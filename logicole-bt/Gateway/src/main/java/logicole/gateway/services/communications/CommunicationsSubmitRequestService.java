package logicole.gateway.services.communications;

import logicole.apis.communications.ICommunicationsSubmitRequestMicroserviceApi;
import logicole.common.datamodels.communications.TranslationConstants;
import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.httpincomingwrapper.HttpIncomingWrapper;
import logicole.common.datamodels.communications.maximo.MaximoDocInfo;
import logicole.common.datamodels.communications.maximo.MaximoDocument;
import logicole.common.datamodels.communications.maximo.MaximoWorkRequest;
import logicole.common.datamodels.communications.maximo.MaximoWorkRequestOutboundWrapper;
import logicole.common.datamodels.communications.pricelookup.InboundTranslationResponse;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityAllocationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityConfigurationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityFunctionWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityMeasurementWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityOccupancyWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityPermitWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityReviewWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.InstallationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.RealPropertyWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.SiteWrapper;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.response.InitialCommunicationsResponse;
import logicole.common.datamodels.communications.response.LogicoleQuickResponse;
import logicole.common.datamodels.communications.translationrequests.ExpenseSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.ObligationSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.finance.output.Expense;
import logicole.common.datamodels.finance.output.Obligations;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.datamodels.order.order.OrderInformation;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.order.OrderService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.realproperty.FacilityService;
import logicole.gateway.services.realproperty.InstallationService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;


@ApplicationScoped
public class CommunicationsSubmitRequestService extends BaseGatewayService<ICommunicationsSubmitRequestMicroserviceApi> {

    private static final String PRIORITY_GROUP_EMERGENCY = "Emergency";
    private static final String PRIORITY_GROUP_URGENT = "Urgent";
    private static final String CLASSIFICATION_TYPE_NAME_RECURRING_WORK = "Recurring Work";

    
    @Inject
    private JSONUtil jsonUtil;

    @Inject
    private StringUtil stringUtil;
    @Inject
    private DateUtil dateUtil;

    @Inject
    CommunicationsTranslationService communicationsTranslationService;

    @Inject
    CommunicationsTransmitService communicationsTransmitService;

    @Inject
    CommunicationsXmlValidationService communicationsXmlValidationService;

    @Inject
    FacilityService facilityService;

    @Inject
    InstallationService installationService;

    @Inject
    ResponseAuditService responseAuditService;

    @Inject
    CommunicationsResponseService communicationsResponseService;

    @Inject
    OrganizationService organizationService;

    @Inject
    OrderService orderService;

