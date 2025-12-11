package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.GeneralRequestResponseOrConfEDI814TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class GeneralRequestResponseOrConfEDI814Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private JSONUtil jsonUtil;

    public LowLevelOutboundTranslationResponse translateEdi814(String dataElementSeparator,
                                                               String componentElementSeparator,
                                                               String segmentTerminator,
                                                               GeneralRequestResponseOrConfEDI814TranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_814,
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
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_814);

            fillBgnSegment(doc, translationInfo, errorUtility);
            fillN1Segment(doc, translationInfo, errorUtility);
            fillRefSegment(doc, translationInfo, errorUtility);
            fillDtmSegment(doc, translationInfo, errorUtility);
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

    private void fillBgnSegment(X12Document doc,
                                GeneralRequestResponseOrConfEDI814TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.transactionDate)) {
            X12Segment bgnSegment = x12DocumentManager.createSegment(EdiConstants.BGN_SEGMENT);
            bgnSegment.setElementValue(1, "00");
            bgnSegment.setElementValue(2, "PCV");
            bgnSegment.setElementValue(3, translationInfo.record110.transactionDate);

            bgnSegment.removeTrailingEmptyDataElements();
            doc.addSegment(bgnSegment);
            ediValidationManager.validateBgnSegment(bgnSegment, errorUtility);
        }
    }

    private void fillN1Segment(X12Document doc,
                               GeneralRequestResponseOrConfEDI814TranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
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

    private void fillRefSegment(X12Document doc,
                                GeneralRequestResponseOrConfEDI814TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.blockNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "SJ");
            refSegment.setElementValue(2, translationInfo.record110.blockNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }

    private void fillDtmSegment(X12Document doc,
                                GeneralRequestResponseOrConfEDI814TranslationInfo translationInfo,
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

    private void fillLinSegment(X12Document doc,
                                GeneralRequestResponseOrConfEDI814TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {

        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record200 record200 = translationInfo.lineItems.get(i);
            X12Segment linSegment = x12DocumentManager.createSegment(EdiConstants.LIN_SEGMENT);
            String lin01 = Integer.toString(i + 1);
            linSegment.setElementValue(1, lin01);
            linSegment.setElementValue(2, "AN");
            linSegment.setElementValue(3, record200.projectCenter);

            linSegment.removeTrailingEmptyDataElements();
            doc.addSegment(linSegment);
            ediValidationManager.validateLinSegment(linSegment, errorUtility);

            fillAmtSegmentsForSupply(doc, record200, errorUtility);
            fillAmtSegmentsForEquipment(doc, record200, errorUtility);
            fillAmtSegmentsForPharmacy(doc, record200, errorUtility);
        }
    }

    private void fillAmtSegmentsForSupply(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.supplyTarget)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "68");
            amtSegment.setElementValue(2, convertAmount(record200.supplyTarget));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.supplySales)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "8P");
            amtSegment.setElementValue(2, convertAmount(record200.supplySales));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.supplySurcharge)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "SU");
            amtSegment.setElementValue(2, convertAmount(record200.supplySurcharge));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.supplyReturns)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "YY");
            amtSegment.setElementValue(2, convertAmount(record200.supplyReturns));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.supplyObligations)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "KC");
            amtSegment.setElementValue(2, convertAmount(record200.supplyObligations));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }
    }

    private void fillAmtSegmentsForEquipment(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.equipmentTarget)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "VC");
            amtSegment.setElementValue(2, convertAmount(record200.equipmentTarget));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.equipmentSales)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "TS");
            amtSegment.setElementValue(2, convertAmount(record200.equipmentSales));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.equipmentSurcharge)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "SD");
            amtSegment.setElementValue(2, convertAmount(record200.equipmentSurcharge));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.equipmentReturns)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "PD");
            amtSegment.setElementValue(2, convertAmount(record200.equipmentReturns));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.equipmentObligations)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "14");
            amtSegment.setElementValue(2, convertAmount(record200.equipmentObligations));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }
    }

    private void fillAmtSegmentsForPharmacy(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.pharmacyTarget)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "B5");
            amtSegment.setElementValue(2, convertAmount(record200.pharmacyTarget));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.pharmacySales)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "FS");
            amtSegment.setElementValue(2, convertAmount(record200.pharmacySales));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.pharmacySurcharge)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "5U");
            amtSegment.setElementValue(2, convertAmount(record200.pharmacySurcharge));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.pharmacyReturns)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "UJ");
            amtSegment.setElementValue(2, convertAmount(record200.pharmacyReturns));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.pharmacyObligations)) {
            X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
            amtSegment.setElementValue(1, "69");
            amtSegment.setElementValue(2, convertAmount(record200.pharmacyObligations));

            addAndValidateAmtSegment(doc, amtSegment, errorUtility);
        }
    }

    private void addAndValidateAmtSegment(X12Document doc, X12Segment amtSegment, TranslationErrorUtility errorUtility) {
        amtSegment.removeTrailingEmptyDataElements();
        doc.addSegment(amtSegment);
        ediValidationManager.validateAmtSegment(amtSegment, errorUtility);
    }

    private String convertAmount(String amount) {
        String convertedAmount;

        if (!amount.contains(".")) {
            convertedAmount = amount.substring(0, 0 + 8) + "." + amount.substring(8, 8 + 2);
        } else {
            convertedAmount = amount;
        }

        return convertedAmount;
    }
}
