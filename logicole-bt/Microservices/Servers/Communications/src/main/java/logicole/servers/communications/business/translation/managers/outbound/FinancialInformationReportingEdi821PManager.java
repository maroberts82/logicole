package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.FinancialInformationReporting821TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.datamodel.Record210;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class FinancialInformationReportingEdi821PManager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private JSONUtil jsonUtil;

    public LowLevelOutboundTranslationResponse translateEdi821PFinancialInfoReporting(String dataElementSeparator,
                                                                                      String componentElementSeparator,
                                                                                      String segmentTerminator,
                                                                                      FinancialInformationReporting821TranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_821P,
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
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_821P);

            fillB2aSegment(doc, errorUtility);
            fillDtmSegment(doc, errorUtility);
            fillTrnSegment(doc, errorUtility);
            fillN1Segments(doc, translationInfo, errorUtility);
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
        b2aSegment.setElementValue(1, "ZZ");

        b2aSegment.removeTrailingEmptyDataElements();
        doc.addSegment(b2aSegment);
        ediValidationManager.validateB2aSegment(b2aSegment, errorUtility);
    }

    private void fillDtmSegment(X12Document doc,
                                TranslationErrorUtility errorUtility) {
        X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
        dtmSegment.setElementValue(1, "097");
        dtmSegment.setElementValue(2, x12DateProcessor.getEightDigitX12DateValue());

        dtmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(dtmSegment);
        ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
    }

    private void fillTrnSegment(X12Document doc, TranslationErrorUtility errorUtility) {
        X12Segment trnSegment = x12DocumentManager.createSegment(EdiConstants.TRN_SEGMENT);
        trnSegment.setElementValue(1, "1");
        trnSegment.setElementValue(2, "ZZ");

        trnSegment.removeTrailingEmptyDataElements();
        doc.addSegment(trnSegment);
        ediValidationManager.validateTrnSegment(trnSegment, errorUtility);
    }

    private void fillN1Segments(X12Document doc,
                                FinancialInformationReporting821TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.supplementalAddress)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "FR");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, translationInfo.record110.supplementalAddress);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);

            X12Segment n1Segment1 = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment1.setElementValue(1, "TO");
            n1Segment1.setElementValue(2, "");
            n1Segment1.setElementValue(3, "10");
            n1Segment1.setElementValue(4, "F87580");

            n1Segment1.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment1);
            ediValidationManager.validateN1Segment(n1Segment1, errorUtility);
        }
    }

    private void fillEntSegment(X12Document doc,
                                FinancialInformationReporting821TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        int entCounter = 0;
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record200 record200 = translationInfo.lineItems.get(i).record200;
            List<Record210> record210List = translationInfo.lineItems.get(i).record210s;
            X12Segment entSegment = x12DocumentManager.createSegment(EdiConstants.ENT_SEGMENT);
            entSegment.setElementValue(1, Integer.toString(++entCounter));

            entSegment.removeTrailingEmptyDataElements();
            doc.addSegment(entSegment);

            fillActSegment(doc);
            fillFirSegment(doc, record200, translationInfo, errorUtility);
            fillFa1Segment(doc, record210List, errorUtility);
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
                                FinancialInformationReporting821TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.amountCalculated)) {
            X12Segment firSegment = x12DocumentManager.createSegment(EdiConstants.FIR_SEGMENT);
            firSegment.setElementValue(1, "ZZ");
            firSegment.setElementValue(2, "1");
            firSegment.setElementValue(3, record200.amountCalculated);

            firSegment.removeTrailingEmptyDataElements();
            doc.addSegment(firSegment);
            ediValidationManager.validateFirSegment(firSegment, errorUtility);

            fillDtmSegment(doc, record200, errorUtility);
            fillRefSegments(doc, record200, errorUtility);
            fillNm1Segment(doc, errorUtility);
            fillN3Segment(doc, record200);
            fillN4Segment(doc, translationInfo, errorUtility);
        }
    }

    private void fillDtmSegment(X12Document doc,
                                Record200 record200,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.effectiveDate)
            && !StringUtil.isBlankOrNull(record200.dateTimePeriodCode)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "007");
            dtmSegment.setElementValue(2, record200.effectiveDate);
            dtmSegment.setElementValue(3, "");
            dtmSegment.setElementValue(4, "");
            dtmSegment.setElementValue(5, "UN");
            dtmSegment.setElementValue(6, record200.dateTimePeriodCode);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }

    private void fillRefSegments(X12Document doc,
                                 Record200 record200,
                                 TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.documentNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "VV");
            refSegment.setElementValue(2, record200.documentNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.supplyBudgetCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "FG");
            refSegment.setElementValue(2, record200.supplyBudgetCode);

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

        if (!StringUtil.isBlankOrNull(record200.generalLedger)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "GZ");
            refSegment.setElementValue(2, record200.generalLedger);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }

    private void fillNm1Segment(X12Document doc, TranslationErrorUtility errorUtility) {
        X12Segment nm1Segment = x12DocumentManager.createSegment(EdiConstants.NM1_SEGMENT);
        nm1Segment.setElementValue(1, "1Q");
        nm1Segment.setElementValue(2, "G");
        nm1Segment.setElementValue(3, "DMLSS");

        nm1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(nm1Segment);
        ediValidationManager.validateNm1Segment(nm1Segment, errorUtility);
    }

    private void fillN3Segment(X12Document doc, Record200 record200) {
        X12Segment n3Segment = x12DocumentManager.createSegment(EdiConstants.N3_SEGMENT);
        n3Segment.setElementValue(1, record200.serviceDesignator);

        n3Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n3Segment);
    }

    private void fillN4Segment(X12Document doc,
                               FinancialInformationReporting821TranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        X12Segment n4Segment = x12DocumentManager.createSegment(EdiConstants.N4_SEGMENT);
        n4Segment.setElementValue(1, "");
        n4Segment.setElementValue(2, "");
        n4Segment.setElementValue(3, "");
        n4Segment.setElementValue(4, "");
        n4Segment.setElementValue(5, "AR");
        n4Segment.setElementValue(6, translationInfo.record110.supplementalAddress);

        n4Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n4Segment);
        ediValidationManager.validateN4Segment(n4Segment, errorUtility);
    }

    private void fillFa1Segment(X12Document doc, List<Record210> record210List, TranslationErrorUtility errorUtility) {
        for (int i = 0; i < record210List.size(); i++) {
            Record210 record210 = record210List.get(i);

            if (!StringUtil.isBlankOrNull(record210.accountingType)) {
                X12Segment fa1Segment = x12DocumentManager.createSegment(EdiConstants.FA1_SEGMENT);
                fa1Segment.setElementValue(1, record210.agencyQualifierCode);
                fa1Segment.setElementValue(2, record210.accountingType);

                fa1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(fa1Segment);
                ediValidationManager.validateFa1Segment(fa1Segment, errorUtility);
            }

            fillFa2Segment(doc, record210, errorUtility);
        }
    }

    private void fillFa2Segment(X12Document doc, Record210 record210, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record210.issuingDepartment)) {
            fillFa2Segment(doc, "A1", record210.issuingDepartment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record210.transferDepartment)) {
            fillFa2Segment(doc, "A2", record210.transferDepartment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record210.fiscalYear)) {
            fillFa2Segment(doc, "A3", record210.fiscalYear, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record210.basicSymbol)) {
            fillFa2Segment(doc, "A4", record210.basicSymbol, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record210.limit)) {
            fillFa2Segment(doc, "A5", record210.limit, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record210.fundCode)) {
            fillFa2Segment(doc, "A6", record210.fundCode, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record210.transactionType)) {
            fillFa2Segment(doc, "N1", record210.transactionType, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record210.eliminationCode)) {
            fillFa2Segment(doc, "E2", record210.eliminationCode, errorUtility);
        }
    }

    private void fillFa2Segment(X12Document doc, String fa201, String fa202, TranslationErrorUtility errorUtility) {
        X12Segment fa2Segment = x12DocumentManager.createSegment(EdiConstants.FA2_SEGMENT);
        fa2Segment.setElementValue(1, fa201);
        fa2Segment.setElementValue(2, fa202);

        fa2Segment.removeTrailingEmptyDataElements();
        doc.addSegment(fa2Segment);
        ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
    }
}
