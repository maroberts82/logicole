package logicole.common.datamodels.dmlss.transactionhistory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.search.filter.RequestFilter;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionHistorySearchInput {
    public String queryString;
    public List<RequestFilter> filters = new ArrayList<>();
    public List<String> searchWithinResults = new ArrayList<>();
    public String operator;
}