package logicole.servers.communications.business;

import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.translationrequests.ObligationSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.utils.TargetFilenameGenerator;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.lang3.BooleanUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class CommunicationsDaasTransmitManager extends BaseHttpTransmitManager {
    @Inject
    private TargetFilenameGenerator targetFilenameGenerator;
    @Inject
    private CommunicationsResponseManager communicationsResponseManager;
    @Inject
    private ResponseAuditManager responseAuditManager;
    @Inject
    private EntityGlobalLocationNumberManager entityGlobalLocationNumberManager;

    public synchronized CommunicationResponse transmitObligation(ObligationSubmitRequest obligationSubmitRequest) {
        TransmitPropertyRecord transmitPropertyRecord = getTransmitPropertyRecord();

        if (BooleanUtils.isFalse(transmitPropertyRecord.externalCommsInd)) {
            setTransmitProperties(obligationSubmitRequest.communicationResponse,
                    TransmitConstants.TRANSMIT_FAILED,
                    "Unable to transmit to DAAS. External communications are disabled.",
                    null, null);
        } else if (BooleanUtils.isFalse(transmitPropertyRecord.daasProperties.interfaceEnabled)) {
            setTransmitProperties(obligationSubmitRequest.communicationResponse,
                    TransmitConstants.TRANSMIT_FAILED,
                    "Unable to transmit to DAAS. DAAS external interface communications are disabled.",
                    null, null);
        } else {
            obligationSubmitRequest.communicationResponse = attemptDaasTransmit(
                    obligationSubmitRequest.financeObject.lcViewNodeId,
                    obligationSubmitRequest.imageData,
                    obligationSubmitRequest.communicationResponse,
                    false,
                    transmitPropertyRecord);
        }

        obligationSubmitRequest.communicationResponse =
                communicationsResponseManager.saveCommunicationResponse(
                        obligationSubmitRequest.communicationResponse);

        try {
            String orderObligationString = jsonUtil.serialize(obligationSubmitRequest.communicationResponse);

            // TODO: We don't have a queue to send the response back yet. This will have to be queued to a new
            //       queue for Obligation responses.
            //            communicationsQueueManager.addResponseToQueue(orderObligationString,
            //                    TransmitConstants.PURCHASE_ORDER_RESPONSE_QUEUE);
        } catch (IOException ioe) {
            logger.error("Unable to add response to the "
                    + TransmitConstants.PURCHASE_ORDER_RESPONSE_QUEUE
                    + ". Failed to serialize the purchase order response: ", ioe);
        } finally {
            obligationSubmitRequest.responseAudit = responseAuditManager.auditObligation(obligationSubmitRequest);
        }


        return obligationSubmitRequest.communicationResponse;
    }

    public synchronized CommunicationResponse transmitPurchaseOrder(
        PurchaseOrderSubmitRequest purchaseOrderSubmitRequest) {
        TransmitPropertyRecord transmitPropertyRecord = getTransmitPropertyRecord();

        if (BooleanUtils.isFalse(transmitPropertyRecord.externalCommsInd)) {
            setTransmitProperties(purchaseOrderSubmitRequest.communicationResponse,
                    TransmitConstants.TRANSMIT_FAILED,
                    "Unable to transmit to DAAS. External communications are disabled.",
                    null, null);
        } else if (BooleanUtils.isFalse(transmitPropertyRecord.daasProperties.interfaceEnabled)) {
            setTransmitProperties(purchaseOrderSubmitRequest.communicationResponse,
                    TransmitConstants.TRANSMIT_FAILED,
                    "Unable to transmit to DAAS. DAAS external interface communications are disabled.",
                    null, null);
        } else {
            purchaseOrderSubmitRequest.communicationResponse = attemptDaasTransmit(
                    Boolean.TRUE.equals(purchaseOrderSubmitRequest.orderObject.isSap)
                            ? purchaseOrderSubmitRequest.orderObject.senderId
                            : purchaseOrderSubmitRequest.order.buyer.managedByNodeRef.nodeIdentifier,
                    purchaseOrderSubmitRequest.imageData,
                    purchaseOrderSubmitRequest.communicationResponse,
                    false,
                    transmitPropertyRecord);
        }

        purchaseOrderSubmitRequest.communicationResponse =
            communicationsResponseManager.saveCommunicationResponse(
                purchaseOrderSubmitRequest.communicationResponse);

        try {
            String orderResponseString = jsonUtil.serialize(purchaseOrderSubmitRequest.communicationResponse);
            if(Boolean.FALSE.equals(purchaseOrderSubmitRequest.orderObject.isSap)) {
                communicationsQueueManager.addResponseToQueue(orderResponseString,
                        TransmitConstants.PURCHASE_ORDER_RESPONSE_QUEUE);
            } else {
                // TODO: Need to figure out what to do about sending a response back to SAP:
                //     1) Do we need to?
                //     2) Will we put this on a kafka topic to call a SAP rest API?
            }
        } catch (IOException ioe) {
            logger.error("Unable to add response to the "
                + TransmitConstants.PURCHASE_ORDER_RESPONSE_QUEUE
                + ". Failed to serialize the purchase order response: ", ioe);
        } finally {
            purchaseOrderSubmitRequest.responseAudit = responseAuditManager.auditOrder(purchaseOrderSubmitRequest);
        }

        return purchaseOrderSubmitRequest.communicationResponse;
    }

    public Request makeDaasRequest(String url, Map<String, String> properties, String dataToSend) {
        Request request = null;

        try {
            request = requestBuilderFacade.configureRequest(
                TransmitConstants.REQUEST_METHOD_POST_MULTIPART_FORM_BODY,
                url,
                TransmitConstants.TEXT_PLAIN_CONTENT_TYPE,
                properties,
                dataToSend,
                false
            );
        } catch (IOException ioe) {
            logger.error("Error creating HTTP request to send data to DAAS");
        }

        return request;
    }

    public CommunicationResponse setTransmitProperties(CommunicationResponse orderResponse,
                                                       String status,
                                                       String details,
                                                       String responseBody,
                                                       String responseHeaders) {
        orderResponse.transmissionStatus = status;
        orderResponse.transmissionStatusDetails = details;
        orderResponse.httpResponse = responseBody;
        orderResponse.httpResponseHeaders = responseHeaders;

        return orderResponse;
    }

    public CommunicationResponse processHttpResponse(Response httpResponse,
                                                     CommunicationResponse orderResponse) {
        if (httpResponse == null) {
            setTransmitProperties(orderResponse,
                TransmitConstants.TRANSMIT_FAILED,
                "No response from receiver", null, null);
        } else {
            String responseBody = httpResponse.body().toString();
            String responseHeaders = getLogString(httpResponse.headers().toMultimap());
            if (httpResponse.isSuccessful()) {
                setTransmitProperties(orderResponse,
                    TransmitConstants.TRANSMIT_GOOD,
                    "Order transmitted successfully!",
                    responseBody, responseHeaders);
            } else {
                setTransmitProperties(orderResponse,
                    TransmitConstants.TRANSMIT_FAILED,
                    "Failed to send data. Error code = " + httpResponse.code() + " - " + httpResponse.message(),
                    responseBody, responseHeaders);
            }

            httpResponse.close();
        }

        return orderResponse;
    }

    public CommunicationResponse attemptDaasTransmit(String lcEntityIdentifier,
                                                     ImageData imageData,
                                                     CommunicationResponse communicationResponse,
                                                     boolean transmitBeforeImage,
                                                     TransmitPropertyRecord transmitPropertyRecord) {
        EntityGlobalLocationNumber logicoleEntity =
                entityGlobalLocationNumberManager
                        .getEntityGlobalLocationNumberByEntityIdentifier(lcEntityIdentifier);
        Map<String, String> transmitProperties = new HashMap<>();
        Integer numberOfRetries = transmitPropertyRecord.httpRetries;
        String targetFilename = targetFilenameGenerator.getTargetFilenameForDLATSUser("MILS",
            logicoleEntity.x12Channel,
            communicationResponse.owningOrgRef.getId());
        communicationResponse.transmitFilename = targetFilename;
        Request ediHttpRequest = null;
        Response ediHttpResponse = null;

        communicationResponse = setTransmitProperties(communicationResponse,
            TransmitConstants.TRANSMIT_FAILED,
            "Initialized status", null, null);

        OkHttpClient sharedClient = httpClientFactory.getHttpClient().newBuilder()
            .connectTimeout(transmitPropertyRecord.connectionTimeoutSeconds, TimeUnit.SECONDS)
            .callTimeout(transmitPropertyRecord.callMaximumTimeoutSeconds, TimeUnit.SECONDS)
            .followRedirects(true)
            .build();

        transmitProperties.put("name", targetFilename);
        transmitProperties.put("file", transmitBeforeImage ? imageData.beforeImage : imageData.afterImage);

        try {
            if (!StringUtil.isBlankOrNull(transmitPropertyRecord.daasProperties.primaryIp)) {
                String url = transmitPropertyRecord.daasProperties.urlPattern.replace("<account>", logicoleEntity.x12Channel);
                String theUrl = url.replace("<ip>", transmitPropertyRecord.daasProperties.primaryIp);
                ediHttpRequest = makeDaasRequest(theUrl,
                        transmitProperties, transmitBeforeImage ? imageData.beforeImage : imageData.afterImage);

                ediHttpResponse = transmit(sharedClient, ediHttpRequest, numberOfRetries);
                communicationResponse = processHttpResponse(ediHttpResponse, communicationResponse);
            }

            if (communicationResponse.transmissionStatus.equalsIgnoreCase(TransmitConstants.TRANSMIT_FAILED)) {
                if (!StringUtil.isBlankOrNull(transmitPropertyRecord.daasProperties.secondaryIp)) {
                    String url = transmitPropertyRecord.daasProperties.urlPattern.replace("<account>", logicoleEntity.x12Channel);
                    String theUrl = url.replace("<ip>", transmitPropertyRecord.daasProperties.secondaryIp);
                    ediHttpRequest = makeDaasRequest(theUrl, transmitProperties,
                            transmitBeforeImage ? imageData.beforeImage : imageData.afterImage);

                    ediHttpResponse = transmit(sharedClient, ediHttpRequest, numberOfRetries);
                    communicationResponse = processHttpResponse(ediHttpResponse, communicationResponse);
                } else {
                    communicationResponse = setTransmitProperties(communicationResponse,
                                    TransmitConstants.TRANSMIT_FAILED,
                                    "Missing connection data for seller", null, null);
                }
            }
        } catch (ApplicationException ex) {
            setTransmitProperties(communicationResponse,
                    TransmitConstants.TRANSMIT_FAILED,
                    "HTTP communications are disabled. Use the LogiCole application to enable communications.",
                    null, null);
        } finally {
            if (ediHttpResponse != null) {
                ediHttpResponse.close();
            }
        }

        return communicationResponse;
    }
}
