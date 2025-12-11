package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.WebServiceClientLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.WebServiceClientLogDao;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrOutgoingTrafficManager extends BaseManager {
    @Inject
    private WebServiceClientLogDao webServiceClientLogDao;

    public List<Integer> getResponseCodeList() {
        return webServiceClientLogDao.getResponseCodeList();
    }

    public List<WebServiceClientLogRecord> getOutgoingTrafficRecords(DateRange dateRange,
                                                                     Integer responseCode) {
        return webServiceClientLogDao.getOutgoingTrafficRecords(dateRange, responseCode);
    }
}
