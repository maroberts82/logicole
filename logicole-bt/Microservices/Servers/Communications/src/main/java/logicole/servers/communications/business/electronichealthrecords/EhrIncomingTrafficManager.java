package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.HttpEndpointLogDao;

import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrIncomingTrafficManager extends BaseManager {
    private static final String EHR_EXTERNAL_SYSTEM = "ehr/external";

    @Inject
    private HttpEndpointLogDao httpEndpointLogDao;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  httpEndpointLogDao;
    }

    public List<Integer> getResponseCodeList() {
        return httpEndpointLogDao.getResponseCodeList();
    }

    public List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange,
                                                                 Integer responseCode) {
        return httpEndpointLogDao.getIncomingTrafficRecords(dateRange, responseCode, EHR_EXTERNAL_SYSTEM);
    }

    public HttpEndpointLogRecord insertIncommingTrafficRecord(HttpEndpointLogRecord logRecord) {
        return httpEndpointLogDao.insert(logRecord);
    }
}
