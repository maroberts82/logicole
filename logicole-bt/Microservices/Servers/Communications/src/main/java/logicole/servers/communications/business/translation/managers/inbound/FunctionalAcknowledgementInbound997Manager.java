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
import logicole.servers.communications.business.translation.datamodel.inbound.FunctionalAcknowledgementInbound997;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class FunctionalAcknowledgementInbound997Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiValidationManager ediValidationManager;

    public LowLevelInboundTranslationResponse translateInboundFunctionalAcknowledgement(String ediDocument) {
        X12Document doc = null;
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        doc = x12DocumentManager.parseX12Document(ediDocument);
        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());

        try {
            List<X12Segment> segments = doc.findSegmentsBySegmentId(EdiConstants.ST_SEGMENT);
            X12Segment stSegment = segments.get(0);
            String documentIdCode = stSegment.lookupElement("ST01");

            if (!StringUtil.safeEquals(documentIdCode, EdiConstants.DOCUMENT_TYPE_997)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("EDI document type is incorrect. Expected %s, got %s.",
                    EdiConstants.DOCUMENT_TYPE_997, documentIdCode);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "ST01";
                errorUtility.getTranslationErrors().add(error);
            } else {
                processFunctionalAcknowledgement(doc, response, errorUtility);
            }
        } catch (ApplicationException ioe) {
            TranslationError error = new TranslationError();
            error.errorMessage = String.format("Could not parse EDI %s Functional Acknowledgement document: %s",
                EdiConstants.DOCUMENT_TYPE_997, ioe.getMessage());
            error.location = "0";
            error.originalData = ediDocument;
            error.valueInError = "";
            errorUtility.getTranslationErrors().add(error);
        }

        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    private void processFunctionalAcknowledgement(X12Document doc,
                                                  LowLevelInboundTranslationResponse response,
                                                  TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();
        FunctionalAcknowledgementInbound997 currentAck = new FunctionalAcknowledgementInbound997();

        for (int idx = 0; idx < segments.size(); idx++) {
            String segmentName = segments.get(idx).getSegmentName();
            switch (segmentName) {
                case EdiConstants.ISA_SEGMENT:
                    X12Segment isaSegment = segments.get(idx);
                    currentAck.documentIdentifierCode = EdiConstants.DOCUMENT_TYPE_997;
                    currentAck.senderId = isaSegment.lookupElement("ISA06");
                    break;
                case EdiConstants.AK1_SEGMENT:
                    X12Segment ak1Segment = segments.get(idx);
                    ediValidationManager.validateAk1Segment(ak1Segment, errorUtility);
                    currentAck.functionalId = ak1Segment.lookupElement("AK101");
                    currentAck.functionalGroupControlNumber = ak1Segment.lookupElement("AK102");
                    break;
                case EdiConstants.AK2_SEGMENT:
                    X12Segment ak2Segment = segments.get(idx);
                    if (StringUtil.isBlankOrNull(currentAck.transactionSetId)) {
                        ediValidationManager.validateAk2Segment(ak2Segment, errorUtility);
                        currentAck.transactionSetId = ak2Segment.lookupElement("AK201");
                        currentAck.transactionSetControlNumber = ak2Segment.lookupElement("AK202");
                    }
                    break;
                case EdiConstants.AK5_SEGMENT:
                    X12Segment ak5Segment = segments.get(idx);
                    if (StringUtil.isBlankOrNull(currentAck.transactionSetAcknowledgementCode)) {
                        ediValidationManager.validateAk5Segment(ak5Segment, errorUtility);
                        currentAck.transactionSetAcknowledgementCode = ak5Segment.lookupElement("AK501");
                    }
                    break;
                case EdiConstants.AK9_SEGMENT:
                    X12Segment ak9Segment = segments.get(idx);
                    ediValidationManager.validateAk9Segment(ak9Segment, errorUtility);
                    currentAck.functionalGroupAcknowledgementCode = ak9Segment.lookupElement("AK901");
                    currentAck.transactionSetsIncluded = ak9Segment.lookupElement("AK902");
                    currentAck.transactionSetsReceived = ak9Segment.lookupElement("AK903");
                    currentAck.transactionSetsAccepted = ak9Segment.lookupElement("AK904");
                    break;
                default:
                    break;
            }
        }

        response.translationResults.add(currentAck);
    }

    public LowLevelInboundTranslationResponse translateInboundFunctionalAcknowledgement(String ediDocument,
                                                                                        boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse response = translateInboundFunctionalAcknowledgement(ediDocument);

        if (includeDmlssLayout && response.translationErrors.isEmpty()) {
            for (int idx = 0; idx < response.translationResults.size(); idx++) {
                FunctionalAcknowledgementInbound997 currentAck =
                    (FunctionalAcknowledgementInbound997) response.translationResults.get(idx);
                String dmlssLayout = StringUtil.safeRightPad(currentAck.senderId, 15, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.functionalId, 2, " ");
                dmlssLayout += StringUtil.safeLeftPad(currentAck.functionalGroupControlNumber, 9, "0");
                dmlssLayout += StringUtil.safeRightPad(currentAck.transactionSetId, 3, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.transactionSetControlNumber, 9, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.transactionSetAcknowledgementCode, 1, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAck.functionalGroupAcknowledgementCode, 1, " ");
                dmlssLayout += StringUtil.safeLeftPad(currentAck.transactionSetsIncluded, 6, "0");
                dmlssLayout += StringUtil.safeLeftPad(currentAck.transactionSetsReceived, 6, "0");
                dmlssLayout += StringUtil.safeLeftPad(currentAck.transactionSetsAccepted, 6, "0");

                response.dmlssStyleResults.add(dmlssLayout);
            }
        }

        return response;
    }
}
