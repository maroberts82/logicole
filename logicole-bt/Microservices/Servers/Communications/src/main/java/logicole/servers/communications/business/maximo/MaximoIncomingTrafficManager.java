package logicole.servers.communications.business.maximo;

import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.HttpEndpointLogDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class MaximoIncomingTrafficManager extends BaseManager {
    private static final String MAXIMO_EXTERNAL_SYSTEM = "maximo/external";

    @Inject
    private HttpEndpointLogDao httpEndpointLogDao;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  httpEndpointLogDao;
    }

    public List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange,
                                                                 Integer responseCode) {
        return httpEndpointLogDao.getIncomingTrafficRecords(dateRange, responseCode, MAXIMO_EXTERNAL_SYSTEM);
    }

    public HttpEndpointLogRecord insertIncomingTrafficRecord(HttpEndpointLogRecord logRecord) {
        return httpEndpointLogDao.insert(logRecord);
    }
}
