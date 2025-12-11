package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.ReceivingAcceptanceCertificateWawfTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.Record235;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class ReceivingAcceptanceCertificateWawf861Manager extends BaseManager {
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
    public LowLevelOutboundTranslationResponse translateWawfReceivingAcceptanceCertificate(
        String dataElementSeparator,
        String componentElementSeparator,
        String segmentTerminator,
        ReceivingAcceptanceCertificateWawfTranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_861,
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
            ediEnvelopeManager.fillGsSegment(doc, "RC", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_861);

            fillBraSegment(doc, translationInfo, errorUtility);
            fillRefSegment(doc, translationInfo, errorUtility);
            fillPerSegment(doc, translationInfo, errorUtility);
            fillDtmSegment(doc, translationInfo, errorUtility);
            fillPrfSegment(doc, translationInfo, errorUtility);
            fillN1Segment(doc, translationInfo, errorUtility);
            fillRcdSegment(doc, translationInfo, errorUtility);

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

    private void fillBraSegment(X12Document doc,
                                ReceivingAcceptanceCertificateWawfTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        X12Segment braSegment = x12DocumentManager.createSegment(EdiConstants.BRA_SEGMENT);
        braSegment.setElementValue(1, "Z");
        braSegment.setElementValue(2, x12DateProcessor.getEightDigitX12DateValue());
        braSegment.setElementValue(3, translationInfo.record125.transactionPurposeCode);
        braSegment.setElementValue(4, "8");
        braSegment.setElementValue(5, x12DateProcessor.getFourDigitX12TimeFormat());
        braSegment.setElementValue(6, translationInfo.record125.actionCode);

        braSegment.removeTrailingEmptyDataElements();
        doc.addSegment(braSegment);
        ediValidationManager.validateBraSegment(braSegment, errorUtility);
    }

    private void fillRefSegment(X12Document doc,
                                ReceivingAcceptanceCertificateWawfTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
        refSegment.setElementValue(1, "SI");
        refSegment.setElementValue(2, translationInfo.record125.shipmentNumber);

        refSegment.removeTrailingEmptyDataElements();
        doc.addSegment(refSegment);
        ediValidationManager.validateRefSegment(refSegment, errorUtility);
    }

    private void fillPerSegment(X12Document doc,
                                ReceivingAcceptanceCertificateWawfTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        String per01 = "";
        String per02 = "DMLSS2WAWF";
        String per03 = "";
        String per04 = translationInfo.record125.aoPhone;
        String per05 = "";
        String per06 = translationInfo.record125.acceptorEmailAddress;
        String per07 = "";
        String per08 = "";
        String per09 = translationInfo.record125.aoName;
        X12Segment perSegment = x12DocumentManager.createSegment(EdiConstants.PER_SEGMENT);

        if (!StringUtil.isBlankOrNull(translationInfo.record125.acceptorUserId)) {
            per01 = "KC";
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record125.aoPhone)) {
            per03 = "TE";
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record125.acceptorEmailAddress)) {
            per05 = "EM";
        }

        perSegment.setElementValue(1, per01);
        perSegment.setElementValue(2, per02);
        perSegment.setElementValue(3, per03);
        perSegment.setElementValue(4, per04);
        perSegment.setElementValue(5, per05);
        perSegment.setElementValue(6, per06);
        perSegment.setElementValue(7, per07);
        perSegment.setElementValue(8, per08);
        perSegment.setElementValue(9, per09);

        perSegment.removeTrailingEmptyDataElements();
        doc.addSegment(perSegment);
        ediValidationManager.validatePerSegment(perSegment, errorUtility);
    }

    private void fillDtmSegment(X12Document doc,
                                ReceivingAcceptanceCertificateWawfTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record125.receivedDate)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "050");
            dtmSegment.setElementValue(2, translationInfo.record125.receivedDate);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record125.acceptedDate)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "201");
            dtmSegment.setElementValue(2, translationInfo.record125.acceptedDate);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }

    private void fillPrfSegment(X12Document doc,
                                ReceivingAcceptanceCertificateWawfTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        X12Segment prfSegment = x12DocumentManager.createSegment(EdiConstants.PRF_SEGMENT);
        prfSegment.setElementValue(1, translationInfo.record125.contractNumber);
        prfSegment.setElementValue(2, translationInfo.record125.callNumber);

        prfSegment.removeTrailingEmptyDataElements();
        doc.addSegment(prfSegment);
        ediValidationManager.validatePrfSegment(prfSegment, errorUtility);
    }

    private void fillN1Segment(X12Document doc,
                               ReceivingAcceptanceCertificateWawfTranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
        String n101 = "";
        String n102 = "";
        String n103 = "";
        String n104 = translationInfo.record125.shipToDodaac;

        if (!StringUtil.isBlankOrNull(translationInfo.record125.shipToDodaac)) {
            n101 = "ST";
            n103 = "10";
        }

        n1Segment.setElementValue(1, n101);
        n1Segment.setElementValue(2, n102);
        n1Segment.setElementValue(3, n103);
        n1Segment.setElementValue(4, n104);

        n1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n1Segment);
        ediValidationManager.validateN1Segment(n1Segment, errorUtility);
    }

    private void fillRcdSegment(X12Document doc,
                                ReceivingAcceptanceCertificateWawfTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record225 lineItem225 = translationInfo.lineItems.get(i).record225;
            Record235 lineItem235 = translationInfo.lineItems.get(i).record235;

            String rcd01 = StringUtils.leftPad(lineItem225.contractLineItemNumber, 4, "0");
            String rcd02 = lineItem225.quantity;
            String rcd03 = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(lineItem225.unitOfSaleCode);
            String rcd04 = "";
            String rcd05 = "";
            String rcd06 = "";
            String rcd07 = "";
            String rcd08 = "";

            if (!StringUtil.isBlankOrNull(lineItem225.numberOfRejectedUii)) {
                rcd06 = lineItem225.numberOfRejectedUii;
                rcd07 = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(lineItem225.rejectedUiiUnitOfMeasure);
                rcd08 = "09";
            }

            X12Segment rcdSegment = x12DocumentManager.createSegment(EdiConstants.RCD_SEGMENT);
            rcdSegment.setElementValue(1, rcd01);
            rcdSegment.setElementValue(2, rcd02);
            rcdSegment.setElementValue(3, rcd03);
            rcdSegment.setElementValue(4, rcd04);
            rcdSegment.setElementValue(5, rcd05);
            rcdSegment.setElementValue(6, rcd06);
            rcdSegment.setElementValue(7, rcd07);
            rcdSegment.setElementValue(8, rcd08);

            rcdSegment.removeTrailingEmptyDataElements();
            doc.addSegment(rcdSegment);
            ediValidationManager.validateRcdSegment(rcdSegment, errorUtility);

            if (lineItem235 != null) {
                fillManSegment(doc, lineItem235, errorUtility);
            }

            fillLmSegment(doc, lineItem225, errorUtility);
        }
    }

    private void fillManSegment(X12Document doc, Record235 lineItem235, TranslationErrorUtility errorUtility) {
        String man01 = "";
        String man02 = "";
        String man03 = "";

        if (!StringUtil.isBlankOrNull(lineItem235.itemUniqueIdentificationNumber)) {
            man01 = "ZZ";
            man02 = lineItem235.itemUniqueIdentificationNumber.substring(0, 0 + 49);
            man03 = lineItem235.itemUniqueIdentificationNumber.substring(49, 49 + 2);
        }

        X12Segment manSegment = x12DocumentManager.createSegment(EdiConstants.MAN_SEGMENT);
        manSegment.setElementValue(1, man01);
        manSegment.setElementValue(2, man02);
        manSegment.setElementValue(3, man03);

        manSegment.removeTrailingEmptyDataElements();
        doc.addSegment(manSegment);
        ediValidationManager.validateManSegment(manSegment, errorUtility);
    }

    private void fillLmSegment(X12Document doc, Record225 lineItem225, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(lineItem225.shipmentAcceptanceDiscrepancyExplanationCode) ||
            !StringUtil.isBlankOrNull(lineItem225.documentIdentifierCode)) {
            X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
            lmSegment.setElementValue(1, "DF");

            lmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lmSegment);

            fillLqSegment(doc, lineItem225, errorUtility);
        }
    }

    private void fillLqSegment(X12Document doc, Record225 lineItem225, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(lineItem225.documentIdentifierCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "0");
            lqSegment.setElementValue(2, lineItem225.documentIdentifierCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(lineItem225.shipmentAcceptanceDiscrepancyExplanationCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "17");
            lqSegment.setElementValue(2, lineItem225.shipmentAcceptanceDiscrepancyExplanationCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }
}
