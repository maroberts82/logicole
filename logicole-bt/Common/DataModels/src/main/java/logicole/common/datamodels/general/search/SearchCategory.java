package logicole.common.datamodels.general.search;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class SearchCategory {
	public String name;
	public String dataType = "String";
	@SuppressWarnings("rawtypes")
	public List<SearchCategoryItem> values;
	
	@JsonIgnore
	public String customizedBson;
}