    public CommunicationsSubmitRequestService() {
        super("CommunicationsSubmitRequest");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public CommunicationResponse submitPurchaseOrderRequest(OrderDTO order) {
        CommunicationResponse orderResponse;
        PurchaseOrderSubmitRequest orderRequest;

        orderRequest = communicationsTranslationService.translatePurchaseOrder(order);
        orderResponse = orderRequest.communicationResponse;

        orderRequest.responseAudit = responseAuditService.auditOrder(orderRequest);

        if (orderResponse.transformationStatus.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            try {
                communicationsTransmitService.queuePurchaseOrderRequestForTransmit(orderRequest);
            } catch (ApplicationException ex) {
                orderResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
                orderResponse.transmissionStatusDetails =
                        String.format("Unable to put request onto the queue to transmit - %s", ex.getMessage());
            }
        } else {
            orderResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
            orderResponse.transmissionStatusDetails = "Transmit not attempted because of translation failure";
        }

        try {
            logger.info("Output Order Response (after translation) - {}", jsonUtil.serialize(orderResponse));
        } catch (IOException ex) {
            logger.info("Error serializing Order Response.", ex);
        }

        return orderResponse;
    }

    public CommunicationResponse processOrderResubmit(String orderId) {
        OrderDTO order = orderService.getOrderById(orderId);

        return submitPurchaseOrderRequest(order);
    }

    public List<OrderInformation> getDlaGsaOrderList(){
        return orderService.getDlaGsaOrderList();
    }

    public InitialCommunicationsResponse submitFacilityDataSyncRequest(FacilityWrapper facilityWrapper) {
        String responseUuid = stringUtil.getUUID();
        RealPropertyWrapper realPropertyWrapper = null;
        InitialCommunicationsResponse returnResponse = new InitialCommunicationsResponse();
        returnResponse.uniqueResponseId = responseUuid;

        try {
            realPropertyWrapper = communicationsTranslationService.translateFacilityForDataSync(facilityWrapper,
                responseUuid);
        } catch (ApplicationException ex) {
            logger.error("An error occurred translating the the Facility data (id = "
                + facilityWrapper.requestId
                + ")");
            realPropertyWrapper = null;
        }

        if (null != realPropertyWrapper && null != realPropertyWrapper.payload) {
            returnResponse = communicationsTransmitService.syncRealPropertyData(realPropertyWrapper);
            returnResponse.uniqueResponseId = responseUuid;
        }

        return returnResponse;
    }

    public InitialCommunicationsResponse submitFacilityAllocationDataSyncRequest(
            FacilityAllocationWrapper facilityAllocationWrapper) {
        String responseUuid = stringUtil.getUUID();
        RealPropertyWrapper realPropertyWrapper = null;
        InitialCommunicationsResponse returnResponse = new InitialCommunicationsResponse();
        returnResponse.uniqueResponseId = responseUuid;

        try {
            realPropertyWrapper = communicationsTranslationService.translateFacilityAllocationForDataSync(
                facilityAllocationWrapper,
                responseUuid);
        } catch (ApplicationException ex) {
            logger.error("An error occurred translating the the Facility Allocation data (id = "
                + facilityAllocationWrapper.requestId
                + ")");
            realPropertyWrapper = null;
        }

        if (null != realPropertyWrapper && null != realPropertyWrapper.payload) {
            returnResponse = communicationsTransmitService.syncRealPropertyData(realPropertyWrapper);
            returnResponse.uniqueResponseId = responseUuid;
        }

        return returnResponse;
    }

    public InitialCommunicationsResponse submitFacilityConfigurationDataSyncRequest(
            FacilityConfigurationWrapper facilityConfigurationWrapper) {
        String responseUuid = stringUtil.getUUID();
        RealPropertyWrapper realPropertyWrapper = null;
        InitialCommunicationsResponse returnResponse = new InitialCommunicationsResponse();
        returnResponse.uniqueResponseId = responseUuid;

        try {
            realPropertyWrapper = communicationsTranslationService.translateFacilityConfigurationForDataSync(
                facilityConfigurationWrapper,
                responseUuid);
        } catch (ApplicationException ex) {
            logger.error("An error occurred translating the the Facility Configuration data (id = "
                + facilityConfigurationWrapper.requestId
                + ")");
            realPropertyWrapper = null;
        }

        if (null != realPropertyWrapper && null != realPropertyWrapper.payload) {
            returnResponse = communicationsTransmitService.syncRealPropertyData(realPropertyWrapper);
            returnResponse.uniqueResponseId = responseUuid;
        }

        return returnResponse;
    }

    public InitialCommunicationsResponse submitFacilityOccupancyDataSyncRequest(
            FacilityOccupancyWrapper facilityOccupancyWrapper) {
        String responseUuid = stringUtil.getUUID();
        RealPropertyWrapper realPropertyWrapper = null;
        InitialCommunicationsResponse returnResponse = new InitialCommunicationsResponse();
        returnResponse.uniqueResponseId = responseUuid;

        try {
            realPropertyWrapper = communicationsTranslationService.translateFacilityOccupancyForDataSync(
                facilityOccupancyWrapper,
                responseUuid);
        } catch (ApplicationException ex) {
            logger.error("An error occurred translating the the Facility Occupancy data (id = "
                + facilityOccupancyWrapper.requestId
                + ")");
            realPropertyWrapper = null;
        }

        if (null != realPropertyWrapper && null != realPropertyWrapper.payload) {
            returnResponse = communicationsTransmitService.syncRealPropertyData(realPropertyWrapper);
            returnResponse.uniqueResponseId = responseUuid;
        }

        return returnResponse;
    }

    public InitialCommunicationsResponse submitFacilityReviewDataSyncRequest(
            FacilityReviewWrapper facilityReviewWrapper) {
        String responseUuid = stringUtil.getUUID();
        RealPropertyWrapper realPropertyWrapper = null;
        InitialCommunicationsResponse returnResponse = new InitialCommunicationsResponse();
        returnResponse.uniqueResponseId = responseUuid;

        try {
            realPropertyWrapper = communicationsTranslationService.translateFacilityReviewForDataSync(
                facilityReviewWrapper,
                responseUuid);
        } catch (ApplicationException ex) {
            logger.error("An error occurred translating the the Facility Review data (id = "
                + facilityReviewWrapper.requestId
                + ")");
            realPropertyWrapper = null;
        }

        if (null != realPropertyWrapper && null != realPropertyWrapper.payload) {
            returnResponse = communicationsTransmitService.syncRealPropertyData(realPropertyWrapper);
            returnResponse.uniqueResponseId = responseUuid;
        }

        return returnResponse;
    }

    public InitialCommunicationsResponse submitFacilityFunctionDataSyncRequest(
            FacilityFunctionWrapper facilityFunctionWrapper) {
        String responseUuid = stringUtil.getUUID();
        RealPropertyWrapper realPropertyWrapper = null;
        InitialCommunicationsResponse returnResponse = new InitialCommunicationsResponse();
        returnResponse.uniqueResponseId = responseUuid;

        try {
            realPropertyWrapper = communicationsTranslationService.translateFacilityFunctionForDataSync(
                facilityFunctionWrapper,
                responseUuid);
        } catch (ApplicationException ex) {
            logger.error("An error occurred translating the the Facility Function data (id = "
                + facilityFunctionWrapper.requestId
                + ")");
            realPropertyWrapper = null;
        }

        if (null != realPropertyWrapper && null != realPropertyWrapper.payload) {
            returnResponse = communicationsTransmitService.syncRealPropertyData(realPropertyWrapper);
            returnResponse.uniqueResponseId = responseUuid;
        }

        return returnResponse;
    }

    public InitialCommunicationsResponse submitFacilityPermitDataSyncRequest(FacilityPermitWrapper facilityPermitWrapper) {
        String responseUuid = stringUtil.getUUID();
        RealPropertyWrapper realPropertyWrapper = null;
        InitialCommunicationsResponse returnResponse = new InitialCommunicationsResponse();
        returnResponse.uniqueResponseId = responseUuid;

        try {
            realPropertyWrapper = communicationsTranslationService.translateFacilityPermitForDataSync(
                facilityPermitWrapper,
                responseUuid);
        } catch (ApplicationException ex) {
            logger.error("An error occurred translating the the Facility Permit data (id = "
                + facilityPermitWrapper.requestId
                + ")");
            realPropertyWrapper = null;
        }

        if (null != realPropertyWrapper && null != realPropertyWrapper.payload) {
            returnResponse = communicationsTransmitService.syncRealPropertyData(realPropertyWrapper);
            returnResponse.uniqueResponseId = responseUuid;
        }

        return returnResponse;
    }

    public InitialCommunicationsResponse submitFacilityMeasurementDataSyncRequest(
            FacilityMeasurementWrapper facilityMeasurementWrapper) {
        String responseUuid = stringUtil.getUUID();
        RealPropertyWrapper realPropertyWrapper = null;
        InitialCommunicationsResponse returnResponse = new InitialCommunicationsResponse();
        returnResponse.uniqueResponseId = responseUuid;

        try {
            realPropertyWrapper = communicationsTranslationService.translateFacilityMeasurementForDataSync(
                facilityMeasurementWrapper,
                responseUuid);
        } catch (ApplicationException ex) {
            logger.error("An error occurred translating the the Facility Measurement data (id = "
                + facilityMeasurementWrapper.requestId
                + ")");
            realPropertyWrapper = null;
        }

        if (null != realPropertyWrapper && null != realPropertyWrapper.payload) {
            returnResponse = communicationsTransmitService.syncRealPropertyData(realPropertyWrapper);
            returnResponse.uniqueResponseId = responseUuid;
        }

        return returnResponse;
    }

    public InitialCommunicationsResponse submitInstallationDataSyncRequest(
            InstallationWrapper installationWrapper) {
        String responseUuid = stringUtil.getUUID();
        RealPropertyWrapper realPropertyWrapper = null;
        InitialCommunicationsResponse returnResponse = new InitialCommunicationsResponse();
        returnResponse.uniqueResponseId = responseUuid;

        try {
            realPropertyWrapper = communicationsTranslationService.translateInstallationForDataSync(
                installationWrapper,
                responseUuid);
        } catch (ApplicationException ex) {
            logger.error("An error occurred translating the the Installation data (id = "
                + installationWrapper.requestId
                + ")");
            realPropertyWrapper = null;
        }

        if (null != realPropertyWrapper && null != realPropertyWrapper.payload) {
            returnResponse = communicationsTransmitService.syncRealPropertyData(realPropertyWrapper);
            returnResponse.uniqueResponseId = responseUuid;
        }

        return returnResponse;
    }

    public InitialCommunicationsResponse submitSiteDataSyncRequest(SiteWrapper siteWrapper) {
        String responseUuid = stringUtil.getUUID();
        RealPropertyWrapper realPropertyWrapper = null;
        InitialCommunicationsResponse returnResponse = new InitialCommunicationsResponse();
        returnResponse.uniqueResponseId = responseUuid;

        try {
            realPropertyWrapper = communicationsTranslationService.translateSiteForDataSync(
                siteWrapper,
                responseUuid);
        } catch (ApplicationException ex) {
            logger.error("An error occurred translating the Site data (id = "
                + siteWrapper.requestId
                + ")");
            realPropertyWrapper = null;
        }

        if (null != realPropertyWrapper && null != realPropertyWrapper.payload) {
            returnResponse = communicationsTransmitService.syncRealPropertyData(realPropertyWrapper);
            returnResponse.uniqueResponseId = responseUuid;
        }

        return returnResponse;
    }

    public InitialCommunicationsResponse submitMaximoWorkRequestRequest(WorkOrder workOrder) {
        MaximoWorkRequest maximoWorkRequest = populateWorkRequestFromWorkOrder(workOrder);
        OrganizationRef nodeRef = workOrder.managedByOrganizationRef;
        CommunicationsMaximoResponse maximoResponse = null;
        MaximoWorkRequestOutboundWrapper maximoWorkRequestOutboundWrapper = new MaximoWorkRequestOutboundWrapper();
        String responseUuid = stringUtil.getUUID();
        InitialCommunicationsResponse returnResponse = new InitialCommunicationsResponse();

        maximoWorkRequestOutboundWrapper.workOrder = workOrder;
        maximoWorkRequestOutboundWrapper.maximoWorkRequest = maximoWorkRequest;

        maximoResponse = communicationsTranslationService.translateMaximoWorkRequest(
                maximoWorkRequestOutboundWrapper, responseUuid, nodeRef);

        maximoResponse.owningOrgRef = nodeRef;
        maximoResponse.workOrderId = workOrder.getId();

        if (!StringUtil.isBlankOrNull(maximoResponse.payload)) {
            returnResponse = communicationsTransmitService.queueMaximoWorkRequestForTransmit(maximoResponse);
        } else {
            responseAuditService.auditMaximo(maximoResponse);
            communicationsResponseService.saveMaximoResponse(maximoResponse);
        }

        returnResponse.uniqueResponseId = responseUuid;

        return returnResponse;
    }

    private MaximoWorkRequest populateWorkRequestFromWorkOrder(WorkOrder workRequest) {
        MaximoWorkRequest maximoWorkRequest = new MaximoWorkRequest();

        Facility facility = facilityService.getFacilityById(workRequest.facilityRef.getId());

        maximoWorkRequest.docInfo = new MaximoDocInfo();

        if (!StringUtil.isBlankOrNull(workRequest.externalWorkOrderId)) {
            maximoWorkRequest.docInfo.action = "UPDATE";
        } else {
            maximoWorkRequest.docInfo.action = "INSERT";
        }
        maximoWorkRequest.docInfo.version = "V1.0";
        maximoWorkRequest.docInfo.timestamp = dateUtil.getCurrentUTCDate();
        maximoWorkRequest.docInfo.source = setStringValue(workRequest.managedByOrganizationRef.nodeIdentifier);
        maximoWorkRequest.docInfo.senderName = setSenderName(workRequest);
        maximoWorkRequest.docInfo.feedbackEmail = setStringValue(getCurrentUser().profile.email);
        maximoWorkRequest.docInfo.changeBy = setStringValue(workRequest.requesterName);

        maximoWorkRequest.workReqNum = setStringValue(workRequest.workOrderNumber);
        maximoWorkRequest.workOrder = setStringValue(workRequest.externalWorkOrderId);
        maximoWorkRequest.subject = setStringValue(workRequest.subject);
        maximoWorkRequest.workReqDesc = setStringValue(workRequest.description);
        maximoWorkRequest.facilityNum = setStringValue(workRequest.facilityRef.facilityNumber);

        if (Objects.nonNull(facility)) {
            maximoWorkRequest.rpuid = setStringValue(facility.facilityRpuid);
        }

        maximoWorkRequest.installName = Objects.nonNull(workRequest.siteRef)
                ? setStringValue(installationService.getInstallationForSite(workRequest.siteRef.id).name)
                : "";

        AtomicReference<String> localRoomList = new AtomicReference<>("");
        workRequest.spaceRefs.forEach(ref -> {
            String rpieList = localRoomList.get();
            if (StringUtil.isBlankOrNull(localRoomList.get())) {
                rpieList = ref.identifier;
            } else {
                rpieList += "," + ref.identifier;
            }
            localRoomList.set(rpieList);
        });

        maximoWorkRequest.localRoomNum = setStringValue(localRoomList.get());    // comma separated list...
        maximoWorkRequest.otherWorkLoc = setStringValue(workRequest.otherLocation);

        AtomicReference<String> rpieIndexNumList = new AtomicReference<>("");
        workRequest.assetRefs.forEach(ref -> {
            String rpieList = rpieIndexNumList.get();
            if (StringUtil.isBlankOrNull(rpieIndexNumList.get())) {
                rpieList = ref.identifier;
            } else {
                rpieList += "," + ref.identifier;
            }
            rpieIndexNumList.set(rpieList);
        });

        maximoWorkRequest.rpieIndexNum = setStringValue(rpieIndexNumList.get());    // comma separated list...

        if (Objects.nonNull(workRequest.cmmsExpenseCenterRef)) {
            maximoWorkRequest.eorCode = setStringValue(workRequest.cmmsExpenseCenterRef.expenseCenterId);
        }

        maximoWorkRequest.requesterName = setStringValue(workRequest.requesterName);
        maximoWorkRequest.requesterPhone = setStringValue(workRequest.requesterContactNumber);
        if ( workRequest.estimatedCostSummary  != null ) {
	        maximoWorkRequest.estEqCost = workRequest.estimatedCostSummary.parts;
	        maximoWorkRequest.estLabCost = workRequest.estimatedCostSummary.labor;
	        maximoWorkRequest.estMatCost = workRequest.estimatedCostSummary.material;
        }
      
        AtomicReference<Date> requiredCompleteDate = new AtomicReference<>();
        AtomicReference<String> specialtyShop = new AtomicReference<>("");

        if (Objects.nonNull(workRequest.assignments)) {
            workRequest.assignments.forEach(assignment -> {
                if (assignment.isLeadShop) {
                    requiredCompleteDate.set(assignment.requiredCompletionDate);
                    specialtyShop.set(assignment.skillRef.name);
                }
            });
        }

        maximoWorkRequest.reqCompleteDate = requiredCompleteDate.get();
        maximoWorkRequest.specialtyShop = setStringValue(specialtyShop.get());
        maximoWorkRequest.leadcraft = setStringValue(specialtyShop.get());

        if (Objects.nonNull(workRequest.priorityGroupRef) && Objects.nonNull(workRequest.priorityGroupRef.priority)) {
        	if ( workRequest.priorityGroupRef.name.equalsIgnoreCase(PRIORITY_GROUP_EMERGENCY)) {
                maximoWorkRequest.woPriority = 5;
        	} else if ( workRequest.priorityGroupRef.name.equalsIgnoreCase(PRIORITY_GROUP_URGENT)) {
                maximoWorkRequest.woPriority = 3;
        	} else {
                maximoWorkRequest.woPriority = 1;
        	}
    
        } else {
            maximoWorkRequest.woPriority = 1;
        }

        if (Objects.nonNull(workRequest.classificationTypeRef) && CLASSIFICATION_TYPE_NAME_RECURRING_WORK.equalsIgnoreCase( workRequest.classificationTypeRef.name)) {
        	maximoWorkRequest.workType = "PM";
        } else {
        	maximoWorkRequest.workType = "";
        }
 
        maximoWorkRequest.classType = Objects.nonNull(workRequest.classificationTypeRef)
                ? setStringValue(workRequest.classificationTypeRef.name) : "";
        maximoWorkRequest.priorityGroup = Objects.nonNull(workRequest.priorityGroupRef)
                ? setStringValue(workRequest.priorityGroupRef.name) : "";
        maximoWorkRequest.workReqStat = setWorkReqStat(workRequest);
        maximoWorkRequest.statusChangeDate = Objects.nonNull(workRequest.workflowState)
                ? workRequest.workflowState.currentStep.stepEntryDate : null;
        maximoWorkRequest.requestDate = workRequest.requestDate;

        return maximoWorkRequest;
    }

    public String submitMaximoWorkOrderForValidation(MaximoDocument workOrder) {
        return communicationsXmlValidationService.validateMaximoWorkOrder(workOrder);
    }

    public String submitExternalEdiForAcceptance(String ediData) {
        return microservice.submitExternalEdiForAcceptance(ediData);
    }

    public String submitExternalEdiForAcceptance(HttpIncomingWrapper daasData) {
        setNodeId(daasData);

        communicationsTranslationService.checkUnitOfMeasureData();

        return microservice.submitExternalEdiForAcceptance(daasData);
    }

    public InboundTranslationResponse submitExternalEdiDataForAcceptance(HttpIncomingWrapper daasData) {
        setNodeId(daasData);

        communicationsTranslationService.checkUnitOfMeasureData();

        return microservice.submitExternalEdiDataForAcceptance(daasData);
    }

    public String submitExternalEcatForAcceptance(HttpIncomingWrapper daasData) {
        setNodeId(daasData);

        return microservice.submitExternalEcatForAcceptance(daasData);
    }

    public String submitExternalGfebsForAcceptance(HttpIncomingWrapper externalData) {
        return microservice.submitExternalGfebsForAcceptance(externalData);
    }

    private void setNodeId(HttpIncomingWrapper daasData) {
        if (!StringUtil.isBlankOrNull(daasData.siteId)) {
            Organization org = organizationService.getOrganizationByOrganizationIdentifier(daasData.siteId);

            if (Objects.nonNull(org)) {
                daasData.nodeId = org.getId();
            } else {
                daasData.nodeId = null;
            }
        }
    }

    private String setStringValue(String inputValue) {
        return !StringUtil.isBlankOrNull(inputValue) ? inputValue : "";
    }

    private String setSenderName(WorkOrder workRequest) {
        String senderName = workRequest.createdByRef != null ? workRequest.createdByRef.fullName : "";

        if (StringUtil.isBlankOrNull(senderName)) {
            senderName = getCurrentUser().profile.getFullName();
        }

        return setStringValue(senderName);
    }

    private String setWorkReqStat(WorkOrder workRequest) {

        String currentStepName = "";
        String previousActionName = "";
        String workReqStat = "";

        if (Objects.nonNull(workRequest.workflowState)) {
            if (!StringUtil.isBlankOrNull(workRequest.workflowState.currentStep.name)) {
                currentStepName = workRequest.workflowState.currentStep.name;
                workReqStat = currentStepName;
            }

            if (!StringUtil.isBlankOrNull(workRequest.workflowState.currentStep.previousActionName)) {
                previousActionName = workRequest.workflowState.currentStep.previousActionName;
            }
        }

        if (!StringUtil.isBlankOrNull(currentStepName)) {
            if (!StringUtil.isBlankOrNull(previousActionName)) {
                workReqStat = currentStepName + "//" + previousActionName;
            }
        } else if (!StringUtil.isBlankOrNull(previousActionName)) {
            workReqStat = previousActionName;
        }

        return setStringValue(workReqStat);
    }

    public CommunicationResponse submitFinancialRequest(Obligations obligations) {
        ObligationSubmitRequest obligationSubmitRequest =
                communicationsTranslationService.translateObligation821(obligations);

        if (obligationSubmitRequest.communicationResponse.transformationStatus.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            try {
                // ***** This is where we should queue the obligationSubmitRequest for transmit, however, we don't have
                // ***** any queues and we can't make any. For now we are going to call the transmit service to do the
                // ***** transmit. This needs to be changed once Kafka topics are available.
                // communicationsTransmitService.queueObligationForTransmit(obligationSubmitRequest);

                obligationSubmitRequest.communicationResponse = communicationsTransmitService.transmitObligation(obligationSubmitRequest);
            } catch (ApplicationException ex) {
                obligationSubmitRequest.communicationResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
                obligationSubmitRequest.communicationResponse.transmissionStatusDetails =
                        String.format("Unable to put request onto the queue to transmit - %s", ex.getMessage());
            }
        } else {
            obligationSubmitRequest.communicationResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
            obligationSubmitRequest.communicationResponse.transmissionStatusDetails = "Transmit not attempted because of translation failure";
        }

        return obligationSubmitRequest.communicationResponse;
    }

    public LogicoleQuickResponse submitFinancialRequest(Expense expense) {
        ExpenseSubmitRequest expenseSubmitRequest = communicationsTranslationService.translateExpense812(expense);

        LogicoleQuickResponse response = new LogicoleQuickResponse();
        response.controlNumber = expense.externalCoordinationId;
        response.logicoleIdentifier = expenseSubmitRequest.communicationResponse.requestUuid;

        if (StringUtil.isEmptyOrNull(expenseSubmitRequest.communicationResponse.transformationStatusDetails)) {
            response.statusDetails =
                    String.format("The Expense Cost Reallocation (%s) has been accepted for translation.",
                            expense.externalCoordinationId);
        } else {
            response.statusDetails = expenseSubmitRequest.communicationResponse.transformationStatusDetails;
        }

        return response;
    }

    public String submitDmlssStatusForAcceptance(HttpIncomingWrapper statusData) {
        return microservice.submitDmlssStatusForAcceptance(statusData);
    }
}
