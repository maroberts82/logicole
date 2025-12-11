package logicole.servers.search.business;

import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.search.DmlesSearchResponse;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.datamodels.search.request.ESearchProvider;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class SearchManager extends BaseManager {

    /*
     * To dynamically select a searchProvider:
     * 1. Uncomment the searchProviders variable.
     * 2. Comment out the searchProvider variable
     * 3. In the getSearchResults() method uncomment the searchProviders.select.
     */
    /*
    @Inject
    @Any
    private Instance<ISearchProvider> searchProviders;
    */
    /*
     * Search provider could optionally be hard coded.
     * 1. Comment out the searchProviders variable above.
     * 2. Uncomment the searchProvider variable below.
     * 3. Change the SearchProvider to the desired provider.
     * 4. In the getSearchResults() method comment out the searchProviders.select.
     */
     @Inject
     @SearchProviderType(ESearchProvider.ELASTIC)
     private ElasticSearchProvider searchProvider;

    /**
     * Call provider specific search methods
     */

    @Override
    public HealthCheckResult checkHealth() {
        return super.checkHealth(false);
    }

    public String getSearchResults(DmlesSearchRequest searchRequest) throws IOException {
        String response = "";

        if (searchRequest == null) return response;

        if (!StringUtil.isEmptyOrNull(searchRequest.queryString) || null != searchRequest.aggregations) {
            //ISearchProvider searchProvider = searchProviders.select(SearchProviderAnnotationLiteral.
            //searchProvider(searchRequest.searchProvider)).get();
            if (searchRequest.searchOperator == null) {
                searchRequest.searchOperator = ESearchOperator.OR;
            }

            response = searchProvider.getSearchResults(searchRequest);
        }

        return response;
    }

    public DmlesSearchResponse getSearchResponse(DmlesSearchRequest searchRequest) throws IOException {
        DmlesSearchResponse dmlesSearchResponse = null;

        if (searchRequest == null) return dmlesSearchResponse;

        if (!StringUtil.isEmptyOrNull(searchRequest.queryString) || null != searchRequest.aggregations) {
            //ISearchProvider searchProvider = searchProviders.select(SearchProviderAnnotationLiteral.
            //searchProvider(searchRequest.searchProvider)).get();
            if (searchRequest.searchOperator == null) {
                searchRequest.searchOperator = ESearchOperator.OR;
            }

            dmlesSearchResponse = searchProvider.getSearchResponseObject(searchRequest);
        }

        return dmlesSearchResponse;
    }

    boolean validQueryString(DmlesSearchRequest req) {
        return !StringUtil.isEmptyOrNull(req.queryString);
    }

    boolean aggregationOnlyQuery(DmlesSearchRequest req) {
        return (StringUtil.isEmptyOrNull(req.queryString)
                && req.aggregations != null
                && req.aggregations.size() > 0);
    }

}

