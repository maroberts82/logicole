package logicole.servers.communications.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.communications.ordering.OrderObject;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.xmlorderrequest.OrderRequest;
import logicole.common.datamodels.communications.xmlorderrequest.OrderRequestFactory;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.servers.communications.business.translation.datamodel.OrderStatusInquiryEdi869LineItem;
import logicole.servers.communications.business.translation.datamodel.OrderStatusInquiryEdi869TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.PurchaseOrderTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.PurchaseOrderTranslationLineItem;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record110;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record165;
import logicole.servers.communications.business.translation.datamodel.Record170;
import logicole.servers.communications.business.translation.datamodel.Record175;
import logicole.servers.communications.business.translation.datamodel.RequisitionTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.RequisitionTranslationLineItem;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

@ApplicationScoped
public class OrderObjectManager extends BaseManager {
    private static final String REACHBACK_DOCUMENT = "AFRB";
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private OrderRequestFactory orderRequestFactory;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;

    public PurchaseOrderTranslationInfo convertToPoti(OrderObject orderObject) {
        PurchaseOrderTranslationInfo poti = new PurchaseOrderTranslationInfo();
        String tradingPartnerPrefix = setTradingParnerPrefix(orderObject);

        poti.isSap = orderObject.isSap;

        poti.record110 = new Record110();
        poti.record165 = new Record165();
        poti.record170 = new Record170();
        poti.record175 = new Record175();

        poti.record100 = getRecord100(orderObject, tradingPartnerPrefix);
        poti.record110.primeVendorCode = setStringValue(orderObject.systemId);   //
        poti.record110.contractNumber = setStringValue(orderObject.contractNumber);
        poti.record110.callNumber = setStringValue(orderObject.callNumber);
        poti.record110.primeVendorCreditIndicator = setStringValue(orderObject.primeVendorCreditIndicator);
        poti.record110.holdingIndicator = setStringValue(orderObject.holdingIndicator);
        poti.record110.deliveryMethodTypeCode = setStringValue(orderObject.deliveryMethodTypeCode);
        poti.record110.projectCode = setStringValue(orderObject.projectCode);
        poti.record110.dfasDocumentNumber = setStringValue(orderObject.dfasDocumentNumber);
        poti.record110.deaNumber = setStringValue(orderObject.deaNumber);
        poti.record112 = getRecord112(orderObject);
        poti.record165.purchaseCardNumber = setStringValue(orderObject.purchaseCardNumber);
        poti.record170.requiredDeliveryDate = x12DateProcessor.getEightDigitX12DateValue(orderObject.requiredDeliveryDate);
        poti.record175.fundCode = setStringValue(orderObject.fundCode);
        poti.record175.signalCode = setStringValue(orderObject.signalCode);
        poti.record175.supplementaryAddress = setStringValue(orderObject.supplementaryAddress);

        // 860 fields
        poti.record110.transactionDate = x12DateProcessor.getEightDigitX12DateValue(orderObject.transactionDate);

        poti.lineItems = new ArrayList<>();
        AtomicInteger orderLineItemCount = new AtomicInteger(0);

        orderObject.orderLineItems.forEach(orderLineItem -> {
            PurchaseOrderTranslationLineItem potli = new PurchaseOrderTranslationLineItem();

            orderLineItemCount.getAndIncrement();

            if (Objects.nonNull(orderLineItem.controlLineItemNumber)) {
                potli.record200.controlLineItemNumber =
                        formatClin(orderLineItem.controlLineItemNumber.toString(), poti.isSap);
            } else {
                potli.record200.controlLineItemNumber =
                        formatClin(orderLineItemCount.toString(), poti.isSap);
            }

            if (Objects.nonNull(orderLineItem.dueInQuantity)) {
                potli.record200.dueInQuantity = setStringValue(orderLineItem.dueInQuantity.toString());
            }

            potli.record200.unitOfPurchaseCode = setStringValue(orderLineItem.unitOfPurchaseCode);

            if (Objects.nonNull(orderLineItem.unitOfPurchasePrice)) {
                potli.record200.unitOfPurchasePrice = setStringValue(orderLineItem.unitOfPurchasePrice.toString());
            }

            potli.record200.typeItemId = setStringValue(orderLineItem.typeItemId);
            potli.record200.vendorItemNumber = setStringValue(orderLineItem.vendorItemNumber);
            potli.record200.contractTypeCode = setStringValue(orderLineItem.contractTypeCode);
            potli.record200.shortItemDescription = setStringValue(orderLineItem.shortItemDescription);
            potli.record200.dapaNumber = setStringValue(orderLineItem.dapaNumber);
            potli.record200.documentNumber = setStringValue(orderLineItem.documentNumber);
            potli.record200.adviceCode = setStringValue(orderLineItem.adviceCode);

            if (Objects.nonNull(orderLineItem.packQuantity)) {
                potli.record205.packQuantity = setStringValue(orderLineItem.packQuantity.toString());
            }

            if (Objects.nonNull(orderLineItem.baseUnitOfMeasureQuantity)) {
                potli.record205.baseUnitOfMeasureQuantity =
                        setStringValue(orderLineItem.baseUnitOfMeasureQuantity.toString());
            }

            potli.record205.baseUnitOfMeasureCode = setStringValue(orderLineItem.baseUnitOfMeasureCode);
            potli.record205.itemId = setStringValue(orderLineItem.itemId);

            poti.lineItems.add(potli);

        });

        return poti;
    }

