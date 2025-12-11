package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Dependent
public class HttpEndpointLogDao extends BaseCommunicationsDao<HttpEndpointLogRecord> {
    private static final String COLLECTION_NAME = "HttpEndpointLog";
    private static final String HTTP_RESPONSE_CODE_PATH = "httpResponseCode";

    public HttpEndpointLogDao() {
        super(HttpEndpointLogRecord.class, COLLECTION_NAME);
    }

    public List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange,
                                                                 Integer responseCode,
                                                                 String system) {
        Query<HttpEndpointLogRecord> query = this.getQuery();
        if (Objects.nonNull(dateRange.startDate)) {
            query.criteria("actionDate").greaterThanOrEq(dateRange.startDate);
        }
        if (Objects.nonNull(dateRange.endDate)) {
            query.criteria("actionDate").lessThan(dateRange.endDate);
        }
        if (Objects.nonNull(responseCode)) {
            query.criteria(HTTP_RESPONSE_CODE_PATH).equal(responseCode);
        }
        if (!StringUtil.isBlankOrNull(system)) {
            query.criteria("requestUrl").contains(system);
        }
        return query.asList();
    }

    public List<Integer> getResponseCodeList() {
        List<Integer> responseCodeList = distinct(Integer.class, HTTP_RESPONSE_CODE_PATH);
        Collections.sort(responseCodeList);

        return responseCodeList;
    }
}
