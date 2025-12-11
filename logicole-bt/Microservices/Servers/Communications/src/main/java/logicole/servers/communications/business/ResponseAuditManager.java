package logicole.servers.communications.business;

import logicole.common.datamodels.communications.TranslationConstants;
import logicole.common.datamodels.communications.audit.EDirectionType;
import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.communications.gfebs.GfebsTranslationWrapper;
import logicole.common.datamodels.communications.httpincomingwrapper.EInterfaceSystemType;
import logicole.common.datamodels.communications.ordering.PurchasingStatusDTO;
import logicole.common.datamodels.communications.ordering.PurchasingStatusWrapper;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ObligationSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.communications.x12.X12TranslationWrapper;
import logicole.common.datamodels.communications.xmlorderrequest.XmlOrderStatusTranslationWrapper;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.EntityGlobalLocationNumberDao;
import logicole.servers.communications.dao.ProcessCodeCommunicationsDao;
import logicole.servers.communications.dao.ResponseAuditDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ResponseAuditManager extends BaseManager {
    public static final String FROM_DAAS = "From Daas";
    public static final String FROM_REACHBACK = "From Reachback";
    @Inject
    private ResponseAuditDao responseAuditDao;

    @Inject
    private DateUtil dateUtil;

    @Inject
    private ProcessCodeCommunicationsDao processCodeCommunicationsDao;

    @Inject
    private SequenceManager sequenceManager;

    public ResponseAudit auditMaximo(CommunicationsMaximoResponse response) {
        ResponseAudit responseAudit = new ResponseAudit();

        responseAudit.auditDate = dateUtil.getCurrentUTCDate();
        responseAudit.callNumber = sequenceManager.getNextCallNumberForOrgId(response.owningOrgRef.id).sequence.toString();
        responseAudit.contractNumber = StringUtil.isBlankOrNull(response.maximoWorkRequest.workReqNum)
                ? response.maximoWorkRequest.workOrder : response.maximoWorkRequest.workReqNum;
        responseAudit.currentIndicator = true;

        if (StringUtil.safeEqualsIgnoreCase(response.responseSubtype.displayText, ERequestSubtype.CMMS_WORKREQUEST.displayText)) {
            responseAudit.directionType = EDirectionType.OUTBOUND;
        } else {
            responseAudit.directionType = EDirectionType.INBOUND;
        }

        responseAudit.imageDataId = response.imageDataId;
        responseAudit.owningOrgRef = response.owningOrgRef;
        responseAudit.processCodeId = StringUtil.isBlankOrNull(response.transformationStatus)
                ? processCodeCommunicationsDao.getProcessCodeByProcessCode(response.transmissionStatus).getId()
                : processCodeCommunicationsDao.getProcessCodeByProcessCode(response.transformationStatus).getId();
        responseAudit.requestUuid = response.requestUuid;
        responseAudit.responseType = response.responseType;
        responseAudit.responseSubtype = response.responseSubtype;
        responseAudit.resubmitIndicator = false;
        // skipping shipmentId
        // skipping sourceOfSupplyCode
        // skipping statusCode
        responseAudit.targetFilename = response.transmitFilename;
        responseAudit.userId = response.userId != null ? response.userId : getCurrentUser().fullName;
        responseAudit.transformationStatus = response.transformationStatus;
        responseAudit.transformationStatusDetails = response.transformationStatusDetails;
        responseAudit.transmissionStatus = response.transmissionStatus;
        responseAudit.transmissionStatusDetails = response.transmissionStatusDetails;

        if (responseAudit.directionType.equals(EDirectionType.INBOUND)
                && StringUtil.safeToUppercase(response.transformationStatus).contains("FAIL")) {
            responseAudit.dismissibleErrorInd = true;
        }

        return responseAuditDao.saveResponseAudit(responseAudit);
    }

    public ResponseAudit getResponseAuditById(String id) {
        return responseAuditDao.getResponseAuditById(id);
    }

    public ResponseAudit saveResponseAudit(ResponseAudit responseAudit) {
        return responseAuditDao.saveResponseAudit(responseAudit);
    }

    public List<ResponseAudit> getResponseAuditListByNodeId(String nodeId) {
        return responseAuditDao.getResponseAuditListByNodeId(nodeId);
    }

    public ResponseAudit getResponseAuditByRequestUuid(String requestUuid) {
        return responseAuditDao.getResponseAuditByRequestUuid(requestUuid);
    }

    public ResponseAudit auditOrder(PurchaseOrderSubmitRequest request) {
        request.responseAudit.auditDate = dateUtil.getCurrentUTCDate();

        request.responseAudit.callNumber = setCallNumber(request, request.communicationResponse.owningOrgRef);
        request.responseAudit.contractNumber = setContractNumber(request, EDirectionType.OUTBOUND);
        request.responseAudit.sourceOfSupplyCode = setSourceOfSupplyCode(request);

        request.responseAudit.currentIndicator = true;

        request.responseAudit.directionType = EDirectionType.OUTBOUND;

        request.responseAudit.imageDataId = request.communicationResponse.imageDataId;
        request.responseAudit.owningOrgRef = request.communicationResponse.owningOrgRef;
        request.responseAudit.processCodeId = StringUtil.isBlankOrNull(request.communicationResponse.transformationStatus)
                ? processCodeCommunicationsDao.getProcessCodeByProcessCode(request.communicationResponse.transmissionStatus).getId()
                : processCodeCommunicationsDao.getProcessCodeByProcessCode(request.communicationResponse.transformationStatus).getId();
        request.responseAudit.requestUuid = request.communicationResponse.requestUuid;
        request.responseAudit.responseType = request.communicationResponse.responseType;
        request.responseAudit.responseSubtype = request.communicationResponse.responseSubtype;
        request.responseAudit.resubmitIndicator = false;

        if (Objects.nonNull(request.customerContract)) {
            request.responseAudit.sourceOfSupplyCode = request.customerContract.sosCd;
        }
        // skipping shipmentId
        // skipping statusCode
        request.responseAudit.targetFilename = request.communicationResponse.transmitFilename;
        request.responseAudit.userId = !StringUtil.isBlankOrNull(request.communicationResponse.userId)
                ? request.communicationResponse.userId : getCurrentUser().fullName;
        request.responseAudit.transformationStatus = request.communicationResponse.transformationStatus;
        request.responseAudit.transformationStatusDetails = request.communicationResponse.transformationStatusDetails;
        request.responseAudit.transmissionStatus = request.communicationResponse.transmissionStatus;
        request.responseAudit.transmissionStatusDetails = request.communicationResponse.transmissionStatusDetails;

        request.responseAudit = responseAuditDao.saveResponseAudit(request.responseAudit);

        return request.responseAudit;
    }

    public ResponseAudit auditObligation(ObligationSubmitRequest request) {
        request.responseAudit.auditDate = dateUtil.getCurrentUTCDate();

        request.responseAudit.callNumber = "";
        request.responseAudit.contractNumber = "";
        request.responseAudit.sourceOfSupplyCode = "";

        request.responseAudit.currentIndicator = true;

        request.responseAudit.directionType = EDirectionType.OUTBOUND;

        request.responseAudit.imageDataId = request.communicationResponse.imageDataId;
        request.responseAudit.owningOrgRef = request.communicationResponse.owningOrgRef;
        request.responseAudit.processCodeId = StringUtil.isBlankOrNull(request.communicationResponse.transformationStatus)
                ? processCodeCommunicationsDao.getProcessCodeByProcessCode(request.communicationResponse.transmissionStatus).getId()
                : processCodeCommunicationsDao.getProcessCodeByProcessCode(request.communicationResponse.transformationStatus).getId();
        request.responseAudit.requestUuid = request.communicationResponse.requestUuid;
        request.responseAudit.responseType = request.communicationResponse.responseType;
        request.responseAudit.responseSubtype = request.communicationResponse.responseSubtype;
        request.responseAudit.resubmitIndicator = false;
        // skipping shipmentId
        // skipping statusCode
        request.responseAudit.targetFilename = request.communicationResponse.transmitFilename;
        request.responseAudit.userId = !StringUtil.isBlankOrNull(request.communicationResponse.userId)
                ? request.communicationResponse.userId : getCurrentUser().fullName;
        request.responseAudit.transformationStatus = request.communicationResponse.transformationStatus;
        request.responseAudit.transformationStatusDetails = request.communicationResponse.transformationStatusDetails;
        request.responseAudit.transmissionStatus = request.communicationResponse.transmissionStatus;
        request.responseAudit.transmissionStatusDetails = request.communicationResponse.transmissionStatusDetails;

        request.responseAudit = responseAuditDao.saveResponseAudit(request.responseAudit);

        return request.responseAudit;
    }

    public List<ResponseAudit> getResponseListForDisplay(Date startDate,
                                                         Date endDate,
                                                         String type,
                                                         String subtype,
                                                         String orgId) {
        return responseAuditDao.getResponseListForDisplay(startDate, endDate, type, subtype, orgId);
    }

    public void updateResponseAuditNodeRef(OrganizationRef orgRef) {
        responseAuditDao.updateResponseAuditNodeRef(orgRef);
    }

    public String setContractNumber(PurchaseOrderSubmitRequest request, EDirectionType directionType) {
        String contractNumber = directionType.equals(EDirectionType.OUTBOUND) ? "To - %s" : "From - %s";

        if (StringUtil.isBlankOrNull(request.orderObject.contractNumber)) {
            if (StringUtil.isBlankOrNull(request.responseAudit.contractNumber)) {
                request.responseAudit.contractNumber = String.format(contractNumber, request.orderObject.systemId);
                request.orderObject.contractNumber = request.responseAudit.contractNumber;
            }
        } else {
            request.responseAudit.contractNumber = request.orderObject.contractNumber;
        }

        return request.responseAudit.contractNumber;
    }

    public String setCallNumber(PurchaseOrderSubmitRequest request, OrganizationRef organizationRef) {
        if (StringUtil.isBlankOrNull(request.orderObject.callNumber)) {
            if (StringUtil.isBlankOrNull(request.responseAudit.callNumber)) {
                request.responseAudit.callNumber = sequenceManager.getNextCallNumberForOrgId(organizationRef.id).sequence.toString();
                request.orderObject.callNumber = request.responseAudit.callNumber;
            }
        } else {
            request.responseAudit.callNumber = request.orderObject.callNumber;
        }

        return request.responseAudit.callNumber;
    }

    public String setSourceOfSupplyCode(PurchaseOrderSubmitRequest request) {
        if (Boolean.TRUE.equals(request.orderObject.isSap) && !request.orderObject.orderLineItems.isEmpty()) {
            request.responseAudit.sourceOfSupplyCode = request.orderObject.orderLineItems.get(0).routingIdentifierCode;
        } else {
            if (StringUtil.isBlankOrNull(request.orderObject.sourceOfSupplyCode)) {
                if (StringUtil.isBlankOrNull(request.responseAudit.sourceOfSupplyCode)) {
                    request.responseAudit.sourceOfSupplyCode = request.orderObject.systemId;
                }
            } else {
                request.responseAudit.sourceOfSupplyCode = request.orderObject.sourceOfSupplyCode;
            }
        }

        return request.responseAudit.sourceOfSupplyCode;
    }

    public ResponseAudit auditGfebsInbound(GfebsTranslationWrapper gfebsTranslationWrapper) {
        gfebsTranslationWrapper.responseAudit.auditDate = dateUtil.getCurrentUTCDate();

        if (gfebsTranslationWrapper.requestSubtype.equals(ERequestSubtype.GFEBS_ACKNOWLEDGEMENT_40XX)) {
            gfebsTranslationWrapper.responseAudit.callNumber =
                    gfebsTranslationWrapper.acknowledgementDocument.acknowledgementHeader.blockNumber;
        } else {
            gfebsTranslationWrapper.responseAudit.callNumber =
                    sequenceManager.getNextSequenceForOrgId(
                            gfebsTranslationWrapper.owningOrgRef.id,
                            gfebsTranslationWrapper.requestSubtype.legacyValue).sequence.toString();
        }

        gfebsTranslationWrapper.responseAudit.contractNumber = "From - GFEBS";

        if (gfebsTranslationWrapper.requestSubtype.equals(ERequestSubtype.GFEBS_OBLIGATION_2128)) {
            gfebsTranslationWrapper.responseAudit.sourceOfSupplyCode = "CON";
        } else {
            gfebsTranslationWrapper.responseAudit.sourceOfSupplyCode = "";
        }

        gfebsTranslationWrapper.responseAudit.currentIndicator = true;
        gfebsTranslationWrapper.responseAudit.directionType = EDirectionType.INBOUND;
        gfebsTranslationWrapper.responseAudit.imageDataId = gfebsTranslationWrapper.imageData.getId();
        gfebsTranslationWrapper.responseAudit.owningOrgRef = gfebsTranslationWrapper.owningOrgRef;
        gfebsTranslationWrapper.responseAudit.processCodeId =
                processCodeCommunicationsDao.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_GOOD).getId();
        gfebsTranslationWrapper.responseAudit.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        gfebsTranslationWrapper.responseAudit.transformationStatusDetails = "Translation was successful";
        gfebsTranslationWrapper.responseAudit.resubmitIndicator = false;
        gfebsTranslationWrapper.responseAudit.targetFilename = gfebsTranslationWrapper.httpIncomingWrapper.trackingId;
        gfebsTranslationWrapper.responseAudit.userId = Objects.nonNull(gfebsTranslationWrapper.currentUserBtRef)
                ? gfebsTranslationWrapper.currentUserBtRef.fullName
                : FROM_DAAS;
        gfebsTranslationWrapper.responseAudit.requestUuid = gfebsTranslationWrapper.messageId;
        gfebsTranslationWrapper.responseAudit.responseType = gfebsTranslationWrapper.requestType;
        gfebsTranslationWrapper.responseAudit.responseSubtype = gfebsTranslationWrapper.requestSubtype;

        return saveResponseAudit(gfebsTranslationWrapper.responseAudit);
    }

    public ResponseAudit auditGenericEdiStatusElements(X12TranslationWrapper x12TranslationWrapper,
                                                       PurchasingStatusWrapper pws) {
        ResponseAudit responseAudit = new ResponseAudit();
        responseAudit.auditDate = dateUtil.getCurrentUTCDate();

        if (StringUtil.safeEqualsIgnoreCase(x12TranslationWrapper.senderGLN,
                EntityGlobalLocationNumberDao.DLA_ENTITY_GLOBAL_LOCATION_NUMBER)) {
            if (Objects.nonNull(x12TranslationWrapper.owningOrgRef)) {
                responseAudit.callNumber =
                        sequenceManager.getNextCallNumberForOrgId(x12TranslationWrapper.owningOrgRef.getId())
                                .sequence.toString();
            }
            responseAudit.contractNumber = "From GSA/DLA/FOA";
        } else {
            for (PurchasingStatusDTO status : pws.statusList) {
                if (StringUtil.safeEqualsIgnoreCase(status.documentIdentifierCode, pws.statusSubtype.legacyValue)) {
                    responseAudit.contractNumber = status.contractNumber;
                    responseAudit.callNumber = status.callNumber;
                    responseAudit.sourceOfSupplyCode = status.sourceOfSupply;
                    break;
                }
            }
        }

        responseAudit.currentIndicator = true;
        responseAudit.directionType = EDirectionType.INBOUND;
        responseAudit.imageDataId = x12TranslationWrapper.imageData.getId();
        responseAudit.owningOrgRef = x12TranslationWrapper.owningOrgRef;
        responseAudit.transformationStatus = x12TranslationWrapper.responseAudit.transformationStatus;
        responseAudit.transformationStatusDetails = x12TranslationWrapper.responseAudit.transformationStatusDetails;
        responseAudit.processCodeId =
                processCodeCommunicationsDao.getProcessCodeByProcessCode(x12TranslationWrapper.responseAudit.transformationStatus).getId();
        responseAudit.resubmitIndicator = false;
        responseAudit.targetFilename = x12TranslationWrapper.httpIncomingWrapper.trackingId;
        responseAudit.userId = Objects.nonNull(x12TranslationWrapper.currentUserBtRef)
                ? x12TranslationWrapper.currentUserBtRef.fullName
                : FROM_DAAS;
        responseAudit.requestUuid = x12TranslationWrapper.messageId;
        responseAudit.responseType = x12TranslationWrapper.responseAudit.responseType;
        responseAudit.responseSubtype = x12TranslationWrapper.responseAudit.responseSubtype;
        responseAudit.transmissionStatus = x12TranslationWrapper.responseAudit.transmissionStatus;
        responseAudit.transmissionStatusDetails = x12TranslationWrapper.responseAudit.transmissionStatusDetails;

        return saveResponseAudit(responseAudit);
    }

    public ResponseAudit auditXmlOrderStatus(XmlOrderStatusTranslationWrapper xmlOrderStatusTranslationWrapper) {
        xmlOrderStatusTranslationWrapper.responseAudit.auditDate = dateUtil.getCurrentUTCDate();
        String userIdDefaultText = FROM_DAAS;

        if (!StringUtil.isBlankOrNull(xmlOrderStatusTranslationWrapper.orderStatus.documentContent.milstripRecords.milstripRecord.get(0).callNum)) {
            xmlOrderStatusTranslationWrapper.responseAudit.callNumber =
                    xmlOrderStatusTranslationWrapper.orderStatus.documentContent.milstripRecords.milstripRecord.get(0).callNum;
        } else {
            xmlOrderStatusTranslationWrapper.responseAudit.callNumber =
                    sequenceManager.getNextSequenceForOrgId(
                            xmlOrderStatusTranslationWrapper.owningOrgRef.id,
                            xmlOrderStatusTranslationWrapper.responseAudit.responseSubtype.legacyValue).sequence.toString();
        }

        if (!StringUtil.isBlankOrNull(xmlOrderStatusTranslationWrapper.orderStatus.documentContent.milstripRecords.milstripRecord.get(0).contractNum)) {
            xmlOrderStatusTranslationWrapper.responseAudit.contractNumber =
                    xmlOrderStatusTranslationWrapper.orderStatus.documentContent.milstripRecords.milstripRecord.get(0).contractNum;
        } else {
            final String interfaceSystem =
                    StringUtil.safeToUppercase(xmlOrderStatusTranslationWrapper.httpIncomingWrapper.interfaceSystem.toString());

            if (StringUtil.safeEqualsIgnoreCase(interfaceSystem, EInterfaceSystemType.ECAT.toString())) {
                xmlOrderStatusTranslationWrapper.responseAudit.contractNumber = "From  ECAT";
            } else {
                // REACHBACK
                xmlOrderStatusTranslationWrapper.responseAudit.contractNumber = FROM_REACHBACK;
                userIdDefaultText = FROM_REACHBACK;
            }
        }

        xmlOrderStatusTranslationWrapper.responseAudit.currentIndicator = true;
        xmlOrderStatusTranslationWrapper.responseAudit.directionType = EDirectionType.INBOUND;
        xmlOrderStatusTranslationWrapper.responseAudit.imageDataId = xmlOrderStatusTranslationWrapper.imageData.getId();
        xmlOrderStatusTranslationWrapper.responseAudit.owningOrgRef = xmlOrderStatusTranslationWrapper.owningOrgRef;
        xmlOrderStatusTranslationWrapper.responseAudit.processCodeId =
                processCodeCommunicationsDao.getProcessCodeByProcessCode(xmlOrderStatusTranslationWrapper.responseAudit.transformationStatus).getId();
        xmlOrderStatusTranslationWrapper.responseAudit.resubmitIndicator = false;
        xmlOrderStatusTranslationWrapper.responseAudit.targetFilename = xmlOrderStatusTranslationWrapper.httpIncomingWrapper.trackingId;
        xmlOrderStatusTranslationWrapper.responseAudit.userId = Objects.nonNull(xmlOrderStatusTranslationWrapper.currentUserBtRef)
                ? xmlOrderStatusTranslationWrapper.currentUserBtRef.fullName
                : userIdDefaultText;
        xmlOrderStatusTranslationWrapper.responseAudit.requestUuid = xmlOrderStatusTranslationWrapper.messageId;

        return saveResponseAudit(xmlOrderStatusTranslationWrapper.responseAudit);
    }
}
