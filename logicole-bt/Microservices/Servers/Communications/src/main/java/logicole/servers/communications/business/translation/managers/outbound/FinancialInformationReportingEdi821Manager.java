package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.FinancialInformationReporting821TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class FinancialInformationReportingEdi821Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private JSONUtil jsonUtil;

    public LowLevelOutboundTranslationResponse translateEdi821FinancialInfoReporting(String dataElementSeparator,
                                                                                     String componentElementSeparator,
                                                                                     String segmentTerminator,
                                                                                     FinancialInformationReporting821TranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_821,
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
            ediEnvelopeManager.fillGsSegment(doc, "FR", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_821);

            fillB2aSegment(doc, errorUtility);
            fillDtmSegment(doc, translationInfo, errorUtility);
            fillTrnSegment(doc, errorUtility);
            fillN1Segment(doc, translationInfo, errorUtility);
            fillRefSegments(doc, translationInfo, errorUtility);
            fillEntSegment(doc, translationInfo, errorUtility);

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

    private void fillB2aSegment(X12Document doc, TranslationErrorUtility errorUtility) {
        X12Segment b2aSegment = x12DocumentManager.createSegment(EdiConstants.B2A_SEGMENT);
        b2aSegment.setElementValue(1, "00");
        b2aSegment.setElementValue(2, "DO");

        b2aSegment.removeTrailingEmptyDataElements();
        doc.addSegment(b2aSegment);
        ediValidationManager.validateB2aSegment(b2aSegment, errorUtility);
    }

    private void fillDtmSegment(X12Document doc,
                                FinancialInformationReporting821TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.transactionDate)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "097");
            dtmSegment.setElementValue(2, translationInfo.record110.transactionDate);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record110.currentFiscalYear)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "YXX");
            dtmSegment.setElementValue(2, translationInfo.record110.currentFiscalYear);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }

    private void fillTrnSegment(X12Document doc, TranslationErrorUtility errorUtility) {
        X12Segment trnSegment = x12DocumentManager.createSegment(EdiConstants.TRN_SEGMENT);
        trnSegment.setElementValue(1, "1");
        trnSegment.setElementValue(2, "Z");

        trnSegment.removeTrailingEmptyDataElements();
        doc.addSegment(trnSegment);
        ediValidationManager.validateTrnSegment(trnSegment, errorUtility);
    }

    private void fillN1Segment(X12Document doc,
                               FinancialInformationReporting821TranslationInfo translationInfo,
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
    }

    private void fillRefSegments(X12Document doc,
                                 FinancialInformationReporting821TranslationInfo translationInfo,
                                 TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.blockNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "SJ");
            refSegment.setElementValue(2, translationInfo.record110.blockNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record110.batchTotal)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "W8");
            refSegment.setElementValue(2, translationInfo.record110.batchTotal);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        String count = Integer.toString(translationInfo.lineItems.size());
        X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);

        if (!StringUtil.isBlankOrNull(translationInfo.record110.recordCount)) {
            count = translationInfo.record110.recordCount;
        }

        refSegment.setElementValue(1, "WF");
        refSegment.setElementValue(2, StringUtil.safeLeftPad(count, 6, "0"));
        refSegment.removeTrailingEmptyDataElements();
        doc.addSegment(refSegment);
        ediValidationManager.validateRefSegment(refSegment, errorUtility);
    }

    private void fillEntSegment(X12Document doc,
                                FinancialInformationReporting821TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record200 record200 = translationInfo.lineItems.get(i).record200;
            X12Segment entSegment = x12DocumentManager.createSegment(EdiConstants.ENT_SEGMENT);
            entSegment.setElementValue(1, "00");

            entSegment.removeTrailingEmptyDataElements();
            doc.addSegment(entSegment);

            fillActSegment(doc);
            fillFirSegment(doc, record200, errorUtility);
        }
    }

    private void fillActSegment(X12Document doc) {
        X12Segment actSegment = x12DocumentManager.createSegment(EdiConstants.ACT_SEGMENT);
        actSegment.setElementValue(1, "1");

        actSegment.removeTrailingEmptyDataElements();
        doc.addSegment(actSegment);
    }

    private void fillFirSegment(X12Document doc,
                                Record200 record200,
//                                FinancialInformationReporting821TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        String fir01 = "";
        String fir02 = "";
        String fir03 = "";
        String fir09 = "";

        if (!StringUtil.isBlankOrNull(record200.totalPrice)) {
            fir01 = "21";
            fir02 = "350";
            fir03 = record200.totalPrice;
        }

        if (StringUtil.safeEquals(record200.customerReversalIndicator, "N")) {
            fir09 = "D";
        }

        if (StringUtil.safeEquals(record200.customerReversalIndicator, "R")) {
            fir09 = "C";
        }

        X12Segment firSegment = x12DocumentManager.createSegment(EdiConstants.FIR_SEGMENT);
        firSegment.setElementValue(1, fir01);
        firSegment.setElementValue(2, fir02);
        firSegment.setElementValue(3, fir03);
        firSegment.setElementValue(4, "");
        firSegment.setElementValue(5, "");
        firSegment.setElementValue(6, "");
        firSegment.setElementValue(7, "");
        firSegment.setElementValue(8, "");
        firSegment.setElementValue(9, fir09);

        firSegment.removeTrailingEmptyDataElements();
        doc.addSegment(firSegment);
        ediValidationManager.validateFirSegment(firSegment, errorUtility);

        fillDtmSegment(doc, record200, errorUtility);
        fillRefSegments(doc, record200, errorUtility);
        fillCtpSegment(doc, record200, errorUtility);
    }

    private void fillDtmSegment(X12Document doc,
                                Record200 record200,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.transactionDate)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "097");
            dtmSegment.setElementValue(2, record200.transactionDate);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.fiscalYearObligation)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "378");
            dtmSegment.setElementValue(2, record200.fiscalYearObligation);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }

    private void fillRefSegments(X12Document doc,
                                 Record200 record200,
                                 TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.vendorItemNumber)
            || !StringUtil.isBlankOrNull(record200.longItemDescription)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            String ref02 = record200.vendorItemNumber.length() >= 15 ? record200.vendorItemNumber.substring(0, 15) : record200.vendorItemNumber;
            refSegment.setElementValue(1, "IX");
            refSegment.setElementValue(2, ref02);
            refSegment.setElementValue(3, record200.longItemDescription);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.documentType)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "ZA");
            refSegment.setElementValue(2, record200.documentType);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.documentNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "RQ");
            refSegment.setElementValue(2, record200.documentNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.organizationId)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "PQ");
            refSegment.setElementValue(2, record200.organizationId);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.materialCatalogCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            String ref02 = record200.materialCatalogCode.length() >= 2 ? record200.materialCatalogCode.substring(0, 2) : record200.materialCatalogCode;
            refSegment.setElementValue(1, "9X");
            refSegment.setElementValue(2, ref02);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.piinAcrn)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "AX");
            refSegment.setElementValue(2, record200.piinAcrn);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.contractNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            String ref02 = record200.contractNumber.length() >= 13 ? record200.contractNumber.substring(0, 13) : record200.contractNumber;
            refSegment.setElementValue(1, "CT");
            refSegment.setElementValue(2, ref02);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.longCallNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "DO");
            refSegment.setElementValue(2, record200.longCallNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        fillRefSegments1(doc, record200, errorUtility);
    }

    private void fillRefSegments1(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.sourceOfSupplyTypeCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "VE");
            refSegment.setElementValue(2, record200.sourceOfSupplyTypeCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.transactionCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "DD");
            refSegment.setElementValue(2, record200.transactionCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.elementOfResourceCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "91");
            refSegment.setElementValue(2, record200.elementOfResourceCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.expenseCenter)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "88");
            refSegment.setElementValue(2, record200.expenseCenter);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.accountingRequirementsCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "AT");
            refSegment.setElementValue(2, record200.accountingRequirementsCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.debitCreditIndicator)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "AM");
            refSegment.setElementValue(2, record200.debitCreditIndicator);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.financialCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "1Z");
            refSegment.setElementValue(2, record200.financialCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.wrmCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "M1");
            refSegment.setElementValue(2, record200.wrmCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.sourceOfSupplyCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "VR");
            refSegment.setElementValue(2, record200.sourceOfSupplyCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.refundCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "8V");
            refSegment.setElementValue(2, record200.refundCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.suffixCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "W8");
            refSegment.setElementValue(2, record200.suffixCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.stratTypeCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "EH");
            refSegment.setElementValue(2, record200.stratTypeCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.projectCenter)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "JB");
            refSegment.setElementValue(2, record200.projectCenter);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.adviceCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "ACC");
            refSegment.setElementValue(2, record200.adviceCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.commodityClassName)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "ACD");
            refSegment.setElementValue(2, record200.commodityClassName);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        fillRefSegments2(doc, record200, errorUtility);
    }

    private void fillRefSegments2(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.premiumTransportationCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "ET");
            refSegment.setElementValue(2, record200.premiumTransportationCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.purchaseOrderNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "PO");
            refSegment.setElementValue(2, record200.purchaseOrderNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.fastdataSosRic)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "0L");
            refSegment.setElementValue(2, record200.fastdataSosRic);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.amFundField)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "8X");
            refSegment.setElementValue(2, record200.amFundField);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }

    private void fillCtpSegment(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        String ctp03 = "";
        String ctp04 = "";
        String ctp05 = "";

        if (!StringUtil.isBlankOrNull(record200.oldUnitPrice)) {
            ctp03 = record200.oldUnitPrice;
        }

        if (!StringUtil.isBlankOrNull(record200.dueInQuantity)
            && !StringUtil.isBlankOrNull(record200.unitOfPurchaseCode)) {
            ctp04 = record200.dueInQuantity;
            ctp05 = record200.unitOfPurchaseCode;
        }

        X12Segment ctpSegment = x12DocumentManager.createSegment(EdiConstants.CTP_SEGMENT);
        ctpSegment.setElementValue(1, "");
        ctpSegment.setElementValue(2, "");
        ctpSegment.setElementValue(3, ctp03);
        ctpSegment.setElementValue(4, ctp04);
        ctpSegment.setElementValue(5, ctp05);

        ctpSegment.removeTrailingEmptyDataElements();
        doc.addSegment(ctpSegment);
        ediValidationManager.validateCtpSegment(ctpSegment, errorUtility);
    }
}
