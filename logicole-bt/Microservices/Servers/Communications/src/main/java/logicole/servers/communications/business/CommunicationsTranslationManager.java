package logicole.servers.communications.business;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.TranslationConstants;
import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.ordering.OrderLineItem;
import logicole.common.datamodels.communications.ordering.OrderObject;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.communications.xmlorderrequest.OrderRequest;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.XmlUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.OrderStatusInquiryEdi869TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.PurchaseOrderTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.RequisitionTranslationInfo;
import logicole.servers.communications.dao.TransmitPropertyCommunicationsDao;
import logicole.servers.communications.utils.XmlDocumentUtil;
import logicole.servers.communications.utils.XmlValidator;
import org.xml.sax.SAXException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

@ApplicationScoped
public class CommunicationsTranslationManager extends BaseManager {
    @Inject
    private X12TranslationManager x12TranslationManager;
    @Inject
    private CommunicationsAdminManager communicationsAdminManager;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private CommunicationsResponseManager communicationsResponseManager;
    @Inject
    private CommunicationsQueueManager communicationsQueueManager;
    @Inject
    private OrderObjectManager orderObjectManager;
    @Inject
    private EntityGlobalLocationNumberManager entityGlobalLocationNumberManager;
    @Inject
    private XmlUtil xmlUtil;
    @Inject
    private XmlValidator xmlValidator;
    @Inject
    private TransmitPropertyCommunicationsDao transmitPropertyCommunicationsDao;
    @Inject
    private ResponseAuditManager responseAuditManager;

    public synchronized PurchaseOrderSubmitRequest translatePurchaseOrder(PurchaseOrderSubmitRequest orderRequest) {
        orderRequest.orderObject = getPurchaseOrderTranslationInfoFromOrder(orderRequest,
                orderRequest.communicationResponse.responseSubtype);
        return translateCommonPurchaseOrder(orderRequest);
    }

    public String determineHexToStringCharacterValue(String separatorOrTerminator) {
        try {
            return (separatorOrTerminator.length() > 1
                    ? Character.toString((char) Integer.parseInt(separatorOrTerminator, 16))
                    : separatorOrTerminator);
        } catch (NumberFormatException ex) {
            return separatorOrTerminator;
        }
    }

