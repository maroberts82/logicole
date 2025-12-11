package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.ehr.WebRequestResponse;
import logicole.common.datamodels.communications.ehr.WebServiceClientLogRecord;
import logicole.common.datamodels.communications.transmitproperty.DmlssAuthToken;
import logicole.common.datamodels.communications.transmitproperty.TransmitHeaderField;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.business.BaseHttpTransmitManager;
import logicole.servers.communications.dao.WebServiceClientLogDao;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class DmlssServerWebClient extends BaseHttpTransmitManager {
    @Inject
    private WebServiceClientLogDao webServiceClientLogDao;

    public WebRequestResponse post(DmlssHost host,
                                   DmlssAuthToken authToken,
                                   String url,
                                   List<TransmitHeaderField> requestHeaders,
                                   String requestBody) throws IOException {
        return post(host, authToken, url, requestHeaders, requestBody, getTransmitPropertyRecord().httpRetries);
    }

    public WebRequestResponse post(DmlssHost host,
                                   DmlssAuthToken authToken,
                                   String url,
                                   List<TransmitHeaderField> requestHeaders,
                                   String requestBody,
                                   int retries) throws IOException {
        WebRequestResponse requestResponse = new WebRequestResponse();
        WebServiceClientLogRecord logRecord = new WebServiceClientLogRecord();
        int statusCode;
        Map<String, String> httpHeaders;

        OkHttpClient sharedClient = httpClientFactory.getHttpClient().newBuilder()
            .connectTimeout(getTimeoutSeconds(getTransmitPropertyRecord().connectionTimeoutSeconds), TimeUnit.SECONDS)
            .callTimeout(getTimeoutSeconds(getTransmitPropertyRecord().callMaximumTimeoutSeconds), TimeUnit.SECONDS)
            .readTimeout(getTimeoutSeconds(getTransmitPropertyRecord().readTimeoutSeconds), TimeUnit.SECONDS)
            .writeTimeout(getTimeoutSeconds(getTransmitPropertyRecord().writeTimeoutSeconds), TimeUnit.SECONDS)
            .followRedirects(true)
            .build();

        httpHeaders = getRequestHeaders(requestHeaders);
        httpHeaders.put("Authorization", authToken.tokenType + " " + authToken.accessToken);

        Response response = null;

        try {
            Request postRequest = requestBuilderFacade.configureRequest(
                TransmitConstants.REQUEST_METHOD_POST,
                url,
                TransmitConstants.APPLICATION_JSON_CONTENT_TYPE,
                httpHeaders,
                requestBody
            );

            logRecord.actionDate = new Date();
            logRecord.webServiceUrl = url;
            logRecord.destinationSiteOrgId = host.dodaac;
            logRecord.requestHeaders = jsonUtil.serialize(httpHeaders);
            logRecord.requestBody = requestBody;
            logRecord.errorMessage = null;

            response = transmit(sharedClient, postRequest, retries);

            logRecord.responseHeaders = response.headers().toString();
            logRecord.reasonPhrase = response.message();
            logRecord.protocolVersion = response.protocol().name();

            statusCode = response.code();
            ResponseBody responseBody = response.body();

            requestResponse.responseCode = statusCode;
            requestResponse.responseBuffer = responseBody != null ? responseBody.string() : null;

            logRecord.responseBody = requestResponse.responseBuffer;
            logRecord.responseCode = requestResponse.responseCode;
        } catch (IOException | ApplicationException ex) {
            logRecord.errorMessage = StringUtil.getExceptionText(ex,  true);;
            throw new IOException(ex);
        } finally {
            webServiceClientLogDao.insert(logRecord);
            if (response != null) {
                response.close();
            }
        }

        return requestResponse;
    }
}