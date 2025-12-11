package logicole.servers.abi.utils;

import logicole.common.general.util.string.StringUtil;

import java.util.regex.Pattern;

public final class ABiRegExUtil {
    public static Pattern createContainsPattern(String filterData) {
        return Pattern.compile(getQuotedString(filterData), Pattern.CASE_INSENSITIVE);
    }

    public static Pattern createStartsWithPattern(String filterData) {
        return Pattern.compile("^" + getQuotedString(filterData) + " ", Pattern.CASE_INSENSITIVE);
    }

    public static Pattern createEndsWithPattern(String filterData) {
        return Pattern.compile(" " + getQuotedString(filterData) + "$", Pattern.CASE_INSENSITIVE);
    }

    public static Pattern createExactPattern(String filterData) {
        return Pattern.compile("^" + getQuotedString(filterData) + "$");
    }

    protected static String getQuotedString(String filterData) {
        String trimmedFilterData = filterData.trim();
        String quotedString = StringUtil.escapeRegExSpecialCharacters(trimmedFilterData);
        return quotedString;
    }
}