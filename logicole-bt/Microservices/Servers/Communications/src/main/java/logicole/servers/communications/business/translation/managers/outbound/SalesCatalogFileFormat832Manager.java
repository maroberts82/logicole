package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record232;
import logicole.servers.communications.business.translation.datamodel.SalesCatalogFileFormat832LineItem;
import logicole.servers.communications.business.translation.datamodel.SalesCatalogFileFormat832TranslationInfo;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.HashMap;
import java.util.Objects;

@ApplicationScoped
public class SalesCatalogFileFormat832Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private JSONUtil jsonUtil;

    private static final HashMap<String, String> typeItemIdLookup;
    static {
        typeItemIdLookup = new HashMap<>();
        typeItemIdLookup.put("HIBCC", "HI");
        typeItemIdLookup.put("ISBN", "IB");
        typeItemIdLookup.put("MFG/PN", "VP");
        typeItemIdLookup.put("NDC", "N4");
        typeItemIdLookup.put("NSN", "FS");
        typeItemIdLookup.put("UCC/EA", "UK");
        typeItemIdLookup.put("UPN", "UX");
        typeItemIdLookup.put("VCN", "VC");
        typeItemIdLookup.put("GTIN", "UK");
        typeItemIdLookup.put("LOC", "VC");
    }

    public LowLevelOutboundTranslationResponse translateEdi832(
        String dataElementSeparator,
        String componentElementSeparator,
        String segmentTerminator,
        SalesCatalogFileFormat832TranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_832,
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
            ediEnvelopeManager.fillGsSegment(doc, "SC", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_832);

            fillBctSegment(doc, translationInfo, errorUtility);
            fillN1Segment(doc, translationInfo, errorUtility);
            fillLinSegment(doc, translationInfo, errorUtility);
            fillCTTSegment(doc);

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

    private void fillBctSegment(X12Document doc,
                                SalesCatalogFileFormat832TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (Objects.nonNull(translationInfo.record130)
            && !StringUtil.isBlankOrNull(translationInfo.record130.transactionPurposeCode)) {
            String transactionPurposeCode = translationInfo.record130.transactionPurposeCode;
            X12Segment bctSegment = x12DocumentManager.createSegment(EdiConstants.BCT_SEGMENT);
            bctSegment.setElementValue(1, "CP");
            bctSegment.setElementValue(2, "");
            bctSegment.setElementValue(3, "");
            bctSegment.setElementValue(4, "");
            bctSegment.setElementValue(5, "");
            bctSegment.setElementValue(6, "");
            bctSegment.setElementValue(7, "");
            bctSegment.setElementValue(8, "");
            bctSegment.setElementValue(9, "");
            bctSegment.setElementValue(10, transactionPurposeCode);

            bctSegment.removeTrailingEmptyDataElements();
            doc.addSegment(bctSegment);
        } else {
            String scti;
            try {
                scti = jsonUtil.serialize(translationInfo);
            } catch (IOException e) {
                scti = null;
            }
            errorUtility.addTranslationError("Information for the BCT segment is missing",
                "BCT segment", "BCT10 - transportaion purpose code", scti);
        }
    }

    private void fillN1Segment(X12Document doc,
                               SalesCatalogFileFormat832TranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        String n101 = "";
        String n103 = "";
        String n104 = "";
        String transactionPurposeCode = "";
        if (Objects.nonNull(translationInfo.record130)) {
            if (!StringUtil.isBlankOrNull(translationInfo.record130.transactionPurposeCode)) {
                transactionPurposeCode = translationInfo.record130.transactionPurposeCode;
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);

                if (transactionPurposeCode.equalsIgnoreCase("00")) {
                    n101 = "40";
                    n103 = "10";
                    n104 = "SL4701";
                } else if (transactionPurposeCode.equalsIgnoreCase("77")) {
                    n101 = "40";
                    n103 = "10";
                    n104 = "SL4BSM";
                }

                n1Segment.setElementValue(1, n101);
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, n103);
                n1Segment.setElementValue(4, n104);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }

            fillN1ForTradingPartnerInformation(doc, translationInfo, errorUtility);

            if (!StringUtil.isBlankOrNull(translationInfo.record130.organizationId)) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "1Q");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, translationInfo.record130.organizationId);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }

            if (!StringUtil.isBlankOrNull(translationInfo.record130.routingIdentifierCode)) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "2N");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "M4");
                n1Segment.setElementValue(4, translationInfo.record130.routingIdentifierCode);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }
        } else {
            String scti;
            try {
                scti = jsonUtil.serialize(translationInfo);
            } catch (IOException e) {
                scti = null;
            }
            errorUtility.addTranslationError("Information for the N1 segment is missing",
                "N1 segment", " transportaion purpose code", scti);
        }
    }

    private void fillN1ForTradingPartnerInformation(X12Document doc,
                                                    SalesCatalogFileFormat832TranslationInfo translationInfo,
                                                    TranslationErrorUtility errorUtility) {

        if (Objects.nonNull(translationInfo.record112)) {
            if (!StringUtil.isBlankOrNull(translationInfo.record112.dmlssAppId)) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "41");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "1");
                n1Segment.setElementValue(4, translationInfo.record112.dmlssAppId);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }
        } else {
            String scti;
            try {
                scti = jsonUtil.serialize(translationInfo);
            } catch (IOException e) {
                scti = null;
            }
            errorUtility.addTranslationError("Information for the N1 segment is missing",
                "N1 segment", "Missing trading partner information", scti);
        }
    }

    private void fillLinSegment(X12Document doc,
                                SalesCatalogFileFormat832TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            X12Segment linSegment = x12DocumentManager.createSegment(EdiConstants.LIN_SEGMENT);
            SalesCatalogFileFormat832LineItem lineItem = translationInfo.lineItems.get(i);
            String lin01 = lineItem.record230.updateType;
            String lin02 = "CB";
            String lin03 = lineItem.record230.itemId;
            String lin04 = "";
            String lin05 = getConditionalMapping(lineItem.record230.vendorItemNumber, "None");
            String lin06 = "MG";
            String lin07 = getConditionalMapping(lineItem.record230.manufacturerPartNumber, "None");
            String lin08 = "CR";
            String lin09 = getConditionalMapping(lineItem.record230.dapaNumber, "None");
            String lin10 = "CG";
            String lin11 = getConditionalMapping(lineItem.record230.elementOfResourceCode, "None");
            String lin12 = "IN";
            String lin13 = getConditionalMapping(lineItem.record230.oldItemId, "None");

            if (!StringUtil.isBlankOrNull(lineItem.record230.typeItemId)) {
                String itemIdKey = lineItem.record230.typeItemId;
                if (typeItemIdLookup.containsKey(itemIdKey)) {
                    lin04 = typeItemIdLookup.get(itemIdKey);
                } else {
                    lin04 = itemIdKey;
                }
            } else {
                lin04 = "VC";
            }

            linSegment.setElementValue(1, lin01);
            linSegment.setElementValue(2, lin02);
            linSegment.setElementValue(3, lin03);
            linSegment.setElementValue(4, lin04);
            linSegment.setElementValue(5, lin05);
            linSegment.setElementValue(6, lin06);
            linSegment.setElementValue(7, lin07);
            linSegment.setElementValue(8, lin08);
            linSegment.setElementValue(9, lin09);
            linSegment.setElementValue(10, lin10);
            linSegment.setElementValue(11, lin11);
            linSegment.setElementValue(12, lin12);
            linSegment.setElementValue(13, lin13);

            linSegment.removeTrailingEmptyDataElements();
            doc.addSegment(linSegment);
            ediValidationManager.validateLinSegment(linSegment, errorUtility);

            fillPidSegment(doc, lineItem);
            fillCtpSegment(doc, lineItem, errorUtility);
            fillLinN1Segment(doc, lineItem, errorUtility);
            fillDtmSegment(doc, lineItem, errorUtility);
            fillLmSegment(doc, lineItem, errorUtility);
            fillN9Segment(doc, lineItem, errorUtility);
        }
    }

    private void fillPidSegment(X12Document doc,
                                SalesCatalogFileFormat832LineItem lineItem) {
        X12Segment pidSegment = x12DocumentManager.createSegment(EdiConstants.PID_SEGMENT);
        String pid01 = "";
        String pid02 = "";
        String pid03 = "";
        String pid04 = "";
        String pid05 = "";

        if (!StringUtil.isBlankOrNull(lineItem.record230.shortItemDescription)) {
            pid01 = "F";
            pid02 = "08";
            pid05 = lineItem.record230.shortItemDescription;
        }

        pidSegment.setElementValue(1, pid01);
        pidSegment.setElementValue(2, pid02);
        pidSegment.setElementValue(3, pid03);
        pidSegment.setElementValue(4, pid04);
        pidSegment.setElementValue(5, pid05);

        pidSegment.removeTrailingEmptyDataElements();
        doc.addSegment(pidSegment);
    }

    private void fillCtpSegment(X12Document doc,
                                SalesCatalogFileFormat832LineItem lineItem,
                                TranslationErrorUtility errorUtility) {
        if (Objects.nonNull(lineItem.record232s)) {
            for (int i = 0; i < lineItem.record232s.size(); i++) {
                Record232 record232 = lineItem.record232s.get(i);

                if (Objects.nonNull(record232)) {
                    X12Segment ctpSegment = x12DocumentManager.createSegment(EdiConstants.CTP_SEGMENT);
                    String ctp01 = "";
                    String ctp02 = "";
                    String ctp03 = record232.unitPrice;     // should already be converted to edi currency by convertEdiCurrency method
                    String ctp04 = record232.ratio;         // should already be converted to edi by convertToEdiQuantity method
                    String ctp05 = "";

                    if (!StringUtil.isBlankOrNull(record232.contractTypeCode)) {
                        ctp02 = record232.contractTypeCode;
                    }

                    if (!StringUtil.isBlankOrNull(record232.unitOfSaleCode)) {
                        ctp05 = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(record232.unitOfSaleCode);
                    }

                    ctpSegment.setElementValue(1, ctp01);
                    ctpSegment.setElementValue(2, ctp02);
                    ctpSegment.setElementValue(3, ctp03);
                    ctpSegment.setElementValue(4, ctp04);
                    ctpSegment.setElementValue(5, ctp05);
                    ctpSegment.setElementValue(6, "");
                    ctpSegment.setElementValue(7, "");
                    ctpSegment.setElementValue(8, "");
                    ctpSegment.setElementValue(9, "");
                    ctpSegment.setElementValue(10, record232.unitOfSaleGroupNumber);

                    ctpSegment.removeTrailingEmptyDataElements();
                    doc.addSegment(ctpSegment);
                    ediValidationManager.validateCtpSegment(ctpSegment, errorUtility);
                }
            }
        }
    }

    private void fillLinN1Segment(X12Document doc,
                                  SalesCatalogFileFormat832LineItem lineItem,
                                  TranslationErrorUtility errorUtility) {
        X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
        String n101 = "MF";
        String n102 = "UNKNOWN";

        if (!StringUtil.isBlankOrNull(lineItem.record230.manufacturerName)) {
            n102 = lineItem.record230.manufacturerName;
        }

        n1Segment.setElementValue(1, n101);
        n1Segment.setElementValue(2, n102);

        n1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n1Segment);
        ediValidationManager.validateN1Segment(n1Segment, errorUtility);
    }

    private void fillDtmSegment(X12Document doc,
                                SalesCatalogFileFormat832LineItem lineItem,
                                TranslationErrorUtility errorUtility) {
        X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
        if (!StringUtil.isBlankOrNull(lineItem.record230.createdDate)) {
            dtmSegment.setElementValue(1, "097");
            dtmSegment.setElementValue(2, lineItem.record230.createdDate);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }

    private void fillLmSegment(X12Document doc,
                               SalesCatalogFileFormat832LineItem lineItem,
                               TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(lineItem.record230.preciousMetalsIndicator)
            || !StringUtil.isBlankOrNull(lineItem.record230.acquisitionAdviceCode)
            || !StringUtil.isBlankOrNull(lineItem.record230.controlledItemInventoryCode)
            || !StringUtil.isBlankOrNull(lineItem.record230.demilCode)) {
            X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
            lmSegment.setElementValue(1, "DF");

            lmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lmSegment);

            fillLqSegments(doc, lineItem, errorUtility);
        }
    }

    private void fillLqSegments(X12Document doc,
                                SalesCatalogFileFormat832LineItem lineItem,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(lineItem.record230.preciousMetalsIndicator)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "90");
            lqSegment.setElementValue(2, lineItem.record230.preciousMetalsIndicator);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(lineItem.record230.acquisitionAdviceCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "AD");
            lqSegment.setElementValue(2, lineItem.record230.acquisitionAdviceCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(lineItem.record230.controlledItemInventoryCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "EQ");
            lqSegment.setElementValue(2, lineItem.record230.controlledItemInventoryCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(lineItem.record230.demilCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "FD");
            lqSegment.setElementValue(2, lineItem.record230.demilCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillN9Segment(X12Document doc,
                               SalesCatalogFileFormat832LineItem lineItem,
                               TranslationErrorUtility errorUtility) {
        X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
        n9Segment.setElementValue(1,
            getConditionalMapping(lineItem.record230.sourceOfSupplyTypeCode, "", "VE"));
        n9Segment.setElementValue(2, getConditionalMapping(lineItem.record230.sourceOfSupplyTypeCode, ""));

        n9Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n9Segment);
        ediValidationManager.validateN9Segment(n9Segment, errorUtility);
    }

    private void fillCTTSegment(X12Document doc) {
        String numLinSegments = Integer.toString(doc.findSegmentsBySegmentId(EdiConstants.LIN_SEGMENT).size());
        X12Segment cttSegment = x12DocumentManager.createSegment(EdiConstants.CTT_SEGMENT);
        cttSegment.setElementValue(1, numLinSegments);
        cttSegment.removeTrailingEmptyDataElements();
        doc.addSegment(cttSegment);
    }

    private String getConditionalMapping(String valueToTest, String valueToUseIfMissing) {
        return StringUtil.isBlankOrNull(valueToTest) ? valueToUseIfMissing : valueToTest;
    }

    private String getConditionalMapping(String valueToTest, String valueToUseIfMissing, String overrideValue) {
        return StringUtil.isBlankOrNull(valueToTest) ? valueToUseIfMissing : overrideValue;
    }
}