    // REVIEWER NOTE: The hardcoded values in this method are there because the Order object is not yet complete.
    //                Once that is complete this method will have to be updated and finalized under a new ticket.
    // TODO: Finish this when the Order object is completed
    public OrderObject getPurchaseOrderTranslationInfoFromOrder(PurchaseOrderSubmitRequest posr,
                                                                ERequestSubtype subtype) {
        posr.orderObject.docType = subtype.legacyValue;

        posr.orderObject.systemId = setSystemId(posr);

        posr.orderObject.dataElementSeparator = posr.dataElementSeparator;
        posr.orderObject.componentElementSeparator = posr.componentElementSeparator;
        posr.orderObject.segmentTerminator = posr.segmentTerminator;

        posr.orderObject.isBsm = false;      // this needs to come from something about the Order
        posr.orderObject.isNora = false;     // this needs to come from something about the Order
        posr.orderObject.isSap = false;
        posr.orderObject.contractNumber = Objects.nonNull(posr.customerContract) ? posr.customerContract.contractNum : "";
        posr.orderObject.callNumber = Objects.nonNull(posr.customerContract) ? posr.customerContract.lastCallNum : "";

        posr.orderObject.transactionDate = setTransactionDate(posr);

        posr.orderObject.deliveryMethodTypeCode = ""; // this needs to come from something about the Order (DRA -> DRS; NUA->NUS; USA -> USE) (not used in 511)
        posr.orderObject.projectCode = ""; // this needs to come from something about the Order (not used in 511)
        posr.orderObject.primeVendorCreditIndicator = "";  // this needs to come from  something about the Order (not used in 511)
        posr.orderObject.dfasDocumentNumber = ""; // this needs to come from something about the Order (not used in 511)
        posr.orderObject.deaNumber = ""; // this needs to come from something about the Order (not used in 511)
        posr.orderObject.holdingIndicator = ""; // this needs to come from something about the Order (not used in 511)
        posr.orderObject.purchaseCardNumber = ""; // this needs to come from something about the Order (not used in 511)

        setPartnerAndSellerDuns(posr.order, posr.orderObject);

        posr.orderObject.testIndicator = determineTestIndicator();
        posr.orderObject.requiredDeliveryDate = dateUtil.getCurrentUTCDate();   // This needs to come from something about the order (not used in 511)
        posr.orderObject.signalCode = ""; // this needs to come from something about the order (not used in 511)
        posr.orderObject.fundCode = getFundCodeFromFundingNodeRef(posr.order.fundingNodeRef);
        posr.orderObject.supplementaryAddress = ""; // this needs to come from something about the order (not used in 511)
        posr.orderObject.customerOrgId = posr.order.buyer.nodeRef.nodeIdentifier;
        posr.orderObject.documentIdentifierCode = "A0A"; // *** this needs to come from something about the order (defaulting for now but this needs to come from the order - used in 511)
        posr.orderObject.transactionPurposeCode = Objects.nonNull(posr.order.transactionPurposeCodeRef)
                ? posr.order.transactionPurposeCodeRef.code : "";
        posr.orderObject.milSvcId = posr.organization.milServiceId;
        posr.orderObject.sourceOfSupplyCode = setSourceOfSupply(posr);
        posr.orderObject.expenseCenter = Objects.nonNull(posr.order.fundingNodeRef)
                ? posr.order.fundingNodeRef.name : "";

        posr.orderObject.orderLineItems = new ArrayList<>();
        posr.order.orderItems.forEach(
                orderItem -> {
                    OrderLineItem orderLineItem = new OrderLineItem();
                    orderLineItem.signalCodeDetail = Objects.nonNull(orderItem.signalCodeRef)
                            ? orderItem.signalCodeRef.code : "";
                    orderLineItem.controlLineItemNumber = orderItem.orderLineNumber;
                    orderLineItem.documentNumber = orderItem.documentNumber;
                    orderLineItem.dueInQuantity = orderItem.requestedQuantity;
                    orderLineItem.unitOfPurchaseCode = orderItem.catalogPurchase.catalog.sellerPackageUnit;
                    orderLineItem.unitOfPurchaseText = orderItem.catalogPurchase.catalog.sellerPackageUnitText;
                    orderLineItem.unitOfPurchasePrice = orderItem.price.getBigDecimalVal();
                    orderLineItem.dapaNumber = orderItem.catalogPurchase.catalog.pricingAgreementIdentifier;
                    orderLineItem.vendorItemNumber = orderItem.catalogPurchase.catalog.sellerProductIdentifier;
                    orderLineItem.demandCode = Objects.nonNull(orderItem.demandCodeRef)
                            ? orderItem.demandCodeRef.code : "";
                    orderLineItem.projectCodeDetail = orderItem.projectCode;
                    orderLineItem.priorityCode = Objects.nonNull(orderItem.priorityCodeRef)
                            ? orderItem.priorityCodeRef.code : "";
                    orderLineItem.distributionCode = Objects.nonNull(orderItem.distributionCodeRef)
                            ? orderItem.distributionCodeRef.code : "";
                    orderLineItem.cognizanceCode = "";          // this needs to come from something about the Order (it is used by the 511)
                    orderLineItem.mediaStatusCode = Objects.nonNull(orderItem.mediaStatusCodeRef)
                            ? orderItem.mediaStatusCodeRef.code : "";
                    orderLineItem.supplementalAddress = orderItem.supplementalAddress;
                    orderLineItem.routingIdentifierCode = orderItem.routingIdentifierCode;
                    orderLineItem.fundCodeDetail = getFundCodeFromFundingNodeRef(orderItem.fundingNodeRef);
                    // TODO: replace orderItem.offer.product.enterpriseProductIdentifierType with corresponding field in CustomerItemSourcing
                    //orderLineItem.typeItemId = orderItem.offer.product.enterpriseProductIdentifierType;     // not used in 511
                    orderLineItem.shortItemDescription = Objects.nonNull(orderItem.catalogPurchase.catalog.itemRef)
                            ? removeSpecialCharacters(orderItem.catalogPurchase.catalog.itemRef.shortItemDescription) : "";
                    orderLineItem.adviceCode = Objects.nonNull(orderItem.adviceCodeRef)
                            ? orderItem.adviceCodeRef.code : "";
                    orderLineItem.contractTypeCode = ""; // this needs to come from something about the Order (not used by 511)
                    orderLineItem.itemId = orderItem.catalogPurchase.catalog.sellerProductIdentifier;
                    orderLineItem.packQuantity = orderItem.catalogPurchase.catalog.sellerPackageQuantity;
                    // this needs to be looked at - using same value for packQuantity
                    // the Order object should have a separate value for this
                    orderLineItem.baseUnitOfMeasureQuantity = orderItem.catalogPurchase.catalog.sellerPackageQuantity;
                    orderLineItem.baseUnitOfMeasureCode = orderItem.catalogPurchase.catalog.sellerPackageUnit;
                    orderLineItem.documentIdentifierCodeDetail = "A0A"; // this needs to come from something about the Order (defaulting for now - used in 511)
                    orderLineItem.requiredDeliveryDate = orderItem.requiredDeliveryDate;

                    // Per Jenna we will populate the order line item expense center with the expense center from the top
                    // level fundingNodeRef.name
                    orderLineItem.expenseCenter = posr.orderObject.expenseCenter;

                    posr.orderObject.orderLineItems.add(orderLineItem);
                });

        return posr.orderObject;
    }

