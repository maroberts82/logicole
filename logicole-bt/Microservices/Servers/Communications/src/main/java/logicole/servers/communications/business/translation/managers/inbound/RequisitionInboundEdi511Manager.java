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
import logicole.servers.communications.business.translation.datamodel.inbound.RequisitionEdi511;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class RequisitionInboundEdi511Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private EdiValidationManager ediValidationManager;

    public LowLevelInboundTranslationResponse translateInboundRequisition(String ediDocument) {
        X12Document doc = null;
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        doc = x12DocumentManager.parseX12Document(ediDocument);
        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());

        try {
            List<X12Segment> segments = doc.findSegmentsBySegmentId(EdiConstants.ST_SEGMENT);
            X12Segment stSegment = segments.get(0);
            String documentIdCode = stSegment.lookupElement("ST01");

            if (!StringUtil.safeEquals(documentIdCode, EdiConstants.DOCUMENT_TYPE_511)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("EDI document type is incorrect. Expected %s, got %s.",
                    EdiConstants.DOCUMENT_TYPE_511, documentIdCode);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "ST01";
                errorUtility.getTranslationErrors().add(error);
            } else {
                int firstLxSegmentIndex = findFirstLxSegmentIndex(doc);

                if (firstLxSegmentIndex >= 0) {
                    processDetailLoop(doc,  firstLxSegmentIndex, response, errorUtility);
                }
            }
        } catch (ApplicationException ioe) {
            TranslationError error = new TranslationError();
            error.errorMessage = String.format("Could not parse EDI %s Requisition document: %s",
                EdiConstants.DOCUMENT_TYPE_511, ioe.getMessage());
            error.location = "0";
            error.originalData = ediDocument;
            error.valueInError = "";
            errorUtility.getTranslationErrors().add(error);
        }

        doc = x12DocumentManager.parseX12Document(ediDocument);
        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());

        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    private void processDetailLoop(X12Document doc,
                                   int firstLxSegmentIndex,
                                   LowLevelInboundTranslationResponse response,
                                   TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();
        RequisitionEdi511 currentRequisition = null;

        for (int idx = firstLxSegmentIndex; idx < segments.size(); idx++) {
            String segmentName = segments.get(idx).getSegmentName();
            switch (segmentName) {
                case EdiConstants.LX_SEGMENT:
                    if (Objects.nonNull(currentRequisition)) {
                        response.translationResults.add(currentRequisition);
                    }
                    currentRequisition = new RequisitionEdi511();
                    break;
                case EdiConstants.N9_SEGMENT:
                    X12Segment n9Segment = segments.get(idx);
                    ediValidationManager.validateN9Segment(n9Segment, errorUtility);
                    processN9Segment(n9Segment, currentRequisition);
                    break;
                case EdiConstants.PO1_SEGMENT:
                    X12Segment po1Segment = segments.get(idx);
                    ediValidationManager.validatePo1Segment(po1Segment, errorUtility);
                    processPo1Segment(po1Segment, currentRequisition);
                    break;
                case EdiConstants.DD_SEGMENT:
                    X12Segment ddSegment = segments.get(idx);
                    ediValidationManager.validateDdSegment(ddSegment, errorUtility);
                    processDdSegment(ddSegment, currentRequisition);
                    break;
                case EdiConstants.G62_SEGMENT:
                    X12Segment g62Segment = segments.get(idx);
                    ediValidationManager.validateG62Segment(g62Segment, errorUtility);
                    processG62Segment(g62Segment, currentRequisition);
                    break;
                case EdiConstants.LQ_SEGMENT:
                    X12Segment lqSegment = segments.get(idx);
                    ediValidationManager.validateLqSegment(lqSegment, errorUtility);
                    processLqSegment(lqSegment, currentRequisition);
                    break;
                case EdiConstants.N1_SEGMENT:
                    X12Segment n1Segment = segments.get(idx);
                    ediValidationManager.validateN1Segment(n1Segment, errorUtility);
                    processN1Segment(n1Segment, currentRequisition);
                    break;
                case EdiConstants.FA2_SEGMENT:
                    X12Segment fa2Segment = segments.get(idx);
                    ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
                    processFa2Segment(fa2Segment, currentRequisition);
                    break;
                default:
                    break;
            }
        }

        if (Objects.nonNull(currentRequisition)) {
            currentRequisition.documentIdentifierCode = EdiConstants.DOCUMENT_TYPE_511;
            response.translationResults.add(currentRequisition);
        }
    }

    private void processFa2Segment(X12Segment fa2Segment, RequisitionEdi511 currentRequisition) {
        String fa201 = fa2Segment.lookupElement("FA201");
        String fa202 = fa2Segment.lookupElement("FA202");

        if (StringUtil.safeEquals(fa201, "B5") && !StringUtil.safeEquals(fa201, "0")) {
            currentRequisition.fundCode = fa202;
        }

        if (StringUtil.safeEquals(fa201, "I1")) {
            currentRequisition.expenseCenter = fa202;
        }
    }

    private void processN1Segment(X12Segment n1Segment, RequisitionEdi511 currentRequisition) {
        String n101 = n1Segment.lookupElement("N101");
        String n103 = n1Segment.lookupElement("N103");
        String n104 = n1Segment.lookupElement("N104");
        String n106 = n1Segment.lookupElement("N106");

        if (StringUtil.safeEquals(n101, "Z4")
            && StringUtil.safeEquals(n103, "M4")
            && StringUtil.safeEquals(n106, "TO")
            && !StringUtil.isBlankOrNull(n104)) {
            currentRequisition.sourceOfSupplyCode = n104;
        }
    }

    private void processG62Segment(X12Segment g62Segment, RequisitionEdi511 currentRequisition) {
        String g6201 = g62Segment.lookupElement("G6201");
        String g6202 = g62Segment.lookupElement("G6202");

        if (StringUtil.safeEquals(g6201, "BD")) {
            currentRequisition.deliveryDate = g6202;
        }
    }

    private void processLqSegment(X12Segment lqSegment, RequisitionEdi511 currentRequisition) {
        String lq01 = lqSegment.lookupElement("LQ01");
        String lq02 = lqSegment.lookupElement("LQ02");

        if (StringUtil.safeEquals(lq01, "0")) {
            currentRequisition.detailDocumentIdCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "DF")) {
            currentRequisition.mediaStatusCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "A9")) {
            currentRequisition.supplementalAddress = lq02;
        }

        if (StringUtil.safeEquals(lq01, "DE")) {
            currentRequisition.signalCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "AL") || StringUtil.safeEquals(lq01, "AK")) {
            currentRequisition.distributionCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "78")) {
            currentRequisition.projectCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "79")) {
            currentRequisition.priorityCode = lq02;
        }

        if (StringUtil.safeEquals(lq01, "80")) {
            currentRequisition.adviceCode = lq02;
        }
    }

    private void processDdSegment(X12Segment ddSegment, RequisitionEdi511 currentRequisition) {
        String dd01 = ddSegment.lookupElement("DD01");
        String dd02 = ddSegment.lookupElement("DD02");

        if (StringUtil.safeEquals(dd02, "74")) {
            currentRequisition.demandCode = dd01;
        }
    }

    private void processPo1Segment(X12Segment po1Segment, RequisitionEdi511 currentRequisition) {
        String po102 = po1Segment.lookupElement("PO102");
        String po103 = po1Segment.lookupElement("PO103");
        String po104 = po1Segment.lookupElement("PO104");
        String po107 = po1Segment.lookupElement("PO107");

        if (!StringUtil.isBlankOrNull(po102)) {
            currentRequisition.quantity = po102;
        }

        if (!StringUtil.isBlankOrNull(po103)) {
            currentRequisition.unitOfSale = unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(po103);
        }

        if (!StringUtil.isBlankOrNull(po104)) {
            currentRequisition.unitPrice = po104;
        }

        if (!StringUtil.isBlankOrNull(po107)) {
            currentRequisition.itemIdVendorNumber = po107;
        }
    }

    private void processN9Segment(X12Segment n9Segment, RequisitionEdi511 currentRequisition) {
        String n902 = n9Segment.lookupElement("N902");

        if (!StringUtil.isBlankOrNull(n902)) {
            currentRequisition.documentNumber = n902;
        }
    }

    private int findFirstLxSegmentIndex(X12Document doc) {
        int firstLxSegmentIndex = -1;
        List<X12Segment> segments = doc.getSegments();
        for (int idx = 0; idx < segments.size(); idx++) {
            X12Segment segment = segments.get(idx);
            if (StringUtil.safeEquals(segment.getSegmentName(), EdiConstants.LX_SEGMENT)) {
                firstLxSegmentIndex = idx;
                break;
            }
        }

        return firstLxSegmentIndex;
    }

    public LowLevelInboundTranslationResponse translateInboundRequisition(String ediDocument,
                                                                          boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse response = translateInboundRequisition(ediDocument);

        if (includeDmlssLayout && response.translationErrors.isEmpty()) {
            for (int idx = 0; idx < response.translationResults.size(); idx++) {
                RequisitionEdi511 currentReq =
                    (RequisitionEdi511) response.translationResults.get(idx);
                String dmlssLayout = StringUtil.safeRightPad(currentReq.detailDocumentIdCode, 3, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.sourceOfSupplyCode, 3, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.itemIdVendorNumber, 32, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.documentNumber, 13, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.mediaStatusCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.unitOfSale, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.quantity, 5, " ");
                dmlssLayout += StringUtil.safeRightPad("", 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.supplementalAddress, 6, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.signalCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.fundCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.distributionCode, 3, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.projectCode, 3, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.priorityCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.demandCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.adviceCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad("", 3, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.unitPrice, 11, " ");
                dmlssLayout += StringUtil.safeRightPad("", 33, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.deliveryDate, 8, " ");
                dmlssLayout += StringUtil.safeRightPad("", 10, " ");
                dmlssLayout += StringUtil.safeRightPad(currentReq.expenseCenter, 6, " ");

                response.dmlssStyleResults.add(dmlssLayout);
            }
        }

        return response;
    }
}
