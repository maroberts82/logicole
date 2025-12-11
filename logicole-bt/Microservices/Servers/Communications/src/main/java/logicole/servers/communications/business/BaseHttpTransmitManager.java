package logicole.servers.communications.business;

import com.fasterxml.jackson.core.JsonParseException;
import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.ehr.WebServiceClientLogRecord;
import logicole.common.datamodels.communications.transmitproperty.AuthTokenCacheRecord;
import logicole.common.datamodels.communications.transmitproperty.BaseDmlssRestResponse;
import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.common.datamodels.communications.transmitproperty.DmlssAuthToken;
import logicole.common.datamodels.communications.transmitproperty.HttpRetry;
import logicole.common.datamodels.communications.transmitproperty.HttpRetryDelay;
import logicole.common.datamodels.communications.transmitproperty.TransmitHeaderField;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.AuthTokenCacheCommunicationsDao;
import logicole.servers.communications.dao.TransmitPropertyCommunicationsDao;
import logicole.servers.communications.httpclient.HttpClientFactory;
import logicole.servers.communications.httpclient.RequestBuilderFacade;
import logicole.servers.communications.jsontransformation.JsonTransformationUtil;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

import javax.inject.Inject;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public abstract class BaseHttpTransmitManager extends BaseManager {
    @Inject
    protected TransmitPropertyCommunicationsDao transmitPropertyCommunicationsDao;
    @Inject
    protected AuthTokenCacheCommunicationsDao authTokenCacheCommunicationsDao;
    @Inject
    protected HttpClientFactory httpClientFactory;
    @Inject
    protected RequestBuilderFacade requestBuilderFacade;
    @Inject
    protected DateUtil dateUtil;
    @Inject
    protected JsonTransformationUtil jsonTransformationUtil;
    @Inject
    protected CommunicationsAdminManager communicationsAdminManager;
    @Inject
    protected CommunicationsDmlssHostManager communicationsDmlssHostManager;
    @Inject
    protected CommunicationsQueueManager communicationsQueueManager;

    public TransmitPropertyRecord getTransmitPropertyRecord() {
        return transmitPropertyCommunicationsDao.getTransmitPropertyRecord();
    }

    public synchronized DmlssAuthToken getDmlssAuthTokenIgnoreCache(final DmlssHost dmlssHost) throws IOException {

        return callDmlssForAuthToken(dmlssHost);
    }


    public synchronized DmlssAuthToken getDmlssAuthToken(final DmlssHost dmlssHost) throws IOException {
        AuthTokenCacheRecord authTokenCacheRecord = getCachedAuthToken(dmlssHost);

        if (authTokenCacheRecord != null) {
            logger.info("Using cached auth token for DODAAC = " + dmlssHost.dodaac + ".");
            return authTokenCacheRecord.authToken;
        }

        return callDmlssForAuthToken(dmlssHost);
    }

    public synchronized DmlssAuthToken callDmlssForAuthToken(DmlssHost dmlssHost) throws IOException {
        final AtomicReference<DmlssAuthToken> returnToken = new AtomicReference<>();
        returnToken.set(null);
        Map<String, String> authHeaders;
        int authTokenRetries;
        Response theResponse;

        TransmitPropertyRecord transmitPropertyRecord = getTransmitPropertyRecord();

        CommunicationsDmlssHost communicationsDmlssHost = communicationsDmlssHostManager.getCommsHostFromDmlssHost(dmlssHost);

        logger.info(String.format("Getting a new auth token from DODAAC = %s for server PKI DN = %s...",
            dmlssHost.dodaac, httpClientFactory.getDmlssFormatDistinguishedName()));

        OkHttpClient sharedClient = httpClientFactory.getHttpClient().newBuilder()
            .connectTimeout(getTimeoutSeconds(transmitPropertyRecord.connectionTimeoutSeconds), TimeUnit.SECONDS)
            .callTimeout(getTimeoutSeconds(transmitPropertyRecord.callMaximumTimeoutSeconds), TimeUnit.SECONDS)
            .readTimeout(getTimeoutSeconds(transmitPropertyRecord.readTimeoutSeconds), TimeUnit.SECONDS)
            .writeTimeout(getTimeoutSeconds(transmitPropertyRecord.writeTimeoutSeconds), TimeUnit.SECONDS)
            .followRedirects(true)
            .build();

        authHeaders = getRequestHeaders(transmitPropertyRecord.dmlssAuthTokenHeaders);

        String url = transmitPropertyRecord.dmlssAuthTokenUrlPattern.replace("<ip>", dmlssHost.ip);

        Request authTokenRequest = requestBuilderFacade.configureRequest(
            TransmitConstants.REQUEST_METHOD_POST,
            url,
            TransmitConstants.FORM_URL_ENCODED_CONTENT_TYPE,
            authHeaders,
            transmitPropertyRecord.dmlssAuthTokenRequestBody
        );

        communicationsDmlssHost.lastHttpConnectionAttempt = new Date();
        authTokenRetries = getAuthTokenRetries(transmitPropertyRecord.httpRetries);

        try {
            theResponse = transmit(sharedClient, authTokenRequest, authTokenRetries);
        } catch (ApplicationException ex) {
            String msg = String.format(
                "Transmission not attempted for %s - %s because external HTTP communications are disabled. Use the LogiCole app to enable external communications.",
                dmlssHost.hostname,
                dmlssHost.dodaac);
            communicationsDmlssHost.lastHttpConnectionFailure = new Date();
            communicationsDmlssHost.lastHttpFailureErrorMessage = msg;

            logger.error(msg);
            communicationsDmlssHostManager.saveHost(communicationsDmlssHost);
            throw new ApplicationException(msg, ex);
        }

        try {
            if (theResponse != null) {
                ResponseBody responseBody = theResponse.body();
                String body = responseBody != null ? responseBody.string() : null;

                if (theResponse.isSuccessful() && !StringUtil.isEmptyOrNull(body)) {
                    communicationsDmlssHost.lastSuccessfulHttpConnection = new Date();
                    returnToken.set(jsonUtil.deserialize(jsonTransformationUtil
                        .transformJsonString(body, JsonTransformationUtil.AUTH_TOKEN_SPEC), DmlssAuthToken.class));
                } else {
                    logResponse(url, theResponse);
                    String message = getResponseString(url, theResponse);
                    throw new ApplicationException(message);
                }
            } else {
                throw new ApplicationException("\nError getting Auth Token from DMLSS server ("
                    + dmlssHost.hostname + "). "
                    + "\n\tVerify that the DMLSS server is configured to accept REST API requests."
                    + "\n\tVerify that the DMLSS Oracle instance is configured to accept requests from LogiCole. "
                    + "\n\tCheck the following DMLSS Oracle tables: "
                    + "\n\t\thttp_endpoint_client \n\t\tsite_http_endpoint_client "
                    + "\n\t\tsite \n\t\thttp_endpoint");
            }
        } catch (JsonParseException jsonParseException) {
            logger.error("Endpoint error posting to url: " + url + ". The JSON returned from the server "
                + "is not what is expected. Check Apache on the DMLSS server (" + dmlssHost.hostname + ").");
            logResponse(url, theResponse);
            throw new IOException(jsonParseException);
        } catch (ApplicationException e) {
            communicationsDmlssHost.lastHttpConnectionFailure = new Date();
            communicationsDmlssHost.lastHttpFailureErrorMessage = e.getMessage();

            throw e;
        } finally {
            if (theResponse != null) {
                theResponse.close();
            }

            communicationsDmlssHostManager.saveHost(communicationsDmlssHost);
        }

        cacheAuthToken(returnToken.get(), dmlssHost);

        return returnToken.get();
    }

    private int getAuthTokenRetries(int dbRetries) {
        return ((dbRetries > TransmitConstants.AUTH_TOKEN_MINIMUM_RETRIES)
            ? dbRetries
            : TransmitConstants.AUTH_TOKEN_MINIMUM_RETRIES);
    }

    private synchronized AuthTokenCacheRecord getCachedAuthToken(final DmlssHost dmlssHost) {
        AuthTokenCacheRecord authTokenCacheRecord = null;

        if (Boolean.TRUE.equals(getTransmitPropertyRecord().useCachedAuthTokens)) {
            authTokenCacheRecord = authTokenCacheCommunicationsDao.getAuthTokenByDmlssHostDodaac(dmlssHost.dodaac);

            if (authTokenCacheRecord != null) {
                Date now = dateUtil.getCurrentUTCDate();

                if (now.after(authTokenCacheRecord.expires)) {
                    authTokenCacheRecord = null;
                }
            }
        }

        return authTokenCacheRecord;
    }

    private synchronized AuthTokenCacheRecord cacheAuthToken(final DmlssAuthToken dmlssAuthToken,
                                                             final DmlssHost dmlssHost) {
        AuthTokenCacheRecord authTokenCacheRecord = new AuthTokenCacheRecord();
        TransmitPropertyRecord transmitPropertyRecord = getTransmitPropertyRecord();
        Integer expirationOffset = transmitPropertyRecord.cachedDmlssAuthTokenExpirationOffset == null
            ? 300 : transmitPropertyRecord.cachedDmlssAuthTokenExpirationOffset;
        long expires = dateUtil.getCurrentUTCDate().getTime() + ((dmlssAuthToken.expiresIn - expirationOffset) * 1000L);
        authTokenCacheRecord.authToken = dmlssAuthToken;
        authTokenCacheRecord.expires = new Date(expires);
        authTokenCacheRecord.dmlssHost = dmlssHost;
        authTokenCacheRecord.serverPkiDn = httpClientFactory.getDmlssFormatDistinguishedName();
        authTokenCacheRecord = authTokenCacheCommunicationsDao.saveCurrentAuthToken(authTokenCacheRecord);

        logger.info(String.format("Auth Token has been cached for DODAAC = %s and server = %s.",
            dmlssHost.dodaac, authTokenCacheRecord.serverPkiDn));

        return authTokenCacheRecord;
    }

    public Map<String, String> getRequestHeaders(List<TransmitHeaderField> headerList) {
        Map<String, String> requestHeaders = new HashMap<>();

        for (TransmitHeaderField field : headerList) {
            requestHeaders.put(field.name, field.value);
        }

        return requestHeaders;
    }

    public TransmitPropertyRecord saveTransmitPropertyRecord(TransmitPropertyRecord transmitPropertyRecord) {
        if (transmitPropertyRecord != null) {
            if (StringUtil.isEmptyOrNull(transmitPropertyRecord.getId())) {
                transmitPropertyRecord = transmitPropertyCommunicationsDao.insert(transmitPropertyRecord);
            } else {
                transmitPropertyRecord = transmitPropertyCommunicationsDao.update(transmitPropertyRecord);
            }
        }

        return transmitPropertyRecord;
    }

    public String getProcessCodeId(String code) {
        return communicationsAdminManager.getProcessCodeByProcessCode(code).getId();
    }

    public String determineTransmitProcessCodeId(boolean transmitSuccess) {
        return transmitSuccess
            ? getProcessCodeId(TransmitConstants.TRANSMIT_GOOD)
            : getProcessCodeId(TransmitConstants.TRANSMIT_FAILED);
    }

    public BaseDmlssRestResponse generateFailedBaseResponse(String dodaac,
                                                            String message,
                                                            String imageDataId,
                                                            String translationProcessCodeId) {
        BaseDmlssRestResponse baseDmlssRestResponse = new BaseDmlssRestResponse();

        baseDmlssRestResponse.dodaac = dodaac;
        baseDmlssRestResponse.message = message;
        baseDmlssRestResponse.responseStatus = "FAILED";
        baseDmlssRestResponse.receivedDate =  EDateFormat.EDI_860.format(dateUtil.getCurrentUTCDate());
        baseDmlssRestResponse.imageDataId = imageDataId;
        baseDmlssRestResponse.translationProcessCodeId = translationProcessCodeId;
        baseDmlssRestResponse.transmitProcessCodeId = getProcessCodeId(TransmitConstants.TRANSMIT_FAILED);
        try {
            if (!StringUtil.isBlankOrNull(baseDmlssRestResponse.receivedDate)) {
                baseDmlssRestResponse.responseReceivedDate = new SimpleDateFormat("yyyy/MM/dd")
                        .parse(baseDmlssRestResponse.receivedDate);
            }
        } catch (ParseException e) {
            logger.error(String.format("Error converting received date - %s", e.getMessage()));
        }
        return baseDmlssRestResponse;
    }

    public BaseDmlssRestResponse callDmlssRestApi(final DmlssHost dmlssHost,
                                                  final String url,
                                                  final String dataToSend,
                                                  final String id,
                                                  final String type,
                                                  final String imageDataId,
                                                  final String translationProcessCodeId) {
        final String failedErrorMessage = "An error occurred calling the "
            + dmlssHost.nodeRef.name
            + " (" + dmlssHost.dodaac + ")"
            + " DMLSS REST API ("
            + url
            + ") for id = "
            + id
            + " and type = "
            + type
            + ".";
        final String authTokenError = "Error getting Auth Token from "
            + dmlssHost.nodeRef.name
            + " (" + dmlssHost.dodaac + ")";
        DmlssAuthToken authToken;
        Map<String, String> apiHeaders;
        int statusCode;
        String statusMessage;
        Response dmlssRestResponse = null;
        BaseDmlssRestResponse baseDmlssRestResponse;
        String body;
        Request dmlssRestRequest = null;

        try {
            authToken = getDmlssAuthToken(dmlssHost);
        } catch (IOException | ApplicationException ex) {
            throw new ApplicationException(authTokenError, ex);
        }

        if (authToken == null) {
            throw new ApplicationException(authTokenError);
        }

        TransmitPropertyRecord transmitPropertyRecord = getTransmitPropertyRecord();

        OkHttpClient sharedClient = httpClientFactory.getHttpClient().newBuilder()
            .connectTimeout(getTimeoutSeconds(transmitPropertyRecord.connectionTimeoutSeconds), TimeUnit.SECONDS)
            .callTimeout(getTimeoutSeconds(transmitPropertyRecord.callMaximumTimeoutSeconds), TimeUnit.SECONDS)
            .readTimeout(getTimeoutSeconds(transmitPropertyRecord.readTimeoutSeconds), TimeUnit.SECONDS)
            .writeTimeout(getTimeoutSeconds(transmitPropertyRecord.writeTimeoutSeconds), TimeUnit.SECONDS)
            .followRedirects(true)
            .build();

        apiHeaders = getRequestHeaders(transmitPropertyRecord.dmlssRestApiHeaders);
        apiHeaders.put("Authorization", authToken.tokenType + " " + authToken.accessToken);

        try {
            dmlssRestRequest = requestBuilderFacade.configureRequest(
                TransmitConstants.REQUEST_METHOD_POST,
                url,
                TransmitConstants.TEXT_PLAIN_CONTENT_TYPE,
                apiHeaders,
                dataToSend
            );
        } catch (IOException ioe) {
            throw new ApplicationException("Error creating request", ioe);
        }

        try {
            dmlssRestResponse = transmit(sharedClient, dmlssRestRequest, transmitPropertyRecord.httpRetries);
            logResponse(url, dmlssRestResponse);
        } catch (ApplicationException ex) {
            baseDmlssRestResponse = generateFailedBaseResponse(dmlssHost.dodaac,
                failedErrorMessage
                    + " Message = "
                    + StringUtil.getExceptionText(ex,  true)
                    + ".",
                imageDataId,
                translationProcessCodeId);
            return baseDmlssRestResponse;
        }

        logResponse(url, dmlssRestResponse);

        if (dmlssRestResponse == null) {
            baseDmlssRestResponse = generateFailedBaseResponse(dmlssHost.dodaac,
                failedErrorMessage,
                imageDataId,
                translationProcessCodeId);
        } else {
            statusCode = dmlssRestResponse.code();
            statusMessage = dmlssRestResponse.message();
            ResponseBody responseBody = dmlssRestResponse.body();

            try {
                body = responseBody != null ? responseBody.string() : null;
                if (StringUtil.isEmptyOrNull(body)) {
                    baseDmlssRestResponse = generateFailedBaseResponse(dmlssHost.dodaac,
                        failedErrorMessage
                            + " Status code = "
                            + statusCode
                            + ". Message = "
                            + statusMessage
                            + ".",
                        imageDataId,
                        translationProcessCodeId);
                } else {
                    baseDmlssRestResponse = jsonUtil.deserialize(jsonTransformationUtil
                                    .transformJsonString(body, JsonTransformationUtil.BASE_DMLSS_REST_RESPONSE_SPEC),
                            BaseDmlssRestResponse.class);
                    baseDmlssRestResponse.imageDataId = imageDataId;
                    baseDmlssRestResponse.translationProcessCodeId = translationProcessCodeId;
                    baseDmlssRestResponse.transmitProcessCodeId =
                            determineTransmitProcessCodeId(dmlssRestResponse.isSuccessful());
                    try {
                        if (!StringUtil.isBlankOrNull(baseDmlssRestResponse.receivedDate)) {
                            baseDmlssRestResponse.responseReceivedDate = new SimpleDateFormat("yyyy/MM/dd")
                                    .parse(baseDmlssRestResponse.receivedDate);
                        }
                    } catch (ParseException e) {
                        logger.error(String.format("Error converting received date - %s", e.getMessage()));
                    }
                }
        } catch (IOException ioEx) {
                baseDmlssRestResponse = generateFailedBaseResponse(dmlssHost.dodaac,
                    failedErrorMessage
                        + " Status code = "
                        + statusCode
                        + ". Message = "
                        + statusMessage
                        + ".",
                    imageDataId,
                    translationProcessCodeId);
            } finally {
                logger.info("Closing DMLSS REST Response for URL = " + url);
                dmlssRestResponse.close();
            }
        }

        return baseDmlssRestResponse;
    }

    public Response transmit(final OkHttpClient client, final Request request, final int transmitRetries) {

        HttpRetry retries = new HttpRetry();
        retries.numberOfRetries = transmitRetries;
        retries.calculateRetryDelays();

        return transmit(client, request, retries, true);
    }

    public Response transmit(final OkHttpClient client, final Request request, final HttpRetry httpRetry, final Boolean checkHttpComms) {
        Response returnResponse = null;
        int statusCode;
        String statusMessage;
        String url = request.url().toString();

        if (!httpCommsEnabled(checkHttpComms)) {
            throw new ApplicationException(
                "HTTP communications are disabled. Use the LogiCole application to enable communications.");
        }

        for (int retry = 0; retry <= httpRetry.numberOfRetries; retry++) {
            try {
                if (null != returnResponse) {
                    returnResponse.close();
                }

                returnResponse = client.newCall(request).execute();
                statusCode = returnResponse.code();
                statusMessage = returnResponse.message();

                logger.info(String.format("Status Code = %d", statusCode));
                logger.info(String.format("Status message = %s", statusMessage));

                logResponse(url, returnResponse);

                if (returnResponse.isSuccessful()) {
                    break;
                }

                if (retry < httpRetry.httpRetryDelays.size()) {
                    executeRetryDelay(httpRetry.httpRetryDelays.get(retry));
                }

            } catch (SocketTimeoutException timeoutException) {
                logger.error("Unable to post to url: " + url + ".  The error = " + timeoutException);
                logResponse(url, returnResponse);
                returnResponse = null;
                if (retry < httpRetry.httpRetryDelays.size()) {
                    executeRetryDelay(httpRetry.httpRetryDelays.get(retry));
                }
            } catch (IOException ioException) {
                logger.error("Unable to post to url: " + url + ".  The Error = " + ioException);
                logResponse(url, returnResponse);
                returnResponse = null;
                break;
            }
        }

        return returnResponse;
    }

    public void executeRetryDelay(HttpRetryDelay retry) {
        try {
            logger.info(String.format("Waiting %d milliseconds before next transmit retry.", retry.retryDelayMillis));
            Thread.sleep(retry.retryDelayMillis);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            logger.info("Delay interrupted");
        }
    }

    public boolean isNoRetry(int statusCode) {
        return (((statusCode >= 300) && (statusCode < 500)) || (statusCode == 204) || (statusCode < 200));
    }

    public void logResponse(String url, Response response) {
        if (response == null) {
            logger.warn("HTTP Response is null.");
        } else {
            logger.info("\nResponse from remote service:\n\t"
                + url
                + "\n"
                + getLogString(response.headers().toMultimap()));
        }
    }

    public String getResponseString(String url, Response response) {
        return "Response from remote service: " + response.message() + "\n\t"
                + url
                + "\n"
                + getLogString(response.headers().toMultimap());
    }

    public String getLogString(Map<String, List<String>> map) {
        StringBuilder sb = new StringBuilder(100);

        for (Map.Entry<String, List<String>> entry : map.entrySet()) {
            List<String> list = entry.getValue();

            if (list.isEmpty()) {
                continue;
            }

            sb.append("\t");
            sb.append(entry.getKey());
            sb.append(": ");

            if (list.size() == 1) {
                sb.append(list.get(0));
            } else {
                sb.append(list.toString());
            }

            sb.append("\n");
        }

        return sb.toString();
    }

    public void removeAuthorizationHeaders(List<TransmitHeaderField> headerFields) {
        ArrayList<TransmitHeaderField> listOfIndexes = new ArrayList<>();

        headerFields.forEach(headerField -> {
            if (headerField.name.equalsIgnoreCase("Authorization")) {
                listOfIndexes.add(headerField);
            }
        });

        listOfIndexes.forEach(headerFields::remove);
    }

    public BaseDmlssRestResponse validateDmlssHost(DmlssHost dmlssHost,
                                                   String dodaac,
                                                   String imageDataId,
                                                   String translationProcessCodeId) {
        BaseDmlssRestResponse baseDmlssRestResponse = null;

        if (dmlssHost == null || StringUtil.isBlankOrNull(dmlssHost.ip)) {
            logger.error("ERROR - Invalid DmlssHost. The DmlssHost is either null or missing the ip value.");
            baseDmlssRestResponse = generateFailedBaseResponse(dodaac,
                "TMTFAIL - The provided DmlssHost is invalid. The DmlssHost must not be null and must contain an ip value.",
                imageDataId,
                translationProcessCodeId);
        }

        return baseDmlssRestResponse;
    }

    public void queueBaseDmlssResponseResponse(String requestId,
                                               String messageType,
                                               String type,
                                               String actionName,
                                               String dodaac,
                                               BaseDmlssRestResponse baseDmlssRestResponse) {
        try {
            Map<String, String> defaultValues = new HashMap<>();
            defaultValues.put("requestId", requestId);
            defaultValues.put("messageType", messageType);
            defaultValues.put("type", type);
            defaultValues.put("action", actionName);
            defaultValues.put("dodacc", dodaac);
            defaultValues.put("receivedDate", EDateFormat.EDI_860.format(dateUtil.getCurrentUTCDate()));
            if (StringUtil.isBlankOrNull(baseDmlssRestResponse.responseStatus)) {
                defaultValues.put("responseStatus", "REJECTED");
            } else {
                defaultValues.put("responseStatus", baseDmlssRestResponse.responseStatus);
            }

            String stringBaseResponse = jsonUtil.serialize(baseDmlssRestResponse);

            communicationsQueueManager.addResponseToQueue(jsonTransformationUtil
                    .transformWithSubstituteDefaultValues(stringBaseResponse,
                        JsonTransformationUtil.RP_DATA_SYNC_RESPONSE_SPEC, defaultValues),
                CommunicationsQueueManager.RP_DATA_SYNC_RESPONSE_QUEUE
            );
        } catch (IOException | ApplicationException ioEx) {
            logger.error("Error serializing Real Property REST Response for DODAAC " + dodaac);
        }
    }

    public int getTimeoutSeconds(Integer timeoutSeconds) {
        return timeoutSeconds == null ? 0 : timeoutSeconds;
}

    public WebServiceClientLogRecord callWebService(final OkHttpClient client,
                                                    final Request request,
                                                    final int transmitRetries,
                                                    WebServiceClientLogRecord responseLog) {
        HttpRetry retries = new HttpRetry();
        retries.numberOfRetries = transmitRetries;
        retries.calculateRetryDelays();

        return callWebService(client, request, retries, responseLog);
    }

    public WebServiceClientLogRecord callWebService(final OkHttpClient client,
                                                    final Request request,
                                                    final HttpRetry httpRetry,
                                                    WebServiceClientLogRecord responseLog) {
        Response returnResponse = null;
        String url = request.url().toString();

        for (int retry = 0; retry <= httpRetry.numberOfRetries; retry++) {
            try {
                if (null != returnResponse) {
                    returnResponse.close();
                }

                returnResponse = client.newCall(request).execute();

                logResponse(url, returnResponse);

                if (returnResponse.isSuccessful()) {
                    break;
                }

                if (retry < httpRetry.httpRetryDelays.size()) {
                    executeRetryDelay(httpRetry.httpRetryDelays.get(retry));
                }
            } catch (SocketTimeoutException timeoutException) {
                logger.error("Unable to post to web service: " + url + ".  Error = " + timeoutException);
                logResponse(url, returnResponse);
                returnResponse = null;
                responseLog.errorMessage = timeoutException.getMessage();
                if (retry < httpRetry.httpRetryDelays.size()) {
                    executeRetryDelay(httpRetry.httpRetryDelays.get(retry));
                }
            } catch (IOException ioException) {
                logger.error("Unable to post to web service: " + url + ".  Error = " + ioException);
                logResponse(url, returnResponse);
                responseLog.errorMessage = ioException.getMessage();
                returnResponse = null;
                break;
            }
        }

        return processResponse(returnResponse, responseLog);
    }

    public WebServiceClientLogRecord processResponse(Response response, WebServiceClientLogRecord responseRecord) {
        if (Objects.nonNull(response)) {
            if (response.isSuccessful()) {
                try {
                    responseRecord = fillResponseRecord(response, responseRecord);
                    responseRecord.errorMessage = null;

                } catch (IOException ioe) {
                    String.format("An error occured getting the body from the response: %s", ioe.getMessage());
                    responseRecord.errorMessage = ioe.getMessage();
                }
            } else {
                try {
                    responseRecord  = fillResponseRecord(response, responseRecord);
                    responseRecord.errorMessage = responseRecord.responseBody;
                } catch (IOException ioe) {
                    responseRecord.errorMessage = ioe.getMessage();
                    logger.error("An error occurred processing the response: " + responseRecord.errorMessage);
                }
            }
        }

        if (Objects.nonNull(response)) {
            response.close();
        }

        return responseRecord;
    }

    public WebServiceClientLogRecord fillResponseRecord(Response response, WebServiceClientLogRecord responseRecord) throws IOException {
        responseRecord.responseHeaders = response.headers().toString();
        responseRecord.reasonPhrase = response.message();
        responseRecord.protocolVersion = response.protocol().name();

        ResponseBody responseBody = response.body();
        responseRecord.responseBody = responseBody != null ? responseBody.string() : null;
        responseRecord.responseCode = response.code();

        return responseRecord;
    }

    public boolean httpCommsEnabled(final boolean checkHttpComms)
    {
        if (!Boolean.TRUE.equals(getTransmitPropertyRecord().externalCommsInd) && checkHttpComms) {
            return false;
        }
        return true;
    }
}
