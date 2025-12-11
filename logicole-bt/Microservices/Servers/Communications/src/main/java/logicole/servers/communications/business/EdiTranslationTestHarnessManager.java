package logicole.servers.communications.business;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.translationrequests.TranslationInput;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.translation.datamodel.AdvanceShipNoticeEdi856TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.CreditDebitAdjustmentEdi812LineItem;
import logicole.servers.communications.business.translation.datamodel.CreditDebitAdjustmentEdi812TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.FinancialInformationReporting821LineItem;
import logicole.servers.communications.business.translation.datamodel.FinancialInformationReporting821TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.GeneralRequestResponseOrConfEDI814TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.InventoryInquiryAdviceBsm846TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.InventoryInquiryAdviceEdi846FTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.InvoiceBsm810TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.MaterialDueInAndReceiptTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.MaterialDueinAndReceiptEdi527LineItem;
import logicole.servers.communications.business.translation.datamodel.MaterialObligationEdi517MLineItem;
import logicole.servers.communications.business.translation.datamodel.MaterialObligationEdi517MTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.MedsurgePrimeVendorEdi830LineItem;
import logicole.servers.communications.business.translation.datamodel.MedsurgePrimeVendorEdi830TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.OrderStatusInquiryEdi869LineItem;
import logicole.servers.communications.business.translation.datamodel.OrderStatusInquiryEdi869TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.ProductTransferAndResaleReportingBsm867Info;
import logicole.servers.communications.business.translation.datamodel.PurchaseOrderTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.PurchaseOrderTranslationLineItem;
import logicole.servers.communications.business.translation.datamodel.ReceivingAcceptanceCertificateEdi861TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.ReceivingAcceptanceCertificateWawfLineItem;
import logicole.servers.communications.business.translation.datamodel.ReceivingAcceptanceCertificateWawfTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.datamodel.Record210;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.Record232;
import logicole.servers.communications.business.translation.datamodel.RequisitionTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.RequisitionTranslationLineItem;
import logicole.servers.communications.business.translation.datamodel.SalesCatalogFileFormat832LineItem;
import logicole.servers.communications.business.translation.datamodel.SalesCatalogFileFormat832TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.TextMessageEdi864LineItem;
import logicole.servers.communications.business.translation.datamodel.TextMessageEdi864TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.WarehouseInventoryAdjustmentAdviceInfo;
import logicole.servers.communications.business.translation.datamodel.WarehouseShippingOrderInfo;
import logicole.servers.communications.business.translation.utility.RecordConstants;
import logicole.servers.communications.business.translation.utility.RecordParser;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class EdiTranslationTestHarnessManager extends BaseManager {
    @Inject
    private RecordParser recordParser;
    @Inject
    private X12TranslationManager x12TranslationManager;

    private static final String[] OUTBOUND_HEX_TYPES = {
            EdiConstants.DOCUMENT_TYPE_511,
            EdiConstants.DOCUMENT_TYPE_517,
            EdiConstants.DOCUMENT_TYPE_527,
            EdiConstants.DOCUMENT_TYPE_810,
            EdiConstants.DOCUMENT_TYPE_812,
            EdiConstants.DOCUMENT_TYPE_814,
            EdiConstants.DOCUMENT_TYPE_821,
            EdiConstants.DOCUMENT_TYPE_832,
            EdiConstants.DOCUMENT_TYPE_846,
            EdiConstants.DOCUMENT_TYPE_856,
            EdiConstants.DOCUMENT_TYPE_861,
            EdiConstants.DOCUMENT_TYPE_864,
            EdiConstants.DOCUMENT_TYPE_867,
            EdiConstants.DOCUMENT_TYPE_869,
            EdiConstants.DOCUMENT_TYPE_947
    };

    private String translatePurchaseOrderTest(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        PurchaseOrderTranslationInfo poti = null;
        try {
            // skb - create translationInfoBuffer here from order object...
            poti = jsonUtil.deserialize(translationInfoBuffer, PurchaseOrderTranslationInfo.class);
            LowLevelOutboundTranslationResponse response =
                    x12TranslationManager.translatePurchaseOrder(
                            dataElementSeparator, componentElementSeparator, segmentTerminator, poti);
            result = jsonUtil.serializeWithBeautify(response);

        } catch (IOException ioException) {
            result = "translatePurchaseOrder exception: " + ioException.getMessage();
        }

        return result;
    }

    private String translate527Test(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        MaterialDueInAndReceiptTranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, MaterialDueInAndReceiptTranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translate527(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Translate527Test exception: " + e.getMessage();
        }

        return result;
    }

    private String translateEdi830(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        MedsurgePrimeVendorEdi830TranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, MedsurgePrimeVendorEdi830TranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateEdi830(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "translateEdi830 exception: " + e.getMessage();
        }

        return result;
    }

    private String translateWawfReceivingAcceptanceCertificate(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        ReceivingAcceptanceCertificateWawfTranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, ReceivingAcceptanceCertificateWawfTranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateWawfReceivingAcceptanceCertificate(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Translate WAWF 861 Test exception: " + e.getMessage();
        }

        return result;
    }

    private String translateRequisitionEdi511(String dataElementSeparator,
                                              String componentElementSeparator,
                                              String segmentTerminator,
                                              String translationInfoBuffer) {
        String result = null;
        RequisitionTranslationInfo translationInfo;
        LowLevelOutboundTranslationResponse response;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, RequisitionTranslationInfo.class);
            response = x12TranslationManager.translateRequisitionEdi511(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Translate 511 Test exception: " + e.getMessage();
        }

        return result;
    }

    private String translateEdi832(String dataElementSeparator,
                                   String componentElementSeparator,
                                   String segmentTerminator,
                                   String translationInfoBuffer) {
        String result = null;
        SalesCatalogFileFormat832TranslationInfo translationInfo;
        LowLevelOutboundTranslationResponse response;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, SalesCatalogFileFormat832TranslationInfo.class);
            response = x12TranslationManager.translateEdi832(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Translate 832 Test exception: " + e.getMessage();
        }

        return result;
    }

    private String translateWarehouseShippingOrderInfo(String dataElementSeparator,
                                                       String componentElementSeparator,
                                                       String segmentTerminator,
                                                       String translationInfoBuffer) {
        String result;
        WarehouseShippingOrderInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, WarehouseShippingOrderInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateWarehouseShippingOrderInfo940(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Translate Warehouse Shipping Order Info 940 Test exception: " + e.getMessage();
        }
        return result;

    }

    private String translateWarehouseInventoryAdjustmentAdviceInfo(String dataElementSeparator,
                                                                   String componentElementSeparator,
                                                                   String segmentTerminator,
                                                                   String translationInfoBuffer) {
        String result;
        WarehouseInventoryAdjustmentAdviceInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, WarehouseInventoryAdjustmentAdviceInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateWarehouseInventoryAdjustmentAdvice947(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Translate Warehouse Inventory Adjustment Advice 947 Test exception: " + e.getMessage();
        }
        return result;

    }

    private String translateBsm846(String dataElementSeparator,
                                   String componentElementSeparator,
                                   String segmentTerminator,
                                   String translationInfoBuffer) {
        String result;
        InventoryInquiryAdviceBsm846TranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, InventoryInquiryAdviceBsm846TranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateBsm846(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Inventory Inquiry Advice BSM 846 Test exception: " + e.getMessage();
        }

        return result;
    }

    private String translateEdi846(String dataElementSeparator,
                                   String componentElementSeparator,
                                   String segmentTerminator,
                                   String translationInfoBuffer) {
        String result;
        InventoryInquiryAdviceEdi846FTranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, InventoryInquiryAdviceEdi846FTranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateEdi846(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Inventory Inquiry Advice BSM 846 Test exception: " + e.getMessage();
        }

        return result;
    }

    private String translateBsm810(String dataElementSeparator,
                                   String componentElementSeparator,
                                   String segmentTerminator,
                                   String translationInfoBuffer) {
        String result;
        InvoiceBsm810TranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, InvoiceBsm810TranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateBsm810(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Invoice BSM 810 Test exception: " + e.getMessage();
        }

        return result;
    }

    private String translateBsm821FinancialInfoReporting(String dataElementSeparator,
                                                         String componentElementSeparator,
                                                         String segmentTerminator,
                                                         String translationInfoBuffer) {
        String result;
        FinancialInformationReporting821TranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer,
                    FinancialInformationReporting821TranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateBsm821FinancialInfoReporting(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Financial Information Reporting BSM 821 Test exception: " + e.getMessage();
        }

        return result;
    }

    private String translateEdi821PFinancialInfoReporting(String dataElementSeparator,
                                                          String componentElementSeparator,
                                                          String segmentTerminator,
                                                          String translationInfoBuffer) {
        String result;
        FinancialInformationReporting821TranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer,
                    FinancialInformationReporting821TranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateEdi821PFinancialInfoReporting(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Financial Information Reporting 821P Test exception: " + e.getMessage();
        }

        return result;
    }

    private String translateEdi821FinancialInfoReporting(String dataElementSeparator,
                                                         String componentElementSeparator,
                                                         String segmentTerminator,
                                                         String translationInfoBuffer) {
        String result;
        FinancialInformationReporting821TranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer,
                    FinancialInformationReporting821TranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateEdi821FinancialInfoReporting(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Financial Information Reporting EDI 821 Test exception: " + e.getMessage();
        }

        return result;
    }

    private String translateBsm867ProductTransferResaleReporting(String dataElementSeparator,
                                                                 String componentElementSeparator,
                                                                 String segmentTerminator,
                                                                 String translationInfoBuffer) {
        String result;
        ProductTransferAndResaleReportingBsm867Info translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer,
                    ProductTransferAndResaleReportingBsm867Info.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateBsm867ProductTransferResaleReporting(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Product Transfer BSM 827 Test exception: " + e.getMessage();
        }

        return result;
    }

    private String translate527R(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        MaterialDueInAndReceiptTranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, MaterialDueInAndReceiptTranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateDueInReceipt(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Translate527RTest exception: " + e.getMessage();
        }

        return result;
    }

    private String translateEdi814(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        GeneralRequestResponseOrConfEDI814TranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, GeneralRequestResponseOrConfEDI814TranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateEdi814(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "TranslateEdi814 exception: " + e.getMessage();
        }

        return result;
    }

    private String translateEdi812(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        CreditDebitAdjustmentEdi812TranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, CreditDebitAdjustmentEdi812TranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateEdi812(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "TranslateEdi812 exception: " + e.getMessage();
        }

        return result;
    }

    private String translateEdi517M(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        MaterialObligationEdi517MTranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, MaterialObligationEdi517MTranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateEdi517M(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "TranslateEdi517M exception: " + e.getMessage();
        }

        return result;
    }

    private String translateEdi861(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        ReceivingAcceptanceCertificateEdi861TranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, ReceivingAcceptanceCertificateEdi861TranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateEdi861(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "TranslateEdi517M exception: " + e.getMessage();
        }

        return result;
    }

    private String translateEdi864TextMessage(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        TextMessageEdi864TranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, TextMessageEdi864TranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateEdi864TextMessage(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Translate EDI 864 exception: " + e.getMessage();
        }

        return result;
    }

    private String translateEdi869OrderStatusInquiry(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        OrderStatusInquiryEdi869TranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, OrderStatusInquiryEdi869TranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateEdi869OrderStatusInquiry(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Translate EDI 869 exception: " + e.getMessage();
        }

        return result;
    }

    private String translateEdi856AdvanceShipNotice(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        AdvanceShipNoticeEdi856TranslationInfo translationInfo;

        try {
            translationInfo = jsonUtil.deserialize(translationInfoBuffer, AdvanceShipNoticeEdi856TranslationInfo.class);
            LowLevelOutboundTranslationResponse response = x12TranslationManager.translateEdi856AdvanceShipNotice(
                    dataElementSeparator, componentElementSeparator, segmentTerminator, translationInfo);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "Translate EDI 856 exception: " + e.getMessage();
        }

        return result;
    }

    // REVIEW NOTE: THIS METHOD IS ONLY USED FOR TESTING PURPOSES AND WILL BE REMOVED ONCE ALL
    // TRANSLATOR WORK IS COMPLETED.  THE ACTUAL METHOD WILL ONLY BE CALLED WITHIN THE COMMS
    // MICROSERVICE.
    public String translateOutboundDocument(
            String documentType,
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = "";
        switch (documentType) {
            case EdiConstants.DOCUMENT_TYPE_850:
                result =
                        translatePurchaseOrderTest(
                                dataElementSeparator,
                                componentElementSeparator,
                                segmentTerminator,
                                translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_860:
                result =
                        translatePurchaseOrderChangeRequest(
                                dataElementSeparator,
                                componentElementSeparator,
                                segmentTerminator,
                                translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_527:
                if (translationInfoBuffer.contains("BSM")) {
                    result = translate527Test(
                            dataElementSeparator,
                            componentElementSeparator,
                            segmentTerminator,
                            translationInfoBuffer);
                } else {
                    result = translate527R(
                            dataElementSeparator,
                            componentElementSeparator,
                            segmentTerminator,
                            translationInfoBuffer);
                }
                break;
            case EdiConstants.DOCUMENT_TYPE_861:
                if (translationInfoBuffer.contains("WAF")) {
                    result = translateWawfReceivingAcceptanceCertificate(
                            dataElementSeparator,
                            componentElementSeparator,
                            segmentTerminator,
                            translationInfoBuffer);
                } else {
                    result = translateEdi861(
                            dataElementSeparator,
                            componentElementSeparator,
                            segmentTerminator,
                            translationInfoBuffer);
                }
                break;
            case EdiConstants.DOCUMENT_TYPE_830:
                result = translateEdi830(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_947:
                result = translateWarehouseInventoryAdjustmentAdviceInfo(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_511:
                result = translateRequisitionEdi511(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_832:
                result = translateEdi832(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_846:
                if (translationInfoBuffer.contains("BSM")) {
                    result = translateBsm846(
                            dataElementSeparator,
                            componentElementSeparator,
                            segmentTerminator,
                            translationInfoBuffer);
                } else {
                    result = translateEdi846(
                            dataElementSeparator,
                            componentElementSeparator,
                            segmentTerminator,
                            translationInfoBuffer);
                }
                break;
            case EdiConstants.DOCUMENT_TYPE_810:
                if (translationInfoBuffer.contains("BSM")) {
                    result = translateBsm810(
                            dataElementSeparator,
                            componentElementSeparator,
                            segmentTerminator,
                            translationInfoBuffer);
                } else {
                    result = "This version of the 810 is not supported yet.";
                }
                break;
            case EdiConstants.DOCUMENT_TYPE_940:
                result = translateWarehouseShippingOrderInfo(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_821:
                result = run821Translations(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_814:
                result = translateEdi814(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_812:
                result = translateEdi812(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_867:
                result = translateBsm867ProductTransferResaleReporting(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_517:
                result = translateEdi517M(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_864:
                result = translateEdi864TextMessage(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_869:
                result = translateEdi869OrderStatusInquiry(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            case EdiConstants.DOCUMENT_TYPE_856:
                result = translateEdi856AdvanceShipNotice(
                        dataElementSeparator,
                        componentElementSeparator,
                        segmentTerminator,
                        translationInfoBuffer);
                break;
            default:
                result = String.format("There is no known translation for document type = %s", documentType);
                break;
        }

        return x12TranslationManager.replaceTranslatedUnicodeSeparatorsWithUnicodeValues(result);
    }

    private String run821Translations(String dataElementSeparator,
                                      String componentElementSeparator,
                                      String segmentTerminator,
                                      String translationInfoBuffer) {
        String result = "";
        if (translationInfoBuffer.contains("BSM")) {
            result = translateBsm821FinancialInfoReporting(
                    dataElementSeparator,
                    componentElementSeparator,
                    segmentTerminator,
                    translationInfoBuffer);
        } else if (translationInfoBuffer.contains("821P")) {
            result = translateEdi821PFinancialInfoReporting(
                    dataElementSeparator,
                    componentElementSeparator,
                    segmentTerminator,
                    translationInfoBuffer);
        } else {
            result = translateEdi821FinancialInfoReporting(
                    dataElementSeparator,
                    componentElementSeparator,
                    segmentTerminator,
                    translationInfoBuffer);
        }

        return result;
    }

    // Begin outbound data area
    public String translateOutboundData(String documentType,
                                        TranslationInput translationInput) {

        String set = this.getSeparatorSet(documentType);
        return this.callTranslation(documentType, set, translationInput);
    }


    public String getSeparatorSet(String documentType) {
        String hex = "\u001D,\u001F,\u001C";
        String caret = "^,>,~";
        if (Arrays.asList(OUTBOUND_HEX_TYPES).contains(documentType)) {
            return hex;
        } else {
            return caret;
        }

    }

    private String callTranslation(String documentType, String separators, TranslationInput translationInput) {
        String result = "";
        String[] seps = separators.split(",");
        LowLevelOutboundTranslationResponse response;
        switch (documentType) {
            case EdiConstants.DOCUMENT_TYPE_511:
                response = x12TranslationManager.translateRequisitionEdi511(seps[0], seps[1], seps[2],
                        this.get511TranslationInfo(translationInput.translationRecords));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_517:
                response = x12TranslationManager.translateEdi517M(seps[0], seps[1], seps[2],
                        this.get517TranslationInfo(translationInput.translationRecords));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_527:
                boolean bsmSubType1 = translationInput.getFirstRecord().contains("BSM");
                if (bsmSubType1) {
                    response = x12TranslationManager.translate527(seps[0], seps[1], seps[2],
                            this.getBsm527TranslationInfo(translationInput.translationRecords));
                    result = response.toString();
                } else {
                    response = x12TranslationManager.translateDueInReceipt(seps[0], seps[1], seps[2],
                            this.getEdi527TranslationInfo(translationInput.translationRecords));
                    result = response.toString();
                }
                break;
            case EdiConstants.DOCUMENT_TYPE_810:
                response = x12TranslationManager.translateBsm810(seps[0], seps[1], seps[2],
                        this.get810TranslationInfo(translationInput.translationRecords));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_812:
                response = x12TranslationManager.translateEdi812(seps[0], seps[1], seps[2],
                        this.get812TranslationInfo(translationInput.translationRecords));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_814:
                response = x12TranslationManager.translateEdi814(seps[0], seps[1], seps[2],
                        this.get814TranslationInfo(translationInput.translationRecords));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_821:
                String subType = "";
                if (translationInput.getFirstRecord().contains("BSM")) {
                    subType = "BSM";
                    response = x12TranslationManager.translateBsm821FinancialInfoReporting(seps[0], seps[1], seps[2],
                            this.get821TranslationInfo(translationInput.translationRecords, subType));
                } else if (translationInput.getFirstRecord().contains("821P")) {
                    subType = "821P";
                    response = x12TranslationManager.translateEdi821PFinancialInfoReporting(seps[0], seps[1], seps[2],
                            this.get821TranslationInfo(translationInput.translationRecords, subType));
                } else {
                    response = x12TranslationManager.translateEdi821FinancialInfoReporting(seps[0], seps[1], seps[2],
                            this.get821TranslationInfo(translationInput.translationRecords, subType));
                }
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_830:
                response = x12TranslationManager.translateEdi830(seps[0], seps[1], seps[2],
                        this.getEdi830TranslationInfo(translationInput.translationRecords));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_832:
                response = x12TranslationManager.translateEdi832(seps[0], seps[1], seps[2],
                        this.get832TranslationInfo(translationInput.translationRecords));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_846:
                boolean bsmSubType2 = translationInput.getFirstRecord().contains("BSM");
                if (bsmSubType2) {
                    response = x12TranslationManager.translateBsm846(seps[0], seps[1], seps[2],
                            this.getBsm846TranslationInfo(translationInput.translationRecords));

                } else {
                    response = x12TranslationManager.translateEdi846(seps[0], seps[1], seps[2],
                            this.getEdi846FTranslationInfo(translationInput.translationRecords));
                }
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_850:
                response = x12TranslationManager.translatePurchaseOrder(seps[0], seps[1], seps[2],
                        this.getPurchaseOrderTranslationInfo(translationInput.translationRecords, EdiConstants.DOCUMENT_TYPE_850));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_856:
                response = x12TranslationManager.translateEdi856AdvanceShipNotice(seps[0], seps[1], seps[2],
                        this.getEdi856STranslationInfo(translationInput.translationRecords));
                result = response.toString();

                break;
            case EdiConstants.DOCUMENT_TYPE_860:
                response = x12TranslationManager.translatePurchaseOrderChangeRequest(seps[0], seps[1], seps[2],
                        this.getPurchaseOrderTranslationInfo(translationInput.translationRecords, EdiConstants.DOCUMENT_TYPE_860));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_861:
                boolean wafSubType = translationInput.getFirstRecord().contains("WAF");
                if (wafSubType) {
                    response = x12TranslationManager.translateWawfReceivingAcceptanceCertificate(seps[0], seps[1], seps[2],
                            this.getWaf861TranslationInfo(translationInput.translationRecords));
                } else {
                    response = x12TranslationManager.translateEdi861(seps[0], seps[1], seps[2],
                            this.getEdi861TranslationInfo(translationInput.translationRecords));
                }
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_864:
                response = x12TranslationManager.translateEdi864TextMessage(seps[0], seps[1], seps[2],
                        this.getEdi864TranslationInfo(translationInput.translationRecords));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_867:
                response = x12TranslationManager.translateBsm867ProductTransferResaleReporting(seps[0], seps[1], seps[2],
                        this.getBsm867TranslationInfo(translationInput.translationRecords));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_869:
                response = x12TranslationManager.translateEdi869OrderStatusInquiry(seps[0], seps[1], seps[2],
                        this.getEdi869TranslationInfo(translationInput.translationRecords));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_940:
                response = x12TranslationManager.translateWarehouseShippingOrderInfo940(seps[0], seps[1], seps[2],
                        this.get940TranslationInfo(translationInput.translationRecords));
                result = response.toString();
                break;
            case EdiConstants.DOCUMENT_TYPE_947:
                response = x12TranslationManager.translateWarehouseInventoryAdjustmentAdvice947(seps[0], seps[1], seps[2],
                        this.get947TranslationInfo(translationInput.translationRecords));
                result = response.toString();
                break;
            default:
                result = String.format("Translation for document type %s not found.", documentType);
                break;


        }

        return result;

    }


    private RequisitionTranslationInfo get511TranslationInfo(List<String> translationRecords) {
        RequisitionTranslationInfo info = new RequisitionTranslationInfo();
        RequisitionTranslationLineItem lineItem = null;

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_125:
                    info.record125 = recordParser.parseRecord125(translationRecord);
                    break;
                case RecordConstants.RECORD_225:
                    lineItem = new RequisitionTranslationLineItem();
                    lineItem.record225 = recordParser.parseRecord225ForEdi511(translationRecord);
                    break;
                case RecordConstants.RECORD_235:
                    if (!Objects.isNull(lineItem)) {
                        lineItem.record235 = recordParser.parseRecord235ForEdi511(translationRecord);
                        info.lineItems.add(lineItem);
                    }
                    break;
                default:
                    break;
            }
        }

        return info;
    }

    private MaterialObligationEdi517MTranslationInfo get517TranslationInfo(List<String> translationRecords) {
        MaterialObligationEdi517MTranslationInfo info = new MaterialObligationEdi517MTranslationInfo();
        MaterialObligationEdi517MLineItem lineItem = null;

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_125:
                    info.record125 = recordParser.parseRecord125(translationRecord);
                    break;
                case RecordConstants.RECORD_225:
                    lineItem = new MaterialObligationEdi517MLineItem();
                    lineItem.record225 = recordParser.parseRecord225ForEdi511(translationRecord);
                    break;
                case RecordConstants.RECORD_235:
                    if (!Objects.isNull(lineItem)) {
                        lineItem.record235 = recordParser.parseRecord235(translationRecord);
                        info.lineItems.add(lineItem);
                    }
                    break;
                default:
                    break;
            }

        }

        return info;
    }

    private MaterialDueInAndReceiptTranslationInfo getBsm527TranslationInfo(List<String> translationRecords) {
        MaterialDueInAndReceiptTranslationInfo info = new MaterialDueInAndReceiptTranslationInfo();
        MaterialDueinAndReceiptEdi527LineItem lineItem = null;

        String target = "235";
        long t235s = translationRecords.stream().filter( t -> t.startsWith(target)).count();
        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_125:
                    info.record125 = recordParser.parseRecord125(translationRecord);
                    break;
                case RecordConstants.RECORD_225:
                    lineItem = new MaterialDueinAndReceiptEdi527LineItem();
                    lineItem.record225 = recordParser.parseRecord225Long(translationRecord);
                    if (t235s < 1) {
                        info.lineItems.add(lineItem);
                    }
                    break;
                case RecordConstants.RECORD_235:
                    if (!Objects.isNull(lineItem)) {
                        lineItem.record235 = recordParser.parseRecord235(translationRecord);
                        info.lineItems.add(lineItem);
                    }
                    break;
                default:
                    break;
            }

        }

        return info;

    }

    private MaterialDueInAndReceiptTranslationInfo getEdi527TranslationInfo(List<String> translationRecords) {
        MaterialDueInAndReceiptTranslationInfo info = new MaterialDueInAndReceiptTranslationInfo();
        MaterialDueinAndReceiptEdi527LineItem lineItem = null;

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_125:
                    info.record125 = recordParser.parseRecord125(translationRecord);
                    break;
                case RecordConstants.RECORD_225:
                    lineItem = new MaterialDueinAndReceiptEdi527LineItem();
                    lineItem.record225 = recordParser.parseRecord225Short(translationRecord);
                    break;
                case RecordConstants.RECORD_235:
                    if (!Objects.isNull(lineItem)) {
                        lineItem.record235 = recordParser.parseRecord235(translationRecord);
                        info.lineItems.add(lineItem);
                    }
                    break;
                default:
                    break;
            }

        }

        return info;

    }

    private InvoiceBsm810TranslationInfo get810TranslationInfo(List<String> translationRecords) {
        InvoiceBsm810TranslationInfo info = new InvoiceBsm810TranslationInfo();

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_125:
                    info.record125 = recordParser.parseRecord125(translationRecord);
                    break;
                case RecordConstants.RECORD_225:
                    Record225 record225 = recordParser.parseRecord225Long(translationRecord);
                    info.lineItems.add(record225);
                    break;
                case RecordConstants.RECORD_235:
                    info.record235 = recordParser.parseRecord235ForTdsValue(translationRecord);
                    break;
                default:
                    break;
            }

        }

        return info;
    }

    private CreditDebitAdjustmentEdi812TranslationInfo get812TranslationInfo(List<String> translationRecords) {
        CreditDebitAdjustmentEdi812TranslationInfo info = new CreditDebitAdjustmentEdi812TranslationInfo();
        CreditDebitAdjustmentEdi812LineItem lineItem = null;

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_110:
                    info.record110 = recordParser.parseRecord110For812(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_200:
                    lineItem = new CreditDebitAdjustmentEdi812LineItem();
                    lineItem.record200 = recordParser.parseRecord200for812(translationRecord);
                    break;
                case RecordConstants.RECORD_210:
                    if (!Objects.isNull(lineItem)) {
                        lineItem.record210 = recordParser.parseRecord210(translationRecord);
                        info.lineItems.add(lineItem);
                    }
                    break;
                default:
                    break;
            }
        }
        return info;
    }

    private GeneralRequestResponseOrConfEDI814TranslationInfo get814TranslationInfo(List<String> translationRecords) {
        GeneralRequestResponseOrConfEDI814TranslationInfo info = new GeneralRequestResponseOrConfEDI814TranslationInfo();

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_110:
                    info.record110 = recordParser.parseRecord110ForEdi814or846F(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_200:
                    Record200 record200 = recordParser.parseRecord200ForEdi814(translationRecord);
                    info.lineItems.add(record200);
                    break;
                default:
                    break;
            }

        }
        return info;
    }

    private FinancialInformationReporting821TranslationInfo get821TranslationInfo(List<String> translationRecords, String subType) {
        FinancialInformationReporting821TranslationInfo info = new FinancialInformationReporting821TranslationInfo();
        FinancialInformationReporting821LineItem lineItem = null;
        ArrayList<Record210> record210s = new ArrayList<>();

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_110:
                    switch (subType) {
                        case "BSM":
                            info.record110 = recordParser.parseRecord110ForBSM821(translationRecord);
                            break;
                        case "821P":
                            info.record110 = recordParser.parseRecord110ForEdi821P(translationRecord);
                            break;
                        default:
                            info.record110 = recordParser.parseRecord110ForEdi821(translationRecord);
                            break;
                    }
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;

                case RecordConstants.RECORD_200:
                    switch (subType) {
                        case "BSM":
                            lineItem = new FinancialInformationReporting821LineItem();
                            lineItem.record200 = recordParser.parseRecord200ForBSM821(translationRecord);
                            info.lineItems.add(lineItem);
                            break;
                        case "821P":
                            if (!Objects.isNull(lineItem) && !record210s.isEmpty()) {
                                lineItem.record210s.addAll(record210s);
                                info.lineItems.add(lineItem);
                                record210s.clear();
                            }
                            lineItem = new FinancialInformationReporting821LineItem();
                            lineItem.record200 = recordParser.parseRecord200ForEdi821P(translationRecord);
                            break;
                        default:
                            lineItem = new FinancialInformationReporting821LineItem();
                            lineItem.record200 = recordParser.parseRecord200ForEdi821(translationRecord);
                            info.lineItems.add(lineItem);
                            break;
                    }
                    break;
                case RecordConstants.RECORD_210:
                    Record210 record210 = recordParser.parseRecord210ForEdi821P(translationRecord);
                    record210s.add(record210);
                    break;
                default:
                    break;
            }
        }

        if (subType.startsWith("821P")) {
            this.addLastRecord210s(info, lineItem, record210s);
        }

        return info;
    }

    // Silly but the evil overlord prefers this to doing it in line...
    private void addLastRecord210s(FinancialInformationReporting821TranslationInfo info,
                                   FinancialInformationReporting821LineItem lineItem, ArrayList<Record210> record210s) {
        if (!Objects.isNull(lineItem)) {
            lineItem.record210s.addAll(record210s);
            info.lineItems.add(lineItem);
        }

    }

    private MedsurgePrimeVendorEdi830TranslationInfo getEdi830TranslationInfo(List<String> translationRecords) {
        MedsurgePrimeVendorEdi830TranslationInfo info = new MedsurgePrimeVendorEdi830TranslationInfo();
        MedsurgePrimeVendorEdi830LineItem lineItem = null;
        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_110:
                    info.record110 = recordParser.parseRecord110ForMedsurge830(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_200:
                    lineItem = new MedsurgePrimeVendorEdi830LineItem();
                    lineItem.record200 = recordParser.parseRecord200ForMedsurge830(translationRecord);
                    break;
                case RecordConstants.RECORD_210:
                    if (!Objects.isNull(lineItem)) {
                        lineItem.record210 = recordParser.parseRecord210ForMedsurge830(translationRecord);
                        info.lineItems.add(lineItem);
                    }
                    break;
                default:
                    break;
            }

        }
        return info;


    }

    private SalesCatalogFileFormat832TranslationInfo get832TranslationInfo(List<String> translationRecords) {
        SalesCatalogFileFormat832TranslationInfo info = new SalesCatalogFileFormat832TranslationInfo();
        SalesCatalogFileFormat832LineItem lineItem = null;
        boolean addLineItem = false;
        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_130:
                    info.record130 = recordParser.parseRecord130(translationRecord);
                    break;
                case RecordConstants.RECORD_230:
                    if (addLineItem) {
                        info.lineItems.add(lineItem);
                    }
                    lineItem = new SalesCatalogFileFormat832LineItem();
                    lineItem.record230 = recordParser.parseRecord230(translationRecord);
                    addLineItem = true;
                    break;
                case RecordConstants.RECORD_232:
                    // Should never have a 232 record that is not associated to a 230 record.
                    if (lineItem != null) {
                        Record232 record232 = recordParser.parseRecord232(translationRecord);
                        lineItem.record232s.add(record232);
                    }
                    break;
                default:
                    break;
            }

        }
        if (addLineItem) {
            info.lineItems.add(lineItem);
        }

        return info;

    }

    private InventoryInquiryAdviceEdi846FTranslationInfo getEdi846FTranslationInfo(List<String> translationRecords) {
        InventoryInquiryAdviceEdi846FTranslationInfo info = new InventoryInquiryAdviceEdi846FTranslationInfo();

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_110:
                    info.record110 = recordParser.parseRecord110ForEdi814or846F(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_200:
                    info.lineItems.add(recordParser.parseRecord200ForEdi846F(translationRecord));
                    break;
                default:
                    break;
            }
        }

        return info;

    }

    private InventoryInquiryAdviceBsm846TranslationInfo getBsm846TranslationInfo(List<String> translationRecords) {
        InventoryInquiryAdviceBsm846TranslationInfo info = new InventoryInquiryAdviceBsm846TranslationInfo();

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_125:
                    info.record125 = recordParser.parseRecord125(translationRecord);
                    break;
                case RecordConstants.RECORD_225:
                    info.lineItems.add(recordParser.parseRecord225Long(translationRecord));
                    break;
                default:
                    break;
            }
        }

        return info;

    }

    private PurchaseOrderTranslationInfo getPurchaseOrderTranslationInfo(List<String> translationRecords, String documentType) {
        PurchaseOrderTranslationInfo info = new PurchaseOrderTranslationInfo();
        PurchaseOrderTranslationLineItem lineItem = null;

        for (String translationRecord : translationRecords) {

            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_110:
                    info.record110 = recordParser.parseRecord110ForEdi850And860(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_165:
                    info.record165 = recordParser.parseRecord165(translationRecord);
                    break;
                case RecordConstants.RECORD_170:
                    info.record170 = recordParser.parseRecord170(translationRecord);
                    break;
                case RecordConstants.RECORD_175:
                    info.record175 = recordParser.parseRecord175(translationRecord);
                    break;
                case RecordConstants.RECORD_200:
                    if (documentType.equalsIgnoreCase(EdiConstants.DOCUMENT_TYPE_850)) {
                        lineItem = new PurchaseOrderTranslationLineItem();
                        lineItem.record200 = recordParser.parseRecord200ForEdi850(translationRecord);
                    }
                    if (documentType.equalsIgnoreCase(EdiConstants.DOCUMENT_TYPE_860)) {
                        lineItem = new PurchaseOrderTranslationLineItem();
                        lineItem.record200 = recordParser.parseRecord200For860(translationRecord);
                    }
                    break;
                case RecordConstants.RECORD_205:
                    if (!Objects.isNull(lineItem)) {
                        lineItem.record205 = recordParser.parseRecord205(translationRecord);
                        info.lineItems.add(lineItem);
                    }
                    break;
                default:
                    break;
            }
        }
        return info;
    }

    private AdvanceShipNoticeEdi856TranslationInfo getEdi856STranslationInfo(List<String> translationRecords) {
        AdvanceShipNoticeEdi856TranslationInfo info = new AdvanceShipNoticeEdi856TranslationInfo();
        OrderStatusInquiryEdi869LineItem lineItem = null;

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_125:
                    info.record125 = recordParser.parseRecord125(translationRecord);
                    break;
                case RecordConstants.RECORD_225:
                    lineItem = new OrderStatusInquiryEdi869LineItem();
                    lineItem.record225 = recordParser.parseRecord225Short(translationRecord);
                    break;
                case RecordConstants.RECORD_235:
                    if (!Objects.isNull(lineItem)) {
                        lineItem.record235 = recordParser.parseRecord235ForEdi856S(translationRecord);
                        info.lineItems.add(lineItem);
                    }
                    break;
                default:
                    break;
            }
        }

        return info;
    }

    private ReceivingAcceptanceCertificateWawfTranslationInfo getWaf861TranslationInfo(List<String> translationRecords) {
        ReceivingAcceptanceCertificateWawfTranslationInfo info = new ReceivingAcceptanceCertificateWawfTranslationInfo();
        ReceivingAcceptanceCertificateWawfLineItem lineItem = null;

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_125:
                    info.record125 = recordParser.parseRecord125ForWawf861(translationRecord);
                    break;
                case RecordConstants.RECORD_225:
                    if (!Objects.isNull(lineItem) && !Objects.isNull(lineItem.record225)) {
                        info.lineItems.add(lineItem);
                    }
                    lineItem = new ReceivingAcceptanceCertificateWawfLineItem();
                    lineItem.record225 = recordParser.parseRecord225ForWawf861(translationRecord);
                    break;
                case RecordConstants.RECORD_235:
                    if (!Objects.isNull(lineItem)) {
                        lineItem.record235 = recordParser.parseRecord235ForWawf861(translationRecord);
                    }
                    break;
                default:
                    break;
            }
        }
        if (!Objects.isNull(lineItem)) {
            info.lineItems.add(lineItem);
        }


        return info;
    }


    private ReceivingAcceptanceCertificateEdi861TranslationInfo getEdi861TranslationInfo(List<String> translationRecords) {
        ReceivingAcceptanceCertificateEdi861TranslationInfo info = new ReceivingAcceptanceCertificateEdi861TranslationInfo();

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_110:
                    info.record110 = recordParser.parseRecord110ForEdi861(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_200:
                    info.lineItems.add(recordParser.parseRecord200ForEdi861(translationRecord));
                    break;
                default:
                    break;
            }
        }

        return info;
    }

    private TextMessageEdi864TranslationInfo getEdi864TranslationInfo(List<String> translationRecords) {
        TextMessageEdi864TranslationInfo info = new TextMessageEdi864TranslationInfo();
        TextMessageEdi864LineItem lineItem = null;
        ArrayList<Record210> record210s = new ArrayList<>();

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_200:
                    if (!Objects.isNull(lineItem)) {
                        if (!record210s.isEmpty()) {
                            lineItem.record210s.addAll(record210s);
                        }
                        info.lineItems.add(lineItem);
                        record210s.clear();
                    }
                    lineItem = new TextMessageEdi864LineItem();
                    lineItem.record200 = recordParser.parseRecord200ForEdi864(translationRecord);

                    break;
                case RecordConstants.RECORD_210:
                    Record210 record210 = recordParser.parseRecord210ForEdi864(translationRecord);
                    record210s.add(record210);
                    break;
                default:
                    break;
            }
        }
        if (!Objects.isNull(lineItem)) {
            if (!record210s.isEmpty()) {
                lineItem.record210s.addAll(record210s);
            }
            info.lineItems.add(lineItem);
        }
        return info;
    }

    private ProductTransferAndResaleReportingBsm867Info getBsm867TranslationInfo(List<String> translationRecords) {
        ProductTransferAndResaleReportingBsm867Info info = new ProductTransferAndResaleReportingBsm867Info();

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_125:
                    info.record125 = recordParser.parseRecord125(translationRecord);
                    break;
                case RecordConstants.RECORD_225:
                    info.lineItems.add(recordParser.parseRecord225Long(translationRecord));
                    break;
                default:
                    break;
            }
        }

        return info;
    }

    private OrderStatusInquiryEdi869TranslationInfo getEdi869TranslationInfo(List<String> translationRecords) {
        OrderStatusInquiryEdi869TranslationInfo info = new OrderStatusInquiryEdi869TranslationInfo();
        OrderStatusInquiryEdi869LineItem lineItem = null;

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_125:
                    info.record125 = recordParser.parseRecord125(translationRecord);
                    break;
                case RecordConstants.RECORD_225:
                    if (!Objects.isNull(lineItem)) {
                        info.lineItems.add(lineItem);
                    }
                    lineItem = new OrderStatusInquiryEdi869LineItem();
                    lineItem.record225 = recordParser.parseRecord225ForEdi511(translationRecord);
                    break;
                case RecordConstants.RECORD_235:
                    if (!Objects.isNull(lineItem)) {
                        lineItem.record235 = recordParser.parseRecord235ForEdi511(translationRecord);
                    }
                    break;
                case RecordConstants.RECORD_245:
                    if (!Objects.isNull(lineItem)) {
                        lineItem.record245 = recordParser.parseRecord245(translationRecord);
                    }
                    break;
                default:
                    break;

            }

        }
        if (!Objects.isNull(lineItem)) {
            info.lineItems.add(lineItem);
        }
        return info;

    }

    private WarehouseShippingOrderInfo get940TranslationInfo(List<String> translationRecords) {
        WarehouseShippingOrderInfo info = new WarehouseShippingOrderInfo();
        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_110:
                    info.record110 = recordParser.parseRecord110For940(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_150:
                    info.record150 = recordParser.parseRecord150(translationRecord);
                    break;
                case RecordConstants.RECORD_200:
                    info.lineItems.add(recordParser.parseRecord200For940(translationRecord));
                    break;
                default:
                    break;
            }
        }

        return info;
    }

    private WarehouseInventoryAdjustmentAdviceInfo get947TranslationInfo(List<String> translationRecords) {
        WarehouseInventoryAdjustmentAdviceInfo info = new WarehouseInventoryAdjustmentAdviceInfo();

        for (String translationRecord : translationRecords) {
            String recordValue = this.getRecordNumber(translationRecord);
            switch (recordValue) {
                case RecordConstants.RECORD_100:
                    info.record100 = this.getRecord100(translationRecord);
                    break;
                case RecordConstants.RECORD_112:
                    info.record112 = this.getRecord112(translationRecord);
                    break;
                case RecordConstants.RECORD_125:
                    info.record125 = recordParser.parseRecord125(translationRecord);
                    break;
                case RecordConstants.RECORD_225:
                    info.lineItems.add(recordParser.parseRecord225Long(translationRecord));
                    break;
                default:
                    break;
            }
        }

        return info;

    }

    public String translateInboundDocument(String documentType, String ediDocument) {
        String result = "";
        switch (documentType) {
            case EdiConstants.DOCUMENT_TYPE_865:
                result = translatePurchaseOrderChangeAcknowledgement(ediDocument, true);
                break;
            case EdiConstants.DOCUMENT_TYPE_855:
                result = translatePurchaseOrderAcknowledgement(ediDocument, true);
                break;
            case EdiConstants.DOCUMENT_TYPE_870:
                result = translateOrderStatusReport(ediDocument, true);
                break;
            case EdiConstants.DOCUMENT_TYPE_856:
                if (StringUtil.safeToUppercase(ediDocument.substring(106, 106 + 23)).contains("WAWF")) {
                    result = translateInboundWawfAdvancedShippingNotice(ediDocument, true);
                } else {
                    result = translateInboundAdvancedShippingNotice(ediDocument, true);
                }
                break;
            case EdiConstants.DOCUMENT_TYPE_517:
                result = translateInboundMaterialObligation(ediDocument, true);
                break;
            case EdiConstants.DOCUMENT_TYPE_846:
                result = translateInboundInventoryInquiryAdvice(ediDocument, true);
                break;
            case EdiConstants.DOCUMENT_TYPE_997:
                result = translateInboundFunctionalAcknowledgement(ediDocument, true);
                break;
            case EdiConstants.DOCUMENT_TYPE_527:
                result = translateInboundMaterialDuein(ediDocument, true);
                break;
            case EdiConstants.DOCUMENT_TYPE_945:
                result = translateInboundWarehouseShippingAdvice(ediDocument, true);
                break;
            case EdiConstants.DOCUMENT_TYPE_511:
                result = translateInboundRequisition(ediDocument, true);
                break;
            case EdiConstants.DOCUMENT_TYPE_824:
                result = translateInboundApplicationAdvice(ediDocument, true);
                break;
            default:
                result = String.format("Document %s is not supported yet.", documentType);
                break;
        }

        return result;
    }

    private String translatePurchaseOrderChangeRequest(
            String dataElementSeparator,
            String componentElementSeparator,
            String segmentTerminator,
            String translationInfoBuffer) {
        String result = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.INDENT_OUTPUT, true);
        PurchaseOrderTranslationInfo poti = null;
        try {
            poti = mapper.readValue(translationInfoBuffer, PurchaseOrderTranslationInfo.class);
            LowLevelOutboundTranslationResponse response =
                    x12TranslationManager.translatePurchaseOrderChangeRequest(
                            dataElementSeparator, componentElementSeparator, segmentTerminator, poti);
            result = mapper.writeValueAsString(response);
        } catch (IOException ioException) {
            result = "translatePurchaseOrderChangeRequest exception: " + ioException.getMessage();
        }
        return result;
    }

    private String translatePurchaseOrderChangeAcknowledgement(String ediDocument, boolean includeDmlessLayout) {
        String result = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.INDENT_OUTPUT, true);
        try {
            LowLevelInboundTranslationResponse response =
                    x12TranslationManager.translatePurchaseOrderChangeAcknowledgement(ediDocument, includeDmlessLayout);
            result = mapper.writeValueAsString(response);
        } catch (IOException ioException) {
            result = "translatePurchaseOrderChangeAcknowledgement exception: " + ioException
                    .getMessage();
        }
        return result;
    }

    private String translatePurchaseOrderAcknowledgement(String ediDocument, boolean includeDmlessLayout) {
        String result = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.INDENT_OUTPUT, true);
        try {
            LowLevelInboundTranslationResponse response = x12TranslationManager.translatePurchaseOrderAcknowledgement(
                    ediDocument,
                    includeDmlessLayout);
            result = mapper.writeValueAsString(response);
        } catch (IOException e) {
            result = "translatePurchaseOrderAcknowledgement exception: " + e.getMessage();
        }
        return result;
    }

    private String translateOrderStatusReport(String ediDocument, boolean includeDmlssLayout) {
        String result = null;

        try {
            LowLevelInboundTranslationResponse response =
                    x12TranslationManager.translateOrderStatusReport(ediDocument, includeDmlssLayout);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "translateOrderStatusReport exception: " + e.getMessage();
        }

        return result;
    }

    private String translateInboundAdvancedShippingNotice(String ediDocument, boolean includeDmlssLayout) {
        String result = null;

        try {
            LowLevelInboundTranslationResponse response =
                    x12TranslationManager.translateInboundAdvancedShippingNotice(ediDocument, includeDmlssLayout);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "translateInboundAdvancedShippingNotice exception: " + e.getMessage();
        }

        return result;
    }

    private String translateInboundMaterialObligation(String ediDocument, boolean includeDmlssLayout) {
        String result = null;

        try {
            LowLevelInboundTranslationResponse response =
                    x12TranslationManager.translateInboundMaterialObligation(ediDocument, includeDmlssLayout);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "translateInboundMaterialObligation exception: " + e.getMessage();
        }

        return result;
    }

    private String translateInboundInventoryInquiryAdvice(String ediDocument, boolean includeDmlssLayout) {
        String result = null;

        try {
            LowLevelInboundTranslationResponse response =
                    x12TranslationManager.translateInboundInventoryInquiryAdvice(ediDocument, includeDmlssLayout);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "translateInboundInventoryInquiryAdvice exception: " + e.getMessage();
        }

        return result;
    }

    private String translateInboundFunctionalAcknowledgement(String ediDocument, boolean includeDmlssLayout) {
        String result = null;

        try {
            LowLevelInboundTranslationResponse response =
                    x12TranslationManager.translateInboundFunctionalAcknowledgement(ediDocument, includeDmlssLayout);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "translateInboundFunctionalAcknowledgement exception: " + e.getMessage();
        }

        return result;
    }

    private String translateInboundMaterialDuein(String ediDocument, boolean includeDmlssLayout) {
        String result = null;

        try {
            LowLevelInboundTranslationResponse response =
                    x12TranslationManager.translateInboundMaterialDuein(ediDocument, includeDmlssLayout);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "translateInboundMaterialDuein exception: " + e.getMessage();
        }

        return result;
    }

    private String translateInboundWarehouseShippingAdvice(String ediDocument, boolean includeDmlssLayout) {
        String result = null;

        try {
            LowLevelInboundTranslationResponse response =
                    x12TranslationManager.translateInboundWarehouseShippingAdvice(ediDocument, includeDmlssLayout);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "translateInboundWarehouseShippingAdvice exception: " + e.getMessage();
        }

        return result;
    }

    private String translateInboundRequisition(String ediDocument, boolean includeDmlssLayout) {
        String result = null;

        try {
            LowLevelInboundTranslationResponse response =
                    x12TranslationManager.translateInboundRequisition(ediDocument, includeDmlssLayout);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "translateInboundRequisition exception: " + e.getMessage();
        }

        return result;
    }

    private String translateInboundApplicationAdvice(String ediDocument, boolean includeDmlssLayout) {
        String result = null;

        try {
            LowLevelInboundTranslationResponse response =
                    x12TranslationManager.translateInboundApplicationAdvice(ediDocument, includeDmlssLayout);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "translateInboundApplicationAdvice exception: " + e.getMessage();
        }

        return result;
    }

    private String translateInboundWawfAdvancedShippingNotice(String ediDocument, boolean includeDmlssLayout) {
        String result = null;

        try {
            LowLevelInboundTranslationResponse response =
                    x12TranslationManager.translateInboundWawfAdvancedShippingNotice(ediDocument, includeDmlssLayout);
            result = jsonUtil.serializeWithBeautify(response);
        } catch (IOException e) {
            result = "translateInboundWawfAdvancedShippingNotice exception: " + e.getMessage();
        }

        return result;
    }

    private Record100 getRecord100(String translationRecord) {
        return recordParser.parseRecord100(translationRecord);
    }

    private Record112 getRecord112(String translationRecord) {
        return recordParser.parseRecord112(translationRecord);
    }

    private String getRecordNumber(String translationRecord) {
        String recordNumber = "";
        try {
            recordNumber = translationRecord.substring(0, 3);

        } catch (StringIndexOutOfBoundsException ex) {
            // Fortify Note: We really don't want to do anything here but I added the logging so we don't have an
            //               empty catch.
            logger.debug("Record number length is invalid.");
        }
        return recordNumber;
    }
}