    public String formatClin(String givenClin, boolean isSap) {
        String clin = givenClin;

        if (isSap) {
            clin = StringUtils.leftPad(clin, 4, "0");
        }

        return clin;
    }

    public String setStringValue(String inputValue) {
        return (!StringUtil.isBlankOrNull(inputValue) ? inputValue : "").trim();
    }

    public String setTradingParnerPrefix(OrderObject orderObject) {
        String tradingPartnerPrefix;

        if (Boolean.TRUE.equals(orderObject.isBsm)) {
            tradingPartnerPrefix = "BSM";
        } else if (Boolean.TRUE.equals(orderObject.isNora)) {
            tradingPartnerPrefix = "CII";
        } else {
            tradingPartnerPrefix = "";
        }

        return tradingPartnerPrefix;
    }

    public Record100 getRecord100(OrderObject orderObject, String tradingPartnerPrefix) {
        Record100 record100 = new Record100();
        record100.tradingPartnerCode = tradingPartnerPrefix
                + setStringValue(orderObject.systemId)
                + setStringValue(orderObject.docType);
        record100.militaryServiceId = setStringValue(orderObject.milSvcId);
        record100.customerOrgId = setStringValue(orderObject.customerOrgId);

        return record100;
    }

    public Record112 getRecord112(OrderObject orderObject) {
        Record112 record112 = new Record112();
        record112.dmlssTypeId = setStringValue(orderObject.senderTypeId);
        record112.dmlssId = setStringValue(orderObject.senderId);
        record112.partnerTypeId = setStringValue(orderObject.partnerTypeId);
        record112.partnerId = setStringValue(orderObject.partnerId);

        if (Objects.nonNull(orderObject.controlNumber)) {
            record112.controlNumber = setStringValue(orderObject.controlNumber.toString());
        }

        record112.testIndicator = setStringValue(orderObject.testIndicator);
        record112.dmlssAppId = setStringValue(orderObject.senderAppId);
        record112.partnerAppId = setStringValue(orderObject.partnerAppId);

        return record112;
    }

