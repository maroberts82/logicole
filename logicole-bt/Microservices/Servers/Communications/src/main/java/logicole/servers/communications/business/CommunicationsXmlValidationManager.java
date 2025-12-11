package logicole.servers.communications.business;

import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.communications.gfebs.GfebsTranslationWrapper;
import logicole.common.datamodels.communications.gfebs.acknowledgement.AcknowledgementDocument;
import logicole.common.datamodels.communications.gfebs.assetmaster.AssetMasterDocument;
import logicole.common.datamodels.communications.gfebs.costallocation.CostAllocationDocument;
import logicole.common.datamodels.communications.gfebs.obligation.ObligationDocumentType;
import logicole.common.datamodels.communications.gfebs.purchaseorder.PurchaseOrderDocument;
import logicole.common.datamodels.communications.gfebs.purchaserequisition.PurchaseRequisitionDocument;
import logicole.common.datamodels.communications.gfebs.wbsfundingsource.FundingSourceDocument;
import logicole.common.datamodels.communications.httpincomingwrapper.HttpIncomingWrapper;
import logicole.common.datamodels.communications.maximo.MaximoDocument;
import logicole.common.datamodels.communications.maximo.MaximoWorkOrderInboundWrapper;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.datamodels.communications.xmlorderrequest.XmlOrderStatusTranslationWrapper;
import logicole.common.datamodels.communications.xmlorderrequest.OrderRequest;
import logicole.common.general.util.XmlUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.utils.XmlDocumentUtil;
import logicole.servers.communications.utils.XmlValidator;
import org.xml.sax.SAXException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.Objects;

@ApplicationScoped
public class CommunicationsXmlValidationManager extends BaseManager {

    @Inject
    private CommunicationsQueueManager communicationsQueueManager;
    @Inject
    private DaasAcceptanceManager daasAcceptanceManager;
    @Inject
    private EntityGlobalLocationNumberManager entityGlobalLocationNumberManager;
    @Inject
    private XmlUtil xmlUtil;
    @Inject
    private XmlValidator xmlValidator;

    public String validateMaximoWorkOrder(MaximoDocument workOrder) {
        String validationResult = "Invalid Maximo XML";
        boolean result;
        String workOrderXml = null;

        try {
            if (Objects.isNull(workOrder.docInfo)) {
                throw new SAXException("The Maximo XML does not contain a DOCINFO element");
            }

            if (Objects.isNull(workOrder.workRequest)) {
                throw new SAXException("The Maximo XML does not contain a WORKREQUEST element");
            }

            // NOTE: The XSD handles the case where the RPUID tag is missing or blank, however, since the RPUID tag is
            //       new, this will provide a much more readable and understandable message as to why the validation
            //       failed.
            if (Objects.isNull(workOrder.workRequest.rpuid)
                    || StringUtil.isBlankOrNull(workOrder.workRequest.rpuid.trim())) {
                throw new SAXException("The Maximo XML does not contain a RPUID element or the value is missing");
            }

            workOrderXml = xmlUtil.serialize(workOrder, false);

            result = xmlValidator.validate(XmlValidator.MAXIMO_XSD, workOrderXml);
        } catch (IOException | SAXException e) {
            result = false;
            validationResult = String.format("The Maximo XML is invalid: %s ", e.getMessage());
        }

        if (result) {
            validationResult = "The Maximo XML is valid and has been accepted by LogiCole for processing.";

            MaximoWorkOrderInboundWrapper woWrapper = new MaximoWorkOrderInboundWrapper();
            woWrapper.maximoWorkOrder = workOrder;
            woWrapper.userId = getCurrentUser().fullName;

            try {
                String woWrapperString = jsonUtil.serialize(woWrapper);

                if (!StringUtil.isBlankOrNull(woWrapperString)) {
                    communicationsQueueManager.addResponseToQueue(woWrapperString,
                            CommunicationsQueueManager.MAXIMO_WORK_ORDER_REQUEST_QUEUE);
                }
            } catch (IOException ioe) {
                logger.error(String.format(
                        "An error occured attempting to serialize the inbound Maximo wrapper. The wrapper was not added to the %s queue",
                        CommunicationsQueueManager.MAXIMO_WORK_ORDER_REQUEST_QUEUE), ioe);
            }
        }

        return validationResult;
    }

