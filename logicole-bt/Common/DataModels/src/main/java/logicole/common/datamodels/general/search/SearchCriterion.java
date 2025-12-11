package logicole.common.datamodels.general.search;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchCriterion {
	public static final String SEARCH_METHOD_IN = "in";
	public static final String SEARCH_METHOD_NOT_IN = "nin";

	public static final String SEARCH_METHOD_EQUAL = "eq";
	public static final String SEARCH_METHOD_NOT_EQUAL = "ne";

	public static final String SEARCH_METHOD_GREAT_THAN = "gt";
	public static final String SEARCH_METHOD_GREAT_EQUAL = "gte";

	public static final String SEARCH_METHOD_LESS_THAN = "lt";
	public static final String SEARCH_METHOD_LESS_EQUAL = "lte";

	public static final String SEARCH_METHOD_BETWEEN = "between";

	public static final String SEARCH_METHOD_REGEX = "regex";

	public static final String STATUS_ACTIVE = "ACTIVE";
	public static final String STATUS_INACTIVE = "INACTIVE";
	public static final String STATUS_ALL = "ALL";

	public static final String SEARCH_METHOD_EXISTS = "exists";
	public static final String CUSTOM_BSON_ONLY = "custom-bson-only";


	public String propName;
	public Object[] propValues;
	public String method = SEARCH_METHOD_IN;

}
