package cn.sh1rocu.tacz.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * NeoForge(Maven)版本范围 -> Fabric(SemVer) 版本范围，用于转换枪包meta文件的依赖版本
 */
public final class VersionConverter {

    private VersionConverter() {
    }

    private static final Pattern SPLIT = Pattern.compile("(?<=[\\])]),\\s*(?=[\\[(])");

    private static final Pattern INTERVAL = Pattern.compile(
            "^([\\[(])\\s*([^,\\[\\]()\\s]*)\\s*(?:(,)\\s*([^,\\[\\]()\\s]*))?\\s*([\\])])$");

    private static final Pattern BARE = Pattern.compile("^[^,\\[\\]()\\s]+$");

    public static List<String> toList(String range) {
        if (range == null || range.isBlank()) {
            throw new IllegalArgumentException("Empty version range");
        }
        List<String> out = new ArrayList<>();
        for (String part : SPLIT.split(range.trim())) {
            String converted = convert(part.trim(), range);
            if (converted.equals("*")) {
                return List.of("*");
            }
            if (!out.contains(converted)) {
                out.add(converted);
            }
        }
        return out;
    }

    private static String convert(String part, String whole) {
        Matcher m = INTERVAL.matcher(part);
        if (!m.matches()) {
            if (BARE.matcher(part).matches()) {
                return ">=" + part;
            }
            throw new IllegalArgumentException("Invalid version range: " + whole);
        }

        boolean loInclusive = m.group(1).equals("[");
        boolean hiInclusive = m.group(5).equals("]");
        String lo = m.group(2);

        if (m.group(3) == null) {
            if (lo.isEmpty() || !loInclusive || !hiInclusive) {
                throw new IllegalArgumentException("Invalid version range: " + whole);
            }
            return lo;
        }

        String hi = m.group(4);
        if (lo.isEmpty() && hi.isEmpty()) {
            return "*";
        }
        if (!lo.isEmpty() && lo.equals(hi)) {
            if (loInclusive && hiInclusive) {
                return lo;
            }
            throw new IllegalArgumentException("Empty version range: " + whole);
        }

        List<String> conds = new ArrayList<>(2);
        if (!lo.isEmpty()) conds.add((loInclusive ? ">=" : ">") + lo);
        if (!hi.isEmpty()) conds.add((hiInclusive ? "<=" : "<") + hi);
        return String.join(" ", conds);
    }
}