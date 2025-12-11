package logicole.servers.search;

import logicole.apis.search.ISearchMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.search.DmlesSearchResponse;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.search.business.SearchManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class SearchMicroservice extends Microservice implements ISearchMicroserviceApi {

    @Inject
    private SearchManager searchManager;

    public SearchMicroservice() {
        super("Search");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = searchManager;
    }

    @Override
    public String getSearchResults(DmlesSearchRequest dmlesSearchRequest)  throws IOException, ApplicationException {
        return searchManager.getSearchResults(dmlesSearchRequest);
    }

    @Override
    public DmlesSearchResponse getSearchResponse(DmlesSearchRequest dmlesSearchRequest) throws IOException, ApplicationException {
        return searchManager.getSearchResponse(dmlesSearchRequest);
    }
}



