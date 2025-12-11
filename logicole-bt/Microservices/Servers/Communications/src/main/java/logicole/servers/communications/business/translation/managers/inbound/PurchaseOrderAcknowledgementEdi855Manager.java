package logicole.servers.communications.business.translation.managers.inbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.TranslationError;
import logicole.servers.communications.business.translation.datamodel.inbound.BasePurchaseOrderInformation;
import logicole.servers.communications.business.translation.datamodel.inbound.PurchaseOrderAcknowledgement;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class PurchaseOrderAcknowledgementEdi855Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private DateUtil dateUtil;

    private static final HashMap<String, String> typeItemIdLookup;
    static {
        typeItemIdLookup = new HashMap<>();
        typeItemIdLookup.put("HI", "HIBCC");
        typeItemIdLookup.put("IB", "ISBN");
        typeItemIdLookup.put("N4", "NDC");
        typeItemIdLookup.put("UK", "UPC/EAN");
        typeItemIdLookup.put("UX", "UPN");
        typeItemIdLookup.put("VC", "VCN");
        typeItemIdLookup.put("VP", "MFG/PN");
    }

	public LowLevelInboundTranslationResponse translatePurchaseOrderAcknowledgement(String ediDocument) {
        
        X12Document doc = null;
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        try {
            doc = x12DocumentManager.parseX12Document(ediDocument);
            ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());

            List<X12Segment> segments = doc.findSegmentsBySegmentId(EdiConstants.ST_SEGMENT);
            X12Segment stSegment = segments.get(0);
            String documentIdCode = stSegment.lookupElement("ST01");

            if (!StringUtil.safeEquals(documentIdCode, EdiConstants.DOCUMENT_TYPE_855)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("EDI document type is incorrect. Expected %s, got %s.", EdiConstants.DOCUMENT_TYPE_855, documentIdCode);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "ST01";
                errorUtility.getTranslationErrors().add(error);
            } else {
                process855Data(doc, response, errorUtility, documentIdCode);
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

	private BasePurchaseOrderInformation getBaseInbounbElements(X12Document doc, TranslationErrorUtility errorUtility) {
        BasePurchaseOrderInformation bpoi = new BasePurchaseOrderInformation();
        List<X12Segment> gsSegments = doc.findSegmentsBySegmentId(EdiConstants.GS_SEGMENT);
        X12Segment gsSegment = gsSegments.get(0);
        List<X12Segment> isaSegments = doc.findSegmentsBySegmentId(EdiConstants.ISA_SEGMENT);
        X12Segment isaSegment = isaSegments.get(0);

        List<X12Segment> segments = doc.findSegmentsBySegmentId(EdiConstants.BAK_SEGMENT);
        X12Segment bakSegment = segments.get(0);

        bpoi.contractNumber = bakSegment.lookupElement("BAK03");
        bpoi.poCreationDateString = bakSegment.lookupElement("BAK04");
        bpoi.callNumber = bakSegment.lookupElement("BAK05");
        bpoi.callOrderDateString = bakSegment.lookupElement("BAK09");
        bpoi.transactionTypeCode = bakSegment.lookupElement("BAK10");

        if (!StringUtil.isBlankOrNull(bpoi.poCreationDateString)) {
            try {
                bpoi.poCreationDate = EDateFormat.X12_8DIGIT.parse(bpoi.poCreationDateString);
            } catch (ParseException e) {
                logger.error(String.format("Unable to parse BAK04 date %s", e.getMessage()));
            }
        }

        if (!StringUtil.isBlankOrNull(bpoi.callOrderDateString)) {
            try {
                bpoi.callOrderDate = EDateFormat.X12_8DIGIT.parse(bpoi.callOrderDateString);
            } catch (ParseException e) {
                logger.error(String.format("Unable to parse BAK09 date %s", e.getMessage()));
            }
        }

        bpoi.creationDateString = gsSegment.lookupElement("GS04");

        if (!StringUtil.isBlankOrNull(bpoi.creationDateString)) {
            try {
                bpoi.creationDate = EDateFormat.X12_8DIGIT.parse(bpoi.creationDateString);
            } catch (ParseException e) {
                logger.error(String.format("Unable to parse GS04 date %s", e.getMessage()));
                bpoi.creationDate = dateUtil.getCurrentUTCDate();
            }
        }

        bpoi.creationTime = gsSegment.lookupElement("GS05");
        String gs02 = gsSegment.lookupElement("GS02");
        if (StringUtil.safeEqualsIgnoreCase(gs02, "CSOS")) {
            bpoi.senderGLN = isaSegment.lookupElement("ISA06");
        } else {
            bpoi.senderGLN = gs02;
        }

        X12Segment n1BYSegment = findN1BYSegment(doc);

        if (Objects.nonNull(n1BYSegment)) {
            bpoi.receiverGLN = n1BYSegment.lookupElement("N104");
        }

        bpoi.usage = "P";

        processN9N1HeaderSegments(doc, bpoi, errorUtility);

        return bpoi;
    }

    private void processN9N1HeaderSegments(X12Document doc,
                                           BasePurchaseOrderInformation bpoi,
                                           TranslationErrorUtility errorUtility) {
        int firstN9Index = findFirstSegmentIndex(doc, EdiConstants.N9_SEGMENT);
        int firstPO1Index = findFirstSegmentIndex(doc, EdiConstants.PO1_SEGMENT);
        List<X12Segment> segments;

        if (firstN9Index >= 0) {
            segments = doc.getSegments();
            for (int idx = firstN9Index; idx < firstPO1Index; idx++) {
                String segmentName = segments.get(idx).getSegmentName();
                if (StringUtil.safeEquals(segmentName, EdiConstants.N9_SEGMENT)) {
                    X12Segment n9Segment = segments.get(idx);
                    ediValidationManager.validateN9Segment(n9Segment, errorUtility);
                    processHeaderN9Segment(bpoi, n9Segment);
                } else if (StringUtil.safeEquals(segmentName, EdiConstants.N1_SEGMENT)) {
                    X12Segment n1Segment = segments.get(idx);
                    ediValidationManager.validateN1Segment(n1Segment, errorUtility);
                    processHeaderN1Segment(bpoi, n1Segment);
                }
            }
        }
    }

    protected void processHeaderN9Segment(BasePurchaseOrderInformation bpoi, X12Segment n9Segment) {
        String n901 = n9Segment.lookupElement("N901");

        if ((!StringUtil.isBlankOrNull(n901)) && (StringUtil.safeEquals(n901, "CR"))
                && !StringUtil.isBlankOrNull(n9Segment.lookupElement("N902"))) {
            bpoi.customerReferenceNumber = n9Segment.lookupElement("N902");
        }

        if ((!StringUtil.isBlankOrNull(n901)) && (StringUtil.safeEquals(n901, "WF"))
                && !StringUtil.isBlankOrNull(n9Segment.lookupElement("N902"))) {
            bpoi.locationAssignmentControlNumber = n9Segment.lookupElement("N902");
        }

        if ((!StringUtil.isBlankOrNull(n901)) && (StringUtil.safeEquals(n901, "P4"))
                && !StringUtil.isBlankOrNull(n9Segment.lookupElement("N902"))) {
            bpoi.projectCode = n9Segment.lookupElement("N902");
        }

        if ((!StringUtil.isBlankOrNull(n901)) && (StringUtil.safeEquals(n901, "FU"))
                && !StringUtil.isBlankOrNull(n9Segment.lookupElement("N902"))) {
            bpoi.fundCode = n9Segment.lookupElement("N902");
        }

        if ((!StringUtil.isBlankOrNull(n901)) && (StringUtil.safeEquals(n901, "TN"))
                && !StringUtil.isBlankOrNull(n9Segment.lookupElement("N902"))) {
            bpoi.transactionReferenceNumber = n9Segment.lookupElement("N902");
        }

        if ((!StringUtil.isBlankOrNull(n901)) && (StringUtil.safeEquals(n901, "PSM"))
                && !StringUtil.isBlankOrNull(n9Segment.lookupElement("N902"))) {
            bpoi.creditCard = n9Segment.lookupElement("N902");
        }
    }

    private void processHeaderN1Segment(BasePurchaseOrderInformation bpoi, X12Segment n1Segment) {
        String n101 = n1Segment.lookupElement("N101");
        String n103 = n1Segment.lookupElement("N103");

        if ((!StringUtil.isBlankOrNull(n101)) && (StringUtil.safeEquals(n101, "BY"))
                && !StringUtil.isBlankOrNull(n1Segment.lookupElement("N104"))) {
            bpoi.buyerGLN = n1Segment.lookupElement("N104");
        }

        if ((!StringUtil.isBlankOrNull(n101)) && (StringUtil.safeEquals(n101, "SE"))
                && (!StringUtil.isBlankOrNull(n103)) && (StringUtil.safeEquals(n103, "1"))
                && !StringUtil.isBlankOrNull(n1Segment.lookupElement("N104"))) {
            bpoi.sellerGLN = n1Segment.lookupElement("N104");
        }

        if ((!StringUtil.isBlankOrNull(n101)) && (StringUtil.safeEquals(n101, "BT"))
                && (!StringUtil.isBlankOrNull(n103)) && (StringUtil.safeEquals(n103, "10"))
                && !StringUtil.isBlankOrNull(n1Segment.lookupElement("N104"))) {
            bpoi.billToDodaac = n1Segment.lookupElement("N104");
        }

        if ((!StringUtil.isBlankOrNull(n101)) && (StringUtil.safeEquals(n101, "ST"))
                && (!StringUtil.isBlankOrNull(n103)) && (StringUtil.safeEquals(n103, "10"))
                && !StringUtil.isBlankOrNull(n1Segment.lookupElement("N104"))) {
            bpoi.shipToDodaac = n1Segment.lookupElement("N104");
        }
    }

    private void process855Data(X12Document doc,
                                LowLevelInboundTranslationResponse response,
                                TranslationErrorUtility errorUtility,
                                String documentIdCode) {
        BasePurchaseOrderInformation bpoi = getBaseInbounbElements(doc, errorUtility);

        List<X12Segment> segments;
        bpoi.documentIdentifierCode = documentIdCode;

        int firstP01Index = findFirstSegmentIndex(doc, EdiConstants.PO1_SEGMENT);
        if (firstP01Index >= 0) {
            segments = doc.getSegments();
            PurchaseOrderAcknowledgement currentAck = null;
            for (int idx = firstP01Index; idx < segments.size(); idx++) {
                String segmentName = segments.get(idx).getSegmentName();
                if (StringUtil.safeEquals(segmentName, EdiConstants.PO1_SEGMENT)) {
                    X12Segment po1Segment = segments.get(idx);
                    if (currentAck != null) {
                        response.translationResults.add(currentAck);
                    }

                    currentAck = new PurchaseOrderAcknowledgement();
                    currentAck.documentIdentifierCode = bpoi.documentIdentifierCode;
                    currentAck.senderGLN = bpoi.senderGLN;
                    currentAck.receiverGLN = bpoi.receiverGLN;
                    currentAck.creationDateString = bpoi.creationDateString;
                    currentAck.creationDate = bpoi.creationDate;
                    currentAck.creationTime = bpoi.creationTime;
                    currentAck.usage = bpoi.usage;
                    currentAck.callNumber = bpoi.callNumber;
                    currentAck.contractNumber = bpoi.contractNumber;
                    currentAck.poCreationDateString = bpoi.poCreationDateString;
                    currentAck.poCreationDate = bpoi.poCreationDate;
                    currentAck.callOrderDateString = bpoi.callOrderDateString;
                    currentAck.callOrderDate = bpoi.callOrderDate;
                    currentAck.transactionTypeCode = bpoi.transactionTypeCode;
                    currentAck.customerReferenceNumber = bpoi.customerReferenceNumber;
                    currentAck.locationAssignmentControlNumber = bpoi.locationAssignmentControlNumber;
                    currentAck.projectCode = bpoi.projectCode;
                    currentAck.fundCode = bpoi.fundCode;
                    currentAck.transactionReferenceNumber = bpoi.transactionReferenceNumber;
                    currentAck.creditCard = bpoi.creditCard;
                    currentAck.buyerGLN = bpoi.buyerGLN;
                    currentAck.sellerGLN = bpoi.sellerGLN;
                    currentAck.billToDodaac = bpoi.billToDodaac;
                    currentAck.shipToDodaac = bpoi.shipToDodaac;

                    ediValidationManager.validatePo1Segment(po1Segment, errorUtility);
                    processPO1Segment(currentAck, po1Segment);
                } else if (StringUtil.safeEquals(segmentName, EdiConstants.ACK_SEGMENT)) {
                    X12Segment ackSegment = segments.get(idx);
                    ediValidationManager.validateAckSegment(ackSegment, errorUtility);
                    processAckSegment(currentAck, ackSegment);
                } else if (StringUtil.safeEquals(segmentName, EdiConstants.N9_SEGMENT)) {
                    X12Segment n9Segment = segments.get(idx);
                    ediValidationManager.validateN9Segment(n9Segment, errorUtility);
                    processN9Segment(currentAck, n9Segment);
                }
            }
            if (currentAck != null) {
                response.translationResults.add(currentAck);
            }
        }
    }

    protected void processPO1Segment(PurchaseOrderAcknowledgement currentAck, X12Segment po1Segment) {
		currentAck.contractLineItemNumber = po1Segment.lookupElement("PO101");
		currentAck.quantity = po1Segment.lookupElement("PO102");
		String ansiUom = po1Segment.lookupElement("PO103");
		currentAck.unitOfIssue = unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(ansiUom);
		currentAck.unitOfPurchasePrice = po1Segment.lookupElement("PO104");
		String incomingTypeItemId = po1Segment.lookupElement("PO106");
		currentAck.typeItemIdOriginalValue = incomingTypeItemId;
		if (typeItemIdLookup.containsKey(incomingTypeItemId)) {
            currentAck.typeItemId = typeItemIdLookup.get(incomingTypeItemId);
        } else {
            currentAck.typeItemId = incomingTypeItemId;
        }
        currentAck.itemIdVendorNumber = po1Segment.lookupElement("PO107");
    }

    protected void processAckSegment(PurchaseOrderAcknowledgement currentAck, X12Segment ackSegment) {
        String statusCode = ackSegment.lookupElement("ACK01");
		if (!StringUtil.isBlankOrNull(statusCode) && !StringUtil.safeEquals(statusCode, "AC")) {
            currentAck.statusCode = statusCode;
        } else {
            currentAck.statusCode = "IA";
        }

		String ack02 = ackSegment.lookupElement("ACK02");
		currentAck.acknowledgmentQuantity = ack02;

		String ack03 = ackSegment.lookupElement("ACK03");
		currentAck.getAcknowledgmentUnitOfMeasure = ack03;

		String ack04 = ackSegment.lookupElement("ACK04");
		if ((!StringUtil.isBlankOrNull(ack04))
            && (StringUtil.safeEquals(ack04, EdiConstants.ESTIMATED_RELEASE_DATE_QUALIFIER))
            && !StringUtil.isBlankOrNull(ackSegment.lookupElement("ACK05"))) {
		    currentAck.estimatedReleaseDate = ackSegment.lookupElement("ACK05");
		}
    }

	protected void processN9Segment(PurchaseOrderAcknowledgement currentAck, X12Segment n9Segment) {
		String n901 = n9Segment.lookupElement("N901");

		if ((!StringUtil.isBlankOrNull(n901)) && (StringUtil.safeEquals(n901, EdiConstants.DAPA_NUMBER_QUALIFIER))
            && !StringUtil.isBlankOrNull(n9Segment.lookupElement("N902"))) {
            currentAck.dapaNumber = n9Segment.lookupElement("N902");
        }

        if ((!StringUtil.isBlankOrNull(n901)) && (StringUtil.safeEquals(n901, "RQ"))
                && !StringUtil.isBlankOrNull(n9Segment.lookupElement("N902"))) {
            currentAck.documentNumber = n9Segment.lookupElement("N902");
        }

        if ((!StringUtil.isBlankOrNull(n901)) && (StringUtil.safeEquals(n901, "CH"))
                && !StringUtil.isBlankOrNull(n9Segment.lookupElement("N902"))) {
            currentAck.catalogItemId = n9Segment.lookupElement("N902");
        }
    }

    protected int findFirstSegmentIndex(X12Document doc, String segmentName) {
        int segmentIndex = -1;
        List<X12Segment> segments = doc.getSegments();
        for (int idx = 0; idx < segments.size(); idx++) {
            if (StringUtil.safeEquals(segments.get(idx).getSegmentName(), segmentName)) {
                segmentIndex = idx;
                break;
            }
        }
        return segmentIndex;
    }

    protected X12Segment findN1BYSegment(X12Document doc) {
        X12Segment n1BYSegment = null;
        List<X12Segment> n1Segments = doc.findSegmentsBySegmentId(EdiConstants.N1_SEGMENT);
        for (int idx = 0; idx < n1Segments.size(); idx++) {
            String n101 = n1Segments.get(idx).lookupElement("N101");
            if (StringUtil.safeEqualsIgnoreCase(n101, "BY")) {
                n1BYSegment = n1Segments.get(idx);
                break;
            }
        }

        return n1BYSegment;
    }

    public LowLevelInboundTranslationResponse translatePurchaseOrderAcknowledgement(String ediDocument,
                                                                                    boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse response = translatePurchaseOrderAcknowledgement(ediDocument);

        if (includeDmlssLayout && response.translationErrors.isEmpty()) {
            for (int idx = 0; idx < response.translationResults.size(); idx++) {
                PurchaseOrderAcknowledgement currentAck =
                    (PurchaseOrderAcknowledgement) response.translationResults.get(idx);
                String dmlssLayout = StringUtil.safeRightPad(currentAck.documentIdentifierCode, 3, " ");
                dmlssLayout += "    ";
                dmlssLayout += StringUtil.safeRightPad(currentAck.itemIdVendorNumber, 32, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.unitOfIssue, 2, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.quantity, 5, " ");
                dmlssLayout += StringUtil.safeRightPad("", 40, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.statusCode, 2, " ");
                dmlssLayout += StringUtil.safeRightPad("", 3, " ");
                if (!StringUtil.isBlankOrNull(currentAck.unitOfPurchasePrice)) {
                    dmlssLayout += StringUtil.safeLeftPad(currentAck.unitOfPurchasePrice, 11, "0");
                } else {
                    dmlssLayout += StringUtil.safeLeftPad(currentAck.unitOfPurchasePrice, 11, " ");
                }
                dmlssLayout += StringUtil.safeRightPad(StringUtil.safeLeftPad(currentAck.estimatedReleaseDate, 23, " "), 41, " ");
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
