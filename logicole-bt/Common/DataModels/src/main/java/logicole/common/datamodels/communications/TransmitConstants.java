package logicole.common.datamodels.communications;

public class TransmitConstants {
    private TransmitConstants() {
        throw new IllegalStateException("Utility class");
    }

    public static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";
    public static final String FORM_URL_ENCODED_CONTENT_TYPE = "application/x-www-form-url-encoded";
    public static final String APPLICATION_JSON_CONTENT_TYPE = "application/json; charset=utf-8";
    public static final String APPLICATION_XML_CONTENT_TYPE = "application/xml";
    public static final String TEXT_XML_CONTENT_TYPE = "text/xml";
    public static final String TEXT_PLAIN_CONTENT_TYPE = "text/plain";
    public static final String GZIP_CONTENT_TYPE = "application/x-gzip";
    public static final String TRUST_MANAGER_X509_ALGORITHM = "X509";
    public static final String SSL_CONTEXT_TLS = "TLS";
    public static final String SSL_CONTEXT_TLS_VERSION_1 = "TLSv1";
    public static final String SSL_CONTEXT_TLS_VERSION_1_DOT_1 = "TLSv1.1";
    public static final String SSL_CONTEXT_TLS_VERSION_1_DOT_2 = "TLSv1.2";

    public static final String SUN_PROVIDER_NAME = "SUN";

    public static final String REQUEST_METHOD_GET = "GET";
    public static final String REQUEST_METHOD_POST = "POST";
    public static final String REQUEST_METHOD_POST_FORM_BODY = "POST-FormBody";
    public static final String REQUEST_METHOD_POST_MULTIPART_FORM_BODY = "POST-MultipartFormBody";
    public static final String REQUEST_METHOD_PUT = "PUT";
    public static final String REQUEST_METHOD_PATCH = "PATCH";
    public static final String REQUEST_METHOD_HEAD = "HEAD";
    public static final String REQUEST_METHOD_DELETE = "DELETE";

    public static final int AUTH_TOKEN_MINIMUM_RETRIES = 5;

    public static final String DMLSS_REST_API_URL_PATTERN = "https://<ip>/Api/JsonRequest/ProcessJsonRequest?requestType=<type>";

    public static final String TRANSMIT_STATUS_SUCCESS = "SUCCESS";
    public static final String TRANSMIT_STATUS_FAILURE = "FAILURE";
    public static final String TRANSMIT_STATUS_NOT_ATTEMPTED = "NOT ATTEMPTED";
    public static final String TRANSMIT_STATUS_PENDING_TRANSLATION = "PENDING TRANSLATION";

    public static final int HTTP_CONNECTION_POOL_MAX_SIZE = 20;
    public static final long HTTP_CONNECTION_KEEP_ALIVE_DURATION_MILLIS = 300000L;

    public static final String REAL_PROPERTY_DATA_SYNC_QUEUE = "RealPropertyDataSync_Request";
    public static final String REAL_PROPERTY_UPDATE_DATA_SYNC_QUEUE = "RealPropertyUpdateDataSync_Request";

    public static final String PURCHASE_ORDER_RESPONSE_QUEUE = "PurchaseOrder_Response";
    public static final String PURCHASE_ORDER_TRANSMIT_REQUEST_QUEUE = "PurchaseOrderTransmit_Request";

    public static final String MAXIMO_WORK_REQUEST_QUEUE = "MaximoWorkRequest_Request";

    public static final String TRANSMIT_GOOD = "TMTGOOD";
    public static final String TRANSMIT_FAILED = "TMTFAIL";
}