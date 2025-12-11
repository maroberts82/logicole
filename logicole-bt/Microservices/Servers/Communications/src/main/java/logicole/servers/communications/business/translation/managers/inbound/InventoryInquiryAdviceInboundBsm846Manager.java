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
import logicole.servers.communications.business.translation.datamodel.inbound.InventoryInquiryAdviceEdi846;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

@ApplicationScoped
public class InventoryInquiryAdviceInboundBsm846Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private EdiValidationManager ediValidationManager;

    public LowLevelInboundTranslationResponse translateInboundInventoryInquiryAdvice(String ediDocument) {
        X12Document doc = null;
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        doc = x12DocumentManager.parseX12Document(ediDocument);
        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());

        try {
            List<X12Segment> segments = doc.findSegmentsBySegmentId(EdiConstants.ST_SEGMENT);
            X12Segment stSegment = segments.get(0);
            String documentIdCode = stSegment.lookupElement("ST01");

            if (!StringUtil.safeEquals(documentIdCode, EdiConstants.DOCUMENT_TYPE_846)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("EDI document type is incorrect. Expected %s, got %s.",
                    EdiConstants.DOCUMENT_TYPE_846, documentIdCode);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "ST01";
                errorUtility.getTranslationErrors().add(error);
            } else {
                int firstLinSegmentIndex = findFirstLinSegmentIndex(doc);

                if (firstLinSegmentIndex >= 0) {
                    processLinLoop(doc, firstLinSegmentIndex, response, errorUtility);
                }
            }
        } catch (ApplicationException ioe) {
            TranslationError error = new TranslationError();
            error.errorMessage = String.format("Could not parse EDI %s Inventory Inquiry Advice document: %s",
                EdiConstants.DOCUMENT_TYPE_846, ioe.getMessage());
            error.location = "0";
            error.originalData = ediDocument;
            error.valueInError = "";
            errorUtility.getTranslationErrors().add(error);
        }

        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    private void processLinLoop(X12Document doc,
                                int firstLinSegmentIndex,
                                LowLevelInboundTranslationResponse response,
                                TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();
        InventoryInquiryAdviceEdi846 currentInquiry = null;

        for (int idx = firstLinSegmentIndex; idx < segments.size(); idx++) {
            String segmentName = segments.get(idx).getSegmentName();
            switch (segmentName) {
                case EdiConstants.LIN_SEGMENT:
                    X12Segment linSegment = segments.get(idx);
                    ediValidationManager.validateLinSegment(linSegment, errorUtility);
                    if (Objects.nonNull(currentInquiry)) {
                        response.translationResults.add(currentInquiry);
                    }
                    currentInquiry = new InventoryInquiryAdviceEdi846();
                    currentInquiry.documentIdentifierCode = EdiConstants.DOCUMENT_TYPE_846;
                    processLinSegment(linSegment, currentInquiry);
                    break;
                case EdiConstants.DTM_SEGMENT:
                    X12Segment dtmSegment = segments.get(idx);
                    ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
                    processDtmSegment(dtmSegment, currentInquiry);
                    break;
                case EdiConstants.LQ_SEGMENT:
                    X12Segment lqSegment = segments.get(idx);
                    ediValidationManager.validateLqSegment(lqSegment, errorUtility);
                    processLqSegment(lqSegment, currentInquiry);
                    break;
                case EdiConstants.QTY_SEGMENT:
                    X12Segment qtySegment = segments.get(idx);
                    ediValidationManager.validateQtySegment(qtySegment, errorUtility);
                    processQtySegment(doc, qtySegment, currentInquiry);
                    break;
                case EdiConstants.N1_SEGMENT:
                    X12Segment n1Segment = segments.get(idx);
                    ediValidationManager.validateN1Segment(n1Segment, errorUtility);
                    processN1Segment(n1Segment, currentInquiry);
                    break;
                default:
                    break;
            }
        }

        if (currentInquiry != null) {
            response.translationResults.add(currentInquiry);
        }
    }

    private void processN1Segment(X12Segment n1Segment, InventoryInquiryAdviceEdi846 currentInquiry) {
        String n101 = n1Segment.lookupElement("N101");
        String n103 = n1Segment.lookupElement("N103");
        String n104 = n1Segment.lookupElement("N104");
        String n106 = n1Segment.lookupElement("N106");

        if (StringUtil.safeEquals(n101, "SB")
            && StringUtil.safeEquals(n103, "M4")
            && StringUtil.safeEquals(n106, "TO")) {
            currentInquiry.routingIdentifierCode = n104;
        }
    }

    private void processQtySegment(X12Document doc,
                                   X12Segment qtySegment,
                                   InventoryInquiryAdviceEdi846 currentInquiry) {
        String qty03 = qtySegment.lookupElement("QTY03");
        currentInquiry.quantity = qtySegment.lookupElement("QTY02");

        if (StringUtil.doesStringContain(qty03, doc.getComponentElementSeparator(), true)) {
            String[] componentParts = qty03.split(Pattern.quote(doc.getComponentElementSeparator()));
            currentInquiry.unitOfSale = unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(componentParts[0]);
        } else {
            currentInquiry.unitOfSale = unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(qty03);
        }
    }

    private void processLqSegment(X12Segment lqSegment, InventoryInquiryAdviceEdi846 currentInquiry) {
        String lq01 = lqSegment.lookupElement("LQ01");
        String lq02 = lqSegment.lookupElement("LQ02");

        if (StringUtil.safeEquals(lq01, "0")) {
            currentInquiry.detailDocumentIdCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "83")) {
            currentInquiry.conditionCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "FC")) {
            currentInquiry.typePhysicalInventoryCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "DF")) {
            currentInquiry.mediaStatusCode = lq02;
        }
    }

    private void processDtmSegment(X12Segment dtmSegment, InventoryInquiryAdviceEdi846 currentInquiry) {
        String dtm01 = dtmSegment.lookupElement("DTM01");
        String dtm02 = dtmSegment.lookupElement("DTM02");

        if (StringUtil.safeEquals(dtm01, "090")) {
            currentInquiry.startDate = dtm02;
        }

        if (StringUtil.safeEquals(dtm01, "091")) {
            currentInquiry.endDate = dtm02;
        }
    }

    private void processLinSegment(X12Segment linSegment, InventoryInquiryAdviceEdi846 currentInquiry) {
        String lin02 = linSegment.lookupElement("LIN02");
        String lin03 = linSegment.lookupElement("LIN03");

        if (StringUtil.safeEquals(lin02, "A3")) {
            currentInquiry.itemIdVendorNumber = lin03;
            currentInquiry.controlNumber = "";
        }

        if (StringUtil.safeEquals(lin02, "FS")) {
            currentInquiry.controlNumber = lin03;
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

    public LowLevelInboundTranslationResponse translateInboundInventoryInquiryAdvice(String ediDocument, boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse response = translateInboundInventoryInquiryAdvice(ediDocument);

        if (includeDmlssLayout && response.translationErrors.isEmpty()) {
            for (int idx = 0; idx < response.translationResults.size(); idx++) {
                InventoryInquiryAdviceEdi846 materialObligation =
                    (InventoryInquiryAdviceEdi846) response.translationResults.get(idx);
                String dmlssLayout = StringUtil.safeRightPad(materialObligation.detailDocumentIdCode, 3, " ")
                    + StringUtil.safeRightPad(materialObligation.routingIdentifierCode, 3, " ")
                    + StringUtil.safeRightPad(materialObligation.mediaStatusCode, 1, " ")
                    + StringUtil.safeRightPad(materialObligation.itemIdVendorNumber, 32, " ")
                    + StringUtil.safeRightPad(materialObligation.unitOfSale, 2, " ");
                dmlssLayout += StringUtil.safeLeftPad(materialObligation.quantity, 5, "0");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.controlNumber, 15, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.startDate, 8, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.endDate, 8, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.conditionCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(materialObligation.typePhysicalInventoryCode, 1, " ");

                response.dmlssStyleResults.add(dmlssLayout);
            }
        }

        return response;
    }
}
