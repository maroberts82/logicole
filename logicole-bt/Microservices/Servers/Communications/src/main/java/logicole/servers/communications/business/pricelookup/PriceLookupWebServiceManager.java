package logicole.servers.communications.business.pricelookup;

import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.pricelookup.PlwsTransmitResponseWrapper;
import logicole.common.datamodels.communications.pricelookup.PriceLookupResponseDocument;
import logicole.common.datamodels.communications.webserviceclient.WebServiceClientConfig;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.XmlUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.business.BaseHttpTransmitManager;
import logicole.servers.communications.dao.WebServiceClientConfigDao;
import logicole.servers.communications.dao.WebServiceClientLogDao;
import okhttp3.OkHttpClient;
import okhttp3.Request;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
public class PriceLookupWebServiceManager extends BaseHttpTransmitManager {
    @Inject
    private WebServiceClientConfigDao webServiceClientConfigDao;
    @Inject
    private WebServiceClientLogDao webServiceClientLogDao;
    @Inject
    private XmlUtil xmlUtil;

    public PlwsTransmitResponseWrapper invokePlws(String soapEnvelope) {
        PlwsTransmitResponseWrapper responseWrapper = new PlwsTransmitResponseWrapper();
        WebServiceClientConfig webServiceClientConfig = webServiceClientConfigDao.getPriceLookupConfig();

        OkHttpClient httpClient = httpClientFactory.getHttpClient()
                .newBuilder()
                .connectTimeout(webServiceClientConfig.connectionOpenTimeout, TimeUnit.SECONDS)
                .readTimeout(webServiceClientConfig.connectionReceiveTimeout, TimeUnit.SECONDS)
                .callTimeout(webServiceClientConfig.connectionCloseTimeout, TimeUnit.SECONDS)
                .writeTimeout(webServiceClientConfig.connectionSendTimeout, TimeUnit.SECONDS)
                .followRedirects(true)
                .build();

        Map<String, String> transmitProperies = new HashMap<>();

        transmitProperies.put("Content-Type", "application/soap+xml; action=https://dmmonline.dscp.dla.mil/WebServices/EntSec/PriceLookup/ServiceContracts/V20090810/GetVendorOrderPrices");

        if (webServiceClientConfig.enableIndicator) {
            try {
                responseWrapper.logRecord.actionDate = new Date();
                responseWrapper.logRecord.webServiceUrl = webServiceClientConfig.hostUrl;
                responseWrapper.logRecord.destinationSiteOrgId = webServiceClientConfig.clientName;
                responseWrapper.logRecord.requestHeaders = jsonUtil.serialize(transmitProperies);
                responseWrapper.logRecord.requestBody = soapEnvelope;
                responseWrapper.logRecord.errorMessage = null;

                Request request = makePlwsRequest(webServiceClientConfig.hostUrl, transmitProperies, soapEnvelope, TransmitConstants.TEXT_XML_CONTENT_TYPE);
                responseWrapper.logRecord = callWebService(
                        httpClient,
                        request,
                        webServiceClientConfig.retries,
                        responseWrapper.logRecord);
            } catch (ApplicationException | IOException ex) {
                responseWrapper.exceptionMessage = "An error occurred making the PLWS request: " + ex.getMessage();
                responseWrapper.logRecord.errorMessage = responseWrapper.exceptionMessage;
                logger.error(responseWrapper.exceptionMessage);
            } finally {
                responseWrapper = processPwlsResponse(responseWrapper);
                webServiceClientLogDao.insert(responseWrapper.logRecord);

            }
        } else {
            responseWrapper.logRecord.errorMessage = "The Price Lookup web service is disabled.";
        }

        return responseWrapper;
    }

    public Request makePlwsRequest(String url, Map<String, String> properties, String soapEnvelop, String mediaType) {
        Request request = null;

        try {
            request = requestBuilderFacade.configureRequest(
                    TransmitConstants.REQUEST_METHOD_POST,
                    url,
                    mediaType,
                    properties,
                    soapEnvelop,
                    false
            );
        } catch (IOException ioe) {
            logger.error("Error creating HTTP request to send data to PLWS");
            throw new ApplicationException(ioe);
        }

        return request;
    }

    public PlwsTransmitResponseWrapper processPwlsResponse(PlwsTransmitResponseWrapper responseWrapper) {

        if (Objects.nonNull(responseWrapper.logRecord) &&
                !StringUtil.isBlankOrNull(responseWrapper.logRecord.responseBody)) {
            List<String> allResults = new ArrayList<>();
            try {
                String reducedResponse = responseWrapper.logRecord.responseBody;
                reducedResponse = reducedResponse.replaceAll("\\s*<", "<");

                Pattern p = Pattern.compile("(<b:OrderItemResult>.*</b:OrderItemResult>)");
                Matcher m = p.matcher(reducedResponse);

                while (m.find()) {
                    allResults.add(m.group().replace("b:", ""));
                }

                if (!allResults.isEmpty()) {
                    for (int i = 0; i < allResults.size(); i++) {
                        PriceLookupResponseDocument result;

                        String currentResult = "<OrderItemResults>" + allResults.get(i) + "</OrderItemResults>";

                        result = xmlUtil.deserialize(currentResult, PriceLookupResponseDocument.class, false);
                        responseWrapper.responseDocument = result;
                    }
                }
            } catch (IOException ioe) {
                String.format("An error occurred getting the body from the response: %s", ioe.getMessage());
                responseWrapper.exceptionMessage = ioe.getMessage();
            }
        }

        return responseWrapper;
    }
}
