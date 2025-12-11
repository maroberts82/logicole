package logicole.common.datamodels.slep;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchCriterion {
	public static final String DEFAULT_SEARCH_METHOD_LIKE =  "like";
	public static final String DEFAULT_SEARCH_METHOD_BETWEEN =  "between";
	public static final String DEFAULT_SEARCH_METHOD_IN =  "in";
	public static final String DEFAULT_SEARCH_METHOD_NOT_IN =  "nin";
	public static final String DEFAULT_SEARCH_METHOD_EQUAL =  "equal";
	public static final String DEFAULT_SEARCH_METHOD_LESS_THAN =  "lt";
	public static final String DEFAULT_SEARCH_METHOD_LESS_EQUAL =  "le";
	public static final String DEFAULT_SEARCH_METHOD_GREAT_THAN =  "gt";
	public static final String DEFAULT_SEARCH_METHOD_GREAT_EQUAL =  "ge";
	public static final String DEFAULT_SEARCH_METHOD_START_WITH =  "start";
	public static final String DEFAULT_SEARCH_METHOD_END_WITH =  "end";

	public String propName;
	public Object[] propValues;
	public boolean caseSensitive = false;
	public boolean include = true;
	public boolean includeNull = false;
	public String method = DEFAULT_SEARCH_METHOD_LIKE;

	public SearchCriterion() {}
	
	public SearchCriterion (String propName, Object[] propValues, String method, boolean include, boolean caseSensitive, boolean includeNull) {
		this.propName = propName;
		this.propValues = propValues;
		this.method = method;
		this.include = include;
		this.caseSensitive = caseSensitive;
		this.includeNull = includeNull;
	}
}