    public String validateEcatStatus(HttpIncomingWrapper ecatData) {
        String validationResult = "Invalid ECAT XML";

        try {
            OrderRequest orderRequest = xmlUtil.deserialize(ecatData.payload, OrderRequest.class, true);
            OrderRequest.Payload.XmlInterfaceDocument orderStatus = orderRequest.payload.xmlInterfaceDocument;
            EntityGlobalLocationNumber receiverGlobalLocationNumber = null;

            if (!StringUtil.isBlankOrNull(orderRequest.daascRoute.receiver)) {
                receiverGlobalLocationNumber =
                        entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByGln(orderRequest.daascRoute.receiver);
                if (Objects.nonNull(receiverGlobalLocationNumber)
                        && Objects.nonNull(receiverGlobalLocationNumber.entityOrganizationRef)) {
                    ecatData.nodeId = receiverGlobalLocationNumber.entityOrganizationRef.getId();
                }
            }

            String milstripPart = xmlUtil.serialize(orderStatus, true);
            milstripPart = XmlDocumentUtil.cleanXml(milstripPart, true);
            xmlValidator.validate(XmlValidator.E_COMMERCE_MILSTRIP_XSD, milstripPart);
            validationResult =
                    String.format("The ECAT XML (%s) is valid and has been accepted by LogiCole for processing.",
                            ecatData.trackingId);

            XmlOrderStatusTranslationWrapper xmlOrderStatusTranslationWrapper = new XmlOrderStatusTranslationWrapper();
            xmlOrderStatusTranslationWrapper.httpIncomingWrapper = ecatData;
            xmlOrderStatusTranslationWrapper.currentUserBtRef = getCurrentUser();
            xmlOrderStatusTranslationWrapper.orderStatus = orderStatus;

            if (Objects.nonNull(receiverGlobalLocationNumber)) {
                xmlOrderStatusTranslationWrapper.receiverGLN = receiverGlobalLocationNumber.globalLocationNumber;
                xmlOrderStatusTranslationWrapper.owningOrgRef = receiverGlobalLocationNumber.entityOrganizationRef;
            }

            communicationsQueueManager.addResponseToQueue(jsonUtil.serialize(xmlOrderStatusTranslationWrapper),
                    CommunicationsQueueManager.EDI_INGEST_TRANSLATION_BROKER);
        } catch (IOException | SAXException ex) {
            logger.error(String.format("An error occured attempting to evaluate the inbound ECAT XML (%s). %s",
                    ecatData.trackingId, ex.getMessage()));
            validationResult = String.format("The ECAT XML (%s) is invalid: %s ", ecatData.trackingId, ex.getMessage());
        }

        return validationResult;
    }

