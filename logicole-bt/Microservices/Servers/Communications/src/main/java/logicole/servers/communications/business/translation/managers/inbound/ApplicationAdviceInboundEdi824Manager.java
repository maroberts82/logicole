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
import logicole.servers.communications.business.translation.datamodel.inbound.ApplicationAdviceEdi824;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ApplicationAdviceInboundEdi824Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiValidationManager ediValidationManager;

    public LowLevelInboundTranslationResponse translateInboundApplicationAdvice(String ediDocument) {
        X12Document doc = null;
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        doc = x12DocumentManager.parseX12Document(ediDocument);
        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());

        try {
            List<X12Segment> segments = doc.findSegmentsBySegmentId(EdiConstants.ST_SEGMENT);
            X12Segment stSegment = segments.get(0);
            String documentIdCode = stSegment.lookupElement("ST01");

            if (!StringUtil.safeEquals(documentIdCode, EdiConstants.DOCUMENT_TYPE_824)) {
                TranslationError error = new TranslationError();
                error.errorMessage = String.format("EDI document type is incorrect. Expected %s, got %s.",
                    EdiConstants.DOCUMENT_TYPE_824, documentIdCode);
                error.location = "0";
                error.originalData = ediDocument;
                error.valueInError = "ST01";
                errorUtility.getTranslationErrors().add(error);
            } else {
                int firstOtiSegmentIndex = findFirstOtiSegmentIndex(doc);

                if (firstOtiSegmentIndex >= 0) {
                    processOtiLoop(doc, firstOtiSegmentIndex, response, errorUtility);
                }
            }
        } catch (ApplicationException ioe) {
            TranslationError error = new TranslationError();
            error.errorMessage = String.format("Could not parse EDI %s Warehouse Shipping Advice document: %s",
                EdiConstants.DOCUMENT_TYPE_824, ioe.getMessage());
            error.location = "0";
            error.originalData = ediDocument;
            error.valueInError = "";
            errorUtility.getTranslationErrors().add(error);
        }

        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    public void processOtiLoop(X12Document doc,
                               int firstOtiSegmentIndex,
                               LowLevelInboundTranslationResponse response,
                               TranslationErrorUtility errorUtility) {
        List<X12Segment> segments = doc.getSegments();
        ApplicationAdviceEdi824 currentAdvice = null;

        for (int idx = firstOtiSegmentIndex; idx < segments.size(); idx++) {
            String segmentName = segments.get(idx).getSegmentName();
            switch (segmentName) {
                case EdiConstants.OTI_SEGMENT:
                    X12Segment otiSegment = segments.get(idx);
                    ediValidationManager.validateOtiSegment(otiSegment, errorUtility);

                    addApplicationAdviceToResponse(currentAdvice, response, errorUtility);

                    currentAdvice = new ApplicationAdviceEdi824();
                    currentAdvice.documentIdentifierCode = EdiConstants.DOCUMENT_TYPE_824;
                    currentAdvice.statusCode = "ZZ";
                    processOtiSegment(otiSegment, currentAdvice);
                    break;
                case EdiConstants.NTE_SEGMENT:
                    X12Segment nteSegment = segments.get(idx);
                    processNteSegment(nteSegment, currentAdvice);
                    break;
                case EdiConstants.LQ_SEGMENT:
                    X12Segment lqSegment = segments.get(idx);
                    ediValidationManager.validateLqSegment(lqSegment, errorUtility);
                    processLqSegment(lqSegment, currentAdvice);
                    break;
                default:
                    break;
            }
        }

        addApplicationAdviceToResponse(currentAdvice, response, errorUtility);

    }

    private void addApplicationAdviceToResponse(ApplicationAdviceEdi824 currentAdvice,
                                                LowLevelInboundTranslationResponse response,
                                                TranslationErrorUtility errorUtility) {
        if (Objects.nonNull(currentAdvice)) {
            validateNoteForLength(currentAdvice, errorUtility);
            response.translationResults.add(currentAdvice);
        }
    }

    private void processLqSegment(X12Segment lqSegment, ApplicationAdviceEdi824 currentAdvice) {
        String lq02 = lqSegment.lookupElement("LQ02");

        if (lq02.length() == 2) {
            currentAdvice.statusCode = lq02;
        }
    }

    private void processNteSegment(X12Segment nteSegment, ApplicationAdviceEdi824 currentAdvice) {
        String nte02 = nteSegment.lookupElement("NTE02");

        if (!StringUtil.isBlankOrNull(nte02)) {
            currentAdvice.notes.add(nte02);
        }
    }

    private void processOtiSegment(X12Segment otiSegment, ApplicationAdviceEdi824 currentAdvice) {
        String oti03 = otiSegment.lookupElement("OTI03");

        if (!StringUtil.isBlankOrNull(oti03)) {
            currentAdvice.controlNumber = oti03;
        }
    }

    private int findFirstOtiSegmentIndex(X12Document doc) {
        int firstOtiSegmentIndex = -1;
        List<X12Segment> segments = doc.getSegments();
        for (int idx = 0; idx < segments.size(); idx++) {
            X12Segment segment = segments.get(idx);
            if (StringUtil.safeEquals(segment.getSegmentName(), EdiConstants.OTI_SEGMENT)) {
                firstOtiSegmentIndex = idx;
                break;
            }
        }

        return firstOtiSegmentIndex;
    }

    public LowLevelInboundTranslationResponse translateInboundApplicationAdvice(String ediDocument,
                                                                                boolean includeDmlssLayout) {
        LowLevelInboundTranslationResponse response = translateInboundApplicationAdvice(ediDocument);
        final int dmlssNoteLength = 161;

        if (includeDmlssLayout && response.translationErrors.isEmpty()) {
            for (int idx = 0; idx < response.translationResults.size(); idx++) {
                ApplicationAdviceEdi824 currentAdvice = (ApplicationAdviceEdi824) response.translationResults.get(idx);
                String dmlssLayout = StringUtil.safeRightPad(currentAdvice.documentIdentifierCode, 3, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAdvice.controlNumber, 14, " ");
                dmlssLayout += StringUtil.safeRightPad(currentAdvice.statusCode, 2, " ");

                dmlssLayout += StringUtil.safeRightPad(buildNotes(currentAdvice), dmlssNoteLength, " ");

                response.dmlssStyleResults.add(dmlssLayout);
            }
        }

        return response;
    }

    private void validateNoteForLength(ApplicationAdviceEdi824 currentAdvice,
                                         TranslationErrorUtility errorUtility) {
        final String noteErrorMessage = "Value is too long to fit in the notes field. "
            + "The notes field is defined with a length of %s characters.";
        final int dmlssNoteLength = 161;
        final String notes = buildNotes(currentAdvice);

        if ((notes.trim().length() + (currentAdvice.notes.size() - 1)) > dmlssNoteLength) {
            errorUtility.addTranslationError(String.format(noteErrorMessage, dmlssNoteLength),
                "NTE segment", "NTE02", notes);
        }
    }

    private String buildNotes(ApplicationAdviceEdi824 currentAdvice) {
        final String noteSeparator = "@";
        StringBuilder noteBuilder = new StringBuilder();

        for (int noteIdx = 0; noteIdx < currentAdvice.notes.size(); noteIdx++) {
            if (noteIdx > 0 && noteIdx < currentAdvice.notes.size()) {
                noteBuilder.append(noteSeparator);
            }

            noteBuilder.append(currentAdvice.notes.get(noteIdx));
        }

        return noteBuilder.toString();
    }
}
