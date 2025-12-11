package logicole.common.general.security;

import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.Principal;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Enumeration;

@ApplicationScoped
public class KeyStoreManager {

    @Inject
    private ConfigurationManager configurationManager;

    @Inject
    private ILogger logger;

    private static final String SUN_PROVIDER_NAME = "SUN";

    private KeyStore iasKeyStore = null;
    private String iasKeyStorePath = null;
    private String iasKeyStorePassword = null;

    private KeyStore keyStore = null;
    private KeyStore trustStore = null;
    private String keyStorePassword = null;
    private String trustStorePassword = null;
    private String serverCertSubjectDn = null;
    private String serverCertIssuerDn = null;
    private String keyStorePath = null;
    private String trustStorePath = null;

    @PostConstruct
    public void init() {
        loadLcTrustStore();
        loadLcKeyStore();
        loadIasLcKeyStore();
    }

    private void loadLcTrustStore(){
        trustStorePath =  configurationManager.getTrustStorePath();
        trustStorePassword = configurationManager.getTrustStorePassword();

        try {
            if (!StringUtil.isEmptyOrNull(trustStorePath)) {
                trustStore = KeyStore.getInstance("jks", SUN_PROVIDER_NAME);

                try (InputStream is = Files.newInputStream(Paths.get(trustStorePath))) {
                    trustStore.load(is, trustStorePassword.toCharArray());
                }
            }
        } catch (IOException | GeneralSecurityException e) {
            throw new FatalProcessingException("Cannot create trust store", e);
        }
    }

    private void loadLcKeyStore(){
        keyStorePath = configurationManager.getKeyStorePath();
        keyStorePassword = configurationManager.getKeyStorePassword();

        try {
            if (!StringUtil.isEmptyOrNull(keyStorePath)) {
                keyStore = KeyStore.getInstance("jks", SUN_PROVIDER_NAME);

                try (InputStream is = Files.newInputStream(Paths.get(keyStorePath))) {
                    keyStore.load(is, keyStorePassword.toCharArray());
                }

                setServerCertDnInfo(keyStore);
            }
        } catch (IOException | GeneralSecurityException e) {
            throw new FatalProcessingException("Cannot create key store", e);
        }
    }

    private void loadIasLcKeyStore(){
        iasKeyStorePath = configurationManager.getIasKeyStorePath();
        iasKeyStorePassword = configurationManager.getIasKeyStorePassword();

        try {
            if (!StringUtil.isEmptyOrNull(iasKeyStorePath)) {
                iasKeyStore = KeyStore.getInstance("jks", SUN_PROVIDER_NAME);

                try (InputStream is = Files.newInputStream(Paths.get(iasKeyStorePath))) {
                    iasKeyStore.load(is, iasKeyStorePassword.toCharArray());
                }
            }
        } catch (IOException | GeneralSecurityException e) {
            throw new FatalProcessingException("Cannot create ias key store", e);
        }
    }

    private void setServerCertDnInfo(KeyStore keyStore) {
        try {
            Enumeration<String> aliases = keyStore.aliases();
            if (aliases.hasMoreElements()) {
                String alias = aliases.nextElement();
                java.security.cert.Certificate cert = keyStore.getCertificate(alias);

                if (cert instanceof X509Certificate) {
                    X509Certificate x509cert = (X509Certificate) cert;

                    // Get subject
                    Principal principal = x509cert.getSubjectDN();
                    String subjectDn = principal.getName();
                    serverCertSubjectDn = subjectDn.replace(", ", ",");

                    // Get issuer
                    principal = x509cert.getIssuerDN();
                    String issuerDn = principal.getName();
                    serverCertIssuerDn = issuerDn.replace(", ", ",");
                }
            }
        } catch (KeyStoreException ex) {
            serverCertSubjectDn = "Configuration Error - check LogiCole JBOSS ";
            serverCertSubjectDn += "configuration properties for KeyStore Properties:\r\n";
            serverCertSubjectDn += "   Keystore Filename: " + keyStorePath + "\r\n";
            serverCertSubjectDn += "   Truststore Filename: " + trustStorePath + "\r\n";

            this.logger.error("*************************************************************************\r\n" +
                    "COULD NOT GET X.509 CERTIFICATE OR DISTINGUISHED NAME FOR THIS SERVER.\r\n" +
                    "CHECK JBOSS CONFIGURATION FOR THE FOLLOWING KEYS:\r\n" +
                    "   dmles.keystore.path\r\n" +
                    "   dmles.keystore.password\r\n" +
                    "   dmles.truststore.path\r\n" +
                    "   dmles.truststore.password\r\n" +
                    "THESE PROPERTIES MUST BE CONFIGURED FOR COMMUNICATIONS WITH DMLSS SERVERS.\r\n" +
                    "*************************************************************************\r\n");
        }
    }

    public X509Certificate getIasX509Certificate(String alias){
        X509Certificate x509cert;

        try {
            Certificate cert = iasKeyStore.getCertificate(alias);
            if (cert instanceof X509Certificate) {
                x509cert = (X509Certificate) cert;
            } else {
                if(alias != null){
                    throw new ApplicationException("Unable to get IAS X509 Certificate: " + alias);
                } else {
                    throw new ApplicationException("Unable to get IAS X509 Certificate: unknown");
                }
            }
        } catch (KeyStoreException ex) {
            throw new RuntimeException(ex);
        }
        return x509cert;
    }

    public KeyStore getKeystore() {
        return keyStore;
    }

    public String getKeystorePassword() {
        return keyStorePassword;
    }

    public KeyStore getTruststore() {
        return trustStore;
    }

    public String getTruststorePassword() {
        return trustStorePassword;
    }

    public String getServerCertSubjectDn() {
        return serverCertSubjectDn;
    }

    public String getServerCertIssuerDn() {
        return serverCertIssuerDn;
    }
}