    public String validateGFEBSDocument(HttpIncomingWrapper gfebsData) {
        String validationResult = "Invalid GFEBS XML";
        String validGfebsMessage = "The GFEBS %s XML (%s) is valid and has been accepted by LogiCole for processing.";
        String gfebsErrorMessage = "An error occured attempting to evaluate the GFEBS %s XML (%s). %s";
        String invalidGfebsMessage = "The GFEBS %s XML (%s) is invalid: %s ";

        switch (gfebsData.interfaceTransaction) {
            case "2064":
                try {
                    CostAllocationDocument ca2064 = xmlUtil.deserialize(gfebsData.payload, CostAllocationDocument.class, true);
                    xmlValidator.validate(XmlValidator.GFEBS_2064_COST_ALLOCATION_XSD, gfebsData.payload);
                    validationResult =
                            String.format(validGfebsMessage, gfebsData.interfaceTransaction, gfebsData.trackingId);
                } catch (IOException | SAXException ex) {
                    logger.error(String.format(gfebsErrorMessage, gfebsData.interfaceTransaction, gfebsData.trackingId, ex));
                    validationResult = String.format(invalidGfebsMessage,
                            gfebsData.interfaceTransaction, gfebsData.trackingId, ex.getMessage());
                }
                break;
            case "2090":
                try {
                    PurchaseRequisitionDocument pr2090 = xmlUtil.deserialize(gfebsData.payload, PurchaseRequisitionDocument.class, true);
                    xmlValidator.validate(XmlValidator.GFEBS_2090_PURCHASE_REQUISITION, gfebsData.payload);
                    validationResult =
                            String.format(validGfebsMessage, gfebsData.interfaceTransaction, gfebsData.trackingId);
                } catch (IOException | SAXException ex) {
                    logger.error(String.format(gfebsErrorMessage, gfebsData.interfaceTransaction, gfebsData.trackingId, ex));
                    validationResult = String.format(invalidGfebsMessage,
                            gfebsData.interfaceTransaction, gfebsData.trackingId, ex.getMessage());
                }
                break;
            case "2091":
                try {
                    PurchaseOrderDocument pO2091 = xmlUtil.deserialize(gfebsData.payload, PurchaseOrderDocument.class, true);
                    xmlValidator.validate(XmlValidator.GFEBS_2091_PURCHASE_ORDER_XSD, gfebsData.payload);
                    validationResult =
                            String.format(validGfebsMessage, gfebsData.interfaceTransaction, gfebsData.trackingId);
                } catch (IOException | SAXException ex) {
                    logger.error(String.format(gfebsErrorMessage, gfebsData.interfaceTransaction, gfebsData.trackingId, ex));
                    validationResult = String.format(invalidGfebsMessage,
                            gfebsData.interfaceTransaction, gfebsData.trackingId, ex.getMessage());
                }
                break;
            case "2128":
                try {
                    xmlValidator.validate(XmlValidator.GFEBS_2128_OBLIGATION_XSD, gfebsData.payload);
                    ObligationDocumentType obl2128 = xmlUtil.deserialize(gfebsData.payload, ObligationDocumentType.class, true);
                    validationResult =
                            String.format(validGfebsMessage, gfebsData.interfaceTransaction, gfebsData.trackingId);

                    GfebsTranslationWrapper translationWrapper = new GfebsTranslationWrapper();
                    translationWrapper.currentUserBtRef = getCurrentUser();
                    translationWrapper.obligationDocument = obl2128;
                    translationWrapper.httpIncomingWrapper = gfebsData;
                    translationWrapper.requestType = ERequestType.GFEBS;
                    translationWrapper.requestSubtype = ERequestSubtype.GFEBS_OBLIGATION_2128;

                    String wrapper = jsonUtil.serialize(translationWrapper);

                    communicationsQueueManager.addResponseToQueue(wrapper,
                            CommunicationsQueueManager.GFEBS_INBOUND_TRANSLATION_BROKER);
                } catch (IOException | SAXException ex) {
                    logger.error(String.format(gfebsErrorMessage, gfebsData.interfaceTransaction, gfebsData.trackingId, ex));
                    validationResult = String.format(invalidGfebsMessage,
                            gfebsData.interfaceTransaction, gfebsData.trackingId, ex.getMessage());
                }
                break;
            case "2494":
                try {
                    xmlValidator.validate(XmlValidator.GFEBS_2494_FUNDING_SOURCE_XSD, gfebsData.payload);
                    FundingSourceDocument fs2494 = xmlUtil.deserialize(gfebsData.payload, FundingSourceDocument.class, true);
                    validationResult =
                            String.format(validGfebsMessage, gfebsData.interfaceTransaction, gfebsData.trackingId);

                    GfebsTranslationWrapper translationWrapper = new GfebsTranslationWrapper();
                    translationWrapper.currentUserBtRef = getCurrentUser();
                    translationWrapper.fundingSourceDocument = fs2494;
                    translationWrapper.httpIncomingWrapper = gfebsData;
                    translationWrapper.requestType = ERequestType.GFEBS;
                    translationWrapper.requestSubtype = ERequestSubtype.GFEBS_FUNDING_SOURCE_2494;

                    String wrapper = jsonUtil.serialize(translationWrapper);

                    communicationsQueueManager.addResponseToQueue(wrapper,
                            CommunicationsQueueManager.GFEBS_INBOUND_TRANSLATION_BROKER);
                } catch (IOException | SAXException ex) {
                    logger.error(String.format(gfebsErrorMessage, gfebsData.interfaceTransaction, gfebsData.trackingId, ex.getMessage()));
                    validationResult = String.format(invalidGfebsMessage,
                            gfebsData.interfaceTransaction, gfebsData.trackingId, ex.getMessage());
                }
                break;
            case "2503":
                try {
                    AssetMasterDocument am2503 = xmlUtil.deserialize(gfebsData.payload, AssetMasterDocument.class, true);
                    xmlValidator.validate(XmlValidator.GFEBS_2503_ASSET_MASTER_XSD, gfebsData.payload);
                    validationResult =
                            String.format(validGfebsMessage, gfebsData.interfaceTransaction, gfebsData.trackingId);
                } catch (IOException | SAXException ex) {
                    logger.error(String.format(gfebsErrorMessage, gfebsData.interfaceTransaction, gfebsData.trackingId, ex));
                    validationResult = String.format(invalidGfebsMessage,
                            gfebsData.interfaceTransaction, gfebsData.trackingId, ex.getMessage());
                }
                break;
            case "4008":
            case "4011":
            case "40XX":
                try {
                    xmlValidator.validate(XmlValidator.GFEBS_4008_4011_ACKNOWLEDGEMENT_XSD, gfebsData.payload);
                    AcknowledgementDocument ack40xx = xmlUtil.deserialize(gfebsData.payload,
                            AcknowledgementDocument.class, true);
                    validationResult =
                            String.format(validGfebsMessage, gfebsData.interfaceTransaction, gfebsData.trackingId);

                    GfebsTranslationWrapper translationWrapper = new GfebsTranslationWrapper();
                    translationWrapper.currentUserBtRef = getCurrentUser();
                    translationWrapper.acknowledgementDocument = ack40xx;
                    translationWrapper.httpIncomingWrapper = gfebsData;
                    translationWrapper.requestType = ERequestType.GFEBS;
                    translationWrapper.requestSubtype = ERequestSubtype.GFEBS_ACKNOWLEDGEMENT_40XX;

                    String wrapper = jsonUtil.serialize(translationWrapper);

                    communicationsQueueManager.addResponseToQueue(wrapper,
                            CommunicationsQueueManager.GFEBS_INBOUND_TRANSLATION_BROKER);
                } catch (IOException | SAXException ex) {
                    logger.error(String.format(gfebsErrorMessage, gfebsData.interfaceTransaction, gfebsData.trackingId, ex));
                    validationResult = String.format(invalidGfebsMessage,
                            gfebsData.interfaceTransaction, gfebsData.trackingId, ex.getMessage());
                }
                break;
            default:
                break;

        }

        return validationResult;
    }

