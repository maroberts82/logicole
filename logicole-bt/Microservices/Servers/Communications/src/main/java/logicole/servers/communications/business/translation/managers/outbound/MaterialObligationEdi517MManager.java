package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.MaterialObligationEdi517MTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.Record235;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.MilitaryServiceManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class MaterialObligationEdi517MManager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private MilitaryServiceManager militaryServiceManager;

    public LowLevelOutboundTranslationResponse translateEdi517M(String dataElementSeparator,
                                                                String componentElementSeparator,
                                                                String segmentTerminator,
                                                                MaterialObligationEdi517MTranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_517,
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
            ediEnvelopeManager.fillGsSegment(doc, "MV", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_517);

            fillBrSegment(doc, translationInfo, errorUtility);
            fillN1Segments(doc, translationInfo, errorUtility);
            fillQtySegment(doc, translationInfo, errorUtility);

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

    private void fillBrSegment(X12Document doc,
                               MaterialObligationEdi517MTranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        X12Segment brSegment = x12DocumentManager.createSegment(EdiConstants.BR_SEGMENT);
        String br02 = "AP";

        if (!StringUtil.isBlankOrNull(translationInfo.record125.documentIdentifierCode)
            && StringUtil.safeEquals(translationInfo.record125.documentIdentifierCode, "APR")) {
            br02 = "AW";
        }

        brSegment.setElementValue(1, translationInfo.record125.transactionPurposeCode);
        brSegment.setElementValue(2, br02);
        brSegment.setElementValue(3, x12DateProcessor.getEightDigitX12DateValue());
        brSegment.setElementValue(4, "");
        brSegment.setElementValue(5, "");
        brSegment.setElementValue(6, "");
        brSegment.setElementValue(7, "");
        brSegment.setElementValue(8, "");
        brSegment.setElementValue(9, x12DateProcessor.getFourDigitX12TimeFormat());

        brSegment.removeTrailingEmptyDataElements();
        doc.addSegment(brSegment);
        ediValidationManager.validateBrSegment(brSegment, errorUtility);
    }

    private void fillN1Segments(X12Document doc,
                                MaterialObligationEdi517MTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record125.organizationId)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "ZR");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, translationInfo.record125.organizationId);
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "FR");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record125.routingIdentifierCode)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "Z4");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "M4");
            n1Segment.setElementValue(4, translationInfo.record125.routingIdentifierCode);
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "TO");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillQtySegment(X12Document doc,
                                MaterialObligationEdi517MTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record225 record225 = translationInfo.lineItems.get(i).record225;
            Record235 record235 = translationInfo.lineItems.get(i).record235;

            X12Segment qtySegment = x12DocumentManager.createSegment(EdiConstants.QTY_SEGMENT);
            String qty01 = "40";

            if (!StringUtil.isBlankOrNull(translationInfo.record125.documentIdentifierCode)
                && StringUtil.safeEquals(translationInfo.record125.documentIdentifierCode, "APR")) {
                qty01 = "38";
            }

            qtySegment.setElementValue(1, qty01);
            qtySegment.setElementValue(2, record225.quantity);
            qtySegment.setElementValue(3, qtySegment.constructElementAsComponent(
                record225.unitOfSaleCode,
                doc.getComponentElementSeparator(),
                ""));  // we don't translate this to ANSI for DLA

            qtySegment.removeTrailingEmptyDataElements();
            doc.addSegment(qtySegment);
            ediValidationManager.validateQtySegment(qtySegment, errorUtility);

            fillN9Segments(doc, record225, record235, errorUtility);
            fillLmSegment(doc);
            fillLqSegments(doc, translationInfo.record100, record225, errorUtility);
            fillFa1Segment(doc, translationInfo, errorUtility);
            fillFa2Segment(doc, record225, errorUtility);
        }
    }

    private void fillN9Segments(X12Document doc,
                                Record225 record225,
                                Record235 record235,
                                TranslationErrorUtility errorUtility) {
        String itemId = record225.vendorReferenceNumber;
        String documentNumber = record225.documentNumber;
        String suffixCode = record235.suffixCode;
        X12Segment n9Segment1 = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
        n9Segment1.setElementValue(1, "TN");
        n9Segment1.setElementValue(2, documentNumber);

        if (!StringUtil.isBlankOrNull(documentNumber) && !StringUtil.isBlankOrNull(suffixCode)) {
            n9Segment1.setElementValue(3, "");
            n9Segment1.setElementValue(4, "");
            n9Segment1.setElementValue(5, "");
            n9Segment1.setElementValue(6, "");
            n9Segment1.setElementValue(7, n9Segment1.constructElementAsComponent(
                "W8", doc.getComponentElementSeparator(), suffixCode));
        }

        n9Segment1.removeTrailingEmptyDataElements();
        doc.addSegment(n9Segment1);
        ediValidationManager.validateN9Segment(n9Segment1, errorUtility);

        if (!StringUtil.isBlankOrNull(itemId)) {
            itemId = itemId.length() > 13 ? itemId.substring(0, 13) : itemId;
            X12Segment n9Segment2 = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment2.setElementValue(1, "NS");
            n9Segment2.setElementValue(2, itemId);

            n9Segment2.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment2);
            ediValidationManager.validateN9Segment(n9Segment2, errorUtility);
        }
    }

    private void fillLmSegment(X12Document doc) {
        X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
        lmSegment.setElementValue(1, "DF");

        lmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lmSegment);
    }

    private void fillLqSegments(X12Document doc,
                                Record100 record100,
                                Record225 record225,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.documentIdentifierCode)) {
            String lq01 = "0";
            String lq02 = record225.documentIdentifierCode;

            addLqSegment(doc, lq01, lq02, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.cognizanceCode)) {
            String lq01 = "COG";
            String lq02 = record225.cognizanceCode;

            addLqSegment(doc, lq01, lq02, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.distributionCode)) {
            String lq01 = "AK";
            String lq02 = record225.distributionCode;

            addLqSegment(doc, lq01, lq02, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.projectCode)) {
            String lq01 = "78";
            String lq02 = record225.projectCode;

            addLqSegment(doc, lq01, lq02, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.priorityCode)) {
            String lq01 = "79";
            String lq02 = record225.priorityCode;

            addLqSegment(doc, lq01, lq02, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.supplementalAddress)) {
            String lq01 = "A9";
            String lq02 = record225.supplementalAddress;
            if (!StringUtil.isBlankOrNull(record100.militaryServiceId)
                && StringUtil.safeEquals(record100.militaryServiceId, "DN")
                && StringUtil.safeEquals(record225.signalCode, "A")) {
                lq02 = "";
            }

            addLqSegment(doc, lq01, lq02, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.signalCode)) {
            String lq01 = "DE";
            String lq02 = record225.signalCode;

            addLqSegment(doc, lq01, lq02, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.mediaStatusCode)) {
            String lq01 = "DF";
            String lq02 = record225.mediaStatusCode;

            addLqSegment(doc, lq01, lq02, errorUtility);
        }
    }

    private void addLqSegment(X12Document doc, String lq01, String lq02, TranslationErrorUtility errorUtility) {
        X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
        lqSegment.setElementValue(1, lq01);
        lqSegment.setElementValue(2, lq02);

        lqSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lqSegment);
        ediValidationManager.validateLqSegment(lqSegment, errorUtility);
    }

    private void fillFa1Segment(X12Document doc,
                                MaterialObligationEdi517MTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        String milServiceId = translationInfo.record100.militaryServiceId;
        if (!StringUtil.isBlankOrNull(milServiceId)) {
            if (StringUtil.safeEqualsIgnoreCase(milServiceId, "DA") && Boolean.TRUE.equals(translationInfo.isSap)) {
                milServiceId = "DF";
            }

            X12Segment fa1Segment = x12DocumentManager.createSegment(EdiConstants.FA1_SEGMENT);
            fa1Segment.setElementValue(1, militaryServiceManager.convertMilitaryServiceCode(milServiceId));
            fa1Segment.setElementValue(2, "D340");

            fa1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(fa1Segment);
            ediValidationManager.validateFa1Segment(fa1Segment, errorUtility);
        }
    }

    private void fillFa2Segment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {
        X12Segment fa2Segment = x12DocumentManager.createSegment(EdiConstants.FA2_SEGMENT);
        fa2Segment.setElementValue(1, "B5");
        fa2Segment.setElementValue(2, record225.fundCode);

        fa2Segment.removeTrailingEmptyDataElements();
        doc.addSegment(fa2Segment);
        ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
    }
}
