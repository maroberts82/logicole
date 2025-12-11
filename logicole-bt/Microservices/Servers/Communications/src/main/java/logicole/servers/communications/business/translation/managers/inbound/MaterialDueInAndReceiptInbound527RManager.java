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
import logicole.servers.communications.business.translation.datamodel.inbound.MaterialDueinAndReceiptEdi527;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.ModeOfShipmentManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

@ApplicationScoped
public class MaterialDueInAndReceiptInbound527RManager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private ModeOfShipmentManager modeOfShipmentManager;

    public LowLevelInboundTranslationResponse translateInboundMaterialDuein(String ediDocument) {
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

            if (!StringUtil.safeEquals(documentIdCode, EdiConstants.DOCUMENT_TYPE_527)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("EDI document type is incorrect. Expected %s, got %s.",
                    EdiConstants.DOCUMENT_TYPE_527, documentIdCode);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "ST01";
                errorUtility.getTranslationErrors().add(error);
            } else {
                int firstLinSegmentIndex = findFirstLinSegmentIndex(doc);

                if (firstLinSegmentIndex >= 0) {
                    processHeaderValues(doc, driverVariables, firstLinSegmentIndex, errorUtility);
                    processLinLoop(doc, driverVariables, firstLinSegmentIndex, response, errorUtility);
                }
            }
        } catch (ApplicationException ioe) {
            TranslationError error = new TranslationError();
            error.errorMessage = String.format("Could not parse EDI %s Material Duein and Receipt document: %s",
                EdiConstants.DOCUMENT_TYPE_527, ioe.getMessage());
            error.location = "0";
            error.originalData = ediDocument;
            error.valueInError = "";
            errorUtility.getTranslationErrors().add(error);
        }

        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    private void processLinLoop(X12Document doc,
                                DriverVariables driverVariables,
                                int firstLinSegmentIndex,
                                LowLevelInboundTranslationResponse response,
                                TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();
        MaterialDueinAndReceiptEdi527 currentDuein = null;

        for (int idx = firstLinSegmentIndex; idx < segments.size(); idx++) {
            String segmentName = segments.get(idx).getSegmentName();
            switch (segmentName) {
                case EdiConstants.LIN_SEGMENT:
                    X12Segment linSegment = segments.get(idx);
                    ediValidationManager.validateLinSegment(linSegment, errorUtility);
                    if (Objects.nonNull(currentDuein)) {
                        response.translationResults.add(currentDuein);
                    }
                    currentDuein = new MaterialDueinAndReceiptEdi527();
                    currentDuein.documentIdentifierCode = EdiConstants.DOCUMENT_TYPE_527;
                    processLinSegment(linSegment, currentDuein);
                    break;
                case EdiConstants.N9_SEGMENT:
                    X12Segment n9Segment = segments.get(idx);
                    ediValidationManager.validateN9Segment(n9Segment, errorUtility);
                    processN9Segment(n9Segment, driverVariables, currentDuein);
                    break;
                case EdiConstants.RCD_SEGMENT:
                    X12Segment rcdSegment = segments.get(idx);
                    ediValidationManager.validateRcdSegment(rcdSegment, errorUtility);
                    processRcdSegment(doc, rcdSegment, currentDuein);
                    break;
                case EdiConstants.G62_SEGMENT:
                    X12Segment g62Segment = segments.get(idx);
                    ediValidationManager.validateG62Segment(g62Segment, errorUtility);
                    processG62Segment(g62Segment, currentDuein);
                    break;
                case EdiConstants.LQ_SEGMENT:
                    X12Segment lqSegment = segments.get(idx);
                    ediValidationManager.validateLqSegment(lqSegment, errorUtility);
                    processLqSegment(lqSegment, driverVariables, currentDuein);
                    break;
                case EdiConstants.N1_SEGMENT:
                    X12Segment n1Segment = segments.get(idx);
                    ediValidationManager.validateN1Segment(n1Segment, errorUtility);
                    processN1Segment(n1Segment, currentDuein);
                    break;
                case EdiConstants.FA1_SEGMENT:
                    X12Segment fa1Segment = segments.get(idx);
                    ediValidationManager.validateFa1Segment(fa1Segment, errorUtility);
                    processFa1Segment(fa1Segment, driverVariables, currentDuein);
                    break;
                case EdiConstants.G66_SEGMENT:
                    X12Segment g66Segment = segments.get(idx);
                    ediValidationManager.validateG66Segment(g66Segment, errorUtility);
                    processG66Segment(g66Segment, currentDuein);
                    break;
                default:
                    break;
            }
        }

        if (Objects.nonNull(currentDuein)) {
            response.translationResults.add(currentDuein);
        }
    }

    private void processG66Segment(X12Segment g66Segment, MaterialDueinAndReceiptEdi527 currentDuein) {
        String g6602 = g66Segment.lookupElement("G6602");

        if (!StringUtil.isBlankOrNull(g6602)) {
            currentDuein.modeOfShipment = modeOfShipmentManager.convertToDodModeOfShipment(g6602);
        }
    }

    private void processFa1Segment(X12Segment fa1Segment,
                                   DriverVariables driverVariables,
                                   MaterialDueinAndReceiptEdi527 currentDuein) {
        String fa101 = fa1Segment.lookupElement("FA101");
        String fa102 = fa1Segment.lookupElement("FA102");

        if ((StringUtil.safeEquals(fa101, "DN")
            || StringUtil.safeEquals(fa101, "DY")
            || StringUtil.safeEquals(fa101, "DZ"))
            && (StringUtil.safeEquals(fa102, "D340") && driverVariables.fa202EqualsB5)) {
            currentDuein.fundCode = driverVariables.potentialFundCode;
        }
    }

    private void processN1Segment(X12Segment n1Segment,
                                  MaterialDueinAndReceiptEdi527 currentDuein) {
        String n101 = n1Segment.lookupElement("N101");
        String n103 = n1Segment.lookupElement("N103");
        String n104 = n1Segment.lookupElement("N104");
        String n106 = n1Segment.lookupElement("N106");

        if (StringUtil.safeEquals(n101, "RC")
            && StringUtil.safeEquals(n103, "10")
            && StringUtil.safeEquals(n106, "TO")) {
            currentDuein.customerId = n104;
        }
    }

    private void processLqSegment(X12Segment lqSegment,
                                  DriverVariables driverVariables,
                                  MaterialDueinAndReceiptEdi527 currentDuein) {
        String lq01 = lqSegment.lookupElement("LQ01");
        String lq02 = lqSegment.lookupElement("LQ02");

        if (StringUtil.safeEquals(lq01, "0")) {
            currentDuein.detailDocumentIdCode = lq02;

            if (driverVariables.brForRic && !StringUtil.isBlankOrNull(driverVariables.potentialRic)) {
                currentDuein.routingIdentifierCode = driverVariables.potentialRic;
            }
        }

        if (StringUtil.safeEquals(lq01, "DF")) {
            currentDuein.mediaStatusCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "A9")) {
            currentDuein.supplementalAddress = lq02;
        }

        if (StringUtil.safeEquals(lq01, "DE")) {
            currentDuein.signalCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "78")) {
            currentDuein.projectCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "AK")) {
            String lq021To1 = lq02.substring(0, 1);
            currentDuein.distributionCode = lq021To1;

            if (!StringUtil.safeEquals(driverVariables.docNumRp30, "N") && lq02.length() >= 3) {
                String lq022To3 = lq02.substring(1, 3);
                currentDuein.cognizanceCode = lq022To3;
            }
        }

        if (StringUtil.safeEquals(lq01, "COG") && StringUtil.safeEquals(driverVariables.docNumRp30, "N")) {
            currentDuein.cognizanceCode = lq02;
        }
    }

    private void processG62Segment(X12Segment g62Segment, MaterialDueinAndReceiptEdi527 currentDuein) {
        String g6201 = g62Segment.lookupElement("G6201");
        String g6202 = g62Segment.lookupElement("G6202");

        if (StringUtil.safeEquals(g6201, "BB")) {
            currentDuein.createdDate = g6202;
        }

        if (StringUtil.safeEquals(g6201, "11")) {
            currentDuein.estimatedShipDate = g6202;
        }
    }

    private void processRcdSegment(X12Document doc,
                                   X12Segment rcdSegment,
                                   MaterialDueinAndReceiptEdi527 currentDuein) {
        String rcd02 = rcdSegment.lookupElement("RCD02");
        String rcd03 = rcdSegment.lookupElement("RCD03");

        if (!StringUtil.isBlankOrNull(rcd02)) {
            currentDuein.quantity = rcd02;
        }

        if (StringUtil.doesStringContain(rcd03, doc.getComponentElementSeparator(), true)) {
            String[] componentParts = rcd03.split(Pattern.quote(doc.getComponentElementSeparator()));
            currentDuein.unitOfSale = unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(componentParts[0]);
        } else {
            currentDuein.unitOfSale = unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(rcd03);
        }
    }

    private void processN9Segment(X12Segment n9Segment,
                                  DriverVariables driverVariables,
                                  MaterialDueinAndReceiptEdi527 currentDuein) {
        String n901 = n9Segment.lookupElement("N901");
        String n902 = n9Segment.lookupElement("N902");

        if (StringUtil.safeEquals(n901, "TN")) {
            currentDuein.documentNumber = n902;
            driverVariables.docNumRp30 = currentDuein.documentNumber.substring(0, 1);
        }

        if (StringUtil.safeEquals(n901, "W8")) {
            currentDuein.suffixCode = n902;
        }
    }

    private void processLinSegment(X12Segment linSegment,
                                   MaterialDueinAndReceiptEdi527 currentDuein) {
        String lin02 = linSegment.lookupElement("LIN02");
        String lin03 = linSegment.lookupElement("LIN03");
        String lin04 = linSegment.lookupElement("LIN04");
        String lin05 = linSegment.lookupElement("LIN05");

        if (StringUtil.safeEquals(lin02, "FS")) {
            currentDuein.itemIdVendorNumber = lin03;
        } else if (StringUtil.safeEquals(lin02, "MG") && StringUtil.safeEquals(lin04, "ZB")) {
            currentDuein.itemIdVendorNumber = String.format("%s%s", lin05, lin03);
        }
    }

    private void processHeaderValues(X12Document doc,
                                     DriverVariables driverVariables,
                                     int firstLinSegmentIndex,
                                     TranslationErrorUtility errorUtility) {
        List<X12Segment> fa2SegmentList = doc.findSegmentsBySegmentId(EdiConstants.FA2_SEGMENT);
        List<X12Segment> segments = doc.getSegments();

        for (int idx = 0; idx < firstLinSegmentIndex; idx++) {
            X12Segment segment = segments.get(idx);
            if (StringUtil.safeEquals(segment.getSegmentName(), EdiConstants.BR_SEGMENT)) {
                processHeaderBrSegment(segment, driverVariables, errorUtility);
            }

            if (StringUtil.safeEquals(segment.getSegmentName(), EdiConstants.N1_SEGMENT)) {
                processHeaderN1Segment(segment, driverVariables, errorUtility);
            }
        }

        if (!fa2SegmentList.isEmpty()) {
            X12Segment fa2Segment = fa2SegmentList.get(0);
            if (StringUtil.safeEquals(fa2Segment.lookupElement("FA201"), "B5")) {
                ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
                driverVariables.fa202EqualsB5 = true;
                driverVariables.potentialFundCode = fa2Segment.lookupElement("FA202");
            }
        }
    }

    private void processHeaderBrSegment(X12Segment brSegment,
                                        DriverVariables driverVariables,
                                        TranslationErrorUtility errorUtility) {
        String br01 = brSegment.lookupElement("BR01");
        String br02 = brSegment.lookupElement("BR02");

        if (StringUtil.safeEquals(br01, "00") && StringUtil.safeEquals(br02, "TG")) {
            ediValidationManager.validateBrSegment(brSegment, errorUtility);
            driverVariables.brForRic = true;
        }
    }

    private void processHeaderN1Segment(X12Segment n1Segment,
                                        DriverVariables driverVariables,
                                        TranslationErrorUtility errorUtility) {
        String n101 = n1Segment.lookupElement("N101");
        String n103 = n1Segment.lookupElement("N103");
        String n104 = n1Segment.lookupElement("N104");
        String n106 = n1Segment.lookupElement("N106");

        if (StringUtil.safeEquals(n101, "Z4")
            && StringUtil.safeEquals(n103, "M4")
            && StringUtil.safeEquals(n106, "FR")) {
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            driverVariables.potentialRic = n104;
        }
    }

    private int findFirstLinSegmentIndex(X12Document doc) {
        int firstLinSegmentIndex = -1;
        List<X12Segment> segments = doc.getSegments();
        for (int idx = 0; idx < segments.size(); idx++) {
            X12Segment segment = segments.get(idx);
            if (StringUtil.safeEquals(segment.getSegmentName(), EdiConstants.LIN_SEGMENT)) {
                firstLinSegmentIndex = idx;
                break;
            }
        }

        return firstLinSegmentIndex;
    }

    public LowLevelInboundTranslationResponse translateInboundMaterialDuein(String ediDocument,
                                                                            boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse response = translateInboundMaterialDuein(ediDocument);

        if (includeDmlssLayout && response.translationErrors.isEmpty()) {
            for (int idx = 0; idx < response.translationResults.size(); idx++) {
                MaterialDueinAndReceiptEdi527 currentDuein =
                    (MaterialDueinAndReceiptEdi527) response.translationResults.get(idx);
                String dmlssLayout = StringUtil.safeRightPad(currentDuein.detailDocumentIdCode, 3, " ")
                    + StringUtil.safeRightPad(currentDuein.routingIdentifierCode, 3, " ")
                    + StringUtil.safeRightPad(currentDuein.mediaStatusCode, 1, " ")
                    + StringUtil.safeRightPad(currentDuein.itemIdVendorNumber, 32, " ")
                    + StringUtil.safeRightPad(currentDuein.unitOfSale, 2, " ");
                dmlssLayout += StringUtil.safeLeftPad(currentDuein.quantity, 5, "0");
                dmlssLayout += StringUtil.safeRightPad(currentDuein.documentNumber, 14, " ");
                dmlssLayout += StringUtil.safeRightPad(currentDuein.suffixCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentDuein.supplementalAddress, 6, " ");
                dmlssLayout += StringUtil.safeRightPad(currentDuein.signalCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentDuein.fundCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentDuein.distributionCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentDuein.cognizanceCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentDuein.projectCode, 3, " ");
                dmlssLayout += StringUtil.safeRightPad("", 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentDuein.createdDate, 8, " ");
                dmlssLayout += StringUtil.safeRightPad("", 17, " ");
                dmlssLayout += StringUtil.safeRightPad(currentDuein.customerId,6," ");
                dmlssLayout += StringUtil.safeRightPad("", 8, " ");
                dmlssLayout += StringUtil.safeRightPad(currentDuein.estimatedShipDate, 8, " ");
                dmlssLayout += StringUtil.safeRightPad("", 17, " ");
                dmlssLayout += StringUtil.safeRightPad(currentDuein.modeOfShipment, 1, " ");

                response.dmlssStyleResults.add(dmlssLayout);
            }
        }

        return response;
    }

    private class DriverVariables {
        String potentialRic = "   ";
        boolean brForRic = false;
        String docNumRp30 = "";
        boolean fa202EqualsB5 = false;
        String potentialFundCode = "";
    }
}
