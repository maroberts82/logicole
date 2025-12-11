package logicole.servers.communications.business;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.communications.httpincomingwrapper.HttpIncomingWrapper;
import logicole.common.datamodels.communications.pricelookup.InboundTranslationResponse;
import logicole.common.datamodels.communications.pricelookup.PlwsTransmitResponseWrapper;
import logicole.common.datamodels.communications.x12.SeparatorStatusResponse;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.common.datamodels.communications.x12.X12TranslationWrapper;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.pricelookup.PriceLookupManager;
import logicole.servers.communications.business.pricelookup.PriceLookupWebServiceManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class DaasAcceptanceManager extends BaseManager {
    private static final String RETURN_ACCEPT = "%s document accepted by LogiCole";
    private static final String RETURN_REJECT = "The data was rejected by LogiCole: %s - %s";

    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private CommunicationsXmlValidationManager xmlValidationManager;
    @Inject
    private X12TranslationManager x12TranslationManager;
    @Inject
    private PriceLookupManager priceLookupManager;
    @Inject
    private PriceLookupWebServiceManager priceLookupWebServiceManager;
    @Inject
    private CommunicationsQueueManager communicationsQueueManager;
    @Inject
    private EntityGlobalLocationNumberManager entityGlobalLocationNumberManager;
    @Inject
    private CommunicationsTranslationManager communicationsTranslationManager;

    public String acceptExternalEdiDocument(String ediData) {
        String returnValue = "";
        String returnReject = String.format(RETURN_REJECT, "Daas", ediData);

        try {
            X12Document doc = x12DocumentManager.parseX12Document(ediData);
            if (Objects.nonNull(doc)) {
                List<X12Segment> stSegments = doc.findSegmentsBySegmentId(EdiConstants.ST_SEGMENT);
                if (stSegments.isEmpty()) {
                    returnValue = returnReject;
                } else {
                    String st01 = stSegments.get(0).lookupElement("ST01");
                    doc.setDocumentName(st01);
                    returnValue = String.format(RETURN_ACCEPT, st01);

                    SeparatorStatusResponse statusResponse;
                    statusResponse = x12DocumentManager.splitX12Document(ediData, "DAASCEDIINA.025946");
                    if (statusResponse.separatorCount < 0) {
                        returnValue = String.format(returnReject, statusResponse.inboundX12DocumentBaseName + " - " + ediData);
                    }

                    //TODO: queue this to a Kafka topic for communications to translate, etc...
                }
            } else {
                returnValue = returnReject;
            }
        }
        catch (ApplicationException ex) {
            returnValue = returnReject;
        }

        return returnValue;
    }

    public String acceptExternalEdiDocument(HttpIncomingWrapper ediData) {
        String returnValue = "";
        String returnReject = String.format(RETURN_REJECT, ediData.trackingId, ediData.payload);
        String recieverGLN;
        String senderGLN;

        try {
            X12Document doc = x12DocumentManager.parseX12Document(x12DocumentManager.fixControlCharacters(ediData.payload));
            if (Objects.nonNull(doc)) {
                ediData = replaceCRLFSeparators(ediData, doc);
                List<X12Segment> stSegments = doc.findSegmentsBySegmentId(EdiConstants.ST_SEGMENT);
                List<X12Segment> gsSegments = doc.findSegmentsBySegmentId(EdiConstants.GS_SEGMENT);
                if (stSegments.isEmpty()) {
                    returnValue = returnReject;
                } else {
                    String st01 = stSegments.get(0).lookupElement(EdiConstants.ST_SEGMENT + "01");
                    doc.setDocumentName(st01);
                    returnValue = String.format(RETURN_ACCEPT, st01);

                    senderGLN = gsSegments.get(0).lookupElement(EdiConstants.GS_SEGMENT + "02");
                    recieverGLN = gsSegments.get(0).lookupElement(EdiConstants.GS_SEGMENT + "03");

                    SeparatorStatusResponse statusResponse;
                    statusResponse = x12DocumentManager.splitX12Document(ediData.payload, ediData.trackingId);
                    if (statusResponse.separatorCount < 0) {
                        returnValue = String.format(returnReject,
                                statusResponse.inboundX12DocumentBaseName + " - " + ediData);
                    } else {
                        X12TranslationWrapper x12TranslationWrapper = new X12TranslationWrapper();
                        x12TranslationWrapper.httpIncomingWrapper = ediData;
                        x12TranslationWrapper.x12Document = doc;
                        x12TranslationWrapper.separatorStatusResponse = statusResponse;
                        x12TranslationWrapper.currentUserBtRef = getCurrentUser();
                        x12TranslationWrapper.receiverGLN = recieverGLN;
                        x12TranslationWrapper.senderGLN = senderGLN;
                        EntityGlobalLocationNumber receiverGlobalLocationNumber =
                                entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByGln(recieverGLN);

                        queueTranslationWrapper(x12TranslationWrapper, receiverGlobalLocationNumber);
                    }
                }
            } else {
                returnValue = returnReject;
            }
        }
        catch (IOException ex) {
            returnValue = returnReject + String.format("    (The data could not be queued to be translated: %s)", ex.getMessage());
        }
        catch (ApplicationException ex) {
            returnValue = returnReject + String.format("    (%s)", ex.getMessage());
        }

        return returnValue;
    }

    public InboundTranslationResponse acceptExternalEdiData(HttpIncomingWrapper ediData) {
        String returnValue = "";
        String returnReject = String.format(RETURN_REJECT, ediData.trackingId, ediData.payload);
        List<String> envelopes = new ArrayList<>();
        InboundTranslationResponse itr = new InboundTranslationResponse();

        try {
            X12Document doc = x12DocumentManager.parseX12Document(x12DocumentManager.fixControlCharacters(ediData.payload));
            if (Objects.nonNull(doc)) {
                ediData = replaceCRLFSeparators(ediData, doc);
                List<X12Segment> stSegments = doc.findSegmentsBySegmentId(EdiConstants.ST_SEGMENT);
                if (stSegments.isEmpty()) {
                    returnValue = returnReject;
                } else {
                    String documentType = stSegments.get(0).lookupElement(EdiConstants.ST_SEGMENT + "01");
                    doc.setDocumentName(documentType);
                    returnValue = String.format(RETURN_ACCEPT, documentType);

                    SeparatorStatusResponse statusResponse;
                    statusResponse = x12DocumentManager.splitX12Document(ediData.payload, ediData.trackingId);
                    if (statusResponse.separatorCount < 0) {
                        returnValue = String.format(returnReject,
                                statusResponse.inboundX12DocumentBaseName + " - " + ediData);
                    } else {
                        acceptExternalEdiDocument(ediData);
                        //TODO: queue this to a Kafka topic for communications to translate and call the PLWS...
                        envelopes = doTranslation(ediData.trackingId, statusResponse, itr, documentType);

                        if (!envelopes.isEmpty()) {
                            // Do the stuff to call the PLWS here...
                            // Note: this will be refactored in future work and the call to the PLWS will happen
                            // when the Kafka topic is consumed.
                            doPlwsCall(envelopes, itr);
                        }
                    }
                }
            } else {
                returnValue = returnReject;
            }
        } catch (ApplicationException ex) {
            returnValue = returnReject;
        }

        itr.acceptanceStatement = returnValue;
        itr.plwsEnvelopes = envelopes;

        return itr;
    }

    public String acceptExternalEcat(HttpIncomingWrapper ecatData) {
        String acceptanceMessage = xmlValidationManager.validateEcatStatus(ecatData);

        if (StringUtil.doesStringContain(acceptanceMessage, "has been accepted", true)) {
            // TODO: queue this to a Kafka topic for communications to translate, etc...
        }

        return acceptanceMessage;
    }

    /*
    Developer's note: This method is hear temporarily. What should really happen here is the data should be queued for
    translation. The code here will be needed after Kafka Consumer of the topic (queue) fires.
     */
    public List<String> doTranslation(String trackingId,
                                      SeparatorStatusResponse statusResponse,
                                      InboundTranslationResponse itr,
                                      String documentType) {
        List<String> envelopes = new ArrayList<>();

        for (int x = 0; x < statusResponse.x12Documents.size(); x++) {
            String documentKey = trackingId;

            if (statusResponse.x12Documents.size() > 1) {
                documentKey = trackingId + "_" + (x + 1);
            }
            LowLevelInboundTranslationResponse translationResponse =
                    x12TranslationManager.translateInboundDocument(
                            documentType,
                            statusResponse.x12Documents.get(documentKey).getCurrentDocumentBuffer(),
                            true);

            if (translationResponse.translationErrors.isEmpty()) {
                itr.dmlssStyleResults.addAll(translationResponse.dmlssStyleResults);

                if (StringUtil.safeEqualsIgnoreCase(documentType, EdiConstants.DOCUMENT_TYPE_855)) {
                    envelopes.addAll(priceLookupManager.buildSoapEnvelopes(translationResponse));
                }
            } else {
                itr.formattedErrors = communicationsTranslationManager.getFormattedTranslationErrors(translationResponse);
            }
        }

        return envelopes;
    }

    public PlwsTransmitResponseWrapper doPlwsCall(List<String> envelopes, InboundTranslationResponse itr) {
        PlwsTransmitResponseWrapper communicationResponseWrapper =
                priceLookupWebServiceManager.invokePlws(envelopes.get(0));

        // This is just to indicate in the PT test screen the call to invoke the PLWS was made.
        if (!StringUtil.isBlankOrNull(communicationResponseWrapper.logRecord.errorMessage)) {
            itr.plwsCallStatement = "The call to the Price Lookup web service was attempted.";
        } else {
            itr.plwsCallStatement = "The call to the Price Lookup web service was executed.";
        }

        return communicationResponseWrapper;
    }

    public X12TranslationWrapper queueTranslationWrapper(X12TranslationWrapper x12TranslationWrapper,
                                                         EntityGlobalLocationNumber entityGlobalLocationNumber)
            throws IOException, ApplicationException {
        if (Objects.nonNull(entityGlobalLocationNumber)) {
                x12TranslationWrapper.owningOrgRef = entityGlobalLocationNumber.entityOrganizationRef;
                communicationsQueueManager.addResponseToQueue(jsonUtil.serialize(x12TranslationWrapper),
                        CommunicationsQueueManager.EDI_INGEST_TRANSLATION_BROKER);
        } else {
            throw new ApplicationException("Could not identify the organization entity for this transaction");
        }

        return x12TranslationWrapper;
    }

    public HttpIncomingWrapper replaceCRLFSeparators(HttpIncomingWrapper ediData, X12Document doc) {
        ediData.payload = x12DocumentManager.fixControlCharacters(ediData.payload.trim());
        if (!ediData.payload.endsWith(doc.getSegmentTerminator())) {
            ediData.payload = ediData.payload + doc.getSegmentTerminator();
        }

        return ediData;
    }
}
