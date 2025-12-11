package logicole.servers.asset.util;

import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.util.regex.Pattern;

@ApplicationScoped
public class SearchQueryUtil {

    public static final String BEGINS_WITH = "BEGINS_WITH";
    public static final String ENDS_WITH = "ENDS_WITH";
    public static final String CONTAINS = "CONTAINS";

    public Pattern getSearchPattern (String searchInput, String matchOption) {
        String trimmedSearchData = searchInput.trim();
        String escapedSearchString = StringUtil.escapeRegExSpecialCharacters(trimmedSearchData);

        String option = StringUtil.safeToUppercase(matchOption);
        Pattern pattern;

        switch (option) {
            case SearchQueryUtil.BEGINS_WITH:
                pattern = Pattern.compile("^" + escapedSearchString, Pattern.CASE_INSENSITIVE);
                break;
            case SearchQueryUtil.ENDS_WITH:
                pattern = Pattern.compile(escapedSearchString + "$", Pattern.CASE_INSENSITIVE);
                break;
            case SearchQueryUtil.CONTAINS:
            default:
                pattern = Pattern.compile(escapedSearchString, Pattern.CASE_INSENSITIVE);
                break;
        }
        return pattern;
    }
}


