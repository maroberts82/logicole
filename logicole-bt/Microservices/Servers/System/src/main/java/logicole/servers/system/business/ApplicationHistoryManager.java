package logicole.servers.system.business;

import logicole.common.datamodels.history.ApplicationHistory;
import logicole.common.datamodels.system.ApplicationHistorySearch;
import logicole.common.general.exception.InvalidDataException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.system.dao.ApplicationHistoryDao;

import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ApplicationHistoryManager extends BaseManager{

    @Inject
    private ApplicationHistoryDao applicationHistoryDao;


    public void saveApplicationHistory(ApplicationHistory history) {
        applicationHistoryDao.insert(history);
    }


    public String getApplicationHistory(ApplicationHistorySearch applicationHistorySearch)  {
//        DmlesSearchRequest searchRequest = new DmlesSearchRequest();
//        searchRequest.searchOperator = SearchOperator.AND;
//        searchRequest.queryString = queryStringCleanup.escapeQueryString(applicationHistorySearch.searchString);
//        searchRequest.filters = applicationHistorySearch.filters;
//
////        searchRequest.searchWithinResults = searchInput.searchWithinResults;
////        searchRequest.numericSearchSortFields = NUMERIC_FIELDS;
////        searchRequest.responseFields = RESPONSE_FIELDS;
//
//        searchRequest.aggregations = historyAggregations.getAggregations();
//        searchRequest.source = new DmlesSearchSource("apphistory");
//
////        searchRequest.searchFields = SEARCH_FIELDS;
////        searchRequest.sortFields = SORT_FIELDS;
//
//        searchRequest.resultSetOffset = 0;
//        searchRequest.resultSetSize = 250;
//        return searchService.getSearchResults(searchRequest);
        return null;
    }

    public List<ApplicationHistory> findByInputParameterId(String id) {
        return applicationHistoryDao.findByInputParameterId(id);
    }

    public List<ApplicationHistory> findByApplication(String application) {
        return applicationHistoryDao.findByApplication(application);
    }

    public List<ApplicationHistory> findByUser(String userId) {
        return applicationHistoryDao.findByUser(userId);
    }
}
