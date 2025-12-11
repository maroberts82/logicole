package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrRequestQueueMicroserviceApi;
import logicole.common.datamodels.communications.ehr.*;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.communications.wrapperbuilder.*;

import java.util.*;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrRequestQueueService extends BaseGatewayService<IEhrRequestQueueMicroserviceApi> {

    @Inject
    JSONUtil jsonUtil;

    private Map<String, IEhrRequestWrapperBuilder> processorMap;

    @PostConstruct
    public void postConstruct() {
        processorMap = new HashMap<>();
        processorMap.put(EEhrRequestType.CONVERT_ORDER_AND_SEND_TO_DMLSS.toString(), ehrPOProcessor);
        processorMap.put(EEhrRequestType.SEND_ORDER_CANCELLATION_TO_GENESIS.toString(), ehrConvertSendPoStatusProcessor);
        processorMap.put(EEhrRequestType.CONVERT_PO_STATUS_AND_SEND_TO_GENESIS.toString(), ehrConvertSendPoStatusProcessor);
        processorMap.put(EEhrRequestType.CHECK_DMLSS_CONNECTIVITY.toString(), ehrCheckDmlssConnectivityProcessor);
        processorMap.put(EEhrRequestType.RESUBMIT_PO_STATUS.toString(), ehrResubmitPOStatusProcessor);
    }

    @Inject
    private EhrPOWrapperBuilder ehrPOProcessor;
    @Inject
    private EhrConvertSendPoStatusBuilder ehrConvertSendPoStatusProcessor;
    @Inject
    private EhrCheckDmlssConnectivityWrapperBuilder ehrCheckDmlssConnectivityProcessor;
    @Inject
    private EhrResubmitPOStatusWrapperBuilder ehrResubmitPOStatusProcessor;

    public EhrRequestQueueService() {
        super("EhrRequestQueue");
    }

    public List<EhrRequestQueueRecord> getRequests(DateRange dateRange) {
        return microservice.getRequests(dateRange);
    }

    public String autoPurgeOldRequests() {
        return microservice.autoPurgeOldRequests();
    }

    public Long getPriorRequestCount(Integer olderThanDays) {
        return microservice.getPriorRequestCount(olderThanDays);
    }

    public Long deleteRequest(String requestId) {
        return microservice.deleteRequest(requestId);
    }

    public Long deletePriorRequests(Integer olderThanDays) {
        return microservice.deletePriorRequests(olderThanDays);
    }

    public void processEhrRequest(EhrRequest ehrRequest) throws ApplicationException {
        IEhrRequestWrapperBuilder builder = processorMap.get(ehrRequest.requestType.toString());
        EhrRequestWrapper wrapper = builder.buildWrapper(ehrRequest);
        if (wrapper != null) {
            microservice.processEhrRequest(wrapper);
        }
    }

    public void sendRequest(EhrRequest request) {
        if (microservice.doesRequestAlreadyExist(request)) {
            this.logger.error("ENVIRONMENT ERROR: Staging Request Already Exists.  Check JMS Queues are configured correctly.");
            EhrErrorInformation errorInfo = new EhrErrorInformation();
            errorInfo.category = microservice.getCategoryForRequestType(request.requestType);
            errorInfo.requestId = request.requestId;
            errorInfo.message = "Ignoring duplicate staging request.";
            errorInfo.ex = null;
            errorInfo.sendingPki = request.currentUserBtRef.pkiDn;
            return;
        }

        microservice.createQueueRecord(request);
        microservice.sendRequest(request);
    }
}
