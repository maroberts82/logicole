package logicole.common.datamodels.general.search;

import java.util.List;
import java.util.Map;

public class AggregateSearch<T> {
	public SearchInput searchInput;
	public List<String> searchFieldNames;
	public Map<String, SearchCategory> criteriaMap;
	public Map<String, SearchCategory> facetCategoryMap;
	public List<String> projection;
	public int limit;
	public List<String> sort;
	public Class<T> objectType;
	public boolean isPhraseUsedInTextSearch;
}
