package logicole.common.datamodels.general.search;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchCategoryItem <T extends Object>{
	@JsonProperty("value")
	public T value;
	
	public int count;
	
	@JsonSetter("_id")
	public void setId(T id) {
		this.value = id;
	}
	
}
