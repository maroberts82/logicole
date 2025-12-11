package logicole.servers.communications;

import logicole.apis.communications.IEhrBackgroundTaskManagerMicroserviceApi;
import logicole.common.datamodels.communications.ehr.EhrRequestQueueRecord;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.CommunicationsAdminManager;
import logicole.servers.communications.dao.EhrRequestQueueDao;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.io.IOException;

public abstract class BaseEhrBackgroundTaskManagerMicroservice extends Microservice implements IEhrBackgroundTaskManagerMicroserviceApi {

    public BaseEhrBackgroundTaskManagerMicroservice(String name) {
        super(name);
    }

    @Inject
    private EhrRequestQueueDao ehrRequestQueueDao;
    @Inject
    private CommunicationsAdminManager communicationsAdminManager;

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = communicationsAdminManager;
    }

    abstract public void run(EhrRequestWrapper wrapper) throws IOException;

    protected void updateStatus(EhrRequestQueueRecord record, String status, String notes) {
        record.status = status;
        record.notes = notes;
        ehrRequestQueueDao.update(record);

    }
}