    public RequisitionTranslationInfo convertToRequisitionTranslationInfo(OrderObject orderObject) {
        RequisitionTranslationInfo rti = new RequisitionTranslationInfo();
        String tradingPartnerPrefix = setTradingParnerPrefix(orderObject);

        rti.isSap = orderObject.isSap;

        rti.record125 = new Record125();

        rti.record100 = getRecord100(orderObject, tradingPartnerPrefix);
        rti.record112 = getRecord112(orderObject);

        rti.record125.transactionPurposeCode = orderObject.transactionPurposeCode;
        rti.record125.documentIdentifierCode = orderObject.documentIdentifierCode;
        rti.record125.organizationId = orderObject.customerOrgId;
        rti.record125.routingIdentifierCode = orderObject.customerRoutingIdentifierCode;

        rti.lineItems = new ArrayList<>();
        AtomicInteger orderLineItemCount = new AtomicInteger(0);

        orderObject.orderLineItems.forEach(orderLineItem -> {
            RequisitionTranslationLineItem rtli = new RequisitionTranslationLineItem();

            orderLineItemCount.getAndIncrement();

            if (Objects.nonNull(orderLineItem.controlLineItemNumber)) {
                rtli.record225.contractLineItemNumber =
                        formatClin(orderLineItem.controlLineItemNumber.toString(), rti.isSap);
            } else {
                rtli.record225.contractLineItemNumber = formatClin(orderLineItemCount.toString(), rti.isSap);
            }

            if (Objects.nonNull(orderLineItem.dueInQuantity)) {
                rtli.record225.quantity = setStringValue(orderLineItem.dueInQuantity.toString());
            }

            rtli.record225.unitOfSaleCode = setStringValue(orderLineItem.unitOfPurchaseCode);

            if (Objects.nonNull(orderLineItem.unitOfPurchasePrice)) {
                rtli.record225.unitPrice = setStringValue(orderLineItem.unitOfPurchasePrice.toString());
            } else {
                rtli.record225.unitPrice = "";
            }

            rtli.record225.signalCode = setStringValue(orderLineItem.signalCodeDetail);
            rtli.record225.vendorReferenceNumber = setStringValue(orderLineItem.vendorItemNumber);
            rtli.record225.demandCode = setStringValue(orderLineItem.demandCode);
            rtli.record225.documentIdentifierCode = setStringValue(orderLineItem.documentIdentifierCodeDetail);
            rtli.record225.projectCode = setStringValue(orderLineItem.projectCodeDetail);
            rtli.record225.priorityCode = setStringValue(orderLineItem.priorityCode);
            rtli.record225.adviceCode = setStringValue(orderLineItem.adviceCode);
            rtli.record225.distributionCode = setStringValue(orderLineItem.distributionCode);
            rtli.record225.cognizanceCode = setStringValue(orderLineItem.cognizanceCode);
            rtli.record225.mediaStatusCode = setStringValue(orderLineItem.mediaStatusCode);
            rtli.record225.supplementalAddress = setStringValue(orderLineItem.supplementalAddress);
            rtli.record225.routingIdentifierCode = setStringValue(orderLineItem.routingIdentifierCode);
            rtli.record225.documentNumber = setStringValue(orderLineItem.documentNumber);
            rtli.record225.fundCode = setStringValue(orderLineItem.fundCodeDetail);
            rtli.record225.yrzExceptionData = setStringValue(orderLineItem.yrzExceptionData);

            rtli.record225.requiredDeliveryDate = x12DateProcessor.getEightDigitX12DateValue(orderLineItem.requiredDeliveryDate);

            rti.lineItems.add(rtli);
        });
        
        return rti;
    }

