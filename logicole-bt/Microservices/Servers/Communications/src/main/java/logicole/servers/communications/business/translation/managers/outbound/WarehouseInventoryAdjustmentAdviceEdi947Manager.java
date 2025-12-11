package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.WarehouseInventoryAdjustmentAdviceInfo;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class WarehouseInventoryAdjustmentAdviceEdi947Manager extends BaseManager {

    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;


    public LowLevelOutboundTranslationResponse translateWarehouseInventoryAdjustmentAdvice(String dataElementSeparator,
                                                                                           String componentElementSeparator,
                                                                                           String segmentTerminator,
                                                                                           WarehouseInventoryAdjustmentAdviceInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_947,
                segmentTerminator, dataElementSeparator, componentElementSeparator);

        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        ediEnvelopeManager.fillIsaSegment(doc, translationInfo);
        ediEnvelopeManager.fillGsSegment(doc, "AW", translationInfo);
        ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_947);

        this.fillW15Segment(doc, translationInfo);
        this.fillN1Segment(doc, translationInfo, errorUtility);
        this.fillG62OuterSegment(doc);
        this.fillLineSegments(doc, translationInfo, errorUtility);

        ediEnvelopeManager.fillSESegment(doc);
        ediEnvelopeManager.fillGESegment(doc, translationInfo);
        ediEnvelopeManager.fillIEASegment(doc, translationInfo);

        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());
        LowLevelOutboundTranslationResponse response = new LowLevelOutboundTranslationResponse();
        response.x12Document = doc;
        response.translationErrors = errorUtility.getTranslationErrors();

        return response;

    }


    private void fillW15Segment(X12Document doc, WarehouseInventoryAdjustmentAdviceInfo translateInfo) {
        String transactionPurposeCode = translateInfo.record125.transactionPurposeCode;
        String dicFromRecord125 = translateInfo.record125.documentIdentifierCode;
        String w1506 = "";
        if (dicFromRecord125.equalsIgnoreCase("DZK")) {
            w1506 = "W1";
        }
        X12Segment w15Segment = x12DocumentManager.createSegment(EdiConstants.W15_SEGMENT);
        w15Segment.setElementValue(1, x12DateProcessor.getEightDigitX12DateValue());
        w15Segment.setElementValue(2, "");
        w15Segment.setElementValue(3, "");
        w15Segment.setElementValue(4, transactionPurposeCode);
        w15Segment.setElementValue(5, "NU");
        w15Segment.setElementValue(6, w1506);

        w15Segment.removeTrailingEmptyDataElements();
        doc.addSegment(w15Segment);

    }


    private void fillN1Segment(X12Document doc,
                               WarehouseInventoryAdjustmentAdviceInfo translateInfo,
                               TranslationErrorUtility errorUtility) {
        String ric = translateInfo.record125.routingIdentifierCode;
        X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
        n1Segment.setElementValue(1, "SB");
        n1Segment.setElementValue(2, "");
        n1Segment.setElementValue(3, "M4");
        n1Segment.setElementValue(4, ric);
        n1Segment.setElementValue(5, "");
        n1Segment.setElementValue(6, "FR");

        n1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n1Segment);
        ediValidationManager.validateN1Segment(n1Segment, errorUtility);
    }

    private void fillG62OuterSegment(X12Document doc) {
        X12Segment g62Segment;
        g62Segment = x12DocumentManager.createSegment(EdiConstants.G62_SEGMENT);
        g62Segment.setElementValue(1, "");
        g62Segment.setElementValue(2, "");
        g62Segment.setElementValue(3, "W");
        g62Segment.setElementValue(4, x12DateProcessor.getFourDigitX12TimeFormat());

        g62Segment.removeTrailingEmptyDataElements();
        doc.addSegment(g62Segment);
    }

    private void fillLineSegments(X12Document doc, WarehouseInventoryAdjustmentAdviceInfo translationInfo,
                                  TranslationErrorUtility errorUtility) {
        Record125 record125 = translationInfo.record125;
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record225 lineItem = translationInfo.lineItems.get(i);
            String w1905 = "";
            String w1906 = "";
            if ((!StringUtil.isEmptyOrNull(lineItem.itemIdentifierCode))
                    && (StringUtil.isEmptyOrNull(lineItem.nationalStockNumber))) {
                w1905 = "A3";
                w1906 = lineItem.itemIdentifierCode;
            } else if ((StringUtil.isEmptyOrNull(lineItem.itemIdentifierCode))
                    && (!StringUtil.isEmptyOrNull(lineItem.nationalStockNumber))) {
                w1905 = "FS";
                w1906 = lineItem.nationalStockNumber;
            }
            String ansiUos = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(lineItem.unitOfSaleCode);
            String documentIdentifierCode = this.convertDocumentIdentifierCode(lineItem.documentIdentifierCode);
            String quantity = lineItem.quantity;

            this.fillW19Segment(doc, w1905, w1906, ansiUos, documentIdentifierCode, quantity, errorUtility);
            this.fillN9Segment(doc, lineItem, errorUtility);
            this.fillG62InnerSegment(doc, lineItem, errorUtility);
            this.fillLmLq(doc, lineItem, record125, errorUtility);
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "Z4");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "M4");
            n1Segment.setElementValue(4, "SMS");
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "TO");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);

            this.fillFa1Segment(doc, translationInfo, errorUtility);
            this.fillFa2Segment(doc, lineItem, errorUtility);
        }
    }

    private void fillW19Segment(X12Document doc, String w1905, String w1906, String unitOfSale,
                                String documentIdentifier, String quantity,
                                TranslationErrorUtility errorUtility) {
        X12Segment w19Segment = x12DocumentManager.createSegment(EdiConstants.W19_SEGMENT);
        w19Segment.setElementValue(1, documentIdentifier);
        w19Segment.setElementValue(2, quantity);
        w19Segment.setElementValue(3, unitOfSale);
        w19Segment.setElementValue(4, "");
        w19Segment.setElementValue(5, w1905);
        w19Segment.setElementValue(6, w1906);

        w19Segment.removeTrailingEmptyDataElements();
        doc.addSegment(w19Segment);
        ediValidationManager.validateW19Segment(w19Segment, errorUtility);

    }

    private void fillN9Segment(X12Document doc,
                               Record225 lineItem,
                               TranslationErrorUtility errorUtility) {

        String n901 = "";
        String n902 = "";
        String n907Component01 = "";
        String n907Component02 = "";

        if (!StringUtil.isBlankOrNull(lineItem.documentNumber)) {
            n901 = "TN";
            n902 = lineItem.documentNumber;
        }
        if (StringUtil.isEmptyOrNull(lineItem.suffixCode)) {
            n907Component01 = "W8";
            n907Component02 = lineItem.suffixCode;
        }

        X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
        n9Segment.setElementValue(1, n901);
        n9Segment.setElementValue(2, n902);
        n9Segment.setElementValue(3, "");
        n9Segment.setElementValue(4, "");
        n9Segment.setElementValue(5, "");
        n9Segment.setElementValue(6, "");

        if (!StringUtil.isEmptyOrNull(n907Component01) && !StringUtil.isEmptyOrNull(n907Component02)) {
            String elementSevenComponent = n9Segment.constructElementAsComponent(
                    n907Component01,
                    doc.getComponentElementSeparator(),
                    n907Component02);
            n9Segment.setElementValue(7, elementSevenComponent);
        }

        n9Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n9Segment);
        ediValidationManager.validateN9Segment(n9Segment, errorUtility);
    }

    private void fillG62InnerSegment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {
        X12Segment g62Segment = x12DocumentManager.createSegment(EdiConstants.G62_SEGMENT);
        String g6201 = "";
        String g6202 = "";
        String dateCreated = record225.dateCreated;
        if (!StringUtil.isEmptyOrNull(dateCreated)) {
            g6202 = dateCreated;
            if (StringUtil.safeEquals(record225.documentIdentifierCode, "D8F") ||
                    StringUtil.safeEquals(record225.documentIdentifierCode, "D9F")) {
                g6201 = "TR";
            } else if (StringUtil.safeEquals(record225.documentIdentifierCode, "DAC") ||
                    !StringUtil.safeEquals(record225.documentIdentifierCode, "D8F") ||
                    !StringUtil.safeEquals(record225.documentIdentifierCode, "D9F")) {
                g6201 = "09";
            }
        }
        g62Segment.setElementValue(1, g6201);
        g62Segment.setElementValue(2, g6202);
        g62Segment.removeTrailingEmptyDataElements();
        doc.addSegment(g62Segment);
        ediValidationManager.validateG62Segment(g62Segment, errorUtility);
    }

    private void fillLmLq(X12Document doc,
                          Record225 lineItem,
                          Record125 record125,
                          TranslationErrorUtility errorUtility) {
        X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
        lmSegment.setElementValue(1, "DF");

        lmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lmSegment);
        String lq01;
        String lq02;
        // LQ 1 - 8
        if (StringUtil.safeEquals(record125.documentIdentifierCode, "DZK")) {
            lq01 = "0";
            lq02 = record125.documentIdentifierCode;
            this.fillLqSegment(doc, lq01, lq02, errorUtility);
        }

        if (!StringUtil.isEmptyOrNull(lineItem.documentIdentifierCode)) {
            lq01 = "0";
            lq02 = lineItem.documentIdentifierCode;
            this.fillLqSegment(doc, lq01, lq02, errorUtility);
        }

        if ((lineItem.documentIdentifierCode.startsWith("D8") || lineItem.documentIdentifierCode.startsWith("D9")) &&
                (!StringUtil.isEmptyOrNull(lineItem.projectCode))) {
            lq01 = "78";
            lq02 = lineItem.projectCode;
            this.fillLqSegment(doc, lq01, lq02, errorUtility);
        }
        if (!StringUtil.safeEquals(lineItem.documentIdentifierCode, "DAC")
                && !StringUtil.isEmptyOrNull(lineItem.conditionCodeFrom)) {
            lq01 = "83";
            lq02 = lineItem.conditionCodeFrom;
            this.fillLqSegment(doc, lq01, lq02, errorUtility);
        }
        if (StringUtil.safeEquals(lineItem.documentIdentifierCode, "DAC")
                && !StringUtil.isEmptyOrNull(lineItem.conditionCodeFrom)) {
            lq01 = "ZZ";
            lq02 = lineItem.conditionCodeFrom;
            this.fillLqSegment(doc, lq01, lq02, errorUtility);
        }
        if (!StringUtil.isEmptyOrNull(lineItem.conditionCodeTo)) {
            lq01 = "83";
            lq02 = lineItem.conditionCodeTo;
            this.fillLqSegment(doc, lq01, lq02, errorUtility);
        }
        if (!StringUtil.isEmptyOrNull(lineItem.purposeCode)) {
            lq01 = "99";
            lq02 = lineItem.purposeCode;
            this.fillLqSegment(doc, lq01, lq02, errorUtility);
        }
        if ((lineItem.documentIdentifierCode.startsWith("D8") || lineItem.documentIdentifierCode.startsWith("D9")) &&
                (!StringUtil.isEmptyOrNull(lineItem.typePhysicalInventoryCode))) {
            lq01 = "FC";
            lq02 = lineItem.typePhysicalInventoryCode;
            this.fillLqSegment(doc, lq01, lq02, errorUtility);
        }
    }

    private void fillLqSegment(X12Document doc, String lq01, String lq02, TranslationErrorUtility errorUtility) {
        X12Segment lqSegment =  x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
        lqSegment.setElementValue(1, lq01);
        lqSegment.setElementValue(2, lq02);

        lqSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lqSegment);
        ediValidationManager.validateLqSegment(lqSegment, errorUtility);

    }

    private void fillFa1Segment(X12Document doc,
                                WarehouseInventoryAdjustmentAdviceInfo translateInfo,
                                TranslationErrorUtility errorUtility) {
        String fa101;
        if (StringUtil.safeEquals(translateInfo.record100.militaryServiceId, "DA")) {
            fa101 = "DZ";
        } else {
            fa101 = translateInfo.record100.militaryServiceId;
        }
        X12Segment fa1Segment = x12DocumentManager.createSegment(EdiConstants.FA1_SEGMENT);
        fa1Segment.setElementValue(1, fa101);
        fa1Segment.setElementValue(2, "D340");
        fa1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(fa1Segment);
        ediValidationManager.validateFa1Segment(fa1Segment, errorUtility);
    }

    private void fillFa2Segment(X12Document doc, Record225 record225,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isEmptyOrNull(record225.fundCode)) {
            X12Segment fa2Segment = x12DocumentManager.createSegment(EdiConstants.FA2_SEGMENT);
            fa2Segment.setElementValue(1, "B5");
            fa2Segment.setElementValue(2, record225.fundCode);

            fa2Segment.removeTrailingEmptyDataElements();
            doc.addSegment(fa2Segment);
            ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
        }
    }



    private String convertDocumentIdentifierCode(String code) {
        // D8A|AA,D9A|AA,D8F|AL,D9F|AL,D9H|AI,D9G|AJ,D8J|AE,D9J|AE,DAC|AC
        String ansiCode = code;
        switch (code) {
            case "D8A":
            case "D9A":
                ansiCode = "AA";
                break;
            case "D8F":
            case "D9F":
                ansiCode = "AL";
                break;
            case "D9H":
                ansiCode = "AI";
                break;
            case "D9G":
                ansiCode = "AJ";
                break;
            case "D8J":
            case "D9J":
                ansiCode = "AE";
                break;
            case "DAC":
                ansiCode = "AC";
                break;
            default:
                break;
        }

        return ansiCode;

    }
}
