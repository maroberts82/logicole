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
import logicole.servers.communications.business.translation.datamodel.inbound.MaterialObligationValidationEDI517M;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.regex.Pattern;

@ApplicationScoped
public class MaterialObligationValidationInbound517MManager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiValidationManager ediValidationManager;

    public LowLevelInboundTranslationResponse translateInboundMaterialObligation(String ediDocument) {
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

            if (!StringUtil.safeEquals(documentIdCode, EdiConstants.DOCUMENT_TYPE_517)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("EDI document type is incorrect. Expected %s, got %s.",
                    EdiConstants.DOCUMENT_TYPE_517, documentIdCode);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "ST01";
                errorUtility.getTranslationErrors().add(error);
            } else {
                int firstQtySegmentIndex = findFirstQTYSegmentIndex(doc);

                if (firstQtySegmentIndex >= 0) {
                    processHeaderValues(doc, driverVariables, firstQtySegmentIndex, errorUtility);
                    processQtyLoop(doc, driverVariables, firstQtySegmentIndex, response, errorUtility);
                }
            }
        } catch (ApplicationException ioe) {
            TranslationError error = new TranslationError();
            error.errorMessage = String.format("Could not parse EDI %s Material Obligation Validation document: %s",
                EdiConstants.DOCUMENT_TYPE_517, ioe.getMessage());
            error.location = "0";
            error.originalData = ediDocument;
            error.valueInError = "";
            errorUtility.getTranslationErrors().add(error);
        }

        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    private void processQtyLoop(X12Document doc,
                                DriverVariables driverVariables,
                                int firstQtySegmentIndex,
                                LowLevelInboundTranslationResponse response,
                                TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();
        MaterialObligationValidationEDI517M materialObligation = null;

        for (int idx = firstQtySegmentIndex; idx < segments.size(); idx++) {
            String segmentName = segments.get(idx).getSegmentName();
            switch (segmentName) {
                case EdiConstants.QTY_SEGMENT:
                    X12Segment qtySegment = segments.get(idx);
                    if (StringUtil.safeEquals(qtySegment.lookupElement("QTY01"), "63")) {
                        ediValidationManager.validateQtySegment(qtySegment, errorUtility);
                        if (materialObligation != null) {
                            response.translationResults.add(materialObligation);
                        }
                        materialObligation = new MaterialObligationValidationEDI517M();
                        materialObligation.documentIdentifierCode = EdiConstants.DOCUMENT_TYPE_517;
                        materialObligation.routingIdentifierCode = driverVariables.ric;
                        materialObligation.cutoffDate = driverVariables.cutoffDate;
                        materialObligation.respondByDate = driverVariables.respondByDate;
                        processQtySegment(doc, qtySegment, materialObligation);
                    }
                    break;
                case EdiConstants.N9_SEGMENT:
                    X12Segment n9Segment = segments.get(idx);
                    ediValidationManager.validateN9Segment(n9Segment, errorUtility);
                    processN9Segment(doc, n9Segment, materialObligation);
                    break;
                case EdiConstants.G62_SEGMENT:
                    X12Segment g62Segment = segments.get(idx);
                    ediValidationManager.validateG62Segment(g62Segment, errorUtility);
                    processG62Segment(g62Segment, materialObligation);
                    break;
                case EdiConstants.LQ_SEGMENT:
                    X12Segment lqSegment = segments.get(idx);
                    ediValidationManager.validateLqSegment(lqSegment, errorUtility);
                    processLqSegment(lqSegment, materialObligation);
                    break;
                case EdiConstants.FA2_SEGMENT:
                    X12Segment fa2Segment = segments.get(idx);
                    ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
                    processFa2Segment(fa2Segment, materialObligation);
                    break;
                default:
                    break;
            }
        }

        if (materialObligation != null) {
            response.translationResults.add(materialObligation);
        }
    }

    private void processFa2Segment(X12Segment fa2Segment, MaterialObligationValidationEDI517M materialObligation) {
        String fa201 = fa2Segment.lookupElement("FA201");
        String fa202 = fa2Segment.lookupElement("FA202");

        if (StringUtil.safeEquals(fa201, "B5")) {
            materialObligation.fundCode = fa202;
        }
    }

    private void processLqSegment(X12Segment lqSegment,
                                  MaterialObligationValidationEDI517M materialObligation) {
        String lq01 = lqSegment.lookupElement("LQ01");
        String lq02 = lqSegment.lookupElement("LQ02");

        if (StringUtil.safeEquals(lq01, "0")) {
            materialObligation.detailDocumentIdCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "81")) {
            materialObligation.statusCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "AK") && lq02.trim().length() >= 1) {
            materialObligation.distributionCode = lq02.substring(0, 1);   //MapForce only uses the first character of lq02
        }

        if (StringUtil.safeEquals(lq01, "DE")) {
            materialObligation.signalCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "DF")) {
            materialObligation.mediaStatusCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "A9")) {
            materialObligation.supplementalAddress = lq02;
        }

        if (StringUtil.safeEquals(lq01, "78")) {
            materialObligation.projectCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "79")) {
            materialObligation.priorityCode = lq02;
        }

        // The MapForce map does not map the cognizantCode. Therefore, the militaryServiceId is not used either.
    }

    private void processG62Segment(X12Segment g62Segment, MaterialObligationValidationEDI517M materialObligation) {
        String g6201 = g62Segment.lookupElement("G6201");
        String g6202 = g62Segment.lookupElement("G6202");

        if (StringUtil.safeEquals(g6201, "CA")) {
            materialObligation.cutoffDate = g6202;
        }

        if (StringUtil.safeEquals(g6201, "64")) {
            materialObligation.respondByDate = g6202;
        }

        if (StringUtil.safeEquals(g6201, "17")) {
            materialObligation.estimatedDeliveryDate = g6202;
        }
    }

    private void processN9Segment(X12Document doc,
                                  X12Segment n9Segment,
                                  MaterialObligationValidationEDI517M materialObligation) {
        String n901 = n9Segment.lookupElement("N901");
        String n902 = n9Segment.lookupElement("N902");
        String n907 = n9Segment.lookupElement("N907");

        if (StringUtil.safeEquals(n901, "TN")) {
            materialObligation.documentNumber = n9Segment.lookupElement("N902");
        }

        if (StringUtil.safeEquals(n901, "NS")) {
            if (n902.trim().length() > 13) {
                materialObligation.itemIdVendorNumber = n902.substring(0, 13);
            } else {
                materialObligation.itemIdVendorNumber = n902;
            }
        }

        if (!StringUtil.isBlankOrNull(n907) && n907.contains(doc.getComponentElementSeparator())) {
            String[] componentParts = n907.split(Pattern.quote(doc.getComponentElementSeparator()));
            if (componentParts.length > 1 && StringUtil.safeEquals(componentParts[0], "W8")) {
                materialObligation.suffixCode = componentParts[1];
            }
        }
    }

    private void processQtySegment(X12Document doc,
                                   X12Segment qtySegment,
                                   MaterialObligationValidationEDI517M materialObligation) {
        materialObligation.quantity = qtySegment.lookupElement("QTY02");
        String qty03 = qtySegment.lookupElement("QTY03");

        if (qty03.contains(doc.getComponentElementSeparator())) {
            String[] componentParts = qty03.split(Pattern.quote(doc.getComponentElementSeparator()));
            materialObligation.unitOfSale = componentParts[0];
        } else {
            materialObligation.unitOfSale = qty03;
        }
    }

    private void processHeaderValues(X12Document doc,
                              DriverVariables driverVariables,
                              int firstQtySegmentIndex,
                              TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();

        for (int idx = 0; idx < firstQtySegmentIndex; idx++) {
            X12Segment segment = segments.get(idx);
            if (StringUtil.safeEquals(segment.getSegmentName(), EdiConstants.G62_SEGMENT)) {
                processHeaderG62Segment(segment, driverVariables, errorUtility);
            }

            if (StringUtil.safeEquals(segment.getSegmentName(), EdiConstants.N1_SEGMENT)) {
                processHeaderN1Segment(segment, driverVariables, errorUtility);
            }
        }
    }

    private void processHeaderG62Segment(X12Segment g62Segment,
                                         DriverVariables driverVariables,
                                         TranslationErrorUtility errorUtility) {
        String g6201 = g62Segment.lookupElement("G6201");
        String g6202 = g62Segment.lookupElement("G6202");

        ediValidationManager.validateG62Segment(g62Segment, errorUtility);
        if (StringUtil.safeEquals(g6201, "CA")) {
            driverVariables.cutoffDate = g6202;
        }

        if (StringUtil.safeEquals(g6201, "64")) {
            driverVariables.respondByDate = g6202;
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
            driverVariables.ric = n104;
        }
    }

    private int findFirstQTYSegmentIndex(X12Document doc) {
        int firstQtySegmentIndex = -1;
        List<X12Segment> segments = doc.getSegments();
        for (int idx = 0; idx < segments.size(); idx++) {
            X12Segment segment = segments.get(idx);
            if (StringUtil.safeEquals(segment.getSegmentName(), EdiConstants.QTY_SEGMENT)) {
                firstQtySegmentIndex = idx;
                break;
            }
        }

        return firstQtySegmentIndex;
    }

    public LowLevelInboundTranslationResponse translateInboundMaterialObligation(String ediDocument, boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse response = translateInboundMaterialObligation(ediDocument);

        if (includeDmlssLayout && response.translationErrors.isEmpty()) {
            for (int idx = 0; idx < response.translationResults.size(); idx++) {
                MaterialObligationValidationEDI517M materialObligation =
                    (MaterialObligationValidationEDI517M) response.translationResults.get(idx);
                String dmlssLayout = StringUtil.safeRightPad(materialObligation.detailDocumentIdCode, 3, " ")
                    + StringUtil.safeRightPad(materialObligation.routingIdentifierCode, 3, " ")
                    + StringUtil.safeRightPad(materialObligation.mediaStatusCode, 1, " ")
                    + StringUtil.safeRightPad(materialObligation.itemIdVendorNumber, 32, " ")
                    + StringUtil.safeRightPad(materialObligation.unitOfSale, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.quantity, 5, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.documentNumber, 14, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.suffixCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.supplementalAddress, 6, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.signalCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.fundCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.distributionCode, 3, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.projectCode, 3, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.priorityCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.cutoffDate, 8, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.statusCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad("", 29, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.estimatedDeliveryDate, 8, " ");
                dmlssLayout += StringUtil.safeRightPad("", 52, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.respondByDate, 8, " ");

                response.dmlssStyleResults.add(dmlssLayout);
            }
        }

        return response;
    }

    private class DriverVariables {
        String ric = "   ";
        String cutoffDate = "";
        String respondByDate = "";
    }
}