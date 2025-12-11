package logicole.servers.search.business;

import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.search.DmlesSearchResponse;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.general.exception.ApplicationException;
import logicole.servers.search.datamodels.SearchResults;

import java.io.IOException;

/**
 * All search providers must implement this interface.
 */
public interface ISearchProvider {

    String COMMA = ",";
    String DOUBLE_QUOTE = "\"";
    String ESC_CLOSE_PAREN = "\\)";
    String ESC_DOUBLE_QUOTE = "\"";
    String IN_BETWEEN = "BETWEEN";
    String IN_EQ = "EQ";
    String IN_GT = "GT";
    String IN_GTE = "GTE";
    String IN_LT = "LT";
    String IN_LTE = "LTE";
    String OUT_EQ = ":";
    String OUT_GT = ":>";
    String OUT_GTE = ":>=";
    String OUT_LT = ":<";
    String OUT_LTE = ":<=";
    String OUT_RANGE_CLOSE = "]";
    String OUT_RANGE_OPEN = ":[";
    String OUT_RANGE_TO = "TO";
    String SINGLE_QUOTE = "'";
    String SPACE = " ";
    String WHITE_SPACE = "\\s";
    String WORD_BOUNDARY = "\\b";
    String RSP_JSON_HITS = "hits";
    String RSP_JSON_FIELDS = "fields";
    String RSP_JSON_TOTAL_HITS = "total";
    String RSP_JSON_QUERY_TIME_MS = "took";
    String RSP_JSON_AGGREGATIONS = "aggregations";

    String getSearchResults(DmlesSearchRequest searchRequest) throws IOException, ApplicationException;

    DmlesSearchResponse getSearchResponseObject(DmlesSearchRequest searchRequest) throws IOException, ApplicationException;

    SearchResults getSearchResultsObject(DmlesSearchRequest searchRequest) throws IOException, ApplicationException;

    HealthCheckResult checkHealth();
}
