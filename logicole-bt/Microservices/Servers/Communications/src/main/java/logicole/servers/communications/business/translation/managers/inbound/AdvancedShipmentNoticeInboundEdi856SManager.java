package logicole.servers.communications.business.translation.managers.inbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.TranslationError;
import logicole.servers.communications.business.translation.datamodel.inbound.AdvanceShippingNoticeEdi856;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.ModeOfShipmentManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.regex.Pattern;

@ApplicationScoped
public class AdvancedShipmentNoticeInboundEdi856SManager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private ModeOfShipmentManager modeOfShipmentManager;

    public LowLevelInboundTranslationResponse translateInboundAdvancedShippingNotice(String ediDocument) {
        X12Document doc = null;
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();
        DriverVariables driverVariables = new DriverVariables();

        doc = x12DocumentManager.parseX12Document(ediDocument);
        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());

        try {
            List<X12Segment> segments = doc.findSegmentsBySegmentId(EdiConstants.ST_SEGMENT);
            X12Segment stSegment = segments.get(0);
            String documentIdCode = stSegment.lookupElement("ST01");

            if (!StringUtil.safeEquals(documentIdCode, EdiConstants.DOCUMENT_TYPE_856)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("EDI document type is incorrect. Expected %s, got %s.",
                    EdiConstants.DOCUMENT_TYPE_856, documentIdCode);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "ST01";
                errorUtility.getTranslationErrors().add(error);
            } else {
                initializeDriverVariables(doc, driverVariables, errorUtility);
                int firstHlWSegmentIndex = findFirstHlWSegmentIndex(doc);

                if (firstHlWSegmentIndex >= 0) {
                    processHlWLoop(doc, driverVariables, firstHlWSegmentIndex, response, errorUtility);
                }
            }
        } catch (ApplicationException ioe) {
            TranslationError error = new TranslationError();
            error.errorMessage = String.format("Could not parse EDI %s Advanced Shipment Notice document: %s",
                EdiConstants.DOCUMENT_TYPE_856, ioe.getMessage());
            error.location = "0";
            error.originalData = ediDocument;
            error.valueInError = "";
            errorUtility.getTranslationErrors().add(error);
        }

        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    private void processHlWLoop(X12Document doc,
                                DriverVariables driverVariables,
                                int firstHlWSegmentIndex,
                                LowLevelInboundTranslationResponse response,
                                TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();
        AdvanceShippingNoticeEdi856 currentNotice = null;

        for (int idx = firstHlWSegmentIndex; idx < segments.size(); idx++) {
            String segmentName = segments.get(idx).getSegmentName();

            switch (segmentName) {
                case  EdiConstants.HL_SEGMENT:
                    X12Segment hlSegment = segments.get(idx);
                    if (StringUtil.safeEquals(hlSegment.lookupElement("HL03"), "W")) {
                        ediValidationManager.validateHlSegment(hlSegment, errorUtility);
                        if (currentNotice != null) {
                            response.translationResults.add(currentNotice);
                        }
                        currentNotice = new AdvanceShippingNoticeEdi856();
                        currentNotice.documentIdentifierCode = EdiConstants.DOCUMENT_TYPE_856;
                        currentNotice.routingIdentifierCode = driverVariables.ric;
                    }
                    break;
                case  EdiConstants.LIN_SEGMENT:
                    X12Segment linSegment = segments.get(idx);
                    ediValidationManager.validateLinSegment(linSegment, errorUtility);
                    processLinSegment(currentNotice, linSegment);
                    break;
                case EdiConstants.SN1_SEGMENT:
                    X12Segment sn1Segment = segments.get(idx);
                    ediValidationManager.validateSn1Segment(sn1Segment, errorUtility);
                    processSn1Segment(currentNotice, sn1Segment);
                    break;
                case EdiConstants.TD5_SEGMENT:
                    X12Segment td5Segment = segments.get(idx);
                    ediValidationManager.validateTd5Segment(td5Segment, errorUtility);
                    processTd5Segment(currentNotice, td5Segment);
                    break;
                case EdiConstants.REF_SEGMENT:
                    X12Segment refSegment = segments.get(idx);
                    ediValidationManager.validateRefSegment(refSegment, errorUtility);
                    processRefSegment(doc, currentNotice, driverVariables, refSegment);
                    break;
                case EdiConstants.DTM_SEGMENT:
                    X12Segment dtmSegment = segments.get(idx);
                    ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
                    processDtmSegment(currentNotice, dtmSegment);
                    break;
                case EdiConstants.LQ_SEGMENT:
                    X12Segment lqSegment = segments.get(idx);
                    ediValidationManager.validateLqSegment(lqSegment, errorUtility);
                    processLqSegment(currentNotice, lqSegment, driverVariables);
                    break;
                default:
                    break;
            }
        }

        if (currentNotice != null) {
            currentNotice.documentIdentifierCode = EdiConstants.DOCUMENT_TYPE_856;
            response.translationResults.add(currentNotice);
        }
    }

    private void processLqSegment(AdvanceShippingNoticeEdi856 currentNotice,
                                  X12Segment lqSegment,
                                  DriverVariables driverVariables) {
        String lq01 = lqSegment.lookupElement("LQ01");
        String lq02 = lqSegment.lookupElement("LQ02");

        if (StringUtil.safeEquals(lq01, "0")) {
            currentNotice.detailDocumentIdCode = lq02;
            if (!StringUtil.isBlankOrNull(driverVariables.ric.trim())) {
                currentNotice.routingIdentifierCode = driverVariables.ric;
                currentNotice.statusCode = "SS";
            }
        }

        if (StringUtil.safeEquals(lq01, "DF")) {
            currentNotice.mediaStatusCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "A9")) {
            currentNotice.supplementalAddress = lq02;
        }

        if (StringUtil.safeEquals(lq01, "79")) {
            currentNotice.priorityCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "AK")) {
            currentNotice.distributionCode = lq02.substring(0, 1);
            if (!StringUtil.safeEquals(driverVariables.docNumRp30, "N")) {
                currentNotice.cognizanceCode = lq02.substring(1, 3);
            }
        }

        if (StringUtil.safeEquals(lq01, "COG") && StringUtil.safeEquals(driverVariables.docNumRp30, "N")) {
            currentNotice.cognizanceCode = lq02;
        }
    }

    private void processDtmSegment(AdvanceShippingNoticeEdi856 currentNotice, X12Segment dtmSegment) {
        if (StringUtil.safeEquals(dtmSegment.lookupElement("DTM01"), "011")) {
            currentNotice.estimatedReleaseDate = dtmSegment.lookupElement("DTM02");
        }
    }

    private void processRefSegment(X12Document doc,
                                   AdvanceShippingNoticeEdi856 currentNotice,
                                   DriverVariables driverVariables,
                                   X12Segment refSegment) {
        String ref01 = refSegment.lookupElement("REF01");
        String ref02 = refSegment.lookupElement("REF02");
        String ref04 = refSegment.lookupElement("REF04");
        String ref0401 = "";
        String ref0402 = "";

        if (!StringUtil.isBlankOrNull(ref04) && ref04.contains(doc.getComponentElementSeparator())) {
            String[] componentParts = ref04.split(Pattern.quote(doc.getComponentElementSeparator()));
            ref0401 = componentParts[0];
            ref0402 = componentParts[1];
        }

        if (StringUtil.safeEquals(ref01, "TN")) {
            currentNotice.documentNumber = ref02;
            driverVariables.docNumRp30 = currentNotice.documentNumber.substring(0, 1);

            if (StringUtil.safeEquals(ref0401, "W8") && !StringUtil.isBlankOrNull(ref0402)) {
                currentNotice.suffixCode = ref0402;
            }
        }

        if (StringUtil.safeEquals(ref01, "FG")
            && StringUtil.safeEquals(ref02, "FC")
            && StringUtil.safeEquals(ref0401, "FU")) {
            currentNotice.fundCode = ref0402;
        }

        if (StringUtil.safeEquals(ref01, "PA")) {
            currentNotice.unitOfPurchasePrice = ref02;
        }

        if (StringUtil.safeEquals(ref01, "TG")) {
            currentNotice.tcnGbl = ref02;
        }
    }

    private void processTd5Segment(AdvanceShippingNoticeEdi856 currentNotice, X12Segment td5Segment) {
        String td504 = td5Segment.lookupElement("TD504");

        if (!StringUtil.isBlankOrNull(td504)) {
            currentNotice.shipmentMode = modeOfShipmentManager.convertToDodModeOfShipment(td504);
        }
    }

    private void processSn1Segment(AdvanceShippingNoticeEdi856 currentNotice, X12Segment sn1Segment) {
        String sn102 = sn1Segment.lookupElement("SN102");
        String sn103 = sn1Segment.lookupElement("SN103");

        if (!StringUtil.isBlankOrNull(sn102)) {
            currentNotice.quantity = sn102;
        }

        if (!StringUtil.isBlankOrNull(sn103)) {
            currentNotice.unitOfIssue = unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(sn103);
        }
    }

    private void processLinSegment(AdvanceShippingNoticeEdi856 currentNotice, X12Segment linSegment) {
        String lin02 = linSegment.lookupElement("LIN02");
        if (StringUtil.safeEquals(lin02, "FS")) {
            currentNotice.itemIdVendorNumber = linSegment.lookupElement("LIN03");
        }
    }

    private void initializeDriverVariables(X12Document doc,
                                           DriverVariables driverVariables,
                                           TranslationErrorUtility errorUtility) {
        List<X12Segment> bsnSegments = doc.findSegmentsBySegmentId(EdiConstants.BSN_SEGMENT);
        X12Segment bsnSegment = bsnSegments.get(0);

        driverVariables.bsn01 = bsnSegment.lookupElement("BSN01");
        driverVariables.bsn02 = bsnSegment.lookupElement("BSN02");
        driverVariables.bsn06 = bsnSegment.lookupElement("BSN06");

        List<X12Segment> hlSegments = doc.findSegmentsBySegmentId(EdiConstants.HL_SEGMENT);
        for (int idx = 0; idx < hlSegments.size(); idx++) {
            X12Segment hlSegment = hlSegments.get(idx);
            ediValidationManager.validateHlSegment(hlSegment, errorUtility);
            String hl01 = hlSegment.lookupElement("HL01");
            String hl03 = hlSegment.lookupElement("HL03");

            if (StringUtil.safeEquals(hl01, "1") && StringUtil.safeEquals(hl03, "V")) {
                driverVariables.hl03V = true;
                break;
            }
        }

        List<X12Segment> n1Segments = doc.findSegmentsBySegmentId(EdiConstants.N1_SEGMENT);
        for (int idx = 0; idx < n1Segments.size(); idx++) {
            X12Segment n1Segment = n1Segments.get(idx);
            String n101 = n1Segment.lookupElement("N101");
            String n103 = n1Segment.lookupElement("N103");
            String n106 = n1Segment.lookupElement("N106");

            if (StringUtil.safeEquals(n101, "Z4")
                && StringUtil.safeEquals(n103, "M4")
                && StringUtil.safeEquals(n106, "FR")
                && driverVariables.hl03V
                && StringUtil.safeEquals(driverVariables.bsn01, "00")
                && StringUtil.safeEquals(driverVariables.bsn02, "ZZ")
                && StringUtil.safeEquals(driverVariables.bsn06, "AS")) {
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
                driverVariables.ric = n1Segment.lookupElement("N104");
                break;
            }
        }
    }

    private int findFirstHlWSegmentIndex(X12Document doc) {
        int hlWSegmentIndex = -1;
        List<X12Segment> segments = doc.getSegments();
        for (int idx = 0; idx < segments.size(); idx++) {
            X12Segment segment = segments.get(idx);
            if (segment.getSegmentName().equals(EdiConstants.HL_SEGMENT)) {
                String hl03 = segment.lookupElement("HL03");
                if (StringUtil.safeEquals(hl03, "W")) {
                    hlWSegmentIndex = idx;
                    break;
                }
            }
        }

        return hlWSegmentIndex;
    }

    public LowLevelInboundTranslationResponse translateInboundAdvancedShippingNotice(String ediDocument,
                                                                                     boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse response = translateInboundAdvancedShippingNotice(ediDocument);

        if (includeDmlssLayout && response.translationErrors.isEmpty()) {
            for (int idx = 0; idx < response.translationResults.size(); idx++) {
                AdvanceShippingNoticeEdi856 currentNotice =
                    (AdvanceShippingNoticeEdi856) response.translationResults.get(idx);
                String dmlssLayout = StringUtil.safeRightPad(currentNotice.detailDocumentIdCode, 3, " ")
                    + StringUtil.safeRightPad(currentNotice.routingIdentifierCode, 3, " ")
                    + StringUtil.safeRightPad(currentNotice.mediaStatusCode, 1, " ")
                    + StringUtil.safeRightPad(currentNotice.itemIdVendorNumber, 32, " ")
                    + StringUtil.safeRightPad(currentNotice.unitOfIssue, 2, " ");
                dmlssLayout += StringUtil.safeLeftPad(currentNotice.quantity, 5, "0");
                dmlssLayout += StringUtil.safeRightPad(currentNotice.documentNumber, 14, " ");
                dmlssLayout += StringUtil.safeRightPad(currentNotice.suffixCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentNotice.supplementalAddress, 6, " ");
                dmlssLayout += " ";
                dmlssLayout += StringUtil.safeRightPad(currentNotice.fundCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentNotice.distributionCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentNotice.cognizanceCode, 2, " ");
                dmlssLayout += "   ";
                dmlssLayout += StringUtil.safeRightPad(currentNotice.priorityCode, 2, " ");
                dmlssLayout += "        ";
                dmlssLayout += StringUtil.safeRightPad(currentNotice.statusCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad("", 29, " ");
                dmlssLayout += StringUtil.safeRightPad(currentNotice.estimatedReleaseDate, 8, " ");
                dmlssLayout += StringUtil.safeRightPad(currentNotice.tcnGbl, 17, " ");
                dmlssLayout += StringUtil.safeRightPad(currentNotice.shipmentMode, 1, " ");

                response.dmlssStyleResults.add(dmlssLayout);
            }
        }

        return response;
    }

    private class DriverVariables {
        String ric = "   ";
        String bsn01 = "";
        String bsn02 = "";
        String bsn06 = "";
        boolean hl03V = false;
        String docNumRp30 = "";
    }
}
