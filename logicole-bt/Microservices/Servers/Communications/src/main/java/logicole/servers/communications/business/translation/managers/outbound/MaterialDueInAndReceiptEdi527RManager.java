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
import logicole.servers.communications.business.translation.datamodel.MaterialDueInAndReceiptTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.Record235;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class MaterialDueInAndReceiptEdi527RManager extends BaseManager {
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

    public LowLevelOutboundTranslationResponse translateDueInReceipt(String dataElementSeparator,
                                                                     String componentElementSeparator,
                                                                     String segmentTerminator,
                                                                     MaterialDueInAndReceiptTranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_527,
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
            ediEnvelopeManager.fillGsSegment(doc, "MD", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_527);

            fillBrSegment(doc, errorUtility);
            fillN1Segment(doc, translationInfo, errorUtility);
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

    private void fillBrSegment(X12Document doc,
                               TranslationErrorUtility errorUtility) {
        X12Segment brSegment = x12DocumentManager.createSegment(EdiConstants.BR_SEGMENT);
        brSegment.setElementValue(1, "00");
        brSegment.setElementValue(2, "TH");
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

    private void fillN1Segment(X12Document doc,
                               MaterialDueInAndReceiptTranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record125.organizationId)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "41");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, translationInfo.record125.organizationId);
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "FR");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillLinSegment(X12Document doc, MaterialDueInAndReceiptTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record225 record225 = translationInfo.lineItems.get(i).record225;
            Record235 record235 = translationInfo.lineItems.get(i).record235;

            if (!StringUtil.isBlankOrNull(record225.itemIdentifierCode)) {      // item_id_vendor_number
                int lengthToUse = record225.itemIdentifierCode.length() > 13 ? 13 : record225.itemIdentifierCode.length();
                String itemId = record225.itemIdentifierCode.substring(0, lengthToUse);
                X12Segment linSegment = x12DocumentManager.createSegment(EdiConstants.LIN_SEGMENT);
                linSegment.setElementValue(1, "");
                linSegment.setElementValue(2, "FS");
                linSegment.setElementValue(3, itemId);

                linSegment.removeTrailingEmptyDataElements();
                doc.addSegment(linSegment);
                ediValidationManager.validateLinSegment(linSegment, errorUtility);
            }

            fillN9Segment(doc, record225, errorUtility);
            fillRcdSegment(doc, record225, (i + 1), errorUtility);
            fillG62Segment(doc, record225, errorUtility);
            fillN9Segment(doc, record235, errorUtility);
            fillLmSegment(doc);
            fillLqSegment(doc, record225, record235, errorUtility);
            fillN1Segment(doc, record225, errorUtility);
            fillFa1Segment(doc, translationInfo.record100, errorUtility);
            fillFa2Segment(doc, record225, errorUtility);
        }
    }

    private void fillN9Segment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.documentNumber)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "TN");
            n9Segment.setElementValue(2, record225.documentNumber);

            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }
    }

    private void fillRcdSegment(X12Document doc,
                                Record225 record225,
                                int lineItemNumber,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.unitOfSaleCode) && !StringUtil.isBlankOrNull(record225.quantity)) {
            String ansiUom = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(record225.unitOfSaleCode);

            X12Segment rcdSegment = x12DocumentManager.createSegment(EdiConstants.RCD_SEGMENT);
            rcdSegment.setElementValue(1, Integer.toString(lineItemNumber, 10));
            rcdSegment.setElementValue(2, record225.quantity);
            rcdSegment.setElementValue(3, ansiUom);

            rcdSegment.removeTrailingEmptyDataElements();
            doc.addSegment(rcdSegment);
            ediValidationManager.validateRcdSegment(rcdSegment, errorUtility);
        }
    }

    private void fillG62Segment(X12Document doc,
                                Record225 record225,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.dateCreated)) {
            X12Segment g62Segment = x12DocumentManager.createSegment(EdiConstants.G62_SEGMENT);
            g62Segment.setElementValue(1, "BV");
            g62Segment.setElementValue(2, record225.dateCreated);

            g62Segment.removeTrailingEmptyDataElements();
            doc.addSegment(g62Segment);
            ediValidationManager.validateG62Segment(g62Segment, errorUtility);
        }
    }

    private void fillN9Segment(X12Document doc, Record235 record235, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record235.suffixCode)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "W8");
            n9Segment.setElementValue(2, record235.suffixCode);

            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }
    }

    private void fillLmSegment(X12Document doc) {
        X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
        lmSegment.setElementValue(1, "DF");
        lmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lmSegment);
    }

    private void fillLqSegment(X12Document doc,
                               Record225 record225,
                               Record235 record235,
                               TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.documentIdentifierCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "0");
            lqSegment.setElementValue(2, record225.documentIdentifierCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.projectCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "78");
            lqSegment.setElementValue(2, record225.projectCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.signalCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "DE");
            lqSegment.setElementValue(2, record225.signalCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record235.discrepencyCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "EI");
            lqSegment.setElementValue(2, record235.discrepencyCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.supplementalAddress)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "A9");
            lqSegment.setElementValue(2, record225.supplementalAddress);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillN1Segment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.routingIdentifierCode)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "Z4");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "M4");
            n1Segment.setElementValue(4, record225.routingIdentifierCode);
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "TO");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillFa1Segment(X12Document doc, Record100 record100, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record100.militaryServiceId)) {
            String fa101;

            if (record100.militaryServiceId.equalsIgnoreCase("DN")) {
                fa101 = "DN";
            } else if (record100.militaryServiceId.equalsIgnoreCase("AF")) {
                fa101 = "DY";
            } else if (record100.militaryServiceId.equalsIgnoreCase("DA")) {
                fa101 = "DZ";
            } else {
                fa101 = record100.militaryServiceId;
            }

            X12Segment fa1Segment = x12DocumentManager.createSegment(EdiConstants.FA1_SEGMENT);
            fa1Segment.setElementValue(1, fa101);
            fa1Segment.setElementValue(2, "D340");

            fa1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(fa1Segment);
            ediValidationManager.validateFa1Segment(fa1Segment, errorUtility);
        }
    }

    private void fillFa2Segment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.fundCode)) {
            X12Segment fa2Segment = x12DocumentManager.createSegment(EdiConstants.FA2_SEGMENT);
            fa2Segment.setElementValue(1, "B5");
            fa2Segment.setElementValue(2, record225.fundCode);

            fa2Segment.removeTrailingEmptyDataElements();
            doc.addSegment(fa2Segment);
            ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
        }
    }
}
