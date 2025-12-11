package logicole.servers.communications.dao;

import com.mongodb.BasicDBObject;
import logicole.common.datamodels.communications.ehr.WebServiceClientLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.servers.persistence.query.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class WebServiceClientLogDao extends BaseCommunicationsDao<WebServiceClientLogRecord> {
    private static final String COLLECTION_NAME = "WebServiceClientLog";
    private static final String RESPONSE_CODE_PATH = "responseCode";

    public WebServiceClientLogDao() {
        super(WebServiceClientLogRecord.class, COLLECTION_NAME);
    }

    public List<WebServiceClientLogRecord> getOutgoingTrafficRecords(DateRange dateRange,
                                                                     Integer responseCode) {
        Query<WebServiceClientLogRecord> query = getQuery();
        if (dateRange.startDate != null) {
            query.criteria("actionDate").greaterThanOrEq(dateRange.startDate);
        }
        if (dateRange.endDate != null) {
            query.criteria("actionDate").lessThan(dateRange.endDate);
        }
        if (responseCode != null) {
            query.criteria(RESPONSE_CODE_PATH).equal(responseCode);
        }

        return query.asList();
    }

    public List<Integer> getResponseCodeList() {
        List<Integer> responseCodeList = distinct(Integer.class, RESPONSE_CODE_PATH);
        Collections.sort(responseCodeList);

        return responseCodeList;
    }
}
