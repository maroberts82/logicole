package logicole.servers.communications.business;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.translation.datamodel.AdvanceShipNoticeEdi856TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.CreditDebitAdjustmentEdi812TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.FinancialInformationReporting821TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.GeneralRequestResponseOrConfEDI814TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.InventoryInquiryAdviceBsm846TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.InventoryInquiryAdviceEdi846FTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.InvoiceBsm810TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.MaterialDueInAndReceiptTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.MaterialObligationEdi517MTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.MedsurgePrimeVendorEdi830TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.OrderStatusInquiryEdi869TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.ProductTransferAndResaleReportingBsm867Info;
import logicole.servers.communications.business.translation.datamodel.PurchaseOrderTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.ReceivingAcceptanceCertificateEdi861TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.ReceivingAcceptanceCertificateWawfTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.RequisitionTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.SalesCatalogFileFormat832TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.TextMessageEdi864TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.TranslationError;
import logicole.servers.communications.business.translation.datamodel.WarehouseInventoryAdjustmentAdviceInfo;
import logicole.servers.communications.business.translation.datamodel.WarehouseShippingOrderInfo;
import logicole.servers.communications.business.translation.managers.inbound.AdvancedShipmentNoticeInboundEdi856SManager;
import logicole.servers.communications.business.translation.managers.inbound.AdvancedShipmentNoticeInboundWawf856Manager;
import logicole.servers.communications.business.translation.managers.inbound.ApplicationAdviceInboundEdi824Manager;
import logicole.servers.communications.business.translation.managers.inbound.FunctionalAcknowledgementInbound997Manager;
import logicole.servers.communications.business.translation.managers.inbound.InventoryInquiryAdviceInboundBsm846Manager;
import logicole.servers.communications.business.translation.managers.inbound.MaterialDueInAndReceiptInbound527RManager;
import logicole.servers.communications.business.translation.managers.inbound.MaterialObligationValidationInbound517MManager;
import logicole.servers.communications.business.translation.managers.inbound.OrderStatusReportEdi870Manager;
import logicole.servers.communications.business.translation.managers.inbound.PurchaseOrderAcknowledgementEdi855Manager;
import logicole.servers.communications.business.translation.managers.inbound.PurchaseOrderChangeAcknowledgementEdi865Manager;
import logicole.servers.communications.business.translation.managers.inbound.RequisitionInboundEdi511Manager;
import logicole.servers.communications.business.translation.managers.inbound.WarehouseShippingAdviceInboundEdi945Manager;
import logicole.servers.communications.business.translation.managers.outbound.AdvanceShipNoticeEdi856Manager;
import logicole.servers.communications.business.translation.managers.outbound.CreditDebitAdjustmentEdi812Manager;
import logicole.servers.communications.business.translation.managers.outbound.FinancialInformationReportingBsm821Manager;
import logicole.servers.communications.business.translation.managers.outbound.FinancialInformationReportingEdi821Manager;
import logicole.servers.communications.business.translation.managers.outbound.FinancialInformationReportingEdi821PManager;
import logicole.servers.communications.business.translation.managers.outbound.GeneralRequestResponseOrConfEDI814Manager;
import logicole.servers.communications.business.translation.managers.outbound.InventoryInquiryAdviceBsm846Manager;
import logicole.servers.communications.business.translation.managers.outbound.InventoryInquiryAdviceEdi846FManager;
import logicole.servers.communications.business.translation.managers.outbound.InvoiceBsm810Manager;
import logicole.servers.communications.business.translation.managers.outbound.MaterialDueInAndReceiptBsm527Manager;
import logicole.servers.communications.business.translation.managers.outbound.MaterialDueInAndReceiptEdi527RManager;
import logicole.servers.communications.business.translation.managers.outbound.MaterialObligationEdi517MManager;
import logicole.servers.communications.business.translation.managers.outbound.MedsurgePrimeVendorEdi830Manager;
import logicole.servers.communications.business.translation.managers.outbound.OrderStatusInquiryEdi869Manager;
import logicole.servers.communications.business.translation.managers.outbound.ProductTransferAndResaleReportingBsm867Manager;
import logicole.servers.communications.business.translation.managers.outbound.PurchaseOrderChangeRequestEdi860Manager;
import logicole.servers.communications.business.translation.managers.outbound.PurchaseOrderEdi850Manager;
import logicole.servers.communications.business.translation.managers.outbound.ReceivingAcceptanceCertificateEdi861Manager;
import logicole.servers.communications.business.translation.managers.outbound.ReceivingAcceptanceCertificateWawf861Manager;
import logicole.servers.communications.business.translation.managers.outbound.RequisitionEdi511Manager;
import logicole.servers.communications.business.translation.managers.outbound.SalesCatalogFileFormat832Manager;
import logicole.servers.communications.business.translation.managers.outbound.TextMessageEdi864Manager;
import logicole.servers.communications.business.translation.managers.outbound.WarehouseInventoryAdjustmentAdviceEdi947Manager;
import logicole.servers.communications.business.translation.managers.outbound.WarehouseShippingOrderEdi940Manager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class X12TranslationManager extends BaseManager {
    @Inject
    private PurchaseOrderEdi850Manager purchaseOrderEdi850Manager;
    @Inject
    private PurchaseOrderChangeRequestEdi860Manager purchaseOrderChangeRequestEdi860Manager;
    @Inject
    private PurchaseOrderChangeAcknowledgementEdi865Manager purchaseOrderChangeAcknowledgementEdi865Manager;
    @Inject
    private PurchaseOrderAcknowledgementEdi855Manager purchaseOrderAcknowledgementEdi855Manager;
    @Inject
    private MaterialDueInAndReceiptBsm527Manager materialDueInAndReceiptBsm527Manager;
    @Inject
    private ReceivingAcceptanceCertificateWawf861Manager receivingAcceptanceCertificateWawf861Manager;
    @Inject
    private MedsurgePrimeVendorEdi830Manager medsurgePrimeVendorEdi830Manager;
    @Inject
    private RequisitionEdi511Manager requisitionEdi511Manager;
    @Inject
    private SalesCatalogFileFormat832Manager salesCatalogFileFormat832Manager;
    @Inject
    private WarehouseShippingOrderEdi940Manager warehouseShippingOrderEdi940Manager;
    @Inject
    private InventoryInquiryAdviceBsm846Manager inventoryInquiryAdviceBsm846Manager;
    @Inject
    private InvoiceBsm810Manager invoiceBsm810Manager;
    @Inject
    private FinancialInformationReportingBsm821Manager financialInformationReportingBsm821Manager;
    @Inject
    private MaterialDueInAndReceiptEdi527RManager materialDueInAndReceiptEdi527RManager;
    @Inject
    private InventoryInquiryAdviceEdi846FManager inventoryInquiryAdviceEdi846FManager;
    @Inject
    private FinancialInformationReportingEdi821PManager financialInformationReportingEdi821PManager;
    @Inject
    private ProductTransferAndResaleReportingBsm867Manager productTransferAndResaleReportingBsm867Manager;
    @Inject
    private WarehouseInventoryAdjustmentAdviceEdi947Manager warehouseInventoryAdjustmentAdviceEdi947Manager;
    @Inject
    private FinancialInformationReportingEdi821Manager financialInformationReportingEdi821Manager;
    @Inject
    private GeneralRequestResponseOrConfEDI814Manager generalRequestResponseOrConfEDI814Manager;
    @Inject
    private CreditDebitAdjustmentEdi812Manager creditDebitAdjustmentEdi812Manager;
    @Inject
    private MaterialObligationEdi517MManager materialObligationEdi517MManager;
    @Inject
    private ReceivingAcceptanceCertificateEdi861Manager receivingAcceptanceCertificateEdi861Manager;
    @Inject
    private TextMessageEdi864Manager textMessageEdi864Manager;
    @Inject
    private OrderStatusInquiryEdi869Manager orderStatusInquiryEdi869Manager;
    @Inject
    private AdvanceShipNoticeEdi856Manager advanceShipNoticeEdi856Manager;
    @Inject
    private OrderStatusReportEdi870Manager orderStatusReportEdi870Manager;
    @Inject
    private AdvancedShipmentNoticeInboundEdi856SManager advancedShipmentNoticeInboundEdi856SManager;
    @Inject
    private MaterialObligationValidationInbound517MManager materialObligationValidationInbound517MManager;
    @Inject
    private InventoryInquiryAdviceInboundBsm846Manager inventoryInquiryAdviceInboundBsm846Manager;
    @Inject
    private FunctionalAcknowledgementInbound997Manager functionalAcknowledgementInbound997Manager;
    @Inject
    private MaterialDueInAndReceiptInbound527RManager materialDueInAndReceiptInbound527RManager;
    @Inject
    private WarehouseShippingAdviceInboundEdi945Manager warehouseShippingAdviceInboundEdi945Manager;
    @Inject
    private RequisitionInboundEdi511Manager requisitionInboundEdi511Manager;
    @Inject
    private ApplicationAdviceInboundEdi824Manager applicationAdviceInboundEdi824Manager;
    @Inject
    private AdvancedShipmentNoticeInboundWawf856Manager advancedShipmentNoticeInboundWawf856Manager;

    public LowLevelOutboundTranslationResponse translatePurchaseOrder(String dataElementSeparator,
                                                                      String componentElementSeparator,
                                                                      String segmentTerminator,
                                                                      PurchaseOrderTranslationInfo translateInfo) {
        return purchaseOrderEdi850Manager.translatePurchaseOrder(dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translateInfo);
    }

    public LowLevelOutboundTranslationResponse translatePurchaseOrderChangeRequest(String dataElementSeparator,
                                                                                   String componentElementSeparator,
                                                                                   String segmentTerminator,
                                                                                   PurchaseOrderTranslationInfo translateInfo) {
        return purchaseOrderChangeRequestEdi860Manager.translatePurchaseOrderChangeRequest(dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translateInfo);
    }

    public LowLevelInboundTranslationResponse translatePurchaseOrderChangeAcknowledgement(String ediDocument,
                                                                                          boolean includeDmlssLayout) {
        return purchaseOrderChangeAcknowledgementEdi865Manager.translatePurchaseOrderChangeAcknowledgement(
                ediDocument,
                includeDmlssLayout);
    }

    public LowLevelInboundTranslationResponse translatePurchaseOrderAcknowledgement(String ediDocument,
                                                                                    boolean includeDmlssLayout) {
        return purchaseOrderAcknowledgementEdi855Manager.translatePurchaseOrderAcknowledgement(
                ediDocument,
                includeDmlssLayout);
    }

    public LowLevelInboundTranslationResponse translateOrderStatusReport(String ediDocument,
                                                                         boolean includeDmlssLayout) {
        return orderStatusReportEdi870Manager.translateOrderStatusReport(ediDocument, includeDmlssLayout);
    }

    public LowLevelInboundTranslationResponse translateInboundAdvancedShippingNotice(String ediDocument,
                                                                                     boolean includeDmlssLayout) {
        return advancedShipmentNoticeInboundEdi856SManager.translateInboundAdvancedShippingNotice(
                ediDocument, includeDmlssLayout);
    }

    public LowLevelInboundTranslationResponse translateInboundMaterialObligation(String ediDocument,
                                                                                 boolean includeDmlssLayout) {
        return materialObligationValidationInbound517MManager.translateInboundMaterialObligation(
                ediDocument, includeDmlssLayout);
    }

    public LowLevelInboundTranslationResponse translateInboundInventoryInquiryAdvice(String ediDocument,
                                                                                     boolean includeDmlssLayout) {
        return inventoryInquiryAdviceInboundBsm846Manager.translateInboundInventoryInquiryAdvice(
                ediDocument, includeDmlssLayout);
    }

    public LowLevelInboundTranslationResponse translateInboundFunctionalAcknowledgement(String ediDocument,
                                                                                        boolean includeDmlssLayout) {
        return functionalAcknowledgementInbound997Manager.translateInboundFunctionalAcknowledgement(
                ediDocument, includeDmlssLayout);
    }

    public LowLevelInboundTranslationResponse translateInboundMaterialDuein(String ediDocument,
                                                                            boolean includeDmlssLayout) {
        return materialDueInAndReceiptInbound527RManager.translateInboundMaterialDuein(
                ediDocument, includeDmlssLayout);
    }

    public LowLevelInboundTranslationResponse translateInboundWarehouseShippingAdvice(String ediDocument,
                                                                                      boolean includeDmlssLayout) {
        return warehouseShippingAdviceInboundEdi945Manager.translateInboundWarehouseShippingAdvice(
                ediDocument, includeDmlssLayout);
    }

    public LowLevelInboundTranslationResponse translateInboundRequisition(String ediDocument,
                                                                          boolean includeDmlssLayout) {
        return requisitionInboundEdi511Manager.translateInboundRequisition(ediDocument, includeDmlssLayout);
    }

    public LowLevelInboundTranslationResponse translateInboundApplicationAdvice(String ediDocument,
                                                                                boolean includeDmlssLayout) {
        return applicationAdviceInboundEdi824Manager.translateInboundApplicationAdvice(ediDocument, includeDmlssLayout);
    }

    public LowLevelInboundTranslationResponse translateInboundWawfAdvancedShippingNotice(String ediDocument,
                                                                                         boolean includeDmlssLayout) {
        return advancedShipmentNoticeInboundWawf856Manager.translateInboundWawfAdvancedShippingNotice(
                ediDocument, includeDmlssLayout);
    }

    public LowLevelOutboundTranslationResponse translate527(String dataElementSeparator,
                                                            String componentElementSeparator,
                                                            String segmentTerminator,
                                                            MaterialDueInAndReceiptTranslationInfo translationInfo) {
        return materialDueInAndReceiptBsm527Manager.translateDueInReceipt(dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateEdi830(String dataElementSeparator,
                                                               String componentElementSeparator,
                                                               String segmentTerminator,
                                                               MedsurgePrimeVendorEdi830TranslationInfo translationInfo) {
        return medsurgePrimeVendorEdi830Manager.translateEdi830(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateWawfReceivingAcceptanceCertificate(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            ReceivingAcceptanceCertificateWawfTranslationInfo translationInfo) {
        return receivingAcceptanceCertificateWawf861Manager.translateWawfReceivingAcceptanceCertificate(dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateRequisitionEdi511(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            RequisitionTranslationInfo translationInfo) {
        return requisitionEdi511Manager.translateRequisitionEdi511(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateEdi832(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            SalesCatalogFileFormat832TranslationInfo translationInfo) {
        return salesCatalogFileFormat832Manager.translateEdi832(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateWarehouseShippingOrderInfo940(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            WarehouseShippingOrderInfo translationInfo) {
        return warehouseShippingOrderEdi940Manager.translateWarehouseShippingOrder(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateWarehouseInventoryAdjustmentAdvice947(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            WarehouseInventoryAdjustmentAdviceInfo translationInfo) {
        return warehouseInventoryAdjustmentAdviceEdi947Manager.translateWarehouseInventoryAdjustmentAdvice
                (dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateBsm846(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            InventoryInquiryAdviceBsm846TranslationInfo translationInfo) {
        return inventoryInquiryAdviceBsm846Manager.translateBsm846(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateEdi846(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            InventoryInquiryAdviceEdi846FTranslationInfo translationInfo) {
        return inventoryInquiryAdviceEdi846FManager.translateEdi846(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateBsm810(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            InvoiceBsm810TranslationInfo translationInfo) {

        return invoiceBsm810Manager.translateBsm810(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateBsm821FinancialInfoReporting(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            FinancialInformationReporting821TranslationInfo translationInfo) {

        return financialInformationReportingBsm821Manager.translateBsm821FinancialInfoReporting(
                dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateEdi821PFinancialInfoReporting(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            FinancialInformationReporting821TranslationInfo translationInfo) {

        return financialInformationReportingEdi821PManager.translateEdi821PFinancialInfoReporting(
                dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateEdi821FinancialInfoReporting(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            FinancialInformationReporting821TranslationInfo translationInfo) {

        return financialInformationReportingEdi821Manager.translateEdi821FinancialInfoReporting(
                dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateDueInReceipt(String dataElementSeparator,
                                                                     String componentElementSeparator,
                                                                     String segmentTerminator,
                                                                     MaterialDueInAndReceiptTranslationInfo translationInfo) {
        return materialDueInAndReceiptEdi527RManager.translateDueInReceipt(dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateEdi814(String dataElementSeparator,
                                                               String componentElementSeparator,
                                                               String segmentTerminator,
                                                               GeneralRequestResponseOrConfEDI814TranslationInfo translationInfo) {
        return generalRequestResponseOrConfEDI814Manager.translateEdi814(dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateBsm867ProductTransferResaleReporting(String dataElementSeparator,
                                                                                             String componentElementSeparator,
                                                                                             String segmentTerminator,
                                                                                             ProductTransferAndResaleReportingBsm867Info translationInfo) {
        return productTransferAndResaleReportingBsm867Manager.translateBsm867ProductTransferResaleReporting(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateEdi812(String dataElementSeparator,
                                                               String componentElementSeparator,
                                                               String segmentTerminator,
                                                               CreditDebitAdjustmentEdi812TranslationInfo translationInfo) {
        return creditDebitAdjustmentEdi812Manager.translateEdi812(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateEdi517M(String dataElementSeparator,
                                                                String componentElementSeparator,
                                                                String segmentTerminator,
                                                                MaterialObligationEdi517MTranslationInfo translationInfo) {
        return materialObligationEdi517MManager.translateEdi517M(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateEdi861(String dataElementSeparator,
                                                               String componentElementSeparator,
                                                               String segmentTerminator,
                                                               ReceivingAcceptanceCertificateEdi861TranslationInfo translationInfo) {
        return receivingAcceptanceCertificateEdi861Manager.translateEdi861(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateEdi864TextMessage(String dataElementSeparator,
                                                                          String componentElementSeparator,
                                                                          String segmentTerminator,
                                                                          TextMessageEdi864TranslationInfo translationInfo) {
        return textMessageEdi864Manager.translateEdi864TextMessage(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateEdi869OrderStatusInquiry(String dataElementSeparator,
                                                                                 String componentElementSeparator,
                                                                                 String segmentTerminator,
                                                                                 OrderStatusInquiryEdi869TranslationInfo translationInfo) {
        return orderStatusInquiryEdi869Manager.translateEdi869OrderStatusInquiry(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public LowLevelOutboundTranslationResponse translateEdi856AdvanceShipNotice(String dataElementSeparator,
                                                                                String componentElementSeparator,
                                                                                String segmentTerminator,
                                                                                AdvanceShipNoticeEdi856TranslationInfo translationInfo) {
        return advanceShipNoticeEdi856Manager.translateEdi856AdvanceShipNotice(
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                translationInfo);
    }

    public String replaceTranslatedUnicodeSeparatorsWithUnicodeValues(String data) {
        return data.replaceAll("\\\\...1[Dd]", "\u001D")
                .replaceAll("\\\\...1[Ff]", "\u001F")
                .replaceAll("\\\\...1[Cc]", "\u001C");
    }

    public LowLevelInboundTranslationResponse translateInboundDocument(String documentType,
                                                                       String ediDocument,
                                                                       boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse result = null;
        switch (documentType) {
            case EdiConstants.DOCUMENT_TYPE_865:
                result = translatePurchaseOrderChangeAcknowledgement(ediDocument, includeDmlssLayout);
                result.type = ERequestType.STATUS;
                result.subtype = ERequestSubtype.STATUS_865;
                break;
            case EdiConstants.DOCUMENT_TYPE_855:
                result = translatePurchaseOrderAcknowledgement(ediDocument, includeDmlssLayout);
                result.type = ERequestType.STATUS;
                result.subtype = ERequestSubtype.STATUS_855;
                break;
            case EdiConstants.DOCUMENT_TYPE_870:
                result = translateOrderStatusReport(ediDocument, includeDmlssLayout);
                result.type = ERequestType.STATUS;
                result.subtype = ERequestSubtype.STATUS_870;
                break;
            case EdiConstants.DOCUMENT_TYPE_856:
                if (StringUtil.safeToUppercase(ediDocument.substring(106, 106 + 23)).contains("WAWF")) {
                    result = translateInboundWawfAdvancedShippingNotice(ediDocument, includeDmlssLayout);
                } else {
                    result = translateInboundAdvancedShippingNotice(ediDocument, includeDmlssLayout);
                }
                result.type = ERequestType.STATUS;
                result.subtype = ERequestSubtype.STATUS_856;
                break;
            case EdiConstants.DOCUMENT_TYPE_517:
                result = translateInboundMaterialObligation(ediDocument, includeDmlssLayout);
                result.type = ERequestType.STATUS;
                result.subtype = ERequestSubtype.STATUS_517;
                break;
            case EdiConstants.DOCUMENT_TYPE_846:
                result = translateInboundInventoryInquiryAdvice(ediDocument, includeDmlssLayout);
                break;
            case EdiConstants.DOCUMENT_TYPE_997:
                result = translateInboundFunctionalAcknowledgement(ediDocument, includeDmlssLayout);
                break;
            case EdiConstants.DOCUMENT_TYPE_527:
                result = translateInboundMaterialDuein(ediDocument, includeDmlssLayout);
                break;
            case EdiConstants.DOCUMENT_TYPE_945:
                result = translateInboundWarehouseShippingAdvice(ediDocument, includeDmlssLayout);
                break;
            case EdiConstants.DOCUMENT_TYPE_511:
                result = translateInboundRequisition(ediDocument, includeDmlssLayout);
                break;
            case EdiConstants.DOCUMENT_TYPE_824:
                result = translateInboundApplicationAdvice(ediDocument, includeDmlssLayout);
                break;
            default:
                result = new LowLevelInboundTranslationResponse();
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("Document %s is not supported yet.", documentType);
                error.originalData = ediDocument;
                result.translationErrors.add(error);
                break;
        }

        return result;
    }
}