    public String getFundCodeFromFundingNodeRef(FundingNodeRef fundingNodeRef) {
        String returnString = "";

        if (Objects.nonNull(fundingNodeRef) && Objects.nonNull(fundingNodeRef.fundingSourceRefs)
                && Objects.nonNull(fundingNodeRef.fundingSourceRefs.get(0).sloa)) {
            returnString = fundingNodeRef.fundingSourceRefs.get(0).sloa.fundCode;
        }

        return returnString;
    }

    public String removeSpecialCharacters(String input) {
        return input
                .replace(">", " ")
                .replace("~", " ")
                .replaceAll(Pattern.quote("^"), " ")
                .replace("#", " ")
                .replace("&", " ");
    }

    public String determineTestIndicator() {
        return Boolean.TRUE.equals(
                transmitPropertyCommunicationsDao.getTransmitPropertyRecord().daasProperties.x12TestIndicator)
                ? "T"
                : "P";
    }

    public String setSourceOfSupply(PurchaseOrderSubmitRequest posr) {
        String sosCode = Objects.nonNull(posr.customerContract) ? posr.customerContract.sosCd : "";

        if (Objects.nonNull(posr.order.orderItems) && !posr.order.orderItems.isEmpty()) {
            sosCode = posr.order.orderItems.get(0).routingIdentifierCode;
        } else {
            if (StringUtil.isBlankOrNull(sosCode)) {
                sosCode = posr.order.seller.sellerTypeRef.sellerType;
            }
        }

        return sosCode;
    }

    public void setPartnerAndSellerDuns(OrderDTO order, OrderObject orderObject) {
        EntityGlobalLocationNumber sellerEntity;
        EntityGlobalLocationNumber buyerEntity;

        if (Objects.isNull(orderObject.sellerEntity)) {
            if (StringUtil.safeEqualsIgnoreCase(orderObject.systemId, "GSA") || StringUtil.safeEqualsIgnoreCase(orderObject.systemId, "DLA")) {
                sellerEntity = entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByEntityIdentifier("DLA");
            } else {
                sellerEntity = entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByEntityIdentifier(orderObject.systemId);
            }
            orderObject.sellerEntity = sellerEntity;
        } else {
            sellerEntity = orderObject.sellerEntity;
        }

        if (Objects.isNull(orderObject.buyerEntity)) {
            buyerEntity = entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByEntityIdentifier(order.buyer.managedByNodeRef.nodeIdentifier);

            if (Objects.isNull(buyerEntity)) {
                buyerEntity = entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByEntityIdentifier(order.buyer.nodeRef.nodeIdentifier);
            }
            orderObject.buyerEntity = buyerEntity;
        } else {
            buyerEntity = orderObject.buyerEntity;
        }

        if (Objects.nonNull(sellerEntity)) {
            orderObject.partnerId = sellerEntity.globalLocationNumber;
            orderObject.partnerTypeId = sellerEntity.glnTypeId;
            orderObject.partnerAppId = (StringUtil.isBlankOrNull(order.controlledSubstanceCode)
                    || StringUtil.isBlankOrNull(orderObject.deaNumber))
                    ? sellerEntity.globalLocationNumber
                    : order.controlledSubstanceCode;
        }

        if (Objects.nonNull(buyerEntity)) {
            orderObject.senderId = buyerEntity.globalLocationNumber;
            orderObject.senderTypeId = buyerEntity.glnTypeId;
        }

        orderObject.senderAppId = orderObject.senderId;
    }

