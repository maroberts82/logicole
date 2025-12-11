package logicole.common.datamodels.abi.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.search.filter.RequestFilter;

import java.util.List;

@JsonIgnoreProperties({"aggregations"})
public class SearchAbiInput {
    public String queryString;
    public List<RequestFilter> filters;
    public List<String> searchWithinResults;
    public String operator;
    public List<String> searchFields;
}