package logicole.common.general.util;

import logicole.common.general.util.string.StringUtil;

import java.util.regex.Pattern;

public class RegExUtil {

    public static Pattern makePattern(String filterData) {
        String trimmedFilterData = filterData.trim();
        String quotedString = StringUtil.escapeRegExSpecialCharacters(trimmedFilterData);
        Pattern pattern = Pattern.compile(quotedString, Pattern.CASE_INSENSITIVE);
        return pattern;
    }
}
