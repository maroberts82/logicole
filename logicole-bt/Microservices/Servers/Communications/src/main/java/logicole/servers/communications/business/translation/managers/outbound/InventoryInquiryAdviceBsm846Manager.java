package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.InventoryInquiryAdviceBsm846TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class InventoryInquiryAdviceBsm846Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private JSONUtil jsonUtil;

    public LowLevelOutboundTranslationResponse translateBsm846(String dataElementSeparator,
                                                               String componentElementSeparator,
                                                               String segmentTerminator,
                                                               InventoryInquiryAdviceBsm846TranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_846,
            segmentTerminator, dataElementSeparator, componentElementSeparator);

        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        String rec100;

        try {
            rec100 = jsonUtil.serialize(translationInfo.record100);
        } catch (IOException e) {
            rec100 = null;
        }

        if (StringUtil.isEmptyOrNull(translationInfo.record100.tradingPartnerCode)) {
            errorUtility.addTranslationError("The trading partner code is missing",
                "Record 100",
                "Trading Partner Code",
                rec100);
        } else {
            ediEnvelopeManager.fillIsaSegment(doc, translationInfo);
            ediEnvelopeManager.fillGsSegment(doc, "IB", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_846);

            fillBiaSegment(doc, translationInfo, errorUtility);
            fillN1Segment(doc, translationInfo, errorUtility);
            fillLmSegment(doc, translationInfo, errorUtility);
            fillLinSegment(doc, translationInfo, errorUtility);

            ediEnvelopeManager.fillSESegment(doc);
            ediEnvelopeManager.fillGESegment(doc, translationInfo);
            ediEnvelopeManager.fillIEASegment(doc, translationInfo);
        }

        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());

        LowLevelOutboundTranslationResponse response = new LowLevelOutboundTranslationResponse();
        response.x12Document = doc;
        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    private void fillBiaSegment(X12Document doc,
                                InventoryInquiryAdviceBsm846TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        String bia01 = translationInfo.record125.transactionPurposeCode;
        String bia02 = "";
        String bia03 = "";
        String bia04 = x12DateProcessor.getEightDigitX12DateValue();
        String bia05 = x12DateProcessor.getFourDigitX12TimeFormat();
        String bia06 = "";
        String tpCode = StringUtil.safeToUppercase(translationInfo.record100.tradingPartnerCode);

        if (tpCode.contains("846A") && !StringUtil.isBlankOrNull(bia01)) {
            bia02 = "LC";
        } else if (tpCode.contains("846C")) {
            if (StringUtil.safeEquals(StringUtil.safeToUppercase(translationInfo.record125.documentIdentifierCode), "DZN")) {
                bia02 = "X4";
            } else if (StringUtil.safeEquals(StringUtil.safeToUppercase(translationInfo.record125.documentIdentifierCode), "DZP")) {
                bia02 = "ZZ";
            }
        }

        if (!StringUtil.isBlankOrNull(bia01)) {
            bia03 = "Z";
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record125.locationReconciliationType)
            && StringUtil.safeEquals(translationInfo.record125.locationReconciliationType, "1")) {
            bia06 = "Z";
        } else if (!StringUtil.isBlankOrNull(translationInfo.record125.locationReconciliationType)
            && StringUtil.safeEquals(translationInfo.record125.locationReconciliationType, "2")) {
            bia06 = "24";
        }

        X12Segment biaSegment = x12DocumentManager.createSegment(EdiConstants.BIA_SEGMENT);
        biaSegment.setElementValue(1, bia01);
        biaSegment.setElementValue(2, bia02);
        biaSegment.setElementValue(3, bia03);
        biaSegment.setElementValue(4, bia04);
        biaSegment.setElementValue(5, bia05);
        biaSegment.setElementValue(6, bia06);

        biaSegment.removeTrailingEmptyDataElements();
        doc.addSegment(biaSegment);
        ediValidationManager.validateBiaSegment(biaSegment, errorUtility);
    }

    private void fillN1Segment(X12Document doc,
                               InventoryInquiryAdviceBsm846TranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        String n101 = "";
        String n102 = "";
        String n103 = "";
        String n104 = "";
        String n105 = "";
        String n106 = "";

        if (!StringUtil.isBlankOrNull(translationInfo.record125.transactionPurposeCode)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n101 = "KA";
            n103 = "M4";
            n104 = "SMS";
            n106 = "TO";
            n1Segment.setElementValue(1, n101);
            n1Segment.setElementValue(2, n102);
            n1Segment.setElementValue(3, n103);
            n1Segment.setElementValue(4, n104);
            n1Segment.setElementValue(5, n105);
            n1Segment.setElementValue(6, n106);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record125.routingIdentifierCode)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n101 = "SB";
            n103 = "M4";
            n104 = translationInfo.record125.routingIdentifierCode;
            n106 = "FR";
            n1Segment.setElementValue(1, n101);
            n1Segment.setElementValue(2, n102);
            n1Segment.setElementValue(3, n103);
            n1Segment.setElementValue(4, n104);
            n1Segment.setElementValue(5, n105);
            n1Segment.setElementValue(6, n106);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillLmSegment(X12Document doc,
                               InventoryInquiryAdviceBsm846TranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record125.documentIdentifierCode)) {
            X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
            lmSegment.setElementValue(1, "DF");

            lmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lmSegment);

            fillLqSegment(doc,"0", translationInfo.record125.documentIdentifierCode, errorUtility);
        }
    }

    private void fillLqSegment(X12Document doc, String lq01, String lq02, TranslationErrorUtility errorUtility) {
        X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
        lqSegment.setElementValue(1, lq01);
        lqSegment.setElementValue(2, lq02);

        lqSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lqSegment);
        ediValidationManager.validateLqSegment(lqSegment, errorUtility);
    }

    private void fillLinSegment(X12Document doc,
                                InventoryInquiryAdviceBsm846TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        int linCount = 0;
        String tpCode = StringUtil.safeToUppercase(translationInfo.record100.tradingPartnerCode);

        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record225 lineItem = translationInfo.lineItems.get(i);
            String lin01 = "";
            String lin02 = "";
            String lin03 = "";

            if (tpCode.contains("846C")) {
                lin02 = "ZZ";
                lin03 = "ZZ";
            } else if (tpCode.contains("846A")) {
                if (!StringUtil.isBlankOrNull(lineItem.itemIdentifierCode)
                    && StringUtil.isBlankOrNull(lineItem.nationalStockNumber)) {
                    lin02 = "A3";
                    lin03 = lineItem.itemIdentifierCode;
                } else if (StringUtil.isBlankOrNull(lineItem.itemIdentifierCode)
                    && !StringUtil.isBlankOrNull(lineItem.nationalStockNumber)) {
                    lin02 = "FS";
                    lin03 = lineItem.nationalStockNumber;
                }
            }

            if (!StringUtil.isBlankOrNull(lin02)) {
                lin01 = Integer.toString(++linCount);
                X12Segment linSegment = x12DocumentManager.createSegment(EdiConstants.LIN_SEGMENT);
                linSegment.setElementValue(1, lin01);
                linSegment.setElementValue(2, lin02);
                linSegment.setElementValue(3, lin03);

                linSegment.removeTrailingEmptyDataElements();
                doc.addSegment(linSegment);
                ediValidationManager.validateLinSegment(linSegment, errorUtility);

                fillDtmSegment(doc, lineItem, errorUtility);

                if (!StringUtil.safeEquals(lin02, "ZZ")) {
                    fillRefSegment(doc, lin01, errorUtility);
                }

                fillLinLmSegment(doc, translationInfo, lineItem, tpCode, errorUtility);
                fillQtySegment(doc, lineItem, tpCode, errorUtility);

            }
        }
    }

    private void fillDtmSegment(X12Document doc,
                                Record225 lineItem,
                                TranslationErrorUtility errorUtility) {
        X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
        String lin01 = "";

        if (!StringUtil.isBlankOrNull(lineItem.dateCreated)) {
            lin01 = "600";
        }

        dtmSegment.setElementValue(1, lin01);
        dtmSegment.setElementValue(2, lineItem.dateCreated);

        dtmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(dtmSegment);
        ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
    }

    private void fillRefSegment(X12Document doc, String lincount, TranslationErrorUtility errorUtility) {
        X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
        refSegment.setElementValue(1, "TN");
        refSegment.setElementValue(2, lincount);

        refSegment.removeTrailingEmptyDataElements();
        doc.addSegment(refSegment);
        ediValidationManager.validateRefSegment(refSegment, errorUtility);
    }

    private void fillLinLmSegment(X12Document doc,
                                  InventoryInquiryAdviceBsm846TranslationInfo translationInfo,
                                  Record225 lineItem,
                                  String tpCode,
                                  TranslationErrorUtility errorUtility) {
        X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
        String lm01 = "";

        if ((tpCode.contains("846C") && !StringUtil.isBlankOrNull(lineItem.mediaStatusCode))
            || (tpCode.contains("846A")
            && (!StringUtil.isBlankOrNull(lineItem.shelfLifeCode) || !StringUtil.isBlankOrNull(lineItem.controlledItemCode)))) {
            lm01 = "DF";
        }

        lmSegment.setElementValue(1, lm01);

        lmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lmSegment);

        fillLinLmLqSegment(doc, translationInfo, lineItem, tpCode, errorUtility);
    }

    private void fillLinLmLqSegment(X12Document doc,
                                    InventoryInquiryAdviceBsm846TranslationInfo translationInfo,
                                    Record225 lineItem,
                                    String tpCode,
                                    TranslationErrorUtility errorUtility) {
        String lq01 = "";
        String lq02 = "";

        if (tpCode.contains("846C") && !StringUtil.isBlankOrNull(lineItem.mediaStatusCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lq01 = "FB";
            lq02 = lineItem.mediaStatusCode;
            lqSegment.setElementValue(1, lq01);
            lqSegment.setElementValue(2, lq02);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (tpCode.contains("846A")) {
            if (!StringUtil.isBlankOrNull(lineItem.controlledItemCode)) {
                X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
                lq01 = "EQ";
                lq02 = lineItem.controlledItemCode;
                lqSegment.setElementValue(1, lq01);
                lqSegment.setElementValue(2, lq02);

                lqSegment.removeTrailingEmptyDataElements();
                doc.addSegment(lqSegment);
                ediValidationManager.validateLqSegment(lqSegment, errorUtility);
            }

            if (!StringUtil.isBlankOrNull(lineItem.shelfLifeCode)) {
                X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
                lq01 = "FE";
                lq02 = lineItem.shelfLifeCode;
                lqSegment.setElementValue(1, lq01);
                lqSegment.setElementValue(2, lq02);

                lqSegment.removeTrailingEmptyDataElements();
                doc.addSegment(lqSegment);
                ediValidationManager.validateLqSegment(lqSegment, errorUtility);
            }
        }

        lq01 = "";
        switch (translationInfo.record125.documentIdentifierCode) {
            case "DZK":
            case "DZJ":
            case "DZN":
            case "DZH":
                lq01 = "FC";
                break;
            case "DZP":
                lq01 = "FH";
                break;
            default:
                break;
        }

        if (!StringUtil.isBlankOrNull(lq01)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lq02 = translationInfo.record125.locationReconciliationType;
            lqSegment.setElementValue(1, lq01);
            lqSegment.setElementValue(2, lq02);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillQtySegment(X12Document doc,
                                Record225 lineItem,
                                String tpCode,
                                TranslationErrorUtility errorUtility) {
        X12Segment qtySegment = x12DocumentManager.createSegment(EdiConstants.QTY_SEGMENT);
        String qty01 = "";
        String qty02 = "";
        String qty03 = "";

        if (tpCode.contains("846C") && !StringUtil.isBlankOrNull(lineItem.numberOfDICode)) {
            qty01 = "46";
            qty02 = lineItem.numberOfDICode;
        } else if (tpCode.contains("846A") && !StringUtil.isBlankOrNull(lineItem.quantity)) {
            qty01 = "17";
            qty02 = lineItem.quantity;

            if (!StringUtil.isBlankOrNull(lineItem.unitOfSaleCode)) {
                qty03 = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(lineItem.unitOfSaleCode);
            }
        }

        qtySegment.setElementValue(1, qty01);
        qtySegment.setElementValue(2, qty02);
        qtySegment.setElementValue(3, qty03);

        qtySegment.removeTrailingEmptyDataElements();
        doc.addSegment(qtySegment);

        if (tpCode.contains("846A")) {
            fillQtyLmSegment(doc, lineItem, errorUtility);
        }
    }

    private void fillQtyLmSegment(X12Document doc, Record225 lineItem, TranslationErrorUtility errorUtility) {
        X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
        lmSegment.setElementValue(1, "DF");

        lmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lmSegment);

        fillQtyLmLqSegment(doc, lineItem, errorUtility);
    }

    private void fillQtyLmLqSegment(X12Document doc, Record225 lineItem, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(lineItem.conditionCodeFrom)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "83");
            lqSegment.setElementValue(2, lineItem.conditionCodeFrom);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
        lqSegment.setElementValue(1, "A1");
        lqSegment.setElementValue(2, "1");

        lqSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lqSegment);
        ediValidationManager.validateLqSegment(lqSegment, errorUtility);
    }
}
