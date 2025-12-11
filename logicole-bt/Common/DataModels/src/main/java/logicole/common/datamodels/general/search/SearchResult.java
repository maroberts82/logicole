package logicole.common.datamodels.general.search;

import java.util.ArrayList;
import java.util.List;

public class SearchResult<T extends Object> {
	public static final String RESULT_DOCUMENT_NAME = "results";
	
    public Long total;
	public int limit;
	public List<SearchCategory> aggregations = new ArrayList<>();
	public List<T> results = new ArrayList<>();
}
