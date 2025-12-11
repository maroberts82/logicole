package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.CreditDebitAdjustmentEdi812TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.datamodel.Record210;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class CreditDebitAdjustmentEdi812Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private JSONUtil jsonUtil;

    public LowLevelOutboundTranslationResponse translateEdi812(
        String dataElementSeparator,
        String componentElementSeparator,
        String segmentTerminator,
        CreditDebitAdjustmentEdi812TranslationInfo translationInfo) {

        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_812,
            segmentTerminator, dataElementSeparator, componentElementSeparator);

        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        String rec100;

        try {
            rec100 = jsonUtil.serialize(translationInfo.record100);
        } catch (IOException e) {
            rec100 = null;
        }

        if (StringUtil.isBlankOrNull(translationInfo.record100.tradingPartnerCode)) {
            errorUtility.addTranslationError("The trading partner code is missing",
                "Record 100",
                "Trading Partner Code",
                rec100);
        } else {
            ediEnvelopeManager.fillIsaSegment(doc, translationInfo);
            ediEnvelopeManager.fillGsSegment(doc, "CD", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_812);

            fillBcdSegment(doc, errorUtility);
            fillDtmSegment(doc, translationInfo, errorUtility);
            fillN1Segment(doc, translationInfo, errorUtility);
            fillN9Segment(doc, translationInfo, errorUtility);
            fillPerSegment(doc, translationInfo, errorUtility);
            fillCddSegment(doc, translationInfo, errorUtility);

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

    private void fillBcdSegment(X12Document doc,
                                TranslationErrorUtility errorUtility) {
        X12Segment bcdSegment = x12DocumentManager.createSegment(EdiConstants.BCD_SEGMENT);
        bcdSegment.setElementValue(1, x12DateProcessor.getEightDigitX12DateValue());
        bcdSegment.setElementValue(2, "Z");
        bcdSegment.setElementValue(3, "T");
        bcdSegment.setElementValue(4, "00");
        bcdSegment.setElementValue(5, "C");
        bcdSegment.setElementValue(6, "");
        bcdSegment.setElementValue(7, "");
        bcdSegment.setElementValue(8, "");
        bcdSegment.setElementValue(9, "");
        bcdSegment.setElementValue(10, "00");

        bcdSegment.removeTrailingEmptyDataElements();
        doc.addSegment(bcdSegment);
        ediValidationManager.validateBcdSegment(bcdSegment, errorUtility);
    }

    private void fillDtmSegment(X12Document doc,
                                CreditDebitAdjustmentEdi812TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.transactionDate)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "097");
            dtmSegment.setElementValue(2, translationInfo.record110.transactionDate);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }

    private void fillN1Segment(X12Document doc,
                               CreditDebitAdjustmentEdi812TranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.supplementalAddress)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "Z4");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, translationInfo.record110.supplementalAddress);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record110.organizationId)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "1Q");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, translationInfo.record110.organizationId);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillN9Segment(X12Document doc,
                               CreditDebitAdjustmentEdi812TranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.blockNumber)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "SJ");
            n9Segment.setElementValue(2, translationInfo.record110.blockNumber);

            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record110.recordCount)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "WF");
            n9Segment.setElementValue(2, translationInfo.record110.recordCount);

            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }
    }

    private void fillPerSegment(X12Document doc,
                                CreditDebitAdjustmentEdi812TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {

        if (!StringUtil.isBlankOrNull(translationInfo.record110.phoneNumber)) {
            X12Segment perSegment = x12DocumentManager.createSegment(EdiConstants.PER_SEGMENT);
            perSegment.setElementValue(1, "IC");
            perSegment.setElementValue(2, "");
            perSegment.setElementValue(3, "TE");
            perSegment.setElementValue(4, translationInfo.record110.phoneNumber);

            perSegment.removeTrailingEmptyDataElements();
            doc.addSegment(perSegment);
            ediValidationManager.validatePerSegment(perSegment, errorUtility);
        }
    }

    private void fillCddSegment(X12Document doc,
                                CreditDebitAdjustmentEdi812TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record200 record200 = translationInfo.lineItems.get(i).record200;
            Record210 record210 = translationInfo.lineItems.get(i).record210;
            X12Segment cddSegment = x12DocumentManager.createSegment(EdiConstants.CDD_SEGMENT);
            String cdd05 = (!StringUtil.isBlankOrNull(record210.reversalIndicator) && StringUtil.safeEquals(record210.reversalIndicator, "R")) ? "Y" : "N";
            cddSegment.setElementValue(1, "D1");
            cddSegment.setElementValue(2, record200.debitCreditIndicator);
            cddSegment.setElementValue(3, "");
            cddSegment.setElementValue(4, record200.totalPrice);
            cddSegment.setElementValue(5, cdd05);
            cddSegment.setElementValue(6, "");
            cddSegment.setElementValue(7, record210.quantity);
            cddSegment.setElementValue(8, record210.unitOfSale);
            cddSegment.setElementValue(9, "");
            cddSegment.setElementValue(10, "CHG");
            cddSegment.setElementValue(11, record210.oldUnitPrice);

            cddSegment.removeTrailingEmptyDataElements();
            doc.addSegment(cddSegment);
            ediValidationManager.validateCddSegment(cddSegment, errorUtility);

            fillN9Segments(doc, record210, errorUtility);
            fillDtmSegments(doc, record200, record210, errorUtility);
        }
    }

    private void fillN9Segments(X12Document doc, Record210 record210, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record210.accountingTransactionCode)) {
            String n901 = "DD";
            String n902 = record210.accountingTransactionCode;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.expenseCenter)) {
            String n901 = "88";
            String n902 = record210.expenseCenter;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.documentNumber)) {
            String n901 = "RQ";
            String n902 = record210.documentNumber;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.projectCode)) {
            String n901 = "P4";
            String n902 = record210.projectCode;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.materialCatelogCode)) {
            String n901 = "9X";
            String n902 = record210.materialCatelogCode.substring(0, 2);
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.elementOfResource)) {
            String n901 = "91";
            String n902 = record210.elementOfResource;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.accountingRequirementsCode)) {
            String n901 = "AT";
            String n902 = record210.accountingRequirementsCode;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.blockNumber)) {
            String n901 = "SJ";
            String n902 = record210.blockNumber;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.financialCode)) {
            String n901 = "1Z";
            String n902 = record210.financialCode;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.sourceOfSupplyTypeCode)) {
            String n901 = "VE";
            String n902 = record210.sourceOfSupplyTypeCode;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.fundCode)) {
            String n901 = "FU";
            String n902 = record210.fundCode;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.projectCenter)) {
            String n901 = "JB";
            String n902 = record210.projectCenter;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.itemId)) {
            String n901 = "IX";
            String n902 = record210.itemId;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.stratTypeCode)) {
            String n901 = "EH";
            String n902 = record210.stratTypeCode;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.wrmCode)) {
            String n901 = "M1";
            String n902 = record210.wrmCode;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        fillN9Segments1(doc, record210, errorUtility);
    }

    private void fillN9Segments1(X12Document doc, Record210 record210, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record210.commodityClass)) {
            String n901 = "ACD";
            String n902 = record210.commodityClass;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.stratStateCode)) {
            String n901 = "CS";
            String n902 = record210.stratStateCode;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.equipmentId)) {
            String n901 = "6Y";
            String n902 = record210.equipmentId;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.refundCode)) {
            String n901 = "8V";
            String n902 = record210.refundCode;
            addN9Segment(doc, errorUtility, n901, n902);
        }

        if (!StringUtil.isBlankOrNull(record210.premiumTransportCode)) {
            String n901 = "ET";
            String n902 = record210.premiumTransportCode;
            addN9Segment(doc, errorUtility, n901, n902);
        }
    }

    private void addN9Segment(X12Document doc, TranslationErrorUtility errorUtility, String n901, String n902) {
        X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
        n9Segment.setElementValue(1, n901);
        n9Segment.setElementValue(2, n902);

        n9Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n9Segment);
        ediValidationManager.validateN9Segment(n9Segment, errorUtility);
    }

    private void fillDtmSegments(X12Document doc,
                                 Record200 record200,
                                 Record210 record210,
                                 TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.fiscalYearObligation)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "378");
            dtmSegment.setElementValue(2, record200.fiscalYearObligation);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record210.transactionDate)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "097");
            dtmSegment.setElementValue(2, record210.transactionDate);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }
}
