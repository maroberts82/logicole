package logicole.common.datamodels.general.search;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;


@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchInput {

	public String searchText;
	public List<SearchCriterion> searchCriteria;
	public Integer resultSetSize;
	public Integer resultSetOffset;
	public Boolean logAggregationQuery = false;
}