    public String setSystemId(PurchaseOrderSubmitRequest posr) {
        String sysId;
        if (StringUtil.safeEqualsIgnoreCase(posr.order.seller.sellerTypeRef.sellerType, "DPV")
                || StringUtil.safeEqualsIgnoreCase(posr.order.seller.sellerTypeRef.sellerType, "EXT")) {
            sysId = entityGlobalLocationNumberManager.getEntityGlobalLocationNumberBySellerId(posr.order.seller.getId())
                            .entityIdentifier;
        } else {
            sysId = posr.order.seller.sellerTypeRef.sellerType;
        }

        return sysId;
    }

    public Date setTransactionDate(PurchaseOrderSubmitRequest posr) {
        Date transDate;

        if (Objects.isNull(posr.order.createdDate)) {
            transDate = dateUtil.getCurrentUTCDate();
        } else {
            transDate = posr.order.createdDate;
        }

        return transDate;
    }

    public synchronized PurchaseOrderSubmitRequest translateCommonPurchaseOrder(PurchaseOrderSubmitRequest orderSubmitRequest) {
        LowLevelOutboundTranslationResponse translationResponse;

        switch (orderSubmitRequest.orderObject.docType) {
            case EdiConstants.DOCUMENT_TYPE_850:
                translationResponse = translatePurchaseOrderEdi(orderSubmitRequest.orderObject);
                orderSubmitRequest = processEdiOrderRequest(orderSubmitRequest, translationResponse);
                break;
            case EdiConstants.DOCUMENT_TYPE_860:
                translationResponse = translatePOChangeRequestEdi(orderSubmitRequest.orderObject);
                orderSubmitRequest = processEdiOrderRequest(orderSubmitRequest, translationResponse);
                break;
            case EdiConstants.DOCUMENT_TYPE_511:
                translationResponse = translateRequisitionEdi(orderSubmitRequest.orderObject);
                orderSubmitRequest = processEdiOrderRequest(orderSubmitRequest, translationResponse);
                break;
            case "ECAT":
            case "REACHBACK":
                OrderRequest orderRequest = orderObjectManager.convertToOrderRequest(orderSubmitRequest.orderObject);
                orderSubmitRequest = processXmlOrderRequest(orderSubmitRequest, orderRequest);
                break;
            case (EdiConstants.DOCUMENT_TYPE_869):
                determine869Subtype(orderSubmitRequest.orderObject);
                translationResponse = translateOrderStatusEdi(orderSubmitRequest.orderObject);
                orderSubmitRequest = processEdiOrderRequest(orderSubmitRequest, translationResponse);
                break;
            case (EdiConstants.DOCUMENT_TYPE_869 + "A"):
            case (EdiConstants.DOCUMENT_TYPE_869 + "C"):
            case (EdiConstants.DOCUMENT_TYPE_869 + "F"):
                translationResponse = translateOrderStatusEdi(orderSubmitRequest.orderObject);
                orderSubmitRequest = processEdiOrderRequest(orderSubmitRequest, translationResponse);
                break;
            default:
                translationResponse = null;
                orderSubmitRequest = processEdiOrderRequest(orderSubmitRequest, translationResponse);
        }

        return orderSubmitRequest;
    }

    public void determine869Subtype(OrderObject orderObject) {
        String dicLen2 = orderObject.documentIdentifierCode.substring(0, 2);

        if (!StringUtil.isBlankOrNull(dicLen2)) {
            switch (dicLen2) {
                case "AF":
                    orderObject.docType = "869A";
                    break;
                case "AT":
                    orderObject.docType = "869F";
                    break;
                case "AC":
                case "AK":
                    orderObject.docType = "869C";
                    break;
                default:
                    break;
            }
        }
    }

    public synchronized LowLevelOutboundTranslationResponse translatePurchaseOrderEdi(OrderObject orderObject) {
        PurchaseOrderTranslationInfo poti = orderObjectManager.convertToPoti(orderObject);

        return x12TranslationManager.translatePurchaseOrder(
                determineHexToStringCharacterValue(orderObject.dataElementSeparator),
                determineHexToStringCharacterValue(orderObject.componentElementSeparator),
                determineHexToStringCharacterValue(orderObject.segmentTerminator), poti);
    }

