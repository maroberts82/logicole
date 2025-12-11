package logicole.servers.communications.business;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.transmitproperty.HttpRetry;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.InvalidCredentialsException;
import logicole.common.general.security.SecurityConstants;
import logicole.common.general.security.token.TokenUtil;
import logicole.common.general.security.token.TokenValidator;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.restserver.http.RequestUtil;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class SsoSapTewlsManager extends BaseHttpTransmitManager {

    public static final String TEWLS_CONNECTION_FAILED = "TEWLS connection failed. ";
    public static final String HTTP_COMM_DISABLED = "External HTTP communications are disabled. Use the LogiCole application to enable communications. ";
    public static final String SAP_USER = "SAP User:TRUE";
    public static final String VALUE = "value";
    public static final String LC_URL = "LC_URL";
    public static final String LC_RESPONSE = "LC_RESPONSE";

    private static final int EXPIRATION_MILLIS = 300 * 1000;  // 5 mins
    private static final int NOTBEFORE_MILLIS = 60000;  // 1 min
    private static final String TOKEN_ISSUER = SecurityConstants.CLIENT_ID_LOGICOLE;

    @Inject
    private RequestUtil requestUtil;
    @Inject
    private TokenUtil tokenUtil;
    @Inject
    private TokenValidator tokenValidator;


    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = transmitPropertyCommunicationsDao;
    }

    public String getTewlsUrl() {

        logger.info("Getting TEWLS URL - Start");

        final TransmitPropertyRecord transmitPropertyRecord = transmitPropertyCommunicationsDao.getTransmitPropertyRecord();

        String lcUrl = "";

        Response response = null;

        try {
            Request request = getRequest(transmitPropertyRecord);
            logger.info("Getting TEWLS URL - getTewlsUrl - Request Created");

            response = getResponse(request, transmitPropertyRecord);
            logger.info("Getting TEWLS URL - getTewlsUrl - Response Received");

            if (response != null) {

                final String responseText = response.toString();
                final String responseBody = Objects.requireNonNull(response.body()).string();
                logResponse(responseText, responseBody);

                final String lcResponse = readLcResponse(responseBody);
                logger.info("Getting TEWLS URL - getTewlsUrl - LC_RESPONSE is " + lcResponse);

                if (isTewlsUser(lcResponse)) {
                    lcUrl = readLcUrl(responseBody);
                    logger.info("Getting TEWLS URL - getTewlsUrl - LC_URL is " + lcUrl);
                }
            }

            else {
                logger.info("TEWLS Response was null.");
            }
        } catch (IOException ioe) {
            logException("getTewlsUrl", "An IOException was thrown while getting the TEWLS URL.", ioe);
        }

        finally {
            if (response != null) {
                response.close();
                logger.info("Getting TEWLS URL - getTewlsUrl - Response Closed");
            }
        }

        logger.info("Getting TEWLS URL - End");

        return lcUrl;
    }

    private Request getRequest(TransmitPropertyRecord transmitPropertyRecord) {

        Request request = null;

        try {

            final String pkiDn = formatPkiDn(getCurrentUser().pkiDn);
            logger.info("Getting TEWLS URL - getRequest - pkiDn is " + pkiDn);

            final String url = transmitPropertyRecord.ssoSapTewlsUrl + "?$filter=LC_EXTID eq '" + pkiDn + "'";
            logger.info("Getting TEWLS URL - getRequest - url is " + url);

            request = requestBuilderFacade
                .configureRequest(TransmitConstants.REQUEST_METHOD_GET, url, MediaType.TEXT_PLAIN, new HashMap<>(), "")
                .newBuilder()
                .addHeader("Accept", "*/*").addHeader("Content-Type", MediaType.TEXT_PLAIN)
                .addHeader("Connection", "Keep-Alive")
                .build();

            logRequest(request);

        } catch (IOException ioe) {
            logException("getRequest", "Unable to connect to TEWLS, error getting request.", ioe);
        }

        return request;
    }

    private Response getResponse(final Request request, TransmitPropertyRecord transmitPropertyRecord) {

        Response response = null;

        if (request != null) {

            try {

                final OkHttpClient sharedClient = httpClientFactory
                    .getHttpClient()
                    .newBuilder()
                    .connectTimeout(transmitPropertyRecord.connectionTimeoutSeconds, TimeUnit.SECONDS)
                    .callTimeout(transmitPropertyRecord.callMaximumTimeoutSeconds, TimeUnit.SECONDS)
                    .followRedirects(true)
                    .build();

                response = transmit(sharedClient, request, transmitPropertyRecord);

            } catch (ApplicationException e) {

                response = null;
                logException("getResponse", HTTP_COMM_DISABLED, e);
            }
        }

        return response;
    }

    private String readLcResponse(final String responseBody) {
        return readValueFromResponse("readLcResponse", responseBody, LC_RESPONSE);
    }

    private String readLcUrl(final String responseBody) {
         return readValueFromResponse("readLcUrl", responseBody, LC_URL);
    }

    private String readValueFromResponse(final String method, final String responseBody, final String fieldToRead) {

        String value = "";

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(responseBody);
            logger.info("Getting TEWLS URL - readValueFromResponse for getting object mapper and root node. Method is - " + method);

            ArrayNode responseArrayNode = (ArrayNode) rootNode.get(VALUE);
            Iterator<JsonNode> responseIterator = responseArrayNode.elements();
            logger.info("Getting TEWLS URL - readValueFromResponse for getting responseArrayNode and responseIterator. Method is - " + method);

            while (responseIterator.hasNext()) {
                JsonNode responseNode = responseIterator.next();
                value = StringUtils.defaultString(responseNode.get(fieldToRead).textValue());
            }

            logger.info("Getting TEWLS URL - readValueFromResponse for " + method + " - value is " + value);
        } catch (JsonProcessingException e) {
            logResponseException(method, responseBody, e);
        }

        return value;
    }

    private boolean isTewlsUser(final String lcResponse) {
        return lcResponse.equalsIgnoreCase(SAP_USER);
    }

    private String formatPkiDn(final String pkiDn) {
        String returnPkiDn = "";

        if (!StringUtil.isBlankOrNull(pkiDn)) {
            returnPkiDn = pkiDn.replace(",", ", ");
        }

        return returnPkiDn;
    }

    private void logRequest(final Request request) {
        logger.info("Request sent to TEWLS:");
        logger.info("Request: " + request.toString());
        logger.info("Headers: " + request.headers());
        logger.info("URL: " + request.url());
    }

    private void logResponse(final String responseText, final String responseBody) {
        logger.info("Response received from TEWLS:");
        logger.info("Response: " + responseText);
        logger.info("Response Body: " + responseBody);
    }

    private void logException(final String method, final String errorMsg, final Exception e) {
        logger.error(String.format("%s - %s %s", method, TEWLS_CONNECTION_FAILED, errorMsg));
        logger.error(StringUtil.getExceptionText(e));
    }

    private void logResponseException(final String method, final String responseBody, final Exception e) {
        logger.error("Exception occurred pulling the 'value' element out of the response in " + method + ": " + e.getMessage());
        logger.error("Response Body: " + responseBody);
        logger.error(StringUtil.getExceptionText(e));
    }

    private Response transmit(final OkHttpClient client, final Request request, TransmitPropertyRecord transmitPropertyRecord) {

        HttpRetry retries = new HttpRetry();
        retries.numberOfRetries = transmitPropertyRecord.ssoSapTewlsHttpRetries;
        retries.calculateRetryDelays();

        return transmit(client, request, retries, false);
    }

    public String getSapTewlsToken() {
        CurrentUserBtRef currentUserBT = getCurrentUser();

        String dmlesToken = requestUtil.getHeaderValue(SecurityConstants.AUTHORIZATION);
        if ( StringUtil.isEmptyOrNull(dmlesToken))
            throw new ApplicationException("In getSapTewlsToken: No dmles token found");

        if (!tokenValidator.authorizationHeaderIsJwt(dmlesToken)) {
            throw new InvalidCredentialsException("In getSapTewlsToken: Missing or invalid JsonWebToken");
        }

        dmlesToken = tokenUtil.stripPrefixFromJsonWebToken(dmlesToken);

        String pkiDn = currentUserBT.pkiDn;

        final Date currentDate = new Date();
        String key = generateSecretKey(pkiDn, dmlesToken);

        final Date expirationDate = new Date(DateUtil.getMillis(currentDate) + EXPIRATION_MILLIS);
        final Date notBeforeDate = new Date(DateUtil.getMillis(currentDate) - NOTBEFORE_MILLIS);

        Map<String, Object> claims = new HashMap<>();
        claims.put("BIPermission", "true");
        claims.put("fullName", currentUserBT.fullName);
        claims.put("currentOrgId", currentUserBT.currentOrgId);


        String jwt = Jwts.builder()
                .setClaims(claims)
                .setId(UUID.randomUUID().toString())
                .setIssuer(TOKEN_ISSUER)
                .setIssuedAt(currentDate)
                .setNotBefore(notBeforeDate)
                .setExpiration(expirationDate)
                .setSubject(pkiDn)
                .signWith(SignatureAlgorithm.HS256, key)
                .compact();


        logger.debug("In getSapTewlsToken: Token JWS for jmar login - " + jwt);
        return jwt;
    }

    private String generateSecretKey(String pkiDn, String dmlesToken) {
        int hashcode = pkiDn.hashCode() ^ (pkiDn + dmlesToken.hashCode()).hashCode();
        return  Integer.toString(hashcode);
    }
}
