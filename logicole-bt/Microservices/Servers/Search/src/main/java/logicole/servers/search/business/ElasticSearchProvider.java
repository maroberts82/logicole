package logicole.servers.search.business;

import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.search.DmlesSearchResponse;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.search.request.ESearchProvider;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.servers.search.dao.ElasticSearchRestDao;
import logicole.servers.search.datamodels.SearchResults;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.io.IOException;
import java.util.Objects;

@Dependent
@SearchProviderType(ESearchProvider.ELASTIC)
public class ElasticSearchProvider implements ISearchProvider {

    @Inject
    private ResponseEntityConverter responseEntityConverter;
    @Inject
    private ElasticSearchRestDao elasticSearchRestDao;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private ElasticSearchBuilder elasticSearchBuilder;

    @Override
    public SearchResults getSearchResultsObject(DmlesSearchRequest searchRequest) throws IOException, ApplicationException {

        Objects.requireNonNull(searchRequest, "DmlesSearchRequest object cannot be null");

        ElasticSearch search = elasticSearchBuilder
                .from(searchRequest.source.from)
                .fields(searchRequest.searchFields)
                .offset(searchRequest.resultSetOffset)
                .size(searchRequest.resultSetSize)
                .queryString(searchRequest.queryString)
                .operator(searchRequest.searchOperator)
                .responseFields(searchRequest.responseFields)
                .searchWithinResults(searchRequest.searchWithinResults)
                .numericSearchSortFields(searchRequest.numericSearchSortFields)
                .sortFields(searchRequest.sortFields)
                .types(searchRequest.source.type)
                .aggregations(searchRequest.aggregations)
                .filters(searchRequest.filters)
                .wholeWordsOnly(searchRequest.wholeWordsOnly)
                .trailingWildcardOnly(searchRequest.trailingWildcardOnly)
                .escapeSpecialCharacters(searchRequest.escapeSpecialCharacters)
                .collapseField(searchRequest.collapseField)
                .build();

        return elasticSearchRestDao.getSearchResults(search);
    }

    @Override
    public HealthCheckResult checkHealth() {
        return elasticSearchRestDao.checkHealth();
    }

    @Override
    public String getSearchResults(DmlesSearchRequest searchRequest) throws IOException, ApplicationException {
        SearchResults rre = getSearchResultsObject(searchRequest);
        DmlesSearchResponse response = responseEntityConverter.convert(rre, true);

        return jsonUtil.serialize(response);
    }

    @Override
    public DmlesSearchResponse getSearchResponseObject(DmlesSearchRequest searchRequest) throws IOException, ApplicationException {
        SearchResults rre = getSearchResultsObject(searchRequest);
        DmlesSearchResponse response = responseEntityConverter.convert(rre, false);
        return response;
    }
}
