package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.EhrEndpoint;
import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.ehr.EEhrRequestType;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.EhrEndpointDao;
import logicole.servers.communications.dao.EhrRequestQueueDao;

import java.util.List;
import java.util.UUID;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrEndpointManager extends BaseManager {
    @Inject
    private EhrEndpointDao ehrEndpointDao;
    @Inject
    private EhrRequestQueueDao ehrRequestQueueDao;
    @Inject
    private EhrRequestQueueManager ehrRequestQueueManager;
    @Inject
    private JSONUtil jsonUtil;

    public EhrEndpoint getEndpointById(String id) {
        return ehrEndpointDao.getEndpointById(id);
    }

    public List<EhrEndpoint> getEhrEndpoints() {
        return ehrEndpointDao.getEhrEndpoints();
    }

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  ehrEndpointDao;
    }

    public EhrEndpoint getEhrEndpoint() {
        List<EhrEndpoint> endpoints = getEhrEndpoints();

        return endpoints.get(0);
    }

    public EhrRequestResponse checkDmlssConnectivity(List<String> dodaacs) {
        EhrRequestResponse response = new EhrRequestResponse();
        if (ehrRequestQueueDao.isRequestTypeQueued(EEhrRequestType.CHECK_DMLSS_CONNECTIVITY)) {
            response.notes = "A Check Connectivity Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            EhrRequest request =  new EhrRequest();
            request.requestId = response.stagingRequestId;
            request.requestType = EEhrRequestType.CHECK_DMLSS_CONNECTIVITY;
            request.argumentList = dodaacs;
            ehrRequestQueueManager.sendRequest(request);

            response.notes = "A New Check Connectivity Request was queued for processing.";
        }

        return response;
    }

    public EhrEndpoint saveEhrEndpoint(EhrEndpoint ehrEndpoint) {
        return ehrEndpointDao.saveEhrEndpoint(ehrEndpoint);
    }
}
