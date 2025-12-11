package logicole.servers.communications;

import logicole.apis.communications.IEhrRequestQueueMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.communications.ehr.EEhrRequestType;
import logicole.common.datamodels.communications.ehr.EhrErrorInformation;
import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.datamodels.communications.ehr.EhrRequestQueueRecord;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
import logicole.common.datamodels.general.DateRange;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.electronichealthrecords.EhrRequestQueueManager;

import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class EhrRequestQueueMicroservice extends Microservice implements IEhrRequestQueueMicroserviceApi {
    @Inject
    private EhrRequestQueueManager ehrRequestQueueManager;

    public EhrRequestQueueMicroservice() {
        super("Communications EHR Request Queue");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = ehrRequestQueueManager;
    }

    public List<EhrRequestQueueRecord> getRequests(DateRange dateRange) {

        return ehrRequestQueueManager.getRequests(dateRange);
    }

    public String autoPurgeOldRequests() {
        return ehrRequestQueueManager.autoPurgeOldRequests();
    }

    public Long getPriorRequestCount(Integer olderThanDays) {
        return ehrRequestQueueManager.getPriorRequestCount(olderThanDays);
    }

    public Long deleteRequest(String requestId) {
        return ehrRequestQueueManager.deleteRequest(requestId);
    }

    public Long deletePriorRequests(Integer olderThanDays) {
        return ehrRequestQueueManager.deletePriorRequests(olderThanDays);
    }

    public void processEhrRequest(EhrRequestWrapper wrapper) {
        ehrRequestQueueManager.processEhrRequest(wrapper);
    }

    @Override
    public void sendRequest(EhrRequest request) {
        ehrRequestQueueManager.sendRequest(request);
    }

    @Override
    public boolean doesRequestAlreadyExist(EhrRequest request) {
        return ehrRequestQueueManager.doesRequestAlreadyExist(request);
    }

    @Override
    public EhrRequestQueueRecord createQueueRecord(EhrRequest ehrRequest) {
        return ehrRequestQueueManager.createQueueRecord(ehrRequest);
    }

    @Override
    public void logError(EhrErrorInformation errorInfo) {
        ehrRequestQueueManager.logError(errorInfo);
    }

    @Override
    public String getCategoryForRequestType(EEhrRequestType requestType) {
        return ehrRequestQueueManager.getCategoryForRequestType(requestType);
    }
}
