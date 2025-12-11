package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.EEhrRequestType;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.*;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrRequestTypeManager extends BaseManager {

    @Inject
    private DmlssConnectivityManagerMicroservice dmlssConnectivityManagerMicroservice;
    @Inject
    private ConvertAndSendOrderManagerMicroservice convertAndSendOrderManagerMicroservice;
    @Inject
    private OrderCancellationManagerMicroservice orderCancellationManagerMicroservice;
    @Inject
    private ResubmitOrderStatusManagerMicroservice resubmitOrderStatusManager;
    @Inject
    private ConvertAndSendOrderStatusManagerMicroservice convertAndSendOrderStatusManagerMicroservice;

    private Map<EEhrRequestType, EhrRequestTypeInformation> requestTypeMap;

    public EhrRequestTypeManager() {
        requestTypeMap = new HashMap<>();
    }

    @PostConstruct
    public void init() {
        EhrRequestTypeInformation dmlssConnectivityInfo = new EhrRequestTypeInformation();
        dmlssConnectivityInfo.category = "CheckDmlssConnectivity";
        dmlssConnectivityInfo.task = dmlssConnectivityManagerMicroservice;
        requestTypeMap.put(EEhrRequestType.CHECK_DMLSS_CONNECTIVITY, dmlssConnectivityInfo);

        EhrRequestTypeInformation convertAndSendInfo = new EhrRequestTypeInformation();
        convertAndSendInfo.category = "ConvertPurchaseOrderAndSendToDMLSS";
        convertAndSendInfo.task = convertAndSendOrderManagerMicroservice;
        requestTypeMap.put(EEhrRequestType.CONVERT_ORDER_AND_SEND_TO_DMLSS, convertAndSendInfo);

        EhrRequestTypeInformation convertStatusAndSendInfo = new EhrRequestTypeInformation();
        convertStatusAndSendInfo.category = "ConvertPurchaseOrderStatus";
        convertStatusAndSendInfo.task = convertAndSendOrderStatusManagerMicroservice;
        requestTypeMap.put(EEhrRequestType.CONVERT_PO_STATUS_AND_SEND_TO_GENESIS, convertStatusAndSendInfo);

        EhrRequestTypeInformation cancellationInfo = new EhrRequestTypeInformation();
        cancellationInfo.category = "SendOrderCancellation";
        cancellationInfo.task = orderCancellationManagerMicroservice;
        requestTypeMap.put(EEhrRequestType.SEND_ORDER_CANCELLATION_TO_GENESIS, cancellationInfo);

        EhrRequestTypeInformation resubmitPoStatusInfo = new EhrRequestTypeInformation();
        resubmitPoStatusInfo.category = "ResubmitOrderStatus";
        resubmitPoStatusInfo.task = resubmitOrderStatusManager;
        requestTypeMap.put(EEhrRequestType.RESUBMIT_PO_STATUS, resubmitPoStatusInfo);
    }

    public String getCategoryForRequestType(EEhrRequestType requestType) {
        return requestTypeMap.get(requestType).category;
    }

    public BaseEhrBackgroundTaskManagerMicroservice getTaskManagerForRequestType(EEhrRequestType requestType) {
        return requestTypeMap.get(requestType).task;
    }
}
