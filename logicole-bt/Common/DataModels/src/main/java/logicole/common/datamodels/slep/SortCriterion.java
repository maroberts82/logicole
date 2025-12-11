package logicole.common.datamodels.slep;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.general.util.string.StringUtil;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SortCriterion {
	public String propName;
	public String sorting;
	
	public boolean isDescOrder() {
		if ( sorting != null && !sorting.isEmpty() ) {
			return StringUtil.safeToLowercase(sorting).contains("desc");
		}
		return false;
	}

}
