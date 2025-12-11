package logicole.common.datamodels.dmlss;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.search.filter.RequestFilter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchInputDmlesInventoryRecord {

    public String queryString;
    public List<RequestFilter> filters;
    public List<String> searchWithinResults;
    public String operator;
}
