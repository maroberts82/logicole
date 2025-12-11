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
import logicole.servers.communications.business.translation.datamodel.inbound.PurchaseOrderChangeAcknowledgement;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.HashMap;
import java.util.List;

@ApplicationScoped
public class PurchaseOrderChangeAcknowledgementEdi865Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private EdiValidationManager ediValidationManager;

    private static final HashMap<String, String> typeItemIdLookup;
    private static final HashMap<String, String> statusCodeLookup;

    private static final String NOT_FOUND = "NOT_FOUND";
    static {
        typeItemIdLookup = new HashMap<>();
        typeItemIdLookup.put("HI", "HIBCC");
        typeItemIdLookup.put("IB", "ISBN");
        typeItemIdLookup.put("N4", "NDC");
        typeItemIdLookup.put("UK", "GTIN");
        typeItemIdLookup.put("UX", "UPN");
        typeItemIdLookup.put("VC", "VCN");
        typeItemIdLookup.put("VP", "MFG/PN");

        statusCodeLookup = new HashMap<>();
        statusCodeLookup.put("QD", "QD");
        statusCodeLookup.put("RC", "RC");
        statusCodeLookup.put("CA", "IP");
        statusCodeLookup.put(NOT_FOUND, "xx");
    }

	public LowLevelInboundTranslationResponse translatePurchaseOrderChangeAcknowledgement(String ediDocument) {
        X12Document doc = null;
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        try {
            doc = x12DocumentManager.parseX12Document(ediDocument);
            ediValidationManager.validateEdiDocument(doc, response.translationErrors);

            List<X12Segment> segments = doc.findSegmentsBySegmentId(EdiConstants.ST_SEGMENT);
            X12Segment stSegment = segments.get(0);
            String documentIdCode = stSegment.lookupElement("ST01");

            if (!StringUtil.safeEquals(documentIdCode, EdiConstants.DOCUMENT_TYPE_865)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("EDI document type is incorrect. Expected %s, got %s.",
                    EdiConstants.DOCUMENT_TYPE_865, documentIdCode);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "ST01";
                errorUtility.getTranslationErrors().add(error);
            } else {
                process865Data(doc, response, documentIdCode, errorUtility);
            }
        } catch (ApplicationException ioe) {
            TranslationError error = new TranslationError();
            error.errorMessage = "Could not parse EDI Document: " + ioe.getMessage();
            error.location = "0";
            error.originalData = "";
            error.valueInError = "";
            errorUtility.getTranslationErrors().add(error);
        }

        response.translationErrors = errorUtility.getTranslationErrors();
        return response;
	}

	private void process865Data(X12Document doc,
                                LowLevelInboundTranslationResponse response,
                                String documentIdCode,
                                TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.findSegmentsBySegmentId(EdiConstants.BCA_SEGMENT);
        X12Segment bcaSegment = segments.get(0);
        String contractNumber = bcaSegment.lookupElement("BCA03");
        String callNumber = bcaSegment.lookupElement("BCA04");

        List<X12Segment> allSegments = doc.getSegments();
        PurchaseOrderChangeAcknowledgement ack = null;

        for (int i = 0; i < allSegments.size(); i++) {
            String segmentName = allSegments.get(i).getSegmentName();

            switch (segmentName) {
                case EdiConstants.POC_SEGMENT:
                    if (ack != null) {
                        response.translationResults.add(ack);
                    }
                    ack = new PurchaseOrderChangeAcknowledgement();
                    ack.documentIdentifierCode = documentIdCode;
                    ack.contractNumber = contractNumber;
                    ack.callNumber = callNumber;
                    X12Segment pocSegment = allSegments.get(i);

                    processPocSegment(pocSegment, ack);
                    break;
                case EdiConstants.REF_SEGMENT:
                    X12Segment refSegment = allSegments.get(i);
                    processRefSegment(refSegment, ack, errorUtility);
                    break;
                default:
                    break;
            }
        }

        if (ack != null) {
            response.translationResults.add(ack);
        }
    }

    private void processPocSegment(X12Segment pocSegment,
                                   PurchaseOrderChangeAcknowledgement ack) {
        ack.contractLineItemNumber = pocSegment.lookupElement("POC01");
        String incomingStatusCode = pocSegment.lookupElement("POC02");

        if (statusCodeLookup.containsKey(incomingStatusCode)) {
            ack.statusCode = statusCodeLookup.get(incomingStatusCode);
        } else {
            ack.statusCode = statusCodeLookup.get(NOT_FOUND);
        }

        ack.quantityToReceive = pocSegment.lookupElement("POC04");
        String ansiUOM = pocSegment.lookupElement("POC05");

        ack.unitOfIssue = unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(ansiUOM);

        if ((!StringUtil.isBlankOrNull(incomingStatusCode)) &&
            (incomingStatusCode.equalsIgnoreCase("CA"))) {
            ack.unitOfIssuePrice = pocSegment.lookupElement("POC06");
        }

        String incomingTypeItemId = pocSegment.lookupElement("POC08");

        if (typeItemIdLookup.containsKey(incomingTypeItemId)) {
            ack.typeItemId = typeItemIdLookup.get(incomingTypeItemId);
        } else {
            ack.typeItemId = incomingTypeItemId;
        }

        ack.itemIdVendorNumber = pocSegment.lookupElement("POC09");
    }

    private void processRefSegment(X12Segment refSegment,
                                   PurchaseOrderChangeAcknowledgement ack,
                                   TranslationErrorUtility errorUtility) {
        String ref01 = refSegment.lookupElement("REF01");
        if (!StringUtil.isBlankOrNull(ref01)
            && StringUtil.safeEquals(ref01, "PL")
            && StringUtil.safeEquals(ack.statusCode, "IP")) {
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
            ack.dapaNumber = refSegment.lookupElement("REF02");
        }
    }

    public LowLevelInboundTranslationResponse translatePurchaseOrderChangeAcknowledgement(String ediDocument,
                                                                                          boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse response = translatePurchaseOrderChangeAcknowledgement(ediDocument);
        if (includeDmlssLayout && response.translationErrors.isEmpty()) {
            for (int idx = 0; idx < response.translationResults.size(); idx++) {
                PurchaseOrderChangeAcknowledgement currentAck =
                    (PurchaseOrderChangeAcknowledgement) response.translationResults.get(idx);
                String dmlssLayout = StringUtil.safeRightPad(currentAck.documentIdentifierCode, 3, " ");
                dmlssLayout += "    ";
                dmlssLayout += StringUtil.safeRightPad(currentAck.itemIdVendorNumber, 32, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.unitOfIssue, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.quantityToReceive, 5, " ");
                dmlssLayout += StringUtil.safeRightPad("", 40, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.statusCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad("", 3, " ");
                if (!StringUtil.isBlankOrNull(currentAck.unitOfIssuePrice)) {
                    dmlssLayout += StringUtil.safeLeftPad(currentAck.unitOfIssuePrice, 11, "0");
                } else {
                    dmlssLayout += StringUtil.safeLeftPad(currentAck.unitOfIssuePrice, 11, " ");
                }
                dmlssLayout += StringUtil.safeRightPad("", 41, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.contractNumber, 25, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.callNumber, 19, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.contractLineItemNumber, 10, " ");
                dmlssLayout += StringUtil.safeRightPad("", 8, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.typeItemId, 6, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.dapaNumber, 30, " ");

                response.dmlssStyleResults.add(dmlssLayout);
            }
        }

        return response;
    }
}
