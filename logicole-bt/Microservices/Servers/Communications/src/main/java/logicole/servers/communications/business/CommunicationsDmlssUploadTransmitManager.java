package logicole.servers.communications.business;

import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.utils.TargetFilenameGenerator;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.apache.commons.lang3.BooleanUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class CommunicationsDmlssUploadTransmitManager extends BaseHttpTransmitManager {
    private static final String FAILURE_MESSAGE = "Unable to transmit purchase order data to DMLSS upload page.";

    @Inject
    private CommunicationsDaasTransmitManager communicationsDaasTransmitManager;
    @Inject
    private CommunicationsResponseManager communicationsResponseManager;
    @Inject
    private ResponseAuditManager responseAuditManager;
    @Inject
    private TargetFilenameGenerator targetFilenameGenerator;

    public synchronized CommunicationResponse transmitPurchaseOrder(
            PurchaseOrderSubmitRequest purchaseOrderSubmitRequest) {
        TransmitPropertyRecord transmitPropertyRecord = getTransmitPropertyRecord();

        if (BooleanUtils.isFalse(transmitPropertyRecord.externalCommsInd)) {
            communicationsDaasTransmitManager.setTransmitProperties(purchaseOrderSubmitRequest.communicationResponse,
                    TransmitConstants.TRANSMIT_FAILED,
                    "Unable to transmit to the Dmlss upload page. External communications are disabled.",
                    null, null);
        } else if (Objects.isNull(purchaseOrderSubmitRequest.dmlssHost)
                || StringUtil.isBlankOrNull(purchaseOrderSubmitRequest.dmlssHost.ip)) {
            communicationsDaasTransmitManager.setTransmitProperties(purchaseOrderSubmitRequest.communicationResponse,
                    TransmitConstants.TRANSMIT_FAILED,
                    "Unable to transmit to the Dmlss upload page. The DmlssHost is not set up to transmit. " +
                            "Please ensure a DmlssHost entry is in the collection and the ip value is set properly.",
                    null, null);
        } else {
            purchaseOrderSubmitRequest.communicationResponse = attemptTransmit(
                    purchaseOrderSubmitRequest,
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

    public CommunicationResponse attemptTransmit(PurchaseOrderSubmitRequest purchaseOrderSubmitRequest,
                                                 TransmitPropertyRecord transmitPropertyRecord) {
        Map<String, String> transmitProperties = new HashMap<>();
        Integer numberOfRetries = transmitPropertyRecord.httpRetries;
        String targetFilename = targetFilenameGenerator.getTargetFilenameForReachback("MILS",
                purchaseOrderSubmitRequest.orderObject.senderId,
                purchaseOrderSubmitRequest.communicationResponse.owningOrgRef.getId(),
                determineServiceId(purchaseOrderSubmitRequest));
        purchaseOrderSubmitRequest.communicationResponse.transmitFilename = targetFilename;
        String url = purchaseOrderSubmitRequest.orderObject.sellerEntity.primaryIp;

        Request dmlssUploadHttpRequest = null;
        Response dmlssUploadHttpResponse = null;

        purchaseOrderSubmitRequest.communicationResponse = communicationsDaasTransmitManager
                .setTransmitProperties(purchaseOrderSubmitRequest.communicationResponse,
                        TransmitConstants.TRANSMIT_FAILED,
                        "Initialized status", null, null);

        OkHttpClient sharedClient = httpClientFactory.getHttpClient().newBuilder()
                .connectTimeout(transmitPropertyRecord.connectionTimeoutSeconds, TimeUnit.SECONDS)
                .callTimeout(transmitPropertyRecord.callMaximumTimeoutSeconds, TimeUnit.SECONDS)
                .followRedirects(true)
                .build();

        transmitProperties.put("Dest", "data");
        transmitProperties.put("name", targetFilename);
        transmitProperties.put("file", purchaseOrderSubmitRequest.imageData.afterImage);

        try {
            url = url.replace("<ip>", purchaseOrderSubmitRequest.dmlssHost.ip);
            dmlssUploadHttpRequest = makeDmlssUploadRequest(url, transmitProperties, purchaseOrderSubmitRequest.imageData.afterImage);
            dmlssUploadHttpResponse = transmit(sharedClient, dmlssUploadHttpRequest, numberOfRetries);
        } catch (IOException ioe) {
            logger.error("Error creating HTTP request to send data to DMLSS upload page.");
            purchaseOrderSubmitRequest.communicationResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
            purchaseOrderSubmitRequest.communicationResponse.transmissionStatusDetails =
                    String.format("%s Error = %s",
                    "Error creating HTTP request to send data to DMLSS upload page.",
                    StringUtil.getExceptionText(ioe));
        } catch (ApplicationException aex) {
            purchaseOrderSubmitRequest.communicationResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
            purchaseOrderSubmitRequest.communicationResponse.transmissionStatusDetails =
                    String.format("%s %s Error = %s", FAILURE_MESSAGE,
                            "External HTTP communications are disabled. Use the LogiCole application to enable communications.",
                            StringUtil.getExceptionText(aex));
            logger.error("External communications are disabled. \r\n", aex);
        } finally {
            purchaseOrderSubmitRequest.communicationResponse = processResponse(dmlssUploadHttpResponse,
                    purchaseOrderSubmitRequest.communicationResponse, FAILURE_MESSAGE, url);
            purchaseOrderSubmitRequest.communicationResponse =
                    communicationsResponseManager.saveCommunicationResponse(purchaseOrderSubmitRequest.communicationResponse);
            purchaseOrderSubmitRequest.responseAudit = responseAuditManager.auditOrder(purchaseOrderSubmitRequest);
        }

        return purchaseOrderSubmitRequest.communicationResponse;
    }

    public Request makeDmlssUploadRequest(String url, Map<String, String> properties, String dataToSend) throws IOException {
        Request request = null;

        request = requestBuilderFacade.configureRequest(
                        TransmitConstants.REQUEST_METHOD_POST_FORM_BODY,
                        url,
                        MediaType.APPLICATION_FORM_URLENCODED,
                        properties,
                        dataToSend,
                        false
                ).newBuilder()
                .addHeader("Accept", "*/*")
                .addHeader("Content-Type", MediaType.APPLICATION_FORM_URLENCODED)
                .addHeader("Connection", "Keep-Alive")
                .build();

        return request;
    }

    public CommunicationResponse processResponse(Response dmlssHttpResponse,
                                CommunicationResponse dmlssResponse,
                                String failureMessage,
                                String url) {
        if (dmlssHttpResponse == null) {
            dmlssResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
            dmlssResponse.transmissionStatusDetails = (StringUtil.isBlankOrNull(dmlssResponse.transmissionStatusDetails))
                    ? "The Dmlss request failed to transmit. Response returned from DMLSS was null."
                    : dmlssResponse.transmissionStatusDetails +
                    "\r\nThe Dmlss request failed to transmit. Response returned from DMLSS was null.";
        } else {
            int statusCode = dmlssHttpResponse.code();
            ResponseBody responseBody = dmlssHttpResponse.body();

            try {
                String body = responseBody != null ? responseBody.string() : null;

                logger.info(String.format("DMLSS upload transmit response body: %s", body));
                dmlssResponse.httpResponse = body;
                dmlssResponse.httpResponseHeaders = getLogString(dmlssHttpResponse.headers().toMultimap());

                if (dmlssHttpResponse.isSuccessful()) {
                    dmlssResponse.transmissionStatus = TransmitConstants.TRANSMIT_GOOD;
                    dmlssResponse.transmissionStatusDetails = String.format(
                            "DMLSS upload request was transmitted successfully. Status code = %d.", statusCode);
                } else {
                    dmlssResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
                    dmlssResponse.transmissionStatusDetails = String.format(
                            "DMLSS upload request failed to transmit. Status code = %d. Response text = %s",
                            statusCode, dmlssResponse.httpResponse);
                }

            } catch (IOException ioe) {
                dmlssHttpResponse = null;
                dmlssResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
                dmlssResponse.transmissionStatusDetails = String.format("%s", failureMessage) + ioe.getMessage();

                logger.error("Error getting the HTTP Request object to transmit to DMLSS upload page. Error = "
                        + ioe.getMessage());
            } finally {
                logger.info("Closing Dmlss upload page response for URL = " + url);
                if (dmlssHttpResponse != null) {
                    dmlssHttpResponse.close();
                }
            }
        }

        return dmlssResponse;
    }

    public String determineServiceId(PurchaseOrderSubmitRequest purchaseOrderSubmitRequest) {
        String serviceId = "";

        if (Objects.nonNull(purchaseOrderSubmitRequest.orderObject.sellerEntity)) {
            serviceId = purchaseOrderSubmitRequest.orderObject.sellerEntity.serviceIdentifier;
        }

        if (StringUtil.isBlankOrNull(serviceId) && Objects.nonNull(purchaseOrderSubmitRequest.orderObject.buyerEntity)) {
            serviceId = purchaseOrderSubmitRequest.orderObject.buyerEntity.serviceIdentifier;
        } else {
            serviceId = "VA";
        }

        return serviceId;
    }
}
