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
import logicole.servers.communications.business.translation.datamodel.inbound.OrderStatusReportEdi870;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ApplicationScoped
public class OrderStatusReportEdi870Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private EdiValidationManager ediValidationManager;

    public LowLevelInboundTranslationResponse translateOrderStatusReport(String ediDocument) {
        X12Document doc = null;
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        DriverVariables driverVariables = new DriverVariables();
        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        doc = x12DocumentManager.parseX12Document(ediDocument);
        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());

        try {
            List<X12Segment> segments = doc.findSegmentsBySegmentId(EdiConstants.ST_SEGMENT);
            X12Segment stSegment = segments.get(0);
            String documentIdCode = stSegment.lookupElement("ST01");

            if (!StringUtil.safeEquals(documentIdCode, EdiConstants.DOCUMENT_TYPE_870)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("EDI document type is incorrect. Expected %s, got %s.", EdiConstants.DOCUMENT_TYPE_870, documentIdCode);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "ST01";
                errorUtility.getTranslationErrors().add(error);
            } else {
                initializeDriverVariables(doc, driverVariables);
                int firstHlSegmentIndex = findFirstHlSegmentIndex(doc);

                if (firstHlSegmentIndex >= 0) {
                    processHlSegmentLoop(doc, driverVariables, firstHlSegmentIndex, response, errorUtility);
                }
            }
        } catch (ApplicationException ioe) {
            TranslationError error = new TranslationError();
            error.errorMessage = "Could not parse EDI 870 Order Status Report document: " + ioe.getMessage();
            error.location = "0";
            error.originalData = ediDocument;
            error.valueInError = "";
            errorUtility.getTranslationErrors().add(error);
        }

        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    protected void processHlSegmentLoop(X12Document doc,
                                        DriverVariables driverVariables,
                                        int firstHlSegmentIndex,
                                        LowLevelInboundTranslationResponse response,
                                        TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();
        OrderStatusReportEdi870 currentReport = null;

        for (int idx = firstHlSegmentIndex; idx < segments.size(); idx++) {
            String segmentName = segments.get(idx).getSegmentName();
            switch (segmentName) {
                case  EdiConstants.HL_SEGMENT:
                    ediValidationManager.validateHlSegment(segments.get(idx), errorUtility);
                    if (currentReport != null) {
                        response.translationResults.add(currentReport);
                    }
                    currentReport = new OrderStatusReportEdi870();
                    currentReport.documentIdentifierCode = EdiConstants.DOCUMENT_TYPE_870;
                    break;
                case EdiConstants.DTM_SEGMENT:
                    X12Segment dtmSegment = segments.get(idx);
                    ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
                    processDtmSegment(currentReport, dtmSegment, driverVariables);
                    break;
                case EdiConstants.CS_SEGMENT:
                    X12Segment csSegment = segments.get(idx);
                    processCsSegment(currentReport, csSegment);
                    break;
                case EdiConstants.REF_SEGMENT:
                    X12Segment refSegment = segments.get(idx);
                    ediValidationManager.validateRefSegment(refSegment, errorUtility);
                    processRefSegment(doc, currentReport, refSegment, driverVariables);
                    break;
                case EdiConstants.N1_SEGMENT:
                    X12Segment n1Segment = segments.get(idx);
                    ediValidationManager.validateN1Segment(n1Segment, errorUtility);
                    processN1Segment(currentReport, n1Segment, driverVariables);
                    break;
                case EdiConstants.LQ_SEGMENT:
                    X12Segment lqSegment = segments.get(idx);
                    ediValidationManager.validateLqSegment(lqSegment, errorUtility);
                    processLqSegment(currentReport, lqSegment, driverVariables);
                    break;
                case EdiConstants.PO1_SEGMENT:
                    X12Segment po1Segment = segments.get(idx);
                    ediValidationManager.validatePo1Segment(po1Segment, errorUtility);
                    processPo1Segment(currentReport, po1Segment, driverVariables);
                    break;
                case EdiConstants.QTY_SEGMENT:
                    X12Segment qtySegment = segments.get(idx);
                    ediValidationManager.validateQtySegment(qtySegment, errorUtility);
                    processQtySegment(qtySegment, driverVariables);
                    break;
                default:
                    break;
            }
        }

        if (currentReport != null) {
            response.translationResults.add(currentReport);
        }
    }

    protected void processQtySegment(X12Segment qtySegment,
                                     DriverVariables driverVariables) {
        String qty01 = qtySegment.lookupElement("QTY01");
        String qty02 = qtySegment.lookupElement("QTY02");

        if (StringUtil.safeEquals(qty01, "57") && driverVariables.dicIsABOrAE) {
            driverVariables.holdMinOrderQty = qty02;
        }
    }

    protected void processPo1Segment(OrderStatusReportEdi870 currentReport,
                                     X12Segment po1Segment,
                                     DriverVariables driverVariables) {
        String po101 = po1Segment.lookupElement("PO101");
        String po102 = po1Segment.lookupElement("PO102");
        String po103 = po1Segment.lookupElement("PO103");
        String po104 = po1Segment.lookupElement("PO104");
        String po107 = po1Segment.lookupElement("PO107");
        String po108 = po1Segment.lookupElement("PO108");

        if (driverVariables.dicIsABOrAE) {
            if (!StringUtil.isBlankOrNull(po101)) {
                currentReport.suffixCode = po101;
            }

            if (!StringUtil.isBlankOrNull(po102)) {
                currentReport.quantity = po102;
            }

            if (!StringUtil.isBlankOrNull(po103)) {
                currentReport.unitOfSale = unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(po103);
            }

            if (!StringUtil.isBlankOrNull(po104)) {
                driverVariables.holdUnitPrice = po104;
            }

            if (!StringUtil.isBlankOrNull(po107)) {
                currentReport.itemIdVendorNumber = po107.length() >= 32 ? po107.substring(0, 32) : po107;
            }

            processPo108ForUnitOfIssue(driverVariables, po108);
        }
    }

    private void processPo108ForUnitOfIssue(DriverVariables driverVariables, String po108) {
        if (!StringUtil.isBlankOrNull(po108)) {
            driverVariables.holdUnitOfIssue = unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(po108);
        }
    }

    protected void processLqSegment(OrderStatusReportEdi870 currentReport,
                                    X12Segment lqSegment,
                                    DriverVariables driverVariables) {
        String lq01 = lqSegment.lookupElement("LQ01");
        String lq02 = lqSegment.lookupElement("LQ02");

        if (StringUtil.safeEquals(lq01, "0")) {
            String dic = lq02;
            if (driverVariables.dicIsAB) {
                currentReport.detailDocumentIdCode = dic;
                currentReport.statusCode = "BV";
            }

            if (driverVariables.dicIsAE) {
                if (StringUtil.safeEquals(dic, "AE1")) {
                    currentReport.detailDocumentIdCode = dic;
                }

                if (StringUtil.safeEquals(dic, "AE2")) {
                    currentReport.detailDocumentIdCode = "AE1";
                }
            }

            currentReport.routingIdentifierCode = driverVariables.ric;
        }

        processLqSegmentForStatusCode(lq01, lq02, currentReport, driverVariables);
        processLqSegmentForABorAE(lq01, lq02, currentReport, driverVariables);
    }

    private void processLqSegmentForStatusCode(String lq01,
                                               String lq02,
                                               OrderStatusReportEdi870 currentReport,
                                               DriverVariables driverVariables) {
        if (StringUtil.safeEquals(lq01, "81") && driverVariables.dicIsABOrAE) {
            currentReport.statusCode = lq02;
            if (StringUtil.safeEquals(lq02, "CE")) {
                currentReport.statusScheduleCode = driverVariables.holdStatusScheduleCode;
                currentReport.unitOfIssue = driverVariables.holdUnitOfIssue;
            } else {
                currentReport.unitPrice = driverVariables.holdUnitPrice;
            }

            if (StringUtil.safeEquals(lq02, "C8")) {
                currentReport.minimumOrderQuantity = driverVariables.holdMinOrderQty;
            }
        }
    }

    private void processLqSegmentForABorAE(String lq01,
                                           String lq02,
                                           OrderStatusReportEdi870 currentReport,
                                           DriverVariables driverVariables) {
        if (driverVariables.dicIsABOrAE) {
            if (StringUtil.safeEquals(lq01, "DF")) {
                currentReport.mediaStatusCode = lq02;
            }

            if (StringUtil.safeEquals(lq01, "A9")) {
                currentReport.supplementalAddress = lq02;
            }

            if (StringUtil.safeEquals(lq01, "DE")) {
                currentReport.signalCode = lq02;
            }

            if (StringUtil.safeEquals(lq01, "AK")) {
                currentReport.distributionCode = lq02;
            }

            if (StringUtil.safeEquals(lq01, "COG")) {
                currentReport.cognizanceCode = lq02;
            }

            if (StringUtil.safeEquals(lq01, "78")) {
                currentReport.projectCode = lq02;
            }

            if (StringUtil.safeEquals(lq01, "79")) {
                currentReport.priorityCode = lq02;
            }
        }
    }

    protected  void processN1Segment(OrderStatusReportEdi870 currentReport,
                                     X12Segment n1Segment,
                                     DriverVariables driverVariables) {
        String n101 = n1Segment.lookupElement("N101");
        String n103 = n1Segment.lookupElement("N103");
        String n106 = n1Segment.lookupElement("N106");

        if (driverVariables.dicIsABOrAE) {
            if (StringUtil.safeEquals(n101, "Z8") && StringUtil.safeEquals(n103, "M4")) {
                currentReport.sourceOfSupply = n1Segment.lookupElement("N104");
            }

            if (StringUtil.safeEquals(n101, "Z1")
                && StringUtil.safeEquals(n103, "10")
                && StringUtil.safeEquals(n106, "TO")) {
                currentReport.customerId = n1Segment.lookupElement("N104");
            }
        }
    }

    protected void processCsSegment(OrderStatusReportEdi870 currentReport, X12Segment csSegment) {
        // In DMLSS we have a condition where the DIC must be an AB*. Monte changed this for LogiCole so we do not
        // require the DIC to be AB*
        String cs01 = csSegment.lookupElement("CS01");
        String cs03 = csSegment.lookupElement("CS03");

        if (!StringUtil.isBlankOrNull(cs01)) {
            currentReport.contractNumber = cs01;
        }

        if (!StringUtil.isBlankOrNull(cs03)) {
            currentReport.callNumber = cs03;
        }
    }

    protected void processRefSegment(X12Document doc,
                                     OrderStatusReportEdi870 currentReport,
                                     X12Segment refSegment,
                                     DriverVariables driverVariables) {
        String ref01 = refSegment.lookupElement("REF01");
        String ref02 = refSegment.lookupElement("REF02");

        if (StringUtil.safeEquals(ref01, "TN") && driverVariables.dicIsABOrAE) {
            currentReport.documentNumber = ref02;
        }

        if (StringUtil.safeEquals(ref01, "FG") && StringUtil.safeEquals(ref02, "FC") && driverVariables.dicIsABOrAE) {
            String ref04 = refSegment.lookupElement("REF04");

            if (ref04.startsWith("FU")) {
                List<String> componentList =
                    new ArrayList<>(Arrays.asList(ref04.split(doc.getComponentElementSeparator())));

                if (componentList.size() > 1) {
                    currentReport.fundCode = componentList.get(1);
                }
            }
        }

        if (StringUtil.safeEquals(ref01, "W6") && driverVariables.dicIsABOrAE) {
            driverVariables.holdStatusScheduleCode = ref02;
        }
    }

    protected void processDtmSegment(OrderStatusReportEdi870 currentReport,
                                     X12Segment dtmSegment,
                                     DriverVariables driverVariables) {
        String dtm01 = dtmSegment.lookupElement("DTM01");

        if (StringUtil.safeEquals(dtm01, "097") && driverVariables.dicIsAE) {
            currentReport.createdDate = dtmSegment.lookupElement("DTM02");
        }

        if (StringUtil.safeEquals(dtm01, "369") && driverVariables.dicIsABOrAE) {
            currentReport.estimatedShipDate = dtmSegment.lookupElement("DTM02");
        }
    }

    protected int findFirstHlSegmentIndex(X12Document doc) {
        int hlSegmentIndex = -1;
        List<X12Segment> segments = doc.getSegments();
        for (int idx = 0; idx < segments.size(); idx++) {
            if (segments.get(idx).getSegmentName().equals(EdiConstants.HL_SEGMENT)) {
                hlSegmentIndex = idx;
                break;
            }
        }

        return hlSegmentIndex;
    }

    private void initializeDriverVariables(X12Document doc, DriverVariables driverVariables) {
        List<X12Segment> bsrSegments = doc.findSegmentsBySegmentId(EdiConstants.BSR_SEGMENT);
        X12Segment bsrSegment = bsrSegments.get(0);
        List<X12Segment> n1Segments = doc.findSegmentsBySegmentId(EdiConstants.N1_SEGMENT);
        X12Segment n1Segment = n1Segments.get(0);
        String bsr01 = bsrSegment.lookupElement("BSR01");
        String bsr02 = bsrSegment.lookupElement("BSR02");
        String bsr03 = bsrSegment.lookupElement("BSR03");
        String bsr11 = bsrSegment.lookupElement("BSR11");
        String n101 = n1Segment.lookupElement("N101");
        String n103 = n1Segment.lookupElement("N103");
        String n106 = n1Segment.lookupElement("N106");

        if (StringUtil.safeEquals(n101, "Z4")
            && StringUtil.safeEquals(n103, "M4")
            && StringUtil.safeEquals(n106, "FR")
            &&
            (StringUtil.safeEquals(bsr01, "7")
                && StringUtil.safeEquals(bsr02, "PP")
                && StringUtil.safeEquals(bsr03, "Z")
                && StringUtil.safeEquals(bsr11, "00"))
            ||
            ((StringUtil.safeEquals(bsr01, "4")
                || StringUtil.safeEquals(bsr01, "5"))
                && StringUtil.safeEquals(bsr02, "CO")
                && StringUtil.safeEquals(bsr03, "Z")
                && StringUtil.safeEquals(bsr11, "00"))) {
            driverVariables.ric = n1Segment.lookupElement("N104");
        }

        if (StringUtil.safeEquals(bsr01, "4")) {
            driverVariables.dicIsAE = true;
            driverVariables.dicIsABOrAE = true;
        }

        if (StringUtil.safeEquals(bsr01, "5")) {
            driverVariables.dicIsAB = true;
            driverVariables.dicIsABOrAE = true;
        }
    }

    public LowLevelInboundTranslationResponse translateOrderStatusReport(String ediDocument, boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse response = translateOrderStatusReport(ediDocument);

        if (includeDmlssLayout && response.translationErrors.isEmpty()) {
            for (int idx = 0; idx < response.translationResults.size(); idx++) {
                OrderStatusReportEdi870 currentReport = (OrderStatusReportEdi870) response.translationResults.get(idx);
                String dmlssLayout = StringUtil.safeRightPad(currentReport.detailDocumentIdCode, 3, " ")
                    + StringUtil.safeRightPad(currentReport.routingIdentifierCode, 3, " ")
                    + StringUtil.safeRightPad(currentReport.mediaStatusCode, 1, " ")
                    + StringUtil.safeRightPad(currentReport.itemIdVendorNumber, 32, " ")
                    + StringUtil.safeRightPad(currentReport.unitOfSale, 2, " ");
                if (!StringUtil.isBlankOrNull(currentReport.minimumOrderQuantity)) {
                    dmlssLayout += StringUtil.safeRightPad(currentReport.minimumOrderQuantity, 5, " ");
                } else {
                    dmlssLayout += StringUtil.safeRightPad(currentReport.quantity, 5, " ");
                }

                dmlssLayout += StringUtil.safeRightPad(currentReport.documentNumber, 14, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.suffixCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.supplementalAddress, 6, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.signalCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.fundCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.distributionCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.cognizanceCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.projectCode, 3, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.priorityCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.createdDate, 8, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.statusCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.sourceOfSupply, 3, " ");

                if (!StringUtil.isBlankOrNull(currentReport.unitPrice)) {
                    dmlssLayout += StringUtil.safeLeftPad(currentReport.unitPrice, 11, "0");
                } else {
                    dmlssLayout += StringUtil.safeLeftPad(currentReport.unitPrice, 11, " ");
                }
                dmlssLayout += " ";
                dmlssLayout += StringUtil.safeRightPad(currentReport.customerId, 6, " ");
                dmlssLayout += StringUtil.safeRightPad("", 34, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.contractNumber, 25, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.callNumber, 19, " ");
                dmlssLayout += StringUtil.safeRightPad(" ", 10, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReport.estimatedShipDate, 8, " ");

                response.dmlssStyleResults.add(dmlssLayout);
            }
        }

        return response;
    }

        private class DriverVariables {
        String ric = "   ";
        boolean dicIsAB = false;
        boolean dicIsAE = false;
        boolean dicIsABOrAE = false;
        String holdStatusScheduleCode = null;
        String holdUnitPrice = null;
        String holdUnitOfIssue = null;
        String holdMinOrderQty = null;
    }
}