    public String validateDmlssStatus(HttpIncomingWrapper statusData) {
        String validationResult = "Invalid status XML.";

        try {
            OrderRequest orderRequest = xmlUtil.deserialize(statusData.payload, OrderRequest.class, true);

            if (Objects.nonNull(orderRequest)
                    && Objects.nonNull(orderRequest.daascRoute)
                    && Objects.nonNull(orderRequest.payload)
                    && Objects.nonNull(orderRequest.payload.xmlInterfaceDocument)) {
                validationResult = validateDmlssStatus(statusData, orderRequest);
            }
        } catch (IOException | SAXException ex) {
            logger.error(String.format("An error occurred attempting to validate the inbound status XML (%s). %s",
                    statusData.trackingId, ex.getMessage()));
            validationResult = String.format("The status XML (%s) is invalid: %s ", statusData.trackingId, ex.getMessage());
        }

        return validationResult;
    }

    public String validateDmlssStatus(HttpIncomingWrapper statusData,
                                      OrderRequest orderRequest) throws IOException, SAXException {
        String returnResult;
        OrderRequest.Payload.XmlInterfaceDocument orderStatus = orderRequest.payload.xmlInterfaceDocument;
        EntityGlobalLocationNumber receiverGlobalLocationNumber = null;
        EntityGlobalLocationNumber senderGlobalLocationNumber = null;

        String milstripPart = xmlUtil.serialize(orderStatus, true);
        milstripPart = XmlDocumentUtil.cleanXml(milstripPart, true);
        xmlValidator.validate(XmlValidator.E_COMMERCE_MILSTRIP_XSD, milstripPart);
        returnResult =
                String.format("The status XML (%s) is valid and has been accepted by LogiCole for processing.",
                        statusData.trackingId);

        statusData.siteId = determineStatusReceiverFromDocumentNumber(orderStatus);

        if (!StringUtil.isBlankOrNull(statusData.siteId)) {
            receiverGlobalLocationNumber =
                    entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByEntityIdentifier(statusData.siteId);
            if (Objects.nonNull(receiverGlobalLocationNumber)
                    && Objects.nonNull(receiverGlobalLocationNumber.entityOrganizationRef)) {
                statusData.nodeId = receiverGlobalLocationNumber.entityOrganizationRef.getId();
            }
        } else {
            String errorMessage = "The status XML (%s) is invalid. The document number is missing or invalid. Cannot determine ownership.";
            logger.error(String.format(errorMessage, statusData.trackingId));
            returnResult = String.format(errorMessage, statusData.trackingId);

            return returnResult;
        }

        if (!StringUtil.isBlankOrNull(orderRequest.daascRoute.sender)) {
            senderGlobalLocationNumber =
                    entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByGln(orderRequest.daascRoute.sender);
        }

        XmlOrderStatusTranslationWrapper xmlOrderStatusTranslationWrapper = new XmlOrderStatusTranslationWrapper();
        xmlOrderStatusTranslationWrapper.httpIncomingWrapper = statusData;
        xmlOrderStatusTranslationWrapper.currentUserBtRef = getCurrentUser();
        xmlOrderStatusTranslationWrapper.orderStatus = orderStatus;

        if (Objects.nonNull(receiverGlobalLocationNumber)) {
            xmlOrderStatusTranslationWrapper.receiverGLN = receiverGlobalLocationNumber.globalLocationNumber;
            xmlOrderStatusTranslationWrapper.owningOrgRef = receiverGlobalLocationNumber.entityOrganizationRef;
        }

        if (Objects.nonNull(senderGlobalLocationNumber)) {
            xmlOrderStatusTranslationWrapper.senderGLN = senderGlobalLocationNumber.globalLocationNumber;
        }

        communicationsQueueManager.addResponseToQueue(jsonUtil.serialize(xmlOrderStatusTranslationWrapper),
                CommunicationsQueueManager.EDI_INGEST_TRANSLATION_BROKER);

        return returnResult;
    }

    public String determineStatusReceiverFromDocumentNumber(OrderRequest.Payload.XmlInterfaceDocument orderStatus) {
        String receiver = "";

        if (!orderStatus.documentContent.milstripRecords.milstripRecord.isEmpty()) {
            String docNum = orderStatus.documentContent.milstripRecords.milstripRecord.get(0).documentNum;

            if (!StringUtil.isEmptyOrNull(docNum) && docNum.length() >= 6) {
                receiver = docNum.substring(0, 6);
            }
        }

        return receiver;
    }
}