    public synchronized LowLevelOutboundTranslationResponse translatePOChangeRequestEdi(OrderObject orderObject) {
        PurchaseOrderTranslationInfo poti = orderObjectManager.convertToPoti(orderObject);

        return x12TranslationManager.translatePurchaseOrderChangeRequest(
                determineHexToStringCharacterValue(orderObject.dataElementSeparator),
                determineHexToStringCharacterValue(orderObject.componentElementSeparator),
                determineHexToStringCharacterValue(orderObject.segmentTerminator), poti);
    }

    public synchronized LowLevelOutboundTranslationResponse translateRequisitionEdi(OrderObject orderObject) {
        RequisitionTranslationInfo rti = orderObjectManager.convertToRequisitionTranslationInfo(orderObject);

        return x12TranslationManager.translateRequisitionEdi511(
                determineHexToStringCharacterValue(orderObject.dataElementSeparator),
                determineHexToStringCharacterValue(orderObject.componentElementSeparator),
                determineHexToStringCharacterValue(orderObject.segmentTerminator), rti);
    }

    public synchronized  LowLevelOutboundTranslationResponse translateOrderStatusEdi(OrderObject orderObject) {
        OrderStatusInquiryEdi869TranslationInfo osii = orderObjectManager.convertToOsI(orderObject);

        return x12TranslationManager.translateEdi869OrderStatusInquiry(
                determineHexToStringCharacterValue(orderObject.dataElementSeparator),
                determineHexToStringCharacterValue(orderObject.componentElementSeparator),
                determineHexToStringCharacterValue(orderObject.segmentTerminator), osii);
    }

    public String getFormattedTranslationErrors(LowLevelOutboundTranslationResponse translationResponse) {
        AtomicReference<String> errors = new AtomicReference<>("Translation failed:");
        AtomicInteger count = new AtomicInteger(0);
        translationResponse.translationErrors.forEach(error ->
                errors.set(errors.get()
                        + String.format("%n%d) Error message: %s%n\tLocation: %s%n\tValue in error: %s",
                        count.incrementAndGet(), error.errorMessage, error.location, error.valueInError)));

        return errors.get();
    }

    public String getFormattedTranslationErrors(LowLevelInboundTranslationResponse translationResponse) {
        AtomicReference<String> errors = new AtomicReference<>("Translation failed:");
        AtomicInteger count = new AtomicInteger(0);
        translationResponse.translationErrors.forEach(error ->
                errors.set(errors.get()
                        + String.format("%n%d) Error message: %s%n\tLocation: %s%n\tValue in error: %s",
                        count.incrementAndGet(), error.errorMessage, error.location, error.valueInError)));

        return errors.get();
    }

    public PurchaseOrderSubmitRequest processEdiOrderRequest(PurchaseOrderSubmitRequest orderRequest,
                                                             LowLevelOutboundTranslationResponse translationResponse) {
        String originalOrderData = null;
        ImageData imageData = null;

        try {
            if (Objects.isNull(translationResponse)) {
                orderRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
                orderRequest.communicationResponse.transformationStatusDetails =
                        String.format("The document type (%s) is not supported yet", orderRequest.orderObject.docType);
            } else if (!translationResponse.translationErrors.isEmpty()) {
                orderRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
                orderRequest.communicationResponse.transformationStatusDetails = getFormattedTranslationErrors(translationResponse);
            } else {
                orderRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_GOOD;
                orderRequest.communicationResponse.transformationStatusDetails = "Translation was successful";
            }

            if (Objects.nonNull(orderRequest.order)) {
                originalOrderData = jsonUtil.serialize(orderRequest.order);
            } else {
                originalOrderData = jsonUtil.serialize(orderRequest.orderObject);
            }

            imageData = new ImageData();
            imageData.responseUuid = orderRequest.communicationResponse.requestUuid;
            imageData.beforeImage = originalOrderData;
            imageData.subtype = orderRequest.communicationResponse.responseSubtype;
            imageData.type = ERequestType.ORDER;
            imageData.nodeId = orderRequest.organization.getId();

            if (orderRequest.communicationResponse.transformationStatus.equalsIgnoreCase(
                    TranslationConstants.TRANSLATION_FORMAT_GOOD) && Objects.nonNull(translationResponse)) {
                imageData.afterImage = translationResponse.toString();
            }

            imageData = communicationsAdminManager.saveImageData(imageData);
            orderRequest.communicationResponse.imageDataId = imageData.getId();
        } catch (IOException ioException) {
            orderRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
            orderRequest.communicationResponse.transformationStatusDetails =
                    "TranslatePurchaseOrder exception: " + ioException.getMessage();
        }

        if (orderRequest.communicationResponse.transformationStatus.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_FAIL)
                && (!orderRequest.orderObject.isSap)) {
            try {
                communicationsQueueManager.addResponseToQueue(jsonUtil.serialize(orderRequest.communicationResponse),
                        TransmitConstants.PURCHASE_ORDER_RESPONSE_QUEUE);
            } catch (IOException ioe) {
                logger.error("Unable to add response to the "
                        + TransmitConstants.PURCHASE_ORDER_RESPONSE_QUEUE
                        + ". Failed to serialize the purchase order response: ", ioe);
            }
        }

