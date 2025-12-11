package logicole.servers.communications.business.electronichealthrecords;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.ehr.WebRequestResponse;
import logicole.common.datamodels.communications.ehr.WebServiceClientLogRecord;
import logicole.common.datamodels.communications.transmitproperty.LogiColeAuthToken;
import logicole.common.datamodels.communications.transmitproperty.TransmitHeaderField;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.InvalidCredentialsException;
import logicole.common.general.security.SecurityConstants;
import logicole.common.general.security.token.TokenUtil;
import logicole.common.general.security.token.TokenValidator;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.restserver.http.RequestUtil;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class EhrWebClient extends BaseHttpTransmitManager {
    @Inject
    private WebServiceClientLogDao webServiceClientLogDao;
    @Inject
    private RequestUtil requestUtil;
    @Inject
    private TokenUtil tokenUtil;
    @Inject
    private TokenValidator tokenValidator;
    @Inject
    private DateUtil dateUtil;

    public LogiColeAuthToken getLogiColeAuthToken(CurrentUserBtRef currentUserBtRef) throws ApplicationException {
        LogiColeAuthToken logiColeAuthToken = new LogiColeAuthToken();

        String dmlesToken = requestUtil.getHeaderValue(SecurityConstants.AUTHORIZATION);
        if (StringUtil.isEmptyOrNull(dmlesToken)) {
            throw new ApplicationException("no dmles token found");
        }

        if (!tokenValidator.authorizationHeaderIsJwt(dmlesToken)) {
            throw new InvalidCredentialsException("Missing or invalid JsonWebToken");
        }

        dmlesToken = tokenUtil.stripPrefixFromJsonWebToken(dmlesToken);

        String pkiDn = currentUserBtRef.pkiDn;

        final Date currentUTCDate = dateUtil.getCurrentUTCDate();
        String key = generateSecretKey(pkiDn, dmlesToken);

        final Date expirationDate = new Date(DateUtil.getMillis(currentUTCDate)
            + SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);

        Map<String, Object> claims = new HashMap<>();
        claims.put("BIPermission", "true");
        claims.put("fullName", currentUserBtRef.fullName);
        claims.put("currentOrgId", currentUserBtRef.currentOrgId);

        String jwt = Jwts.builder()
            .setClaims(claims)
            .setId(UUID.randomUUID().toString())
            .setIssuer(SecurityConstants.CLIENT_ID_LOGICOLE)
            .setIssuedAt(currentUTCDate)
            .setNotBefore(currentUTCDate)
            .setExpiration(expirationDate)
            .setSubject(pkiDn)
            .signWith(SignatureAlgorithm.HS256, key)
            .compact();

        logger.debug("Token JWS for communications login - " + jwt);

        logiColeAuthToken.authctoken = jwt;

        return logiColeAuthToken;
    }

    private String generateSecretKey(String pkiDn, String dmlesToken) {
        int hashcode = pkiDn.hashCode() ^ (pkiDn + dmlesToken.hashCode()).hashCode();
        return Integer.toString(hashcode);

    }

    public WebRequestResponse post(String url,
                                   List<TransmitHeaderField> requestHeaders,
                                   String requestBody) throws IOException {
        return post(null, url, requestHeaders, requestBody, getTransmitPropertyRecord().httpRetries);
    }

    public WebRequestResponse post(LogiColeAuthToken token,
                                   String url,
                                   List<TransmitHeaderField> requestHeaders,
                                   String requestBody) throws IOException {
        return post(token, url, requestHeaders, requestBody, getTransmitPropertyRecord().httpRetries);
    }

    public WebRequestResponse post(LogiColeAuthToken token,
                                   String url,
                                   List<TransmitHeaderField> requestHeaders,
                                   String requestBody,
                                   int retries) throws IOException {

        WebRequestResponse requestResponse = new WebRequestResponse();
        WebServiceClientLogRecord logRecord = new WebServiceClientLogRecord();
        int statusCode;

        if (token != null) {
            removeAuthorizationHeaders(requestHeaders);
            String authorization = SecurityConstants.AUTH_JWT_PREFIX + token.authctoken;
            requestHeaders.add(new TransmitHeaderField("Authorization", authorization));
        }

        if (requestBody == null) {
            requestBody = "";
        }

        OkHttpClient sharedClient = httpClientFactory.getHttpClient().newBuilder()
            .connectTimeout(getTimeoutSeconds(getTransmitPropertyRecord().connectionTimeoutSeconds), TimeUnit.SECONDS)
            .callTimeout(getTimeoutSeconds(getTransmitPropertyRecord().callMaximumTimeoutSeconds), TimeUnit.SECONDS)
            .readTimeout(getTimeoutSeconds(getTransmitPropertyRecord().readTimeoutSeconds), TimeUnit.SECONDS)
            .writeTimeout(getTimeoutSeconds(getTransmitPropertyRecord().writeTimeoutSeconds), TimeUnit.SECONDS)
            .followRedirects(true)
            .build();

        Response response = null;

        try {
            Request postRequest = requestBuilderFacade.configureRequest(
                TransmitConstants.REQUEST_METHOD_POST,
                url,
                TransmitConstants.APPLICATION_JSON_CONTENT_TYPE,
                getRequestHeaders(requestHeaders),
                requestBody
            );

            logRecord.actionDate = new Date();
            logRecord.webServiceUrl = url;
            logRecord.destinationSiteOrgId = "GENESIS";
            logRecord.requestHeaders = jsonUtil.serialize(requestHeaders);
            logRecord.requestBody = requestBody;
            logRecord.errorMessage = null;

            response = transmit(sharedClient, postRequest, retries);

            if (response == null) {
                throw new IOException("Null response from transmit attempt.");
            }

            statusCode = response.code();
            ResponseBody responseBody = response.body();

            requestResponse.responseCode = statusCode;
            requestResponse.responseBuffer = responseBody != null ? responseBody.string() : null;

            logRecord.responseBody = requestResponse.responseBuffer;
            logRecord.responseCode = requestResponse.responseCode;
            logRecord.reasonPhrase = response.message();
            logRecord.protocolVersion = response.protocol().name();
            logRecord.responseHeaders = serializeResponseHeaders(response);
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

    public WebRequestResponse get(LogiColeAuthToken token,
                                  String url,
                                  List<TransmitHeaderField> requestHeaders,
                                  int retries) throws IOException {

        WebRequestResponse requestResponse = new WebRequestResponse();
        WebServiceClientLogRecord logRecord = new WebServiceClientLogRecord();
        int statusCode;

        if (token != null) {
            removeAuthorizationHeaders(requestHeaders);
            String authorization = SecurityConstants.AUTH_JWT_PREFIX + token.authctoken;
            requestHeaders.add(new TransmitHeaderField("Authorization", authorization));
        }

        OkHttpClient sharedClient = httpClientFactory.getHttpClient().newBuilder()
            .connectTimeout(getTimeoutSeconds(getTransmitPropertyRecord().connectionTimeoutSeconds), TimeUnit.SECONDS)
            .callTimeout(getTimeoutSeconds(getTransmitPropertyRecord().callMaximumTimeoutSeconds), TimeUnit.SECONDS)
            .readTimeout(getTimeoutSeconds(getTransmitPropertyRecord().readTimeoutSeconds), TimeUnit.SECONDS)
            .writeTimeout(getTimeoutSeconds(getTransmitPropertyRecord().writeTimeoutSeconds), TimeUnit.SECONDS)
            .followRedirects(true)
            .build();

        Response response = null;

        try {
            Request getRequest = requestBuilderFacade.configureRequest(
                TransmitConstants.REQUEST_METHOD_GET,
                url,
                TransmitConstants.APPLICATION_JSON_CONTENT_TYPE,
                getRequestHeaders(requestHeaders),
                null
            );

            logRecord.actionDate = new Date();
            logRecord.webServiceUrl = url;
            logRecord.destinationSiteOrgId = "GENESIS";
            logRecord.requestHeaders = jsonUtil.serialize(requestHeaders);
            logRecord.requestBody = null;
            logRecord.errorMessage = null;

            response = transmit(sharedClient, getRequest, retries);

            if (response == null) {
                throw new IOException("Null response from transmit attempt.");
            }

            statusCode = response.code();
            ResponseBody responseBody = response.body();

            requestResponse.responseCode = statusCode;
            requestResponse.responseBuffer = responseBody != null ? responseBody.string() : null;

            logRecord.responseBody = requestResponse.responseBuffer;
            logRecord.responseCode = requestResponse.responseCode;
            logRecord.reasonPhrase = response.message();
            logRecord.protocolVersion = response.protocol().name();
            logRecord.responseHeaders = serializeResponseHeaders(response);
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

    public String serializeResponseHeaders(Response response) {
        String headers;

        try {
            headers = jsonUtil.serialize(response.headers());
        } catch (IOException ex) {
            headers = response.headers().toString();
        }

        return headers;
    }
}
