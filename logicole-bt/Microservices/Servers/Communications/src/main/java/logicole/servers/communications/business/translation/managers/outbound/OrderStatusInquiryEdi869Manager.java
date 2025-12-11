package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.OrderStatusInquiryEdi869TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.Record235;
import logicole.servers.communications.business.translation.datamodel.Record245;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.MilitaryServiceManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class OrderStatusInquiryEdi869Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private MilitaryServiceManager militaryServiceManager;

    public LowLevelOutboundTranslationResponse translateEdi869OrderStatusInquiry(
        String dataElementSeparator,
        String componentElementSeparator,
        String segmentTerminator,
        OrderStatusInquiryEdi869TranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_869,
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
            ediEnvelopeManager.fillGsSegment(doc, "RS", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_869);

            fillBsiSegment(doc, translationInfo, errorUtility);
            int hlCount = fillHeaderHlSegment(doc, translationInfo, errorUtility);
            fillHlSegment(doc, translationInfo, hlCount, errorUtility);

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

    private void fillBsiSegment(X12Document doc,
                                OrderStatusInquiryEdi869TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        final String bsiSegmentString = "BSI segment";
        final String transactionPurposeCode = determineTransactionPurposeCode(translationInfo);
        String dic1To2 = "";

        if (!StringUtil.isBlankOrNull(translationInfo.record125.documentIdentifierCode)) {
            dic1To2 = translationInfo.record125.documentIdentifierCode.substring(0, 2);
        } else {
            errorUtility.addTranslationError(
                    "Document Identifier Code is missing but is required for the BSI segment",
                    bsiSegmentString, "BSI08", "");
        }

        if (!StringUtil.isBlankOrNull(transactionPurposeCode)) {
            if (translationInfo.record100.tradingPartnerCode.contains("869F")) {
                fill869FBsiSegment(doc, transactionPurposeCode, dic1To2, errorUtility);
            } else if (translationInfo.record100.tradingPartnerCode.contains("869A")) {
                fill869ABsiSegment(doc, transactionPurposeCode, dic1To2, errorUtility);
            } else {
                if (StringUtil.safeEquals(dic1To2, "AC") || StringUtil.safeEquals(dic1To2, "AK")) {
                    X12Segment bsiSegment = x12DocumentManager.createSegment(EdiConstants.BSI_SEGMENT);
                    bsiSegment.setElementValue(1, "Z");
                    bsiSegment.setElementValue(2, x12DateProcessor.getEightDigitX12DateValue());
                    bsiSegment.setElementValue(3, "PP");
                    bsiSegment.setElementValue(4, "");
                    bsiSegment.setElementValue(5, "");
                    bsiSegment.setElementValue(6, x12DateProcessor.getFourDigitX12TimeFormat());
                    bsiSegment.setElementValue(7, transactionPurposeCode);
                    bsiSegment.setElementValue(8, "AC");

                    bsiSegment.removeTrailingEmptyDataElements();
                    doc.addSegment(bsiSegment);
                    ediValidationManager.validateBsiSegment(bsiSegment, errorUtility);
                } else {
                    errorUtility.addTranslationError(
                            String.format("Document Identifier Code (%s) is incorrect for 869C", dic1To2),
                            bsiSegmentString, "document identifier code", "");
                }
            }
        } else {
            errorUtility.addTranslationError(
                    "Transaction Purpose Code is missing but is required for the BSI segment",
                    bsiSegmentString, "BSI07", "");
        }
    }

    private void fill869ABsiSegment(X12Document doc,
                                    String transactionPurposeCode,
                                    String dic1To2,
                                    TranslationErrorUtility errorUtility) {
        X12Segment bsiSegment = x12DocumentManager.createSegment(EdiConstants.BSI_SEGMENT);
        bsiSegment.setElementValue(1, "Z");
        bsiSegment.setElementValue(2, x12DateProcessor.getEightDigitX12DateValue());
        bsiSegment.setElementValue(3, "PO");
        bsiSegment.setElementValue(4, "");
        bsiSegment.setElementValue(5, "");
        bsiSegment.setElementValue(6, x12DateProcessor.getFourDigitX12TimeFormat());
        bsiSegment.setElementValue(7, transactionPurposeCode);
        bsiSegment.setElementValue(8, dic1To2);

        bsiSegment.removeTrailingEmptyDataElements();
        doc.addSegment(bsiSegment);
        ediValidationManager.validateBsiSegment(bsiSegment, errorUtility);
    }

    private void fill869FBsiSegment(X12Document doc,
                                    String transactionPurposeCode,
                                    String dic1To2,
                                    TranslationErrorUtility errorUtility) {
        if (StringUtil.safeEquals(dic1To2, "AT")) {
            X12Segment bsiSegment = x12DocumentManager.createSegment(EdiConstants.BSI_SEGMENT);
            bsiSegment.setElementValue(1, "Z");
            bsiSegment.setElementValue(2, x12DateProcessor.getEightDigitX12DateValue());
            bsiSegment.setElementValue(3, "PO");
            bsiSegment.setElementValue(4, "");
            bsiSegment.setElementValue(5, "");
            bsiSegment.setElementValue(6, x12DateProcessor.getFourDigitX12TimeFormat());
            bsiSegment.setElementValue(7, transactionPurposeCode);
            bsiSegment.setElementValue(8, "IN");

            bsiSegment.removeTrailingEmptyDataElements();
            doc.addSegment(bsiSegment);
            ediValidationManager.validateBsiSegment(bsiSegment, errorUtility);
        } else {
            errorUtility.addTranslationError(
                    String.format("Document Identifier Code (%s) is incorrect for 869F", dic1To2),
                    "BSI segment", "document identifier code", "");
        }
    }

    private String determineTransactionPurposeCode(OrderStatusInquiryEdi869TranslationInfo translationInfo) {
        String transactionPurposeCode;

        if (!StringUtil.isBlankOrNull(translationInfo.record125.transactionPurposeCode)) {
            transactionPurposeCode = translationInfo.record125.transactionPurposeCode;
        } else {
            if (Boolean.TRUE.equals(translationInfo.isSap)) {
                transactionPurposeCode = "00";
            } else {
                transactionPurposeCode = "77";
            }
        }

        return transactionPurposeCode;
    }

    private int fillHeaderHlSegment(X12Document doc,
                                     OrderStatusInquiryEdi869TranslationInfo translationInfo,
                                     TranslationErrorUtility errorUtility) {
        int hlCount = 0;
        if (!StringUtil.isBlankOrNull(translationInfo.record125.organizationId)) {
            X12Segment hlSegment = x12DocumentManager.createSegment(EdiConstants.HL_SEGMENT);
            hlSegment.setElementValue(1, Integer.toString(++hlCount));
            hlSegment.setElementValue(2, "");
            hlSegment.setElementValue(3, "V");

            hlSegment.removeTrailingEmptyDataElements();
            doc.addSegment(hlSegment);
            ediValidationManager.validateHlSegment(hlSegment, errorUtility);

            fillHeaderHlN1Segment(doc, translationInfo, errorUtility);
        } else {
            // NOTE: Putting the error here and associating it to the N1 segment since that is where the
            //       organizationId value is used. If the organization id is missing the N1 segment cannot be
            //       written and is a format fail.
            errorUtility.addTranslationError("Organization/customer Id data element is missing",
                    "N1 segment", "N104",
                    "");
        }


        return hlCount;
    }

    private void fillHeaderHlN1Segment(X12Document doc,
                                       OrderStatusInquiryEdi869TranslationInfo translationInfo,
                                       TranslationErrorUtility errorUtility) {
        X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
        n1Segment.setElementValue(1, "OB");
        n1Segment.setElementValue(2, "");
        n1Segment.setElementValue(3, "10");
        n1Segment.setElementValue(4, translationInfo.record125.organizationId);
        n1Segment.setElementValue(5, "");
        n1Segment.setElementValue(6, "FR");

        n1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n1Segment);
        ediValidationManager.validateN1Segment(n1Segment, errorUtility);
    }

    private void fillHlSegment(X12Document doc,
                               OrderStatusInquiryEdi869TranslationInfo translationInfo,
                               int hlCount,
                               TranslationErrorUtility errorUtility) {
        // This is used by 869A, 869C and 869F
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record225 record225 = translationInfo.lineItems.get(i).record225;
            Record235 record235 = translationInfo.lineItems.get(i).record235;
            Record245 record245 = translationInfo.lineItems.get(i).record245;

            if (!StringUtil.isBlankOrNull(record225.documentIdentifierCode)) {
                X12Segment hlSegment = x12DocumentManager.createSegment(EdiConstants.HL_SEGMENT);
                hlSegment.setElementValue(1, Integer.toString(++hlCount));
                hlSegment.setElementValue(2, "1");
                hlSegment.setElementValue(3, "W");

                hlSegment.removeTrailingEmptyDataElements();
                doc.addSegment(hlSegment);
                ediValidationManager.validateHlSegment(hlSegment, errorUtility);
            }

            fillDtmSegment(doc, translationInfo, record225, errorUtility);
            fillLinSegment(doc, record225, record235, record245, translationInfo.record100, errorUtility);
            fillQtySegment(doc, record225, translationInfo.record100, errorUtility);
            fillRefSegments(doc, record225, translationInfo.record100, errorUtility);
            fillN1Segments(doc, translationInfo, record225, errorUtility);
            fillLmSegment(doc, record225, translationInfo.record100, errorUtility);
            fillFa1Segment(doc, translationInfo, errorUtility);
            fillFa2Segment(doc, record225, errorUtility);
        }
    }

    private void fillDtmSegment(X12Document doc,
                                OrderStatusInquiryEdi869TranslationInfo translationInfo,
                                Record225 record225,
                                TranslationErrorUtility errorUtility) {
        // DTM segment is not used for 869A
        if (translationInfo.record100.tradingPartnerCode.contains("869C")) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "097");
            dtmSegment.setElementValue(2, x12DateProcessor.getEightDigitX12DateValue());

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        } else if (translationInfo.record100.tradingPartnerCode.contains("869F")
            && !StringUtil.isBlankOrNull(record225.requiredDeliveryDate)) {
                X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
                dtmSegment.setElementValue(1, "996");
                dtmSegment.setElementValue(2, record225.requiredDeliveryDate);

                dtmSegment.removeTrailingEmptyDataElements();
                doc.addSegment(dtmSegment);
                ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }

    private void fillLinSegment(X12Document doc,
                                Record225 record225,
                                Record235 record235,
                                Record245 record245,
                                Record100 record100,
                                TranslationErrorUtility errorUtility) {
        if (record100.tradingPartnerCode.contains("869F")) {
            HashMap<String, String> keyDataMap;
            String lin02 = "";
            String lin03 = "";
            String lin04 = "";
            String lin05 = "";
            String lin06 = "";
            String lin07 = "";
            String lin08 = "";
            String lin09 = "";
            String lin10 = "";
            String lin11 = "";

            if (Objects.nonNull(record245)) {
                keyDataMap = getLinPair("CN", record245.longItemDescriptionPart1);
                lin02 = keyDataMap.get("key");
                lin03 = keyDataMap.get("data");

                keyDataMap = getLinPair("CN", record245.longItemDescriptionPart2);
                lin04 = keyDataMap.get("key");
                lin05 = keyDataMap.get("data");

                keyDataMap = getLinPair("CN", record245.longItemDescriptionPart3);
                lin06 = keyDataMap.get("key");
                lin07 = keyDataMap.get("data");

                keyDataMap = getLinPair("CN", record245.longItemDescriptionPart4);
                lin08 = keyDataMap.get("key");
                lin09 = keyDataMap.get("data");

                if (Objects.nonNull(record235)) {
                    keyDataMap = getLinPair("VN", record235.vendorId);
                    lin10 = keyDataMap.get("key");
                    lin11 = keyDataMap.get("data");
                }

                X12Segment linSegment = x12DocumentManager.createSegment(EdiConstants.LIN_SEGMENT);
                linSegment.setElementValue(1, "");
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

                linSegment.removeTrailingEmptyDataElements();
                doc.addSegment(linSegment);
                ediValidationManager.validateLinSegment(linSegment, errorUtility);
            }
        } else {
            // Same for 869A and 869C
            if (!StringUtil.isBlankOrNull(record225.vendorReferenceNumber)) {
                String itemId = record225.vendorReferenceNumber.length() > 13
                    ? record225.vendorReferenceNumber.substring(0, 13)
                    : record225.vendorReferenceNumber;
                X12Segment linSegment = x12DocumentManager.createSegment(EdiConstants.LIN_SEGMENT);
                linSegment.setElementValue(1, "");
                linSegment.setElementValue(2, "FS");
                linSegment.setElementValue(3, itemId);

                linSegment.removeTrailingEmptyDataElements();
                doc.addSegment(linSegment);
                ediValidationManager.validateLinSegment(linSegment, errorUtility);
            }
        }
    }

    private HashMap<String, String> getLinPair(String pairKey, String pairData) {
        HashMap<String, String> map = new HashMap<>();

        if (!StringUtil.isBlankOrNull(pairData)) {
            map.put("key", pairKey);
            map.put("data", pairData);
        } else {
            map.put("key", "");
            map.put("data", "");
        }

        return map;
    }

    private void fillQtySegment(X12Document doc,
                                Record225 record225,
                                Record100 record100,
                                TranslationErrorUtility errorUtility) {
        String dic = record225.documentIdentifierCode;
        String qty01 = "";
        String unitOfSale = record225.unitOfSaleCode;
        String qty03 = "";
        String qty02 = "";

        if (!StringUtil.isBlankOrNull(unitOfSale)) {
            qty03 = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(unitOfSale);
        }

        if (record100.tradingPartnerCode.contains("869A")) {
            if (!StringUtil.isBlankOrNull(dic)) {
                if (StringUtil.safeEquals(dic, "AFC")) {
                    qty01 = "AB";
                } else {
                    qty01 = "01";
                }
            }

            if (!StringUtil.isBlankOrNull(record225.quantity) && !StringUtil.isBlankOrNull(dic)) {
                qty02 = record225.quantity;
            }
        }

        if (record100.tradingPartnerCode.contains("869C") && !StringUtil.isBlankOrNull(record225.quantity)) {
            qty01 = "QC";
            qty02 = record225.quantity;
        }

        if (record100.tradingPartnerCode.contains("869F") && !StringUtil.isBlankOrNull(record225.quantity)) {
            qty01 = "01";
            qty02 = record225.quantity;
        }

        X12Segment qtySegment = x12DocumentManager.createSegment(EdiConstants.QTY_SEGMENT);
        qtySegment.setElementValue(1, qty01);
        qtySegment.setElementValue(2, qty02);
        qtySegment.setElementValue(3, qty03);

        qtySegment.removeTrailingEmptyDataElements();
        doc.addSegment(qtySegment);
        ediValidationManager.validateQtySegment(qtySegment, errorUtility);
    }

    private void fillRefSegments(X12Document doc,
                                 Record225 record225,
                                 Record100 record100,
                                 TranslationErrorUtility errorUtility) {
        // Same for 869A and 869C and 869F
        if (!StringUtil.isBlankOrNull(record225.documentNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "TN");
            refSegment.setElementValue(2, record225.documentNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        // used only by 869F
        if (record100.tradingPartnerCode.contains("869F")
            && !StringUtil.isBlankOrNull(record225.vendorReferenceNumber)) {
                String itemId1To13 = record225.vendorReferenceNumber.length() >= 13
                    ? record225.vendorReferenceNumber.substring(0, 13)
                    : record225.vendorReferenceNumber;
                X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
                refSegment.setElementValue(1, "NS");
                refSegment.setElementValue(2, itemId1To13);

                refSegment.removeTrailingEmptyDataElements();
                doc.addSegment(refSegment);
                ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }

    private void fillN1Segments(X12Document doc,
                                OrderStatusInquiryEdi869TranslationInfo translationInfo,
                                Record225 record225,
                                TranslationErrorUtility errorUtility) {
        if (translationInfo.record100.tradingPartnerCode.contains("869A")) {
            if (!StringUtil.isBlankOrNull(record225.routingIdentifierCode)) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "Z8");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "M4");
                n1Segment.setElementValue(4, record225.routingIdentifierCode);
                n1Segment.setElementValue(5, "");
                n1Segment.setElementValue(6, "TO");

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }

            fill869AN1SegmentForDocNum(doc, record225, errorUtility);
        } else if (translationInfo.record100.tradingPartnerCode.contains("869C")) {
            fill869CN1Segments(doc, record225, errorUtility);
        } else {
            fill869FN1Segments(doc, translationInfo.record125, record225, errorUtility);
        }
    }

    private void fill869AN1SegmentForDocNum(X12Document doc, Record225 record225,TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.documentNumber)
                && record225.documentNumber.length() >= 6) {
            String docNum = record225.documentNumber.substring(0, 6);
            String mscd = record225.mediaStatusCode;
            if (!StringUtil.safeEquals(mscd, "4")
                    && !StringUtil.safeEquals(mscd, "D")
                    && !StringUtil.safeEquals(mscd, "M")
                    && !StringUtil.safeEquals(mscd, "U")) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "Z1");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, docNum);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }
        }
    }

    private void fill869FN1Segments(X12Document doc,
                                    Record125 record125,
                                    Record225 record225,
                                    TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.routingIdentifierCode)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "Z8");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "M4");
            n1Segment.setElementValue(4, record225.routingIdentifierCode);
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "TO");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

        String signalCode = record225.signalCode;

        if (StringUtil.safeEquals(signalCode, "B")
            || StringUtil.safeEquals(signalCode, "C")
            || StringUtil.safeEquals(signalCode, "D")) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "ST");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, record125.organizationId);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        } else if (StringUtil.safeEquals(signalCode, "J")) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "BT");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, record125.organizationId);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        } else if (StringUtil.safeEquals(signalCode, "A")) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "BS");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, record125.organizationId);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

        fill869FN1Segments(doc, record225, errorUtility);
    }

    private void fill869FN1Segments(X12Document doc,
                                    Record225 record225,
                                    TranslationErrorUtility errorUtility) {
        String signalCode = record225.signalCode;
        if (!StringUtil.isBlankOrNull(record225.supplementalAddress)) {
            if (StringUtil.safeEquals(signalCode, "J")
                || StringUtil.safeEquals(signalCode, "L")
                || StringUtil.safeEquals(signalCode, "M")) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "ST");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, record225.supplementalAddress);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            } else if (StringUtil.safeEquals(signalCode, "B")) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "BT");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, record225.supplementalAddress);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            } else if (StringUtil.safeEquals(signalCode, "K")) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "BS");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, record225.supplementalAddress);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }
        }
    }

    private void fill869CN1Segments(X12Document doc,
                                    Record225 record225,
                                    TranslationErrorUtility errorUtility) {
        List<String> docNumMediaStatusCodeList = Arrays.asList("2,3,A,B,C,F,G,J,K,L,P,S,T,Z".split(","));
        List<String> suppAddrMediaStatusCodeList = Arrays.asList("4,5,D,E,H,M,N,Q,U,V".split(","));

        String ric = record225.routingIdentifierCode;
        String docNum = record225.documentNumber;
        String mediaStatusCode = record225.mediaStatusCode;
        String docNum1To6 = docNum.length() >= 6 ? docNum.substring(0, 6) : docNum;
        String supplementalAddress = record225.supplementalAddress;

        if (!StringUtil.isBlankOrNull(ric)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "Z4");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "M4");
            n1Segment.setElementValue(4, ric);
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "TO");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(mediaStatusCode)) {
            if (!StringUtil.isBlankOrNull(docNum1To6)
            && docNumMediaStatusCodeList.contains(mediaStatusCode)) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "Z1");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, docNum1To6);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }

            if (suppAddrMediaStatusCodeList.contains(mediaStatusCode)
                && !StringUtil.isBlankOrNull(supplementalAddress)) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "Z1");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, supplementalAddress);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }
        }
    }

    private void fillLmSegment(X12Document doc,
                               Record225 record225,
                               Record100 record100,
                               TranslationErrorUtility errorUtility) {
        // Used by 869A and 869C and 869F
        X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
        lmSegment.setElementValue(1, "DF");

        lmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lmSegment);

        if (record100.tradingPartnerCode.contains("869F")) {
            fillLqSegmentsFor869F(doc, record225, errorUtility);
        } else {
            fillLqSegmentsFor869AAnd869C(doc, record225, record100, errorUtility);
        }
    }

    private void fillLqSegmentsFor869F(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.documentIdentifierCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "0");
            lqSegment.setElementValue(2, record225.documentIdentifierCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.demandCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "74");
            lqSegment.setElementValue(2, record225.demandCode);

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

        if (!StringUtil.isBlankOrNull(record225.priorityCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "79");
            lqSegment.setElementValue(2, record225.priorityCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.adviceCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "80");
            lqSegment.setElementValue(2, record225.adviceCode);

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

        if (!StringUtil.isBlankOrNull(record225.signalCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "DE");
            lqSegment.setElementValue(2, record225.signalCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.mediaStatusCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "DF");
            lqSegment.setElementValue(2, record225.mediaStatusCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.distributionCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "AK");
            lqSegment.setElementValue(2, record225.distributionCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.cognizanceCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "COG");
            lqSegment.setElementValue(2, record225.cognizanceCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLqSegmentsFor869AAnd869C(X12Document doc,
                                              Record225 record225,
                                              Record100 record100,
                                              TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.documentIdentifierCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "0");
            lqSegment.setElementValue(2, record225.documentIdentifierCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.priorityCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "79");
            lqSegment.setElementValue(2, record225.priorityCode);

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

        if (!StringUtil.isBlankOrNull(record225.distributionCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "AK");
            lqSegment.setElementValue(2, record225.distributionCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.cognizanceCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "COG");
            lqSegment.setElementValue(2, record225.cognizanceCode);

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

        if (!StringUtil.isBlankOrNull(record225.mediaStatusCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "DF");
            lqSegment.setElementValue(2, record225.mediaStatusCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (record100.tradingPartnerCode.contains("869C") && !StringUtil.isBlankOrNull(record225.adviceCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "80");
            lqSegment.setElementValue(2, record225.adviceCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillFa1Segment(X12Document doc,
                                OrderStatusInquiryEdi869TranslationInfo translationInfo,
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

