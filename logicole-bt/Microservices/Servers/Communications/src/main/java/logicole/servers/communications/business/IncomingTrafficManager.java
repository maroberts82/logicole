package logicole.servers.communications.business;

import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.HttpEndpointLogDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class IncomingTrafficManager extends BaseManager {

    @Inject
    private HttpEndpointLogDao httpEndpointLogDao;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  httpEndpointLogDao;
    }

    public List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange,
                                                                 Integer responseCode,
                                                                 String externalSystem) {
        return httpEndpointLogDao.getIncomingTrafficRecords(dateRange, responseCode, externalSystem);
    }

    public HttpEndpointLogRecord insertIncomingTrafficRecord(HttpEndpointLogRecord logRecord) {
        return httpEndpointLogDao.insert(logRecord);
    }
}