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
import logicole.servers.communications.business.translation.datamodel.inbound.WarehouseShippingAdviceEdi945;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

@ApplicationScoped
public class WarehouseShippingAdviceInboundEdi945Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiValidationManager ediValidationManager;

    public LowLevelInboundTranslationResponse translateInboundWarehouseShippingAdvice(String ediDocument) {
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

            if (!StringUtil.safeEquals(documentIdCode, EdiConstants.DOCUMENT_TYPE_945)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("EDI document type is incorrect. Expected %s, got %s.",
                    EdiConstants.DOCUMENT_TYPE_945, documentIdCode);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "ST01";
                errorUtility.getTranslationErrors().add(error);
            } else {
                int firstW12SegmentIndex = findFirstW12SegmentIndex(doc);

                if (firstW12SegmentIndex >= 0) {
                    processHeaderValues(doc, driverVariables, firstW12SegmentIndex, errorUtility);
                    processW12Loop(doc, driverVariables, firstW12SegmentIndex, response, errorUtility);
                }
            }
        } catch (ApplicationException ioe) {
            TranslationError error = new TranslationError();
            error.errorMessage = String.format("Could not parse EDI %s Warehouse Shipping Advice document: %s",
                EdiConstants.DOCUMENT_TYPE_945, ioe.getMessage());
            error.location = "0";
            error.originalData = ediDocument;
            error.valueInError = "";
            errorUtility.getTranslationErrors().add(error);
        }

        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    private void processW12Loop(X12Document doc,
                                DriverVariables driverVariables,
                                int firstW12SegmentIndex,
                                LowLevelInboundTranslationResponse response,
                                TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();
        WarehouseShippingAdviceEdi945 currentAdvice = null;

        for (int idx = firstW12SegmentIndex; idx < segments.size(); idx++) {
            String segmentName = segments.get(idx).getSegmentName();
            switch (segmentName) {
                case EdiConstants.W12_SEGMENT:
                    if (Objects.nonNull(currentAdvice)) {
                        response.translationResults.add(currentAdvice);
                    }
                    currentAdvice = new WarehouseShippingAdviceEdi945();
                    currentAdvice.documentIdentifierCode = EdiConstants.DOCUMENT_TYPE_945;
                    currentAdvice.transportationTypeCode = driverVariables.potentialTransTypeCode;
                    break;
                case EdiConstants.N9_SEGMENT:
                    X12Segment n9Segment = segments.get(idx);
                    ediValidationManager.validateN9Segment(n9Segment, errorUtility);
                    processN9Segment(doc, n9Segment, currentAdvice);
                    break;
                case EdiConstants.LQ_SEGMENT:
                    X12Segment lqSegment = segments.get(idx);
                    ediValidationManager.validateLqSegment(lqSegment, errorUtility);
                    processLqSegment(lqSegment, currentAdvice);
                    break;
                case EdiConstants.G62_SEGMENT:
                    if (currentAdvice != null && StringUtil.isBlankOrNull(currentAdvice.shipDate)) {
                        X12Segment g62Segment = segments.get(idx);
                        ediValidationManager.validateG62Segment(g62Segment, errorUtility);
                        processG62Segment(g62Segment, currentAdvice);
                    }
                    break;
                default:
                    break;
            }
        }

        if (Objects.nonNull(currentAdvice)) {
            response.translationResults.add(currentAdvice);
        }
    }

    private void processG62Segment(X12Segment g62Segment, WarehouseShippingAdviceEdi945 currentAdvice) {
        String g6201 = g62Segment.lookupElement("G6201");
        String g6202 = g62Segment.lookupElement("G6202");

        currentAdvice.shipDateCode = g6201;
        currentAdvice.shipDate = g6202;
    }

    private void processLqSegment(X12Segment lqSegment, WarehouseShippingAdviceEdi945 currentAdvice) {
        String lq01 = lqSegment.lookupElement("LQ01");
        String lq02 = lqSegment.lookupElement("LQ02");

        if (StringUtil.safeEquals(lq01, "BC") || StringUtil.safeEquals(lq01, "81")) {
            currentAdvice.indCodeQualifier = lq01;
            currentAdvice.indCode = lq02;
        }
    }

    private void processN9Segment(X12Document doc, X12Segment n9Segment, WarehouseShippingAdviceEdi945 currentAdvice) {
        String n901 = n9Segment.lookupElement("N901");
        String n902 = n9Segment.lookupElement("N902");
        String n907 = n9Segment.lookupElement("N907");

        if (StringUtil.safeEquals(n901, "TG")) {
            currentAdvice.transportationControlNumber = n902;
        }

        if (StringUtil.safeEquals(n901, "TN")) {
            currentAdvice.documentNumber = n902;
        }

        if (StringUtil.doesStringContain(n907, doc.getComponentElementSeparator(), true)) {
            String[] componentParts = n907.split(Pattern.quote(doc.getComponentElementSeparator()));
            if (componentParts.length > 1 && StringUtil.safeEquals(componentParts[0], "W8")) {
                currentAdvice.suffixCode = componentParts[1];
            }
        }
    }

    private void processHeaderValues(X12Document doc,
                                     DriverVariables driverVariables,
                                     int firstW12SegmentIndex,
                                     TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();

        for (int idx = 0; idx <= firstW12SegmentIndex; idx++) {
            X12Segment segment = segments.get(idx);
            if (StringUtil.safeEquals(segment.getSegmentName(), EdiConstants.W06_SEGMENT)) {
                ediValidationManager.validateW06Segment(segment, errorUtility);
                driverVariables.potentialTransTypeCode = segment.lookupElement("W0611");
                break;
            }
        }
    }

    private int findFirstW12SegmentIndex(X12Document doc) {
        int firstW12SegmentIndex = -1;
        List<X12Segment> segments = doc.getSegments();
        for (int idx = 0; idx < segments.size(); idx++) {
            X12Segment segment = segments.get(idx);
            if (StringUtil.safeEquals(segment.getSegmentName(), EdiConstants.W12_SEGMENT)) {
                firstW12SegmentIndex = idx;
                break;
            }
        }

        return firstW12SegmentIndex;
    }

    public LowLevelInboundTranslationResponse translateInboundWarehouseShippingAdvice(String ediDocument,
                                                                                      boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse response = translateInboundWarehouseShippingAdvice(ediDocument);

        if (includeDmlssLayout && response.translationErrors.isEmpty()) {
            for (int idx = 0; idx < response.translationResults.size(); idx++) {
                WarehouseShippingAdviceEdi945 currentAdvice =
                    (WarehouseShippingAdviceEdi945) response.translationResults.get(idx);
                String dmlssLayout = StringUtil.safeRightPad(currentAdvice.documentIdentifierCode, 3, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAdvice.transportationTypeCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAdvice.indCodeQualifier, 3, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAdvice.indCode, 30, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAdvice.documentNumber, 30, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAdvice.suffixCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAdvice.transportationControlNumber, 30, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAdvice.shipDateCode, 3, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAdvice.shipDate, 8, " ");

                response.dmlssStyleResults.add(dmlssLayout);
            }
        }

        return response;
    }

    private class DriverVariables {
        String potentialTransTypeCode = "";
    }
}