    public OrderRequest convertToOrderRequest(OrderObject orderObject) {
        OrderRequest orderRequestXml = orderRequestFactory.createOrderRequestStructure();

        orderRequestXml.daascRoute.senderType = setStringValue(orderObject.senderTypeId);
        orderRequestXml.daascRoute.sender = setStringValue(orderObject.senderId);
        orderRequestXml.daascRoute.receiverType = setStringValue(orderObject.partnerTypeId);
        orderRequestXml.daascRoute.receiver = setStringValue(orderObject.partnerId);
        orderRequestXml.daascRoute.document = getDaasRouteDocumentValue(setStringValue(orderObject.docType));
        orderRequestXml.daascRoute.applicationSender = setStringValue(orderObject.senderAppId);
        orderRequestXml.daascRoute.applicationReceiver = setStringValue(orderObject.partnerAppId);

        if (Boolean.TRUE.equals(orderObject.isSap)) {
            orderRequestXml.removeEnvelope = false;
            orderRequestXml.payload.xmlInterfaceDocument.documentHeader.contentVersion.interfaceName = "TEWLS-ECAT";
        }

        orderObject.orderLineItems.forEach(orderLineItem -> {
            OrderRequest.Payload.XmlInterfaceDocument.DocumentContent.MilstripRecords.MilstripRecord milstripRecord =
                    orderRequestFactory.createMilstripRecord();
            milstripRecord.documentNum = setStringValue(orderLineItem.documentNumber);
            milstripRecord.quantity = orderLineItem.dueInQuantity;
            milstripRecord.packCd = unitOfMeasureManager.getDodUnitOfMeasureForPackageTextAndAnsiCode(
                    orderLineItem.unitOfPurchaseText, orderLineItem.unitOfPurchaseCode);
            milstripRecord.packPriceAmt = new MonetaryValue(orderLineItem.unitOfPurchasePrice);
            milstripRecord.signalCd = setStringValue(orderLineItem.signalCodeDetail);
            milstripRecord.vendorItemNum = setStringValue(orderLineItem.vendorItemNumber);
            milstripRecord.demandCd = setStringValue(orderLineItem.demandCode);
            milstripRecord.dic = setStringValue(orderLineItem.documentIdentifierCodeDetail);
            milstripRecord.projectCd = setStringValue(orderLineItem.projectCodeDetail);
            milstripRecord.priorityCd = setStringValue(orderLineItem.priorityCode);
            milstripRecord.adviceCd = setStringValue(orderLineItem.adviceCode);
            milstripRecord.distributionCd = setStringValue(orderLineItem.distributionCode);
            milstripRecord.mediaStatusCd = setStringValue(orderLineItem.mediaStatusCode);
            milstripRecord.supplementalAddress = setStringValue(orderLineItem.supplementalAddress);
            milstripRecord.ric = setStringValue(orderLineItem.routingIdentifierCode);
            milstripRecord.fundCd = setStringValue(orderLineItem.fundCodeDetail);
            milstripRecord.callNum = setStringValue(orderLineItem.callNumberEcat);
            milstripRecord.nsn = setStringValue(orderLineItem.nsnEcat);

            if (Objects.nonNull(orderLineItem.requiredDeliveryDate)) {
                milstripRecord.requiredDeliveryDt = setStringValue(StringUtil.safeToUppercase(
                        EDateTimeFormat.DMLSS.format(orderLineItem.requiredDeliveryDate)));
            }

            if (Objects.nonNull(orderLineItem.transactionDateEcat)) {
                milstripRecord.transactionDt = setStringValue(StringUtil.safeToUppercase(
                        EDateTimeFormat.DMLSS.format(orderLineItem.transactionDateEcat)));
            }

            milstripRecord.ndc = setStringValue(orderLineItem.ndcEcat);

            if (StringUtil.isBlankOrNull(orderLineItem.productItemNumEcat)) {
                milstripRecord.productItemNum = setStringValue(orderLineItem.vendorItemNumber);
            } else {
                milstripRecord.productItemNum = setStringValue(orderLineItem.productItemNumEcat);
            }

            milstripRecord.contractNum = setStringValue(orderLineItem.dapaNumber);
            milstripRecord.manufacturerPartNum = setStringValue(orderLineItem.manufacturerPartNumEcat);
            milstripRecord.shortDescription = setStringValue(orderLineItem.shortDescriptionEcat);
            milstripRecord.requestor = setStringValue(orderLineItem.requestorEcat);
            milstripRecord.expenseCenter = setStringValue(getDmlssExpenseCenter(orderLineItem.expenseCenter));

            orderRequestXml.payload.xmlInterfaceDocument.documentContent.milstripRecords.milstripRecord.add(milstripRecord);
        });

        return orderRequestXml;
    }

    public String getDmlssExpenseCenter(String logiColeExpenseCenter) {
        String expenseCenter = "";

        if (!StringUtil.isBlankOrNull(logiColeExpenseCenter)) {
            if (logiColeExpenseCenter.length() > 6) {
                expenseCenter = logiColeExpenseCenter.substring(0, 6);
            } else {
                expenseCenter = logiColeExpenseCenter;
            }
        }

        return expenseCenter;
    }

    public String getDaasRouteDocumentValue(String docType) {
        if (StringUtil.safeEqualsIgnoreCase(docType, ERequestSubtype.ORDER_REACHBACK.legacyValue)) {
            return REACHBACK_DOCUMENT;
        }

        return docType;
    }

