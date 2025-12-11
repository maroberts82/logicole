package logicole.servers.communications.httpclient;

import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.security.KeyStoreManager;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.dao.TransmitPropertyCommunicationsDao;
import okhttp3.ConnectionPool;
import okhttp3.ConnectionSpec;
import okhttp3.OkHttpClient;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.net.ssl.*;
import java.security.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class HttpClientFactory {

    @Inject
    private TransmitPropertyCommunicationsDao transmitPropertyCommunicationsDao;
    @Inject
    private KeyStoreManager keyStoreManager;
    @Inject
    private ILogger logger;

    private OkHttpClient httpClient;

    @PostConstruct
    public void init() {
        try {
            int readTimeoutSeconds;
            int writeTimeoutSeconds;
            int connectionTimeoutSeconds;
            int callTimeoutSeconds;
            TransmitPropertyRecord transmitPropertyRecord = transmitPropertyCommunicationsDao.getTransmitPropertyRecord();
            readTimeoutSeconds = transmitPropertyRecord.readTimeoutSeconds == null
                ? 0
                : transmitPropertyRecord.readTimeoutSeconds.intValue();
            writeTimeoutSeconds = transmitPropertyRecord.writeTimeoutSeconds == null
                ? 0
                : transmitPropertyRecord.writeTimeoutSeconds.intValue();
            connectionTimeoutSeconds = transmitPropertyRecord.connectionTimeoutSeconds == null
                ? 0
                : transmitPropertyRecord.connectionTimeoutSeconds.intValue();
            callTimeoutSeconds = transmitPropertyRecord.callMaximumTimeoutSeconds == null
                ? 0
                : transmitPropertyRecord.callMaximumTimeoutSeconds.intValue();
            X509TrustManager[] trustManagers = getX509TrustManagers();
            X509KeyManager[] keyManagers = getX509KeyManagers();

            SSLContext sslContext = SSLContext.getInstance(TransmitConstants.SSL_CONTEXT_TLS_VERSION_1_DOT_2);
            sslContext.init(keyManagers,  trustManagers, new SecureRandom());
            sslContext.getDefaultSSLParameters().setWantClientAuth(false);
            SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

            httpClient = new OkHttpClient.Builder()
                .sslSocketFactory(sslSocketFactory, trustManagers[0])
                .readTimeout(readTimeoutSeconds, TimeUnit.SECONDS)
                .writeTimeout(writeTimeoutSeconds, TimeUnit.SECONDS)
                .connectTimeout(connectionTimeoutSeconds, TimeUnit.SECONDS)
                .callTimeout(callTimeoutSeconds, TimeUnit.SECONDS)
                .connectionSpecs(Arrays.asList(ConnectionSpec.MODERN_TLS, ConnectionSpec.COMPATIBLE_TLS))
                .connectionPool(new ConnectionPool(TransmitConstants.HTTP_CONNECTION_POOL_MAX_SIZE,
                    TransmitConstants.HTTP_CONNECTION_KEEP_ALIVE_DURATION_MILLIS,
                    TimeUnit.MILLISECONDS))
                .build();

        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            logger.error("********** OkHttpClient error: " + e.getMessage());
            throw new FatalProcessingException("Cannot create OkHttpClient", e);
        }
    }

    private X509TrustManager[] getX509TrustManagers() {
        KeyStore trustStore = keyStoreManager.getTruststore();
        X509TrustManager[] x509TrustManagers = null;

        try {
            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(
                TransmitConstants.TRUST_MANAGER_X509_ALGORITHM);    // TrustManagerFactory.getDefaultAlgorithm()
            trustManagerFactory.init(trustStore);
            TrustManager[] trustManagers = trustManagerFactory.getTrustManagers();

            x509TrustManagers = new X509TrustManager[trustManagers.length];
            int index = 0;

            for (TrustManager trustManager : trustManagers) {
                if (trustManager instanceof X509TrustManager) {
                    x509TrustManagers[index++] = (X509TrustManager) trustManager;
                }
            }
        } catch (NoSuchAlgorithmException | KeyStoreException  e) {
            logger.error("********** OkHttpClient error - error getting trust managers: " + e.getMessage());
            throw new FatalProcessingException("Cannot create OkHttpClient - error getting trust managers", e);
        }

        return x509TrustManagers;
    }

    private X509KeyManager[] getX509KeyManagers() {
        KeyStore keyStore = keyStoreManager.getKeystore();
        String keyStorePwd = keyStoreManager.getKeystorePassword();
        X509KeyManager[] x509KeyManagers = null;

        try {
            KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance(
                KeyManagerFactory.getDefaultAlgorithm());
            keyManagerFactory.init(keyStore, keyStorePwd.toCharArray());
            KeyManager[] keyManagers = keyManagerFactory.getKeyManagers();

            x509KeyManagers = new X509KeyManager[keyManagers.length];
            int index = 0;

            for (KeyManager keyManager : keyManagers) {
                if (keyManager instanceof X509KeyManager) {
                    x509KeyManagers[index++] = (X509KeyManager) keyManager;
                }
            }
        } catch (NoSuchAlgorithmException | KeyStoreException | UnrecoverableKeyException e) {
            logger.error("********** OkHttpClient error - error getting key managers: " + e.getMessage());
            x509KeyManagers = new X509KeyManager[0];
        }

        return x509KeyManagers;
    }

    public OkHttpClient getHttpClient() {
        return httpClient;
    }

    @PreDestroy
    private void close() {
        logger.info("Closing httpClient connection pool (size = "
            + httpClient.connectionPool().connectionCount()
            + ")."
        );
        httpClient.connectionPool().evictAll();
    }

    public String getServerCertSubjectDn() {
        return keyStoreManager.getServerCertSubjectDn();
    }

    public String getServerCertIssuerDn() {
        return keyStoreManager.getServerCertIssuerDn();
    }

    public String getDmlssFormatDistinguishedName() {
        String dmlssFormatServerCertSubjectDn = null;
        String dn = getServerCertSubjectDn();
        String[] parts = dn.split(",");
        List<String> newParts = new ArrayList<>();

        for (int i = parts.length - 1; i >= 0; i--) {
            String part = parts[i];
            part = part.replace("OU=DoD", "OU=DOD");
            part = part.replace("O=U.S. Government", "O=U.S. GOVERNMENT");
            newParts.add(part);
        }
        dmlssFormatServerCertSubjectDn = String.join("/", newParts);
        dmlssFormatServerCertSubjectDn = StringUtil.safeToUppercase(dmlssFormatServerCertSubjectDn).trim();

        if (dmlssFormatServerCertSubjectDn.endsWith("/")) {
            dmlssFormatServerCertSubjectDn =
                dmlssFormatServerCertSubjectDn.substring(0, dmlssFormatServerCertSubjectDn.length() - 1);
            dmlssFormatServerCertSubjectDn = dmlssFormatServerCertSubjectDn.trim();
        }

        if (!dmlssFormatServerCertSubjectDn.startsWith("/")) {
            dmlssFormatServerCertSubjectDn = "/" + dmlssFormatServerCertSubjectDn;
        }

        return dmlssFormatServerCertSubjectDn;
    }
}