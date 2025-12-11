package logicole.servers.communications.httpclient;

import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.general.util.string.StringUtil;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.Request;
import okhttp3.RequestBody;
import okio.Buffer;
import okio.BufferedSink;
import okio.GzipSink;
import okio.Okio;

import javax.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.util.Map;

@ApplicationScoped
public class RequestBuilderFacade {
    public Request configureRequest(final String method,
                                    final String url,
                                    final String contentType,
                                    final Map<String, String> properties,
                                    final String dataToSend) throws IOException {
        return configureRequest(method, url, contentType, properties, dataToSend, false);
    }

    public Request configureRequest(final String method,
                                    final String url,
                                    final String contentType,
                                    final Map<String, String> properties,
                                    final String dataToSend,
                                    final boolean gzipContents) throws IOException {
        Request.Builder requestBuilder = new Request.Builder();
        requestBuilder = requestBuilder.url(url);

        switch (method) {
            case TransmitConstants.REQUEST_METHOD_GET:
                requestBuilder = requestBuilder.get();
                break;
            case TransmitConstants.REQUEST_METHOD_POST:
                RequestBody requestBody = buildNonFormRequestBodyToSend(contentType, dataToSend);
                if (gzipContents) {
                    requestBody = forceContentLength(gzip(requestBody));
                }
                requestBuilder = requestBuilder.post(requestBody);
                break;
            case TransmitConstants.REQUEST_METHOD_POST_FORM_BODY:
                requestBody = setFormBodyProperties(properties);
                requestBuilder = requestBuilder.post(requestBody);
                requestBuilder = requestBuilder.addHeader("Content-Type", contentType);
                break;
            case TransmitConstants.REQUEST_METHOD_POST_MULTIPART_FORM_BODY:
                requestBody = setMulitpartFormBodyProperties(properties);
                requestBuilder = requestBuilder.post(requestBody);
                requestBuilder = requestBuilder.addHeader("Content-Type", contentType);
                break;
            case TransmitConstants.REQUEST_METHOD_PUT:
                requestBody = buildNonFormRequestBodyToSend(contentType, dataToSend);
                if (gzipContents) {
                    requestBody = forceContentLength(gzip(requestBody));
                }
                requestBuilder = requestBuilder.put(requestBody);
                break;
            case TransmitConstants.REQUEST_METHOD_PATCH:
                requestBody = buildNonFormRequestBodyToSend(contentType, dataToSend);
                if (gzipContents) {
                    requestBody = forceContentLength(gzip(requestBody));
                }
                requestBuilder = requestBuilder.patch(requestBody);
                break;
            case TransmitConstants.REQUEST_METHOD_HEAD:
                requestBuilder = requestBuilder.head();
                break;
            case TransmitConstants.REQUEST_METHOD_DELETE:
                requestBuilder = requestBuilder.delete();
                break;
            default:
                requestBuilder = requestBuilder.method(method, null);
        }

        if (!method.contains("-")) {
            requestBuilder = setHeaderProperties(requestBuilder, properties, gzipContents);
        }

        return requestBuilder.build();
    }

    // This should work for non-form requests like getting auth tokens and DMLSS rest api calls.
    private RequestBody buildNonFormRequestBodyToSend(final String contentType, final String dataToSend) {
        RequestBody requestBody;

        if (StringUtil.isBlankOrNull(dataToSend)) {
            requestBody = RequestBody.create(new byte[0], null);
        } else {
            requestBody = new RequestBody() {
                @Override
                public MediaType contentType() {
                    String contentTypeToUse = StringUtil.isBlankOrNull(contentType)
                        ? TransmitConstants.DEFAULT_CONTENT_TYPE : contentType;
                    return MediaType.parse(contentTypeToUse);
                }

                @Override
                public void writeTo(BufferedSink bufferedSink) throws IOException {
                    bufferedSink.writeUtf8(dataToSend);
                }

                @Override
                public long contentLength() {
                    return dataToSend.length();
                }
            };
        }

        return requestBody;
    }

    private Request.Builder setHeaderProperties(Request.Builder requestBuilder,
                                                Map<String, String> headers,
                                                boolean addContentEncodingHeader) {
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                String headerKey = entry.getKey();
                String headerVal = entry.getValue();

                requestBuilder = requestBuilder.addHeader(headerKey, headerVal);
            }
        }

        if (addContentEncodingHeader) {
            requestBuilder = requestBuilder.addHeader("Content-Encoding", "gzip");
        }

        return requestBuilder;
    }

    // This request body should work for all posts to DAASC
    private MultipartBody setMulitpartFormBodyProperties(Map<String, String> properties) {
        MultipartBody.Builder requestBodyBuilder = new MultipartBody.Builder();
        requestBodyBuilder = requestBodyBuilder.setType(MultipartBody.FORM);

        if (properties != null) {
            for (Map.Entry<String, String> entry : properties.entrySet()) {
                String propertyKey = entry.getKey();
                String propertyVal = entry.getValue();

                requestBodyBuilder = requestBodyBuilder.addFormDataPart(propertyKey, propertyVal);
            }
        }

        return requestBodyBuilder.build();
    }

    // This request body should work for Maximo
    private FormBody setFormBodyProperties(Map<String, String> properties) {
        FormBody.Builder requestBodyBuilder = new FormBody.Builder();

        if (properties != null) {
            for (Map.Entry<String, String> entry : properties.entrySet()) {
                String propertyKey = entry.getKey();
                String propertyVal = entry.getValue();

                if (propertyKey.equalsIgnoreCase("file")) {
                    requestBodyBuilder = requestBodyBuilder.addEncoded(propertyKey, propertyVal);
                } else {
                    requestBodyBuilder = requestBodyBuilder.add(propertyKey, propertyVal);
                }
            }
        }

        return requestBodyBuilder.build();
    }

    private RequestBody gzip(final RequestBody body) {
        return new RequestBody() {
            @Override
            public MediaType contentType() {
                return body.contentType();
            }

            @Override
            public long contentLength() {
                return -1;      // Don't know the compressed length in advance
            }

            @Override
            public void writeTo(BufferedSink sink) throws IOException {
                BufferedSink gzipSink = Okio.buffer(new GzipSink(sink));
                body.writeTo(gzipSink);
                gzipSink.close();
            }
        };
    }

    private RequestBody forceContentLength(final RequestBody requestBody) throws IOException {
        final Buffer buffer = new Buffer();
        requestBody.writeTo(buffer);
        return new RequestBody() {
            @Override
            public MediaType contentType() {
                return requestBody.contentType();
            }

            @Override
            public long contentLength() {
                return buffer.size();
            }

            @Override
            public void writeTo(BufferedSink sink) throws IOException {
                sink.write(buffer.snapshot());
            }
        };
    }
}