    public OrderStatusInquiryEdi869TranslationInfo convertToOsI(OrderObject orderObject) {
        OrderStatusInquiryEdi869TranslationInfo osi = new OrderStatusInquiryEdi869TranslationInfo();
        String tradingPartnerPrefix = setTradingParnerPrefix(orderObject);

        osi.isSap = orderObject.isSap;

        osi.record125 = new Record125();

        osi.record100 = getRecord100(orderObject, tradingPartnerPrefix);
        osi.record112 = getRecord112(orderObject);

        osi.record125.transactionPurposeCode = orderObject.transactionPurposeCode;
        osi.record125.documentIdentifierCode = orderObject.documentIdentifierCode;
        osi.record125.organizationId = orderObject.customerOrgId;

        osi.lineItems = new ArrayList<>();
        AtomicInteger orderLineItemCount = new AtomicInteger(0);

        orderObject.orderLineItems.forEach(orderLineItem -> {
            OrderStatusInquiryEdi869LineItem osli = new OrderStatusInquiryEdi869LineItem();

            orderLineItemCount.getAndIncrement();

            if (Objects.nonNull(orderLineItem.controlLineItemNumber)) {
                osli.record225.contractLineItemNumber =
                        formatClin(orderLineItem.controlLineItemNumber.toString(), osi.isSap);
            } else {
                osli.record225.contractLineItemNumber = formatClin(orderLineItemCount.toString(), osi.isSap);
            }

            osli.record225.documentIdentifierCode = setStringValue(orderLineItem.documentIdentifierCodeDetail);
            osli.record225.requiredDeliveryDate = x12DateProcessor.getEightDigitX12DateValue(orderLineItem.requiredDeliveryDate);

            if (!StringUtil.isBlankOrNull(orderLineItem.longItemDescription)) {
                String[] split48 = orderLineItem.longItemDescription.split("(?<=\\G.{48})");
                osli.record245.longItemDescriptionPart1 = getLongItemDescriptionPart(split48, 1);
                osli.record245.longItemDescriptionPart2 = getLongItemDescriptionPart(split48, 2);
                osli.record245.longItemDescriptionPart3 = getLongItemDescriptionPart(split48, 3);
                osli.record245.longItemDescriptionPart4 = getLongItemDescriptionPart(split48, 4);
            }

            osli.record235.vendorId = setStringValue(orderLineItem.vendorId);
            osli.record225.vendorReferenceNumber = setStringValue(orderLineItem.vendorItemNumber);
            osli.record225.unitOfSaleCode = setStringValue(orderLineItem.unitOfPurchaseCode);

            if (Objects.nonNull(orderLineItem.dueInQuantity)) {
                osli.record225.quantity = setStringValue(orderLineItem.dueInQuantity.toString());
            }

            osli.record225.documentNumber = setStringValue(orderLineItem.documentNumber);
            osli.record225.routingIdentifierCode = setStringValue(orderLineItem.routingIdentifierCode);
            osli.record225.mediaStatusCode = setStringValue(orderLineItem.mediaStatusCode);
            osli.record235.customerId = setStringValue(osi.record125.organizationId);  // this needs to be re-assessed we probably don't need this. It is only used in dmlss when it is outbound to TEWLS
            osli.record225.supplementalAddress = setStringValue(orderLineItem.supplementalAddress);
            osli.record225.demandCode = setStringValue(orderLineItem.demandCode);
            osli.record225.projectCode = setStringValue(orderLineItem.projectCodeDetail);
            osli.record225.priorityCode = setStringValue(orderLineItem.priorityCode);
            osli.record225.adviceCode = setStringValue(orderLineItem.adviceCode);
            osli.record225.signalCode = setStringValue(orderLineItem.signalCodeDetail);
            osli.record225.distributionCode = setStringValue(orderLineItem.distributionCode);
            osli.record225.cognizanceCode = setStringValue(orderLineItem.cognizanceCode);
            osli.record225.fundCode = setStringValue(orderLineItem.fundCodeDetail);

            osi.lineItems.add(osli);
        });

        return osi;
    }

    public String getLongItemDescriptionPart(String[] split48, int part) {
        return split48.length >= part ? setStringValue(split48[(part-1)]) : "";
    }
}
