package logicole.servers.communications.business;

import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.utils.TargetFilenameGenerator;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.apache.commons.lang3.BooleanUtils;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RequestScoped
public class CommunicationsMaximoTransmitManager extends BaseHttpTransmitManager {
    @Inject
    private TargetFilenameGenerator targetFilenameGenerator;
    @Inject
    private CommunicationsResponseManager communicationsResponseManager;
    @Inject
    private ResponseAuditManager responseAuditManager;

    public synchronized String transmitMaximoWorkRequest(CommunicationsMaximoResponse maximoResponse) {
        TransmitPropertyRecord transmitPropertyRecord = getTransmitPropertyRecord();
        String maximoResponseString;
        String failureMessage = "Unable to transmit Maximo work request data.";

        if (BooleanUtils.isFalse(transmitPropertyRecord.externalCommsInd) || StringUtil.isBlankOrNull(maximoResponse.payload)) {
            maximoResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
            maximoResponse.transmissionStatusDetails = BooleanUtils.isFalse(transmitPropertyRecord.externalCommsInd)
                ? String.format("%s External communications are disabled.", failureMessage)
                : String.format("%s Translated Maximo data is missing.", failureMessage);
        } else if (BooleanUtils.isFalse(transmitPropertyRecord.maximoEnabled)) {
            maximoResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
            maximoResponse.transmissionStatusDetails = String.format("%s Maximo communications are disabled.",
                failureMessage);
        } else {
            maximoResponse = sendMaximoData(maximoResponse,transmitPropertyRecord,failureMessage);
        }

        try {
            maximoResponseString = jsonUtil.serialize(maximoResponse);
            communicationsQueueManager.addResponseToQueue(maximoResponseString,
                CommunicationsQueueManager.MAXIMO_WORK_REQUEST_RESPONSE_QUEUE);
        } catch (IOException ioe) {
            logger.error(String.format(
                "An error occured attempting to serialize the Maximo response. The response was not added to the %s queue",
                CommunicationsQueueManager.MAXIMO_WORK_REQUEST_RESPONSE_QUEUE), ioe);
        }

        logger.info(String.format("Communications Maximo Response - this is what will be sent to Maximo:%n%s",
            maximoResponse.payload));

        logger.info(String.format("Transmit Maximo work request returned: %s - %s",
            maximoResponse.transmissionStatus, maximoResponse.transmissionStatusDetails));

        maximoResponse = communicationsResponseManager.saveMaximoResponse(maximoResponse);
        responseAuditManager.auditMaximo(maximoResponse);

        return String.format("%s - %s", maximoResponse.transmissionStatus, maximoResponse.transmissionStatusDetails);
    }

