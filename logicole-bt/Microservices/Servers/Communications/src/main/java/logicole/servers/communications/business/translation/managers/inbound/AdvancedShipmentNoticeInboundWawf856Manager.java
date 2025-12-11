package logicole.servers.communications.business.translation.managers.inbound;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.TranslationError;
import logicole.servers.communications.business.translation.datamodel.inbound.AdvanceShippingNoticeEdi856;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Pattern;

@ApplicationScoped
public class AdvancedShipmentNoticeInboundWawf856Manager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private EdiValidationManager ediValidationManager;

    private static final HashMap<String, String> typeItemIdLookup;

    static {
        typeItemIdLookup = new HashMap<>();
        typeItemIdLookup.put("FS", "NSN");
        typeItemIdLookup.put("HI", "HIBCC");
        typeItemIdLookup.put("IB", "ISBN");
        typeItemIdLookup.put("MG", "MFG/PN");
        typeItemIdLookup.put("N4", "NDC");
        typeItemIdLookup.put("UK", "UCC/EA");
        typeItemIdLookup.put("UX", "UPN");
        typeItemIdLookup.put("VC", "VCN");
        typeItemIdLookup.put("VP", "MFG/PN");
    }

    public LowLevelInboundTranslationResponse translateInboundWawfAdvancedShippingNotice(String ediDocument) {
        X12Document doc = null;
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();
        DriverVariables driverVariables = new DriverVariables();

        doc = x12DocumentManager.parseX12Document(ediDocument);
        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());

        try {
            List<X12Segment> stSegments = doc.findSegmentsBySegmentId(EdiConstants.ST_SEGMENT);
            X12Segment stSegment = stSegments.get(0);
            String documentIdCode = stSegment.lookupElement("ST01");

            List<X12Segment> gsSegments = doc.findSegmentsBySegmentId(EdiConstants.GS_SEGMENT);
            X12Segment gsSegment = gsSegments.get(0);
            String senderId = gsSegment.lookupElement("GS02");

            if (!StringUtil.safeEquals(documentIdCode, EdiConstants.DOCUMENT_TYPE_856)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("EDI document type is incorrect. Expected %s, got %s.",
                    EdiConstants.DOCUMENT_TYPE_856, documentIdCode);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "ST01";
                errorUtility.getTranslationErrors().add(error);
            } else if (!StringUtil.doesStringContain(senderId, "WAWF", true)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("This document is not a WAWF %s. GS02 value is %s.",
                    EdiConstants.DOCUMENT_TYPE_856, senderId);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "GS02";
                errorUtility.getTranslationErrors().add(error);
            } else {
                initializeDriverVariables(doc, driverVariables, errorUtility);
                createControlNumberRecord(doc, stSegment, response);
                processDocument(doc, driverVariables, response, errorUtility);
            }
        } catch (ApplicationException ioe) {
            TranslationError error = new TranslationError();
            error.errorMessage = String.format("Could not parse WAWF %s Order Advanced Shipment Notice document: %s",
                EdiConstants.DOCUMENT_TYPE_856, ioe.getMessage());
            error.location = "0";
            error.originalData = ediDocument;
            error.valueInError = "";
            errorUtility.getTranslationErrors().add(error);
        }

        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    private void processDocument(X12Document doc,
                                 DriverVariables driverVariables,
                                 LowLevelInboundTranslationResponse response,
                                 TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();
        for (int idx = 0; idx < segments.size(); idx++) {
            X12Segment segment = segments.get(idx);
            String segmentName = segment.getSegmentName();
            if (StringUtil.safeEquals(segmentName, EdiConstants.HL_SEGMENT)) {
                processHlSegment(doc, segment, idx, driverVariables, response, errorUtility);
            }
        }
    }

    private void processHlSegment(X12Document doc,
                                  X12Segment hlSegment,
                                  int hlSegmentIndex,
                                  DriverVariables driverVariables,
                                  LowLevelInboundTranslationResponse response,
                                  TranslationErrorUtility errorUtility) {
        String hl01 = hlSegment.lookupElement("HL01");
        String hl02 = hlSegment.lookupElement("HL02");
        String hl03 = hlSegment.lookupElement("HL03");
        driverVariables.hl01 = hl01;
        driverVariables.hl02 = hl02;
        driverVariables.hl03 = hl03;

        switch (hl03) {
            case "I":
                processHlISegment(doc, hlSegmentIndex, driverVariables, response, errorUtility);
                break;
            case "D":
            case "E":
            case "A":
            case "F":
                processHlDEAFSegment(doc, hlSegmentIndex, driverVariables, response, errorUtility);
                break;
            case "P":
                processHlPSegment(doc, hlSegmentIndex, driverVariables, response, errorUtility);
                break;
            default:
                break;
        }
    }

    private void processHlPSegment(X12Document doc,
                                   int hlSegmentIndex,
                                   DriverVariables driverVariables,
                                   LowLevelInboundTranslationResponse response,
                                   TranslationErrorUtility errorUtility) {
        final String ref01String = "REF01";
        List<X12Segment> segments = doc.getSegments();

        for (int idx = (hlSegmentIndex + 1); idx < segments.size(); idx++) {
            X12Segment segment = segments.get(idx);
            String segmentName = segment.getSegmentName();

            switch (segmentName) {
                case EdiConstants.REF_SEGMENT:
                    ediValidationManager.validateRefSegment(segment, errorUtility);
                    if (StringUtil.safeEquals(segment.lookupElement(ref01String), "JH")) {
                        driverVariables.rfidRef01 = segment.lookupElement(ref01String);
                        driverVariables.rfidRef03 = segment.lookupElement("REF03");
                    }
                    break;
                case EdiConstants.SDQ_SEGMENT:
                    ediValidationManager.validateSdqSegment(segment, errorUtility);
                    processSdqSegmentForRfid(segment, driverVariables, response);
                    break;
                default:
                    break;
            }
        }
    }

    private void processSdqSegmentForRfid(X12Segment sdqSegment,
                                          DriverVariables driverVariables,
                                          LowLevelInboundTranslationResponse response) {
        String sdq01 = sdqSegment.lookupElement("SDQ01");

        if (StringUtil.safeEquals(driverVariables.rfidRef01, "JH")
            && !StringUtil.isBlankOrNull(driverVariables.rfidRef03)) {
            if (StringUtil.safeEquals(sdq01, "ZZ")) {
                processSdqSegmentForRfidZZ(sdqSegment, driverVariables, response);
            } else {
                AdvanceShippingNoticeEdi856 currentNotice = creatRfidBasics(driverVariables);
                response.translationResults.add(currentNotice);
            }
        }
    }

    private AdvanceShippingNoticeEdi856 creatRfidBasics(DriverVariables driverVariables) {
        AdvanceShippingNoticeEdi856 currentNotice = new AdvanceShippingNoticeEdi856();
        currentNotice.documentIdentifierCode = "RFID";
        currentNotice.rfidNumber = driverVariables.rfidRef03;
        currentNotice.hlSequence = driverVariables.hl01;
        currentNotice.hlParent = driverVariables.hl02;
        currentNotice.shipmentId = driverVariables.shipmentId;

        return currentNotice;
    }

    private void processSdqSegmentForRfidZZ(X12Segment sdqSegment,
                                            DriverVariables driverVariables,
                                            LowLevelInboundTranslationResponse response) {
        String sdq03 = sdqSegment.lookupElement("SDQ03");
        String sdq04 = sdqSegment.lookupElement("SDQ04");
        String sdq05 = sdqSegment.lookupElement("SDQ05");
        String sdq06 = sdqSegment.lookupElement("SDQ06");
        String sdq07 = sdqSegment.lookupElement("SDQ07");
        String sdq08 = sdqSegment.lookupElement("SDQ08");
        String sdq09 = sdqSegment.lookupElement("SDQ09");
        String sdq10 = sdqSegment.lookupElement("SDQ10");
        String sdq11 = sdqSegment.lookupElement("SDQ11");
        String sdq12 = sdqSegment.lookupElement("SDQ12");
        String sdq13 = sdqSegment.lookupElement("SDQ13");
        String sdq14 = sdqSegment.lookupElement("SDQ14");
        String sdq15 = sdqSegment.lookupElement("SDQ15");
        String sdq16 = sdqSegment.lookupElement("SDQ16");

        if (!StringUtil.isBlankOrNull(sdq03) && !StringUtil.isBlankOrNull(sdq04)) {
            AdvanceShippingNoticeEdi856 currentNotice = creatRfidBasics(driverVariables);
            currentNotice.rfidClin = Integer.toString(Integer.parseInt(sdq03));
            currentNotice.rfidQuantity = sdq04;
            response.translationResults.add(currentNotice);
        }

        if (!StringUtil.isBlankOrNull(sdq05) && !StringUtil.isBlankOrNull(sdq06)) {
            AdvanceShippingNoticeEdi856 currentNotice = creatRfidBasics(driverVariables);
            currentNotice.rfidClin = Integer.toString(Integer.parseInt(sdq05));
            currentNotice.rfidQuantity = sdq06;
            response.translationResults.add(currentNotice);
        }

        if (!StringUtil.isBlankOrNull(sdq07) && !StringUtil.isBlankOrNull(sdq08)) {
            AdvanceShippingNoticeEdi856 currentNotice = creatRfidBasics(driverVariables);
            currentNotice.rfidClin = Integer.toString(Integer.parseInt(sdq07));
            currentNotice.rfidQuantity = sdq08;
            response.translationResults.add(currentNotice);
        }

        if (!StringUtil.isBlankOrNull(sdq09) && !StringUtil.isBlankOrNull(sdq10)) {
            AdvanceShippingNoticeEdi856 currentNotice = creatRfidBasics(driverVariables);
            currentNotice.rfidClin = Integer.toString(Integer.parseInt(sdq09));
            currentNotice.rfidQuantity = sdq10;
            response.translationResults.add(currentNotice);
        }

        if (!StringUtil.isBlankOrNull(sdq11) && !StringUtil.isBlankOrNull(sdq12)) {
            AdvanceShippingNoticeEdi856 currentNotice = creatRfidBasics(driverVariables);
            currentNotice.rfidClin = Integer.toString(Integer.parseInt(sdq11));
            currentNotice.rfidQuantity = sdq12;
            response.translationResults.add(currentNotice);
        }

        if (!StringUtil.isBlankOrNull(sdq13) && !StringUtil.isBlankOrNull(sdq14)) {
            AdvanceShippingNoticeEdi856 currentNotice = creatRfidBasics(driverVariables);
            currentNotice.rfidClin = Integer.toString(Integer.parseInt(sdq13));
            currentNotice.rfidQuantity = sdq14;
            response.translationResults.add(currentNotice);
        }

        if (!StringUtil.isBlankOrNull(sdq15) && !StringUtil.isBlankOrNull(sdq16)) {
            AdvanceShippingNoticeEdi856 currentNotice = creatRfidBasics(driverVariables);
            currentNotice.rfidClin = Integer.toString(Integer.parseInt(sdq15));
            currentNotice.rfidQuantity = sdq16;
            response.translationResults.add(currentNotice);
        }

        processSdqSegmentForRfidZZContinued(sdqSegment, driverVariables, response);
    }

    private void processSdqSegmentForRfidZZContinued(X12Segment sdqSegment,
                                            DriverVariables driverVariables,
                                            LowLevelInboundTranslationResponse response) {
        String sdq17 = sdqSegment.lookupElement("SDQ17");
        String sdq18 = sdqSegment.lookupElement("SDQ18");
        String sdq19 = sdqSegment.lookupElement("SDQ19");
        String sdq20 = sdqSegment.lookupElement("SDQ20");
        String sdq21 = sdqSegment.lookupElement("SDQ21");
        String sdq22 = sdqSegment.lookupElement("SDQ22");

        if (!StringUtil.isBlankOrNull(sdq17) && !StringUtil.isBlankOrNull(sdq18)) {
            AdvanceShippingNoticeEdi856 currentNotice = creatRfidBasics(driverVariables);
            currentNotice.rfidClin = Integer.toString(Integer.parseInt(sdq17));
            currentNotice.rfidQuantity = sdq18;
            response.translationResults.add(currentNotice);
        }

        if (!StringUtil.isBlankOrNull(sdq19) && !StringUtil.isBlankOrNull(sdq20)) {
            AdvanceShippingNoticeEdi856 currentNotice = creatRfidBasics(driverVariables);
            currentNotice.rfidClin = Integer.toString(Integer.parseInt(sdq19));
            currentNotice.rfidQuantity = sdq20;
            response.translationResults.add(currentNotice);
        }

        if (!StringUtil.isBlankOrNull(sdq21) && !StringUtil.isBlankOrNull(sdq22)) {
            AdvanceShippingNoticeEdi856 currentNotice = creatRfidBasics(driverVariables);
            currentNotice.rfidClin = Integer.toString(Integer.parseInt(sdq21));
            currentNotice.rfidQuantity = sdq22;
            response.translationResults.add(currentNotice);
        }
    }

    private void processHlDEAFSegment(X12Document doc,
                                      int hlSegmentIndex,
                                      DriverVariables driverVariables,
                                      LowLevelInboundTranslationResponse response,
                                      TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();
        boolean timeToBreak = false;
        AdvanceShippingNoticeEdi856 currentNotice = new AdvanceShippingNoticeEdi856();
        currentNotice.documentIdentifierCode = "UID";

        for (int idx = (hlSegmentIndex + 1); (idx < segments.size() && !timeToBreak); idx++) {
            X12Segment segment = segments.get(idx);
            String segmentName = segment.getSegmentName();

            switch (segmentName) {
                case EdiConstants.SLN_SEGMENT:
                    processSlnSegmentForHlDSegment(segment, driverVariables, currentNotice);
                    break;
                case EdiConstants.REF_SEGMENT:
                    processRefSegmentForEAFSegment(doc, segment, driverVariables, currentNotice, errorUtility);
                    break;
                case EdiConstants.PID_SEGMENT:
                    ediValidationManager.validatePidSegment(segment, errorUtility);
                    processPidSegmentForEAFSegment(segment, currentNotice);
                    break;
                case EdiConstants.HL_SEGMENT:
                case EdiConstants.SE_SEGMENT:
                    timeToBreak = true;
                    response.translationResults.add(currentNotice);
                    break;
                default:
                    break;
            }
        }
    }

    private void processPidSegmentForEAFSegment(X12Segment pidSegment,
                                                AdvanceShippingNoticeEdi856 currentNotice) {
        currentNotice.embeddedItemDescription = pidSegment.lookupElement("PID05");
    }

    private void processRefSegmentForEAFSegment(X12Document doc,
                                                X12Segment refSegment,
                                                DriverVariables driverVariables,
                                                AdvanceShippingNoticeEdi856 currentNotice,
                                                TranslationErrorUtility errorUtility) {
        ediValidationManager.validateRefSegment(refSegment, errorUtility);
        String ref04 = refSegment.lookupElement("REF04");
        currentNotice.uidSerialNumber = refSegment.lookupElement("REF02");
        currentNotice.uidNumber = refSegment.lookupElement("REF03");
        currentNotice.hlSequence = driverVariables.hl01;
        currentNotice.hlParent = driverVariables.hl02;
        currentNotice.shipmentId = driverVariables.shipmentId;
        currentNotice.controlLineItemNumber = driverVariables.controlLineItemNumber;
        currentNotice.recordTypeCode = driverVariables.hl03;

        if (StringUtil.doesStringContain(ref04, doc.getComponentElementSeparator(), false)) {
            String[] componentParts = ref04.split(Pattern.quote(doc.getComponentElementSeparator()));
            currentNotice.embeddedUii = componentParts[1];
        } else {
            currentNotice.embeddedUii = ref04;
        }
    }

    private void processSlnSegmentForHlDSegment(X12Segment slnSegment,
                                                DriverVariables driverVariables,
                                                AdvanceShippingNoticeEdi856 currentNotice) {
        String sln06 = slnSegment.lookupElement("SLN06");
        String sln09 = slnSegment.lookupElement("SLN09");
        String sln10 = slnSegment.lookupElement("SLN10");
        String sln11 = slnSegment.lookupElement("SLN11");
        String sln12 = slnSegment.lookupElement("SLN12");
        String sln13 = slnSegment.lookupElement("SLN13");
        String sln14 = slnSegment.lookupElement("SLN14");
        String sln15 = slnSegment.lookupElement("SLN15");
        String sln16 = slnSegment.lookupElement("SLN16");
        String sln17 = slnSegment.lookupElement("SLN17");
        String sln18 = slnSegment.lookupElement("SLN18");
        String sln19 = slnSegment.lookupElement("SLN19");
        String sln20 = slnSegment.lookupElement("SLN20");
        String sln21 = slnSegment.lookupElement("SLN21");
        String sln22 = slnSegment.lookupElement("SLN22");
        String sln23 = slnSegment.lookupElement("SLN23");
        String sln24 = slnSegment.lookupElement("SLN24");

        currentNotice.hlSequence = driverVariables.hl01;
        currentNotice.hlParent = driverVariables.hl02;
        currentNotice.shipmentId = driverVariables.shipmentId;
        currentNotice.unitOfMeasure = slnSegment.lookupElement("SLN05");

        if (!StringUtil.isBlankOrNull(sln06)) {
            currentNotice.unitPrice = new MonetaryValue(sln06).getStringVal();
        }

        currentNotice.controlLineItemNumber = driverVariables.controlLineItemNumber;
        currentNotice.recordTypeCode = driverVariables.hl03;

        if (StringUtil.safeEquals(sln09, "KF")) {
            currentNotice.uidType = sln10;
        }

        if (StringUtil.safeEquals(sln11, "MF")) {
            currentNotice.enterpriseIdentifier = sln12;
        }

        if (StringUtil.safeEquals(sln13, "MG")) {
            currentNotice.originalPartNumber = sln14;
        }

        if (StringUtil.safeEquals(sln15, "XZ")) {
            currentNotice.issuingAgencyCode = sln16;
        }

        if (StringUtil.safeEquals(sln17, "B8")) {
            currentNotice.lotOrBatchNumber = sln18;
        }

        if (StringUtil.safeEquals(sln19, "VU")) {
            currentNotice.originalManufacturerId = sln20;
        }

        if (StringUtil.safeEquals(sln21, "DS")) {
            currentNotice.originalManufacturerCode = sln22;
        }

        if (StringUtil.safeEquals(sln23, "BZ")) {
            currentNotice.warrentyIndicator = sln24;
        }
    }

    private void processHlISegment(X12Document doc,
                                   int hlSegmentIndex,
                                   DriverVariables driverVariables,
                                   LowLevelInboundTranslationResponse response,
                                   TranslationErrorUtility errorUtility) {
        boolean timeToBreak = false;
        List<X12Segment> segments = doc.getSegments();
        AdvanceShippingNoticeEdi856 currentNotice = new AdvanceShippingNoticeEdi856();
        currentNotice.documentIdentifierCode = "856";
        currentNotice.statusCode = "ID";
        currentNotice.createdDate = driverVariables.createdDate;
        currentNotice.estimatedReleaseDate = driverVariables.estimatedReleaseDate;
        currentNotice.tcnGbl = driverVariables.tcnGbl;
        currentNotice.contractNumber = driverVariables.contractNumber;
        currentNotice.callNumber = driverVariables.callNumber;
        currentNotice.estimatedDeliveryDate = driverVariables.estimatedDeliveryDate;
        currentNotice.shipmentId = driverVariables.shipmentId;
        currentNotice.hlSequence = driverVariables.hl01;
        currentNotice.hlParent = driverVariables.hl02;
        currentNotice.shipToDodaac = driverVariables.shipToDodaac;

        for (int idx = (hlSegmentIndex + 1); (idx < segments.size() && !timeToBreak); idx++) {
            X12Segment segment = segments.get(idx);
            String segmentName = segment.getSegmentName();

            switch (segmentName) {
                case EdiConstants.LIN_SEGMENT:
                    ediValidationManager.validateLinSegment(segment, errorUtility);
                    String lin01 = segment.lookupElement("LIN01");
                    String lin02 = segment.lookupElement("LIN02");
                    String lin03 = segment.lookupElement("LIN03");
                    currentNotice.itemIdVendorNumber = lin03;
                    if (!StringUtil.isBlankOrNull(lin01)) {
                        currentNotice.controlLineItemNumber = Integer.toString(Integer.parseInt(lin01));
                        driverVariables.controlLineItemNumber = currentNotice.controlLineItemNumber;
                    }

                    if (typeItemIdLookup.containsKey(lin02)) {
                        currentNotice.typeItemId = typeItemIdLookup.get(lin02);
                    } else {
                        currentNotice.typeItemId = lin02;
                    }
                    break;
                case EdiConstants.SN1_SEGMENT:
                    ediValidationManager.validateSn1Segment(segment, errorUtility);
                    String sn102 = segment.lookupElement("SN102");
                    String sn103 = segment.lookupElement("SN103");
                    currentNotice.unitOfIssue = unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(sn103);
                    currentNotice.quantity = sn102;
                    break;
                case EdiConstants.SLN_SEGMENT:
                    String sln06 = segment.lookupElement("SLN06");
                    if (!StringUtil.isBlankOrNull(sln06)) {
                        currentNotice.unitOfPurchasePrice = new MonetaryValue(sln06).getStringVal();
                    }
                    break;
                case EdiConstants.HL_SEGMENT:
                case EdiConstants.SE_SEGMENT:
                    timeToBreak = true;
                    response.translationResults.add(currentNotice);
                    break;
                default:
                    break;
            }
        }
    }


    private void initializeDriverVariables(X12Document doc,
                                           DriverVariables driverVariables,
                                           TranslationErrorUtility errorUtility) {
        List<X12Segment> bsnSegments = doc.findSegmentsBySegmentId(EdiConstants.BSN_SEGMENT);
        X12Segment bsnSegment = bsnSegments.get(0);

        ediValidationManager.validateBsnSegment(bsnSegment, errorUtility);
        driverVariables.shipmentId = bsnSegment.lookupElement("BSN02");
        driverVariables.createdDate = bsnSegment.lookupElement("BSN03");

        processN1SegmentDriverVariables(doc, driverVariables, errorUtility);
        processPrfSegmentDriverVariables(doc, driverVariables, errorUtility);
        processRefSegmentDriverVariables(doc, driverVariables, errorUtility);

        List<X12Segment> dtmSegments = doc.findSegmentsBySegmentId(EdiConstants.DTM_SEGMENT);
        String holdDtm011Value = "";
        String holdDtm017Value = "";

        for (int idx = 0; idx < dtmSegments.size(); idx++) {
            X12Segment dtmSegment = dtmSegments.get(idx);
            String dtm01 = dtmSegment.lookupElement("DTM01");
            String dtm02 = dtmSegment.lookupElement("DTM02");

            if (!StringUtil.isBlankOrNull(dtm02)) {
                if (StringUtil.safeEquals(dtm01, "011")) {
                    ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
                    holdDtm011Value = dtm02;
                }

                if (StringUtil.safeEquals(dtm01, "017")) {
                    ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
                    holdDtm017Value = dtm02;
                }

                if (StringUtil.safeEquals(dtm01, "139")) {
                    ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
                    driverVariables.estimatedReleaseDate = dtm02;
                }
            }
        }

        if (!StringUtil.isBlankOrNull(holdDtm011Value)) {
            driverVariables.estimatedDeliveryDate = holdDtm011Value;
        } else {
            driverVariables.estimatedDeliveryDate = holdDtm017Value;
        }
    }

    private void processN1SegmentDriverVariables(X12Document doc,
                                                 DriverVariables driverVariables,
                                                 TranslationErrorUtility errorUtility) {

        List<X12Segment> n1Segments = doc.findSegmentsBySegmentId(EdiConstants.N1_SEGMENT);
        for (int idx = 0; idx < n1Segments.size(); idx++) {
            X12Segment n1Segment = n1Segments.get(idx);
            String n101 = n1Segment.lookupElement("N101");
            String n103 = n1Segment.lookupElement("N103");
            String n104 = n1Segment.lookupElement("N104");

            if (StringUtil.safeEquals(n101, "ST") && StringUtil.safeEquals(n103, "10")) {
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
                driverVariables.shipToDodaac = n104;
            }
        }
    }

    private void processPrfSegmentDriverVariables(X12Document doc,
                                                  DriverVariables driverVariables,
                                                  TranslationErrorUtility errorUtility) {
        List<X12Segment> prfSegments = doc.findSegmentsBySegmentId(EdiConstants.PRF_SEGMENT);
        for (int idx = 0; idx < prfSegments.size(); idx++) {
            X12Segment prfSegment = prfSegments.get(idx);
            String prf01 = prfSegment.lookupElement("PRF01");
            String prf02 = prfSegment.lookupElement("PRF02");

            ediValidationManager.validatePrfSegment(prfSegment, errorUtility);

            if (!StringUtil.isBlankOrNull(prf01)) {
                driverVariables.contractNumber = prf01;
            }

            if (!StringUtil.isBlankOrNull(prf02)) {
                driverVariables.callNumber = prf02;
            }
        }
    }

    private void processRefSegmentDriverVariables(X12Document doc,
                                                  DriverVariables driverVariables,
                                                  TranslationErrorUtility errorUtility) {

        List<X12Segment> refSegments = doc.findSegmentsBySegmentId(EdiConstants.REF_SEGMENT);
        for (int idx = 0; idx < refSegments.size(); idx++) {
            X12Segment refSegment = refSegments.get(idx);
            String ref01 = refSegment.lookupElement("REF01");
            String ref02 = refSegment.lookupElement("REF02");

            if (!StringUtil.isBlankOrNull(ref02)
                && (StringUtil.safeEquals(ref01, "BM") || StringUtil.safeEquals(ref01, "TG"))) {
                ediValidationManager.validateRefSegment(refSegment, errorUtility);
                driverVariables.tcnGbl = ref02;
            }
        }
    }

    private void createControlNumberRecord(X12Document doc,
                                           X12Segment stSegment,
                                           LowLevelInboundTranslationResponse response) {
        AdvanceShippingNoticeEdi856 currentNotice = new AdvanceShippingNoticeEdi856();
        currentNotice.documentIdentifierCode = "CTRL";
        currentNotice.transactionSetControlNumber = stSegment.lookupElement("ST02");
        List<X12Segment> isaSegments = doc.findSegmentsBySegmentId(EdiConstants.ISA_SEGMENT);
        X12Segment isaSegment = isaSegments.get(0);
        currentNotice.interchangeControlNumber = isaSegment.lookupElement("ISA13");

        response.translationResults.add(currentNotice);
    }

    private class DriverVariables {
        String shipmentId = "";
        String createdDate = "";
        String shipToDodaac = "";
        String contractNumber = "";
        String callNumber = "";
        String estimatedReleaseDate = "";
        String estimatedDeliveryDate = "";
        String tcnGbl = "";
        String controlLineItemNumber = "";
        String hl01 = "";
        String hl02 = "";
        String hl03 = "";
        String rfidRef01 = "";
        String rfidRef03 = "";
    }

    public LowLevelInboundTranslationResponse translateInboundWawfAdvancedShippingNotice(String ediDocument,
                                                                                         boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse response = translateInboundWawfAdvancedShippingNotice(ediDocument);

        if (includeDmlssLayout && response.translationErrors.isEmpty()) {
            for (int idx = 0; idx < response.translationResults.size(); idx++) {
                AdvanceShippingNoticeEdi856 currentNotice =
                    (AdvanceShippingNoticeEdi856) response.translationResults.get(idx);
                switch (currentNotice.documentIdentifierCode) {
                    case "CTRL":
                        StringBuilder dmlssLayoutCtrlBuilder = new StringBuilder();
                        dmlssLayoutCtrlBuilder.append(StringUtil.safeRightPad(currentNotice.documentIdentifierCode, 4, " "));
                        dmlssLayoutCtrlBuilder.append((StringUtil.safeRightPad(currentNotice.interchangeControlNumber, 9, " ")));
                        dmlssLayoutCtrlBuilder.append(StringUtil.safeRightPad(currentNotice.transactionSetControlNumber, 9, " "));

                        response.dmlssStyleResults.add(dmlssLayoutCtrlBuilder.toString());
                        break;
                    case "856":
                        processDmlssStyle856Record(currentNotice, response);
                        break;
                    case "UID":
                        StringBuilder dmlssLayoutUidBuilder = new StringBuilder();
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.documentIdentifierCode, 3, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.unitOfMeasure, 2, " "));

                        if (!StringUtil.isBlankOrNull(currentNotice.unitPrice)) {
                            dmlssLayoutUidBuilder.append(StringUtil.safeLeftPad(currentNotice.unitPrice, 11, "0"));
                        } else {
                            dmlssLayoutUidBuilder.append(StringUtil.safeLeftPad(currentNotice.unitPrice, 11, " "));
                        }

                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.uidType, 4, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.enterpriseIdentifier, 13, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.originalPartNumber, 32, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.issuingAgencyCode, 3, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.lotOrBatchNumber, 20, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.originalManufacturerId, 13, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.originalManufacturerCode, 3, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.warrentyIndicator, 1, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.uidSerialNumber, 30, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.uidNumber, 50, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.hlSequence, 10, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.hlParent, 10, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.shipmentId, 30, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.embeddedUii, 30, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.embeddedItemDescription, 75, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.controlLineItemNumber, 10, " "));
                        dmlssLayoutUidBuilder.append(StringUtil.safeRightPad(currentNotice.recordTypeCode, 1, " "));

                        response.dmlssStyleResults.add(dmlssLayoutUidBuilder.toString());
                        break;
                    case "RFID":
                        StringBuilder dmlssLayoutRfidBuilder = new StringBuilder();
                        dmlssLayoutRfidBuilder.append(StringUtil.safeRightPad(currentNotice.documentIdentifierCode, 3, " "));
                        dmlssLayoutRfidBuilder.append(StringUtil.safeRightPad(currentNotice.rfidNumber, 32, " "));
                        dmlssLayoutRfidBuilder.append(StringUtil.safeRightPad(currentNotice.rfidClin, 10, " "));
                        dmlssLayoutRfidBuilder.append(StringUtil.safeRightPad(currentNotice.rfidQuantity, 10, " "));
                        dmlssLayoutRfidBuilder.append(StringUtil.safeRightPad(currentNotice.hlSequence, 10, " "));
                        dmlssLayoutRfidBuilder.append(StringUtil.safeRightPad(currentNotice.hlParent, 10, " "));
                        dmlssLayoutRfidBuilder.append(StringUtil.safeRightPad(currentNotice.shipmentId, 30, " "));

                        response.dmlssStyleResults.add(dmlssLayoutRfidBuilder.toString());
                        break;
                    default:
                        break;
                }
            }
        }

        return response;
    }
    
    private void processDmlssStyle856Record(AdvanceShippingNoticeEdi856 currentNotice,
                                            LowLevelInboundTranslationResponse response) {
        StringBuilder dmlssLayout856Builder = new StringBuilder();
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.documentIdentifierCode, 3, " ")
            + StringUtil.safeRightPad(currentNotice.routingIdentifierCode, 3, " ")
            + StringUtil.safeRightPad(currentNotice.mediaStatusCode, 1, " ")
            + StringUtil.safeRightPad(currentNotice.itemIdVendorNumber, 32, " ")
            + StringUtil.safeRightPad(currentNotice.unitOfIssue, 2, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.quantity, 5, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad("", 32, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.createdDate, 8, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.statusCode, 2, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad("", 3, " "));

        if (!StringUtil.isBlankOrNull(currentNotice.unitOfPurchasePrice)) {
            dmlssLayout856Builder.append(StringUtil.safeLeftPad(currentNotice.unitOfPurchasePrice, 11, "0"));
        } else {
            dmlssLayout856Builder.append(StringUtil.safeLeftPad(currentNotice.unitOfPurchasePrice, 11, " "));
        }

        dmlssLayout856Builder.append(StringUtil.safeRightPad("", 15, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.estimatedReleaseDate, 8, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.tcnGbl, 17, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad("", 1, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.contractNumber, 25, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.callNumber, 19, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.controlLineItemNumber, 10, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.estimatedDeliveryDate, 8, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.typeItemId, 6, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad("", 87, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.shipmentId, 30, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad("", 3, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.hlSequence, 10, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.hlParent, 10, " "));
        dmlssLayout856Builder.append(StringUtil.safeRightPad(currentNotice.shipToDodaac, 6, " "));

        response.dmlssStyleResults.add(dmlssLayout856Builder.toString());
    }
}
