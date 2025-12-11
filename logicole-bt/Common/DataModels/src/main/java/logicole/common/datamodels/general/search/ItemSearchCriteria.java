package logicole.common.datamodels.general.search;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;


@JsonIgnoreProperties(ignoreUnknown = true)
public class ItemSearchCriteria {
	public String manufacturerName;
	public String manufacturerCatalogNumber;
	public String ndc;
	public List<String> managedByNodeIds;

}
