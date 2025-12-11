package logicole.servers.search.security;

import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.logging.ILogger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class KeyStoreFactory {

    @Inject
    private ConfigurationManager configurationManager;

    @Inject
    private ILogger logger;

    private KeyStore keyStore = null;

    @PostConstruct
    public void init() {

        String keyStorePath = configurationManager.getEsKeyStorePath();
        String keyStorePassword = configurationManager.getEsKeyStorePassword();

        // TODO: Get resource as a stream.  See dmles-bt. This is a fortify finding.
        try {
            keyStore = KeyStore.getInstance("jks");
            InputStream is = Files.newInputStream(Paths.get(keyStorePath));
            keyStore.load(is, keyStorePassword.toCharArray());
        } catch (IOException | GeneralSecurityException e) {
            throw new FatalProcessingException("Cannot create trust store", e);
        }
    }

    public KeyStore getKeyStore() {
        return keyStore;
    }
}
