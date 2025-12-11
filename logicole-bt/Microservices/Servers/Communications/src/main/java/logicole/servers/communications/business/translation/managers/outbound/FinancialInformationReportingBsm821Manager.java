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
public class FinancialInformationReportingBsm821Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private JSONUtil jsonUtil;

    public LowLevelOutboundTranslationResponse translateBsm821FinancialInfoReporting(String dataElementSeparator,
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

        b2aSegment.removeTrailingEmptyDataElements();
        doc.addSegment(b2aSegment);
        ediValidationManager.validateB2aSegment(b2aSegment, errorUtility);
    }

    private void fillDtmSegment(X12Document doc,
                                FinancialInformationReporting821TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
        dtmSegment.setElementValue(1, "097");
        dtmSegment.setElementValue(2, translationInfo.record110.transactionDate);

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

    private void fillN1Segment(X12Document doc,
                               FinancialInformationReporting821TranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
        n1Segment.setElementValue(1, "BY");
        n1Segment.setElementValue(2, "");
        n1Segment.setElementValue(3, "1");
        n1Segment.setElementValue(4, translationInfo.record112.dmlssAppId);

        n1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n1Segment);
        ediValidationManager.validateN1Segment(n1Segment, errorUtility);
    }

    private void fillEntSegment(X12Document doc,
                                FinancialInformationReporting821TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        int entCounter = 0;
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record200 record200 = translationInfo.lineItems.get(i).record200;
            X12Segment entSegment = x12DocumentManager.createSegment(EdiConstants.ENT_SEGMENT);
            entSegment.setElementValue(1, Integer.toString(++entCounter));

            entSegment.removeTrailingEmptyDataElements();
            doc.addSegment(entSegment);

            fillActSegment(doc);
            fillTsuSegment(doc, record200, errorUtility);
            fillRefSegments(doc, record200, errorUtility);
        }
    }

    private void fillActSegment(X12Document doc) {
        X12Segment actSegment = x12DocumentManager.createSegment(EdiConstants.ACT_SEGMENT);
        actSegment.setElementValue(1, "1");

        actSegment.removeTrailingEmptyDataElements();
        doc.addSegment(actSegment);
    }

    private void fillTsuSegment(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        X12Segment tsuSegment = x12DocumentManager.createSegment(EdiConstants.TSU_SEGMENT);
        tsuSegment.setElementValue(1, "52");
        tsuSegment.setElementValue(2, "AA");
        tsuSegment.setElementValue(3, record200.totalPrice);

        tsuSegment.removeTrailingEmptyDataElements();
        doc.addSegment(tsuSegment);
        ediValidationManager.validateTsuSegment(tsuSegment, errorUtility);
    }

    private void fillRefSegments(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.contractNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "CT");
            refSegment.setElementValue(2, record200.contractNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
        if (!StringUtil.isBlankOrNull(record200.callNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "DO");
            refSegment.setElementValue(2, record200.callNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
        if (!StringUtil.isBlankOrNull(record200.financialCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "FU");
            refSegment.setElementValue(2, record200.financialCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
        if (!StringUtil.isBlankOrNull(record200.transactionCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "TD");
            refSegment.setElementValue(2, record200.transactionCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
        if (!StringUtil.isBlankOrNull(record200.documentNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "TN");
            refSegment.setElementValue(2, record200.documentNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }
}