        orderRequest.communicationResponse =
                communicationsResponseManager.saveCommunicationResponse(orderRequest.communicationResponse);
        orderRequest.imageData = imageData;

        return orderRequest;
    }

    public PurchaseOrderSubmitRequest processXmlOrderRequest(PurchaseOrderSubmitRequest orderSubmitRequest,
                                                             OrderRequest orderRequestXml) {
        String originalOrderData = null;
        String orderRequestXmlString = null;
        String translationFailureText;
        boolean documentIsValid = false;
        ImageData imageData = null;

        try {
            orderRequestXmlString = xmlUtil.serialize(orderRequestXml, false);
            orderRequestXmlString = XmlDocumentUtil.cleanXml(orderRequestXmlString, true);
            orderRequestXmlString = XmlDocumentUtil.addXmlVersion(orderRequestXmlString, false,
                    XmlDocumentUtil.EXmlVersionType.L);

            originalOrderData = jsonUtil.serialize(orderSubmitRequest.order);

            documentIsValid = xmlValidator.validate(XmlValidator.E_COMMERCE_DAASC_ENVELOPE_XSD, orderRequestXmlString);

            orderSubmitRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_GOOD;
            orderSubmitRequest.communicationResponse.transformationStatusDetails = "Translation was successful";

        } catch (IOException | SAXException ex) {
            translationFailureText = String.format("Error parsing order request XML - %s", ex);
            documentIsValid = false;
            orderSubmitRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
            orderSubmitRequest.communicationResponse.transformationStatusDetails = translationFailureText;
            logger.error("An error occured attempting to validate the outbound XML order request.", ex);
        }

        imageData = new ImageData();
        imageData.responseUuid = orderSubmitRequest.communicationResponse.requestUuid;
        imageData.beforeImage = originalOrderData;
        imageData.type = ERequestType.ORDER;
        imageData.subtype = orderSubmitRequest.orderDocumentType;
        imageData.nodeId = orderSubmitRequest.organization.getId();

        // In order to get DMLSS to understand our XML we need to remove the namespace from the DaascDocument tag.
        if (Objects.nonNull(orderRequestXmlString)) {
            imageData.afterImage = orderRequestXmlString.replaceFirst(" xmlns=\"JMLFDC\"", "");
        }
        imageData = communicationsAdminManager.saveImageData(imageData);
        orderSubmitRequest.communicationResponse.imageDataId = imageData.getId();
        orderSubmitRequest.imageData = imageData;

        if ((!documentIsValid) && (!orderSubmitRequest.orderObject.isSap)) {
            try {
                communicationsQueueManager.addResponseToQueue(jsonUtil.serialize(orderSubmitRequest.communicationResponse),
                        TransmitConstants.PURCHASE_ORDER_RESPONSE_QUEUE);
            } catch (IOException ioe) {
                logger.error("Unable to add response to the "
                        + TransmitConstants.PURCHASE_ORDER_RESPONSE_QUEUE
                        + " queue. Failed to serialize the purchase order response: ", ioe);
            } finally {
                orderSubmitRequest.responseAudit = responseAuditManager.auditOrder(orderSubmitRequest);
            }
        } else if (documentIsValid) {
                orderSubmitRequest.communicationResponse.transmissionStatusDetails =
                        String.format("Valid XML queued to %s to be transmitted.",
                                TransmitConstants.PURCHASE_ORDER_TRANSMIT_REQUEST_QUEUE);
                orderSubmitRequest.communicationResponse =
                        communicationsResponseManager.saveCommunicationResponse(orderSubmitRequest.communicationResponse);
                orderSubmitRequest.responseAudit = responseAuditManager.auditOrder(orderSubmitRequest);
        } else {
            // the xml is not valid and it is for SAP
            // We need to transmit a response (format failed) to SAP
        }

        return orderSubmitRequest;
    }
}