    public CommunicationsMaximoResponse sendMaximoData(CommunicationsMaximoResponse maximoResponse,
                                                       TransmitPropertyRecord transmitPropertyRecord,
                                                       String failureMessage) {
        String targetFilename;
        Response maximoHttpResponse;
        Request maximoHttpRequest = null;

        targetFilename = targetFilenameGenerator.getTargetFilenameForMaximo(
            maximoResponse.owningOrgRef.nodeIdentifier,
            maximoResponse.owningOrgRef.getId());
        Map<String, String> maximoRequestProperties = setMaximoFormProperties(targetFilename, maximoResponse.payload);
        maximoResponse.transmitFilename = targetFilename;

        OkHttpClient sharedClient = httpClientFactory.getHttpClient().newBuilder()
            .connectTimeout(transmitPropertyRecord.connectionTimeoutSeconds, TimeUnit.SECONDS)
            .callTimeout(transmitPropertyRecord.callMaximumTimeoutSeconds, TimeUnit.SECONDS)
            .followRedirects(true)
            .build();

        try {
            maximoHttpRequest = requestBuilderFacade.configureRequest(
                TransmitConstants.REQUEST_METHOD_POST_FORM_BODY,
                transmitPropertyRecord.maximoUrl,
                MediaType.APPLICATION_FORM_URLENCODED,
                maximoRequestProperties,
                maximoResponse.payload
            ).newBuilder()
                .addHeader("Accept", "*/*")
                .addHeader("Content-Type", MediaType.APPLICATION_FORM_URLENCODED)
                .addHeader("Connection", "Keep-Alive")
                .build();
        } catch (IOException ex) {
            throw new ApplicationException("Error creating request", ex);
        }

        logger.info(String.format("Attempting to transmit to url: %s", transmitPropertyRecord.maximoUrl));

        try {
            maximoHttpResponse = transmit(sharedClient, maximoHttpRequest, transmitPropertyRecord.httpRetries);
        } catch (ApplicationException ex) {
            maximoHttpResponse = null;
            maximoResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
            maximoResponse.transmissionStatusDetails = String.format("%s %s Error = %s", failureMessage,
                "External HTTP communications are disabled. Use the LogiCole application to enable communications.",
                StringUtil.getExceptionText(ex));

            logger.error("External communications are disabled. \r\n", ex);
        }

        processMaximoHttpResponse(maximoHttpResponse, maximoResponse, failureMessage, transmitPropertyRecord.maximoUrl);

        return maximoResponse;
    }

    public void processMaximoHttpResponse(Response maximoHttpResponse,
                                          CommunicationsMaximoResponse maximoResponse,
                                          String failureMessage,
                                          String url) {
        if (maximoHttpResponse == null) {
            maximoResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
            maximoResponse.transmissionStatusDetails = (StringUtil.isBlankOrNull(maximoResponse.transmissionStatusDetails))
                ? (String.format(
                "Maximo work request, %s, failed to transmit. Response returned from Maximo was null.",
                maximoResponse.maximoWorkRequest.workReqNum))
                : (maximoResponse.transmissionStatusDetails + String.format(
                "\r%nMaximo work request, %s, failed to transmit. Response returned from Maximo was null.",
                maximoResponse.maximoWorkRequest.workReqNum));
        } else {
            int statusCode = maximoHttpResponse.code();
            ResponseBody responseBody = maximoHttpResponse.body();

            try {
                String body = responseBody != null ? responseBody.string() : null;

                logger.info(String.format("Maximo transmit response body: %s", body));
                maximoResponse.httpResponse = body;
                maximoResponse.httpResponseHeaders = getLogString(maximoHttpResponse.headers().toMultimap());

                if (maximoHttpResponse.isSuccessful()) {
                    maximoResponse.transmissionStatus = TransmitConstants.TRANSMIT_GOOD;
                    maximoResponse.transmissionStatusDetails = String.format(
                        "Maximo work request, %s, was transmitted successfully.",
                        maximoResponse.maximoWorkRequest.workReqNum);
                } else {
                    maximoResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
                    maximoResponse.transmissionStatusDetails = String.format(
                        "Maximo work request, %s, failed to transmit. Status code = %d.",
                        maximoResponse.maximoWorkRequest.workReqNum, statusCode);
                }

            } catch (IOException ioe) {
                maximoHttpResponse = null;
                maximoResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
                maximoResponse.transmissionStatusDetails = String.format("%s", failureMessage) + ioe.getMessage();

                logger.error("Error getting the HTTP Request object to transmit Maximo. Error = " + ioe.getMessage());
            } finally {
                logger.info("Closing Maximo REST Response for URL = " + url);
                if (maximoHttpResponse != null) {
                    maximoHttpResponse.close();
                }
            }
        }
    }

    public Map<String, String> setMaximoFormProperties(String targetFilename, String dataToSend) {
        Map<String, String> maximoRequestProperties = new HashMap<>();

        maximoRequestProperties.put("dest", "data");
        maximoRequestProperties.put("name", targetFilename);
        maximoRequestProperties.put("file", dataToSend);

        return maximoRequestProperties;
    }
}
