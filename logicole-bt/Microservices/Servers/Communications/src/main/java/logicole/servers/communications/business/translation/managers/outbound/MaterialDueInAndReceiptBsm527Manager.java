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
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;
import org.apache.commons.lang3.tuple.ImmutableTriple;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.HashMap;

@ApplicationScoped
public class MaterialDueInAndReceiptBsm527Manager extends BaseManager {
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

            fillBrSegment(doc, translationInfo, errorUtility);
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
                               MaterialDueInAndReceiptTranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        switch (StringUtil.safeToUppercase(translationInfo.record100.tradingPartnerCode)
            .substring(translationInfo.record100.tradingPartnerCode.length() - 4)) {
            case "527D":
            case "527E":
            case "527V":
                fillBrSegment(doc, "TH", "", errorUtility);
                break;
            case "527M":
                String br06 = "";
                if (translationInfo.record125.documentIdentifierCode.equalsIgnoreCase("DZK")) {
                    br06 = "W1";
                }
                fillBrSegment(doc, "D4", br06, errorUtility);
                break;
            default:
                fillBrSegment(doc, "", "", errorUtility);
                break;
        }
    }

    private void fillBrSegment(X12Document doc, String br02, String br06, TranslationErrorUtility errorUtility) {
        X12Segment brSegment = x12DocumentManager.createSegment(EdiConstants.BR_SEGMENT);
        brSegment.setElementValue(1, "00");
        brSegment.setElementValue(2, br02);
        brSegment.setElementValue(3, x12DateProcessor.getEightDigitX12DateValue());
        brSegment.setElementValue(4, "");
        brSegment.setElementValue(5, "");
        brSegment.setElementValue(6, br06);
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
        String n101 = "";
        String n103 = "";
        String n104 = "";
        String n106 = "";
        switch (StringUtil.safeToUppercase(translationInfo.record100.tradingPartnerCode)
            .substring(translationInfo.record100.tradingPartnerCode.length() - 4)) {
            case "527D":
            case "527E":
            case "527V":
                n101 = "41";
                n103 = "10";
                n104 = translationInfo.record125.organizationId;
                n106 = "FR";
                fillN1Segment(doc, n101, n103, n104, n106, errorUtility);
                break;
            case "527M":
                n101 = "RC";
                n103 = "M4";
                n104 = translationInfo.record125.routingIdentifierCode;
                n106 = "FR";
                fillN1Segment(doc, n101, n103, n104, n106, errorUtility);
                break;
            default:
                fillN1Segment(doc, n101, n103, n104, n106, errorUtility);
                break;
        }
    }

    private void fillN1Segment(X12Document doc, String n101, String n103, String n104, String n106,
                               TranslationErrorUtility errorUtility) {
        X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
        n1Segment.setElementValue(1, n101);
        n1Segment.setElementValue(2, "");
        n1Segment.setElementValue(3, n103);
        n1Segment.setElementValue(4, n104);
        n1Segment.setElementValue(5, "");
        n1Segment.setElementValue(6, n106);

        n1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n1Segment);
        ediValidationManager.validateN1Segment(n1Segment, errorUtility);
    }

    private void fillLinSegment(X12Document doc, MaterialDueInAndReceiptTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record225 lineItem = translationInfo.lineItems.get(i).record225;
            String lin01;
            String lin02;
            String lin03;

            switch (StringUtil.safeToUppercase(translationInfo.record100.tradingPartnerCode)
                .substring(translationInfo.record100.tradingPartnerCode.length() - 4)) {
                case "527E":
                case "527V":
                    lin01 = "";
                    lin02 = "A3";
                    lin03 = lineItem.itemIdentifierCode;
                    break;
                case "527M":
                    ImmutableTriple<String, String, String> triple = getLinValuesFor527M(lineItem);
                    lin01 = triple.getLeft();
                    lin02 = triple.getMiddle();
                    lin03 = triple.getRight();
                    break;
                default:
                    lin01 = "";
                    if (!StringUtil.isEmptyOrNull(lineItem.itemIdentifierCode) &&
                        StringUtil.isEmptyOrNull(lineItem.nationalStockNumber)) {
                        lin02 = "A3";
                        lin03 = lineItem.itemIdentifierCode;
                    } else if (StringUtil.isEmptyOrNull(lineItem.itemIdentifierCode) &&
                        !StringUtil.isEmptyOrNull(lineItem.nationalStockNumber)) {
                        lin02 = "FS";
                        lin03 = lineItem.nationalStockNumber;
                    } else {
                        lin02 = "";
                        lin03 = "";
                    }
                    break;
            }

            fillLinSegment(doc, lin01, lin02, lin03, errorUtility);
            fillCsSegment(doc, translationInfo, lineItem);
            fillN9Segment(doc, translationInfo, lineItem, errorUtility);
            fillRcdSegment(doc, lineItem, (i + 1), errorUtility);
            fillG62Segment(doc, translationInfo, lineItem, errorUtility);
            fillRcdN9Segment(doc, lineItem, errorUtility);
            fillAmtSegment(doc, translationInfo, lineItem, errorUtility);
            fillLmSegment(doc);
            fillLqSegment(doc, translationInfo, lineItem);
            fillLmN1Segment(doc, errorUtility);
            fillFa1Segment(doc, translationInfo, errorUtility);
            fillFa2Segment(doc, translationInfo, lineItem, errorUtility);
        }
    }

    private void fillLinSegment(X12Document doc, String lin01, String lin02, String lin03,
                                TranslationErrorUtility errorUtility) {
        X12Segment linSegment = x12DocumentManager.createSegment(EdiConstants.LIN_SEGMENT);
        linSegment.setElementValue(1, lin01);
        linSegment.setElementValue(2, lin02);
        linSegment.setElementValue(3, lin03);

        linSegment.removeTrailingEmptyDataElements();
        doc.addSegment(linSegment);
        ediValidationManager.validateLinSegment(linSegment, errorUtility);
    }

    private ImmutableTriple<String, String, String> getLinValuesFor527M(Record225 lineItem) {
        String lin01 = "";
        String lin02 = "";
        String lin03 = "";

        if (lineItem.documentIdentifierCode.equalsIgnoreCase("D4S")) {
            lin01 = "A";
        } else if (lineItem.documentIdentifierCode.equalsIgnoreCase("D6B")) {
            lin01 = "J";
        } else if (lineItem.documentIdentifierCode.equalsIgnoreCase("D6J")) {
            lin01 = "P";
        } else if (lineItem.documentIdentifierCode.equalsIgnoreCase("D6K")) {
            lin01 = "N";
        } else if (lineItem.documentIdentifierCode.equalsIgnoreCase("D6U")) {
            lin01 = "B";
        }

        if (!StringUtil.isEmptyOrNull(lineItem.itemIdentifierCode) &&
            StringUtil.isEmptyOrNull(lineItem.nationalStockNumber)) {
            lin02 = "A3";
            lin03 = lineItem.itemIdentifierCode;
        } else if (StringUtil.isEmptyOrNull(lineItem.itemIdentifierCode) &&
            !StringUtil.isEmptyOrNull(lineItem.nationalStockNumber)) {
            lin02 = "FS";
            lin03 = lineItem.nationalStockNumber;
        } else {
            lin02 = "";
            lin03 = "";
        }

        return ImmutableTriple.of(lin01, lin02, lin03);
    }

    private void fillCsSegment(X12Document doc,
                               MaterialDueInAndReceiptTranslationInfo translationInfo,
                               Record225 lineItem) {
        String cs01 = "";
        String cs03 = "";
        String cs04 = "";
        String cs05 = "";
        String cs15 = "";

        switch (StringUtil.safeToUppercase(translationInfo.record100.tradingPartnerCode)
            .substring(translationInfo.record100.tradingPartnerCode.length() - 4)) {
            case "527M":
                if (isPiid(lineItem)) {
                    cs01 = lineItem.callNumber;
                    cs03 = "";
                } else {
                    cs01 = lineItem.contractNumber;
                    cs03 = lineItem.callNumber;
                }

                if (!StringUtil.isEmptyOrNull(lineItem.contractLineItemNumber)) {
                    cs04 = "FJ";
                    cs05 = lineItem.contractLineItemNumber.trim();
                }
                if (!StringUtil.isEmptyOrNull(lineItem.purchaseCardAccountNumber) ||
                    lineItem.sourceOfSupplyCode.equalsIgnoreCase("DPV")) {
                    cs15 = lineItem.unitPrice;
                }
                break;
            case "527V":
                if (isPiid(lineItem)) {
                    cs01 = lineItem.callNumber;
                    cs03 = "";
                } else {
                    cs01 = lineItem.contractNumber;
                    cs03 = lineItem.callNumber;
                }

                if (!StringUtil.isEmptyOrNull(lineItem.contractLineItemNumber)) {
                    cs04 = "FJ";
                    cs05 = lineItem.contractLineItemNumber.trim();
                }
                cs15 = lineItem.unitPrice;
                break;
            case "527E":
                cs15 = lineItem.unitPrice;
                break;
            default:
                cs01 = "";
                cs03 = "";
                cs04 = "";
                cs05 = "";
                cs15 = "";
                break;
        }

        fillCsSegment(doc, cs01, cs03, cs04, cs05, cs15);
    }

    private boolean isPiid(Record225 lineItem) {
        boolean isPiid = false;
        if (lineItem.callNumber.length() >= 9 &&
            lineItem.callNumber.substring(8, 8 + 1).equalsIgnoreCase("F")) {
            isPiid = true;
        }

        return isPiid;
    }

    private void fillCsSegment(X12Document doc, String cs01, String cs03, String cs04, String cs05, String cs15) {
        X12Segment csSegment = x12DocumentManager.createSegment(EdiConstants.CS_SEGMENT);
        csSegment.setElementValue(1, cs01);
        csSegment.setElementValue(2, "");
        csSegment.setElementValue(3, cs03);
        csSegment.setElementValue(4, cs04);
        csSegment.setElementValue(5, cs05);
        csSegment.setElementValue(6, "");
        csSegment.setElementValue(7, "");
        csSegment.setElementValue(8, "");
        csSegment.setElementValue(9, "");
        csSegment.setElementValue(10, "");
        csSegment.setElementValue(11, "");
        csSegment.setElementValue(12, "");
        csSegment.setElementValue(13, "");
        csSegment.setElementValue(14, "");
        csSegment.setElementValue(15, cs15);

        csSegment.removeTrailingEmptyDataElements();
        doc.addSegment(csSegment);
    }

    private void fillN9Segment(X12Document doc,
                               MaterialDueInAndReceiptTranslationInfo translationInfo,
                               Record225 lineItem,
                               TranslationErrorUtility errorUtility) {
        String n901 = "";
        String n902 = "";
        String n907Component01 = "";
        String n907Component02 = "";

        if (!StringUtil.isEmptyOrNull(lineItem.purchaseCardAccountNumber)) {
            n901 = "11";
            n902 = lineItem.purchaseCardAccountNumber;
            if (!StringUtil.isEmptyOrNull(lineItem.purchaseCardCallNumber)) {
                n907Component01 = "5B";
                n907Component02 = lineItem.purchaseCardCallNumber;
            }
        }

        switch (StringUtil.safeToUppercase(translationInfo.record100.tradingPartnerCode)
            .substring(translationInfo.record100.tradingPartnerCode.length() - 4)) {
            case "527M":
                if (!lineItem.documentIdentifierCode.substring(0, 2).equalsIgnoreCase("D4")) {
                    n901 = "TN";
                    n902 = lineItem.documentNumber;
                } else if (!StringUtil.isEmptyOrNull(lineItem.purchaseCardAccountNumber)) {
                    n901 = "11";
                    n902 = lineItem.purchaseCardAccountNumber;
                    if (!StringUtil.isEmptyOrNull(lineItem.purchaseCardCallNumber)) {
                        n907Component01 = "5B";
                        n907Component02 = lineItem.purchaseCardCallNumber;
                    }
                }
                break;
            case "527D":
            case "527E":
            case "527V":
                n901 = "TN";
                n902 = lineItem.documentNumber;
                break;
            default:
                break;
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

    private void fillRcdSegment(X12Document doc,
                                Record225 lineItem,
                                int lineItemNumber,
                                TranslationErrorUtility errorUtility) {
        String ansiUom = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(lineItem.unitOfSaleCode);

        X12Segment rcdSegment = x12DocumentManager.createSegment(EdiConstants.RCD_SEGMENT);
        rcdSegment.setElementValue(1, Integer.toString(lineItemNumber, 10));
        rcdSegment.setElementValue(2, lineItem.quantity);
        rcdSegment.setElementValue(3, ansiUom);

        rcdSegment.removeTrailingEmptyDataElements();
        doc.addSegment(rcdSegment);
        ediValidationManager.validateRcdSegment(rcdSegment, errorUtility);
    }

    private void fillG62Segment(X12Document doc,
                                MaterialDueInAndReceiptTranslationInfo translationInfo,
                                Record225 lineItem,
                                TranslationErrorUtility errorUtility) {
        String g6201 = "";
        String g6202 = "";
        String g6203 = "";
        String g6204 = "";
        String g6205 = "";

        switch (StringUtil.safeToUppercase(translationInfo.record100.tradingPartnerCode)
            .substring(translationInfo.record100.tradingPartnerCode.length() - 4)) {
            case "527M":
                HashMap<String, String> g62Values = getG62ValuesFor527M(lineItem);
                g6201 = g62Values.get("g6201");
                g6202 = g62Values.get("g6202");
                g6203 = g62Values.get("g6203");
                g6204 = g62Values.get("g6204");
                g6205 = g62Values.get("g6205");
                break;
            case "527D":
                if (!StringUtil.isEmptyOrNull(lineItem.dateCreated)) {
                    g6201 = "BV";
                    g6202 = lineItem.dateCreated;
                }
                if (!StringUtil.isEmptyOrNull(lineItem.timeCreated)) {
                    g6203 = "W";
                    g6204 = lineItem.timeCreated;
                    g6205 = "LT";
                }
                break;
            case "527E":
            case "527V":
                if (!StringUtil.isEmptyOrNull(lineItem.dateCreated)) {
                    g6201 = "BV";
                    g6202 = lineItem.dateCreated;
                }
                break;
            default:
                break;
        }

        X12Segment g62Segment = x12DocumentManager.createSegment(EdiConstants.G62_SEGMENT);
        g62Segment.setElementValue(1, g6201);
        g62Segment.setElementValue(2, g6202);
        g62Segment.setElementValue(3, g6203);
        g62Segment.setElementValue(4, g6204);
        g62Segment.setElementValue(5, g6205);

        g62Segment.removeTrailingEmptyDataElements();
        doc.addSegment(g62Segment);
        ediValidationManager.validateG62Segment(g62Segment, errorUtility);
    }

    private HashMap<String, String> getG62ValuesFor527M(Record225 lineItem) {
        String g6201 = "";
        String g6202 = "";
        String g6203 = "";
        String g6204 = "";
        String g6205 = "";
        HashMap<String, String> returnValues = new HashMap<>();

        if (!StringUtil.isEmptyOrNull(lineItem.purchaseCardAccountNumber) ||
            lineItem.sourceOfSupplyCode.equalsIgnoreCase("DPV")) {
            g6201 = "BB";
            g6202 = lineItem.dateCreated;
            g6203 = "W";
            g6204 = lineItem.timeCreated;
            g6205 = "LT";
        } else if (lineItem.documentIdentifierCode.substring(0, 2).equalsIgnoreCase("D4") ||
            lineItem.documentIdentifierCode.substring(0, 2).equalsIgnoreCase("D6") &&
                (StringUtil.isEmptyOrNull((lineItem.purchaseCardAccountNumber)) &&
                    !lineItem.sourceOfSupplyCode.equalsIgnoreCase("DPV"))) {
            g6201 = "35";
            g6202 = lineItem.dateCreated;
            g6203 = "W";
            g6204 = lineItem.timeCreated;
            g6205 = "LT";
        }

        returnValues.put("g6201", g6201);
        returnValues.put("g6202", g6202);
        returnValues.put("g6203", g6203);
        returnValues.put("g6204", g6204);
        returnValues.put("g6205", g6205);

        return returnValues;
    }

    private void fillRcdN9Segment(X12Document doc, Record225 lineItem, TranslationErrorUtility errorUtility) {

        if (!StringUtil.isEmptyOrNull(lineItem.finalReceiptIndicator)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "FS");
            n9Segment.setElementValue(2, lineItem.finalReceiptIndicator);
            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }

        if (!StringUtil.isEmptyOrNull(lineItem.vendorReferenceNumber)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "VR");
            n9Segment.setElementValue(2, lineItem.vendorReferenceNumber);
            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }

        if (!StringUtil.isEmptyOrNull(lineItem.suffixCode)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "W8");
            n9Segment.setElementValue(2, lineItem.suffixCode);
            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }

        if (lineItem.documentIdentifierCode.substring(0, 2).equalsIgnoreCase("D4")) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "X9");
            n9Segment.setElementValue(2, lineItem.documentNumber);
            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }
    }

    private void fillAmtSegment(X12Document doc,
                                MaterialDueInAndReceiptTranslationInfo translationInfo,
                                Record225 lineItem,
                                TranslationErrorUtility errorUtility) {
        String amt01 = "";
        String amt02 = "";

        switch (StringUtil.safeToUppercase(translationInfo.record100.tradingPartnerCode)
            .substring(translationInfo.record100.tradingPartnerCode.length() - 4)) {
            case "527M":
                if ((lineItem.documentIdentifierCode.substring(0, 2).equalsIgnoreCase("D4") ||
                    lineItem.documentIdentifierCode.substring(0, 2).equalsIgnoreCase("D6")) &&
                    StringUtil.isEmptyOrNull(lineItem.purchaseCardAccountNumber) &&
                    !lineItem.sourceOfSupplyCode.equalsIgnoreCase("DPV")) {
                    amt01 = "LI";
                    amt02 = lineItem.totalAmount;
                } else if (!StringUtil.isEmptyOrNull(lineItem.purchaseCardAccountNumber) ||
                    lineItem.sourceOfSupplyCode.equalsIgnoreCase("DPV")) {
                    amt01 = "JJ";
                    amt02 = lineItem.totalAmount;
                }
                break;
            case "527D":
                break;
            case "527V":
                amt01 = "JJ";
                amt02 = lineItem.totalAmount;
                break;
            default:
                break;
        }

        X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
        amtSegment.setElementValue(1, amt01);
        amtSegment.setElementValue(2, amt02);
        amtSegment.removeTrailingEmptyDataElements();
        doc.addSegment(amtSegment);
        ediValidationManager.validateAmtSegment(amtSegment, errorUtility);
    }

    private void fillLmSegment(X12Document doc) {
        X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
        lmSegment.setElementValue(1, "DF");
        lmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lmSegment);
    }

    private void fillLqSegment(X12Document doc,
                               MaterialDueInAndReceiptTranslationInfo translationInfo,
                               Record225 lineItem) {
        String lq01 = "";
        String lq02 = "";
        String docType = StringUtil.safeToUppercase(translationInfo.record100.tradingPartnerCode)
            .substring(translationInfo.record100.tradingPartnerCode.length() - 4);

        if (StringUtil.safeToUppercase(translationInfo.record125.documentIdentifierCode).equalsIgnoreCase("DZK")) {
            lq01 = "0";
            lq02 = StringUtil.safeToUppercase(translationInfo.record125.documentIdentifierCode);
            setLqSegment(doc, lq01, lq02);
        }

        if (!StringUtil.isEmptyOrNull(lineItem.documentIdentifierCode)) {
            lq01 = "0";
            lq02 = lineItem.documentIdentifierCode;
            setLqSegment(doc, lq01, lq02);
        }

        switch (docType) {
            case "527M":
                setLqSegmentsFor527M(doc, lineItem);
                break;
            case "527D":
            case "527E":
                if (!StringUtil.isEmptyOrNull(lineItem.signalCode)) {
                    lq01 = "DE";
                    lq02 = lineItem.signalCode;
                    setLqSegment(doc, lq01, lq02);
                }
                break;
            default:
                break;
        }
    }

    private void setLqSegmentsFor527M(X12Document doc, Record225 lineItem) {
        String lq01 = "";
        String lq02 = "";

        if (!StringUtil.isEmptyOrNull(lineItem.projectCode)) {
            lq01 = "78";
            lq02 = lineItem.projectCode;
            setLqSegment(doc, lq01, lq02);
        }
        if (!StringUtil.isEmptyOrNull(lineItem.conditionCodeFrom)) {
            lq01 = "83";
            lq02 = lineItem.conditionCodeFrom;
            setLqSegment(doc, lq01, lq02);
        }
        if (!StringUtil.isEmptyOrNull(lineItem.purposeCode)) {
            lq01 = "99";
            lq02 = lineItem.purposeCode;
            setLqSegment(doc, lq01, lq02);
        }
        if (!StringUtil.isEmptyOrNull(lineItem.supplementalAddress)) {
            lq01 = "A9";
            lq02 = lineItem.supplementalAddress;
            setLqSegment(doc, lq01, lq02);
        }
        if (!StringUtil.isEmptyOrNull(lineItem.distributionCode)) {
            lq01 = "AK";
            lq02 = lineItem.distributionCode;
            setLqSegment(doc, lq01, lq02);
        }
        if (!StringUtil.isEmptyOrNull(lineItem.signalCode)) {
            lq01 = "DE";
            lq02 = lineItem.signalCode;
            setLqSegment(doc, lq01, lq02);
        }
    }

    private void setLqSegment(X12Document doc, String lq01, String lq02) {
        X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
        lqSegment.setElementValue(1, lq01);
        lqSegment.setElementValue(2, lq02);
        lqSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lqSegment);
    }

    private void fillLmN1Segment(X12Document doc, TranslationErrorUtility errorUtility) {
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
    }

    private void fillFa1Segment(X12Document doc,
                                MaterialDueInAndReceiptTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        String fa101 = "";
        String fa102 = "D340";
        String docType = StringUtil.safeToUppercase(translationInfo.record100.tradingPartnerCode)
            .substring(translationInfo.record100.tradingPartnerCode.length() - 4);

        if (translationInfo.record100.militaryServiceId.equalsIgnoreCase("DA")) {
            fa101 = "DZ";
        } else {
            fa101 = translationInfo.record100.militaryServiceId;
        }

        switch (docType) {
            case "527E":
            case "527V":
                if (translationInfo.record100.militaryServiceId.equalsIgnoreCase("DN")) {
                    fa101 = "DN";
                } else if (translationInfo.record100.militaryServiceId.equalsIgnoreCase("AF")) {
                    fa101 = "DY";
                } else if (translationInfo.record100.militaryServiceId.equalsIgnoreCase("DA")) {
                    fa101 = "DZ";
                } else {
                    fa101 = translationInfo.record100.militaryServiceId;
                }
                break;
            case "527D":
            case "527M":
                if (translationInfo.record100.militaryServiceId.equalsIgnoreCase("DA")) {
                    fa101 = "DZ";
                } else {
                    fa101 = translationInfo.record100.militaryServiceId;
                }
                break;
            default:
                break;
        }

        X12Segment fa1Segment = x12DocumentManager.createSegment(EdiConstants.FA1_SEGMENT);
        fa1Segment.setElementValue(1, fa101);
        fa1Segment.setElementValue(2, fa102);
        fa1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(fa1Segment);
        ediValidationManager.validateFa1Segment(fa1Segment, errorUtility);
    }

    private void fillFa2Segment(X12Document doc,
                                MaterialDueInAndReceiptTranslationInfo translationInfo,
                                Record225 lineItem,
                                TranslationErrorUtility errorUtility) {
        String fa201 = "";
        String fa202 = "";
        String docType = StringUtil.safeToUppercase(translationInfo.record100.tradingPartnerCode)
            .substring(translationInfo.record100.tradingPartnerCode.length() - 4);

        if (docType.equalsIgnoreCase("527M")) {
            if (!StringUtil.isEmptyOrNull(lineItem.fundCode)) {
                fa201 = "B5";
                fa202 = lineItem.fundCode;
                setFa2Segment(doc, fa201, fa202, errorUtility);
            }
            if (!StringUtil.isEmptyOrNull(lineItem.purchaseCardAccountNumber)) {
                fa201 = "18";
                fa202 = lineItem.billingOfficialAccountNumber;
                setFa2Segment(doc, fa201, fa202, errorUtility);
            }
        } else {
            if (!StringUtil.isEmptyOrNull(lineItem.fundCode)) {
                fa201 = "B5";
                fa202 = lineItem.fundCode;
                setFa2Segment(doc, fa201, fa202, errorUtility);
            }
        }
    }

    private void setFa2Segment(X12Document doc, String fa201, String fa202, TranslationErrorUtility errorUtility) {
        X12Segment fa2Segment = x12DocumentManager.createSegment(EdiConstants.FA2_SEGMENT);
        fa2Segment.setElementValue(1, fa201);
        fa2Segment.setElementValue(2, fa202);
        fa2Segment.removeTrailingEmptyDataElements();
        doc.addSegment(fa2Segment);
        ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
    }
}
