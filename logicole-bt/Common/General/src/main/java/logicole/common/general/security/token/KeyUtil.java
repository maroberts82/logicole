package logicole.common.general.security.token;

import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.security.SecurityConstants;


import java.security.Key;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.PostConstruct;
import javax.crypto.spec.SecretKeySpec;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class KeyUtil {

    @Inject
    private ConfigurationManager configurationManager;
    private Map<String, Key> keyMap = new HashMap<>();


    @PostConstruct
    protected void postConstruct() {
        this.keyMap.put(SecurityConstants.CLIENT_ID_LOGICOLE, this.generateKey());
    }

    protected Key generateKey() {

        String saltString = configurationManager.getJwtSecretKeySaltString();
        int length = saltString.length();
        while (length <=256){
            saltString = saltString + saltString;
            length = saltString.length();
        }

        byte[] secretKeyBase64Bytes = Base64.getEncoder().encode(saltString.getBytes());
        return new SecretKeySpec(secretKeyBase64Bytes, 0, secretKeyBase64Bytes.length, SecurityConstants.KEY_HASHING_ALGORITHM);
    }

    protected Key getKeyForClient(final String clientId) {

        Key key;
        if (keyMap.containsKey(clientId)) {
            key = keyMap.get(clientId);
        } else {
            throw new RuntimeException(String.format("clientId %s was not found", clientId));
        }
        return key;
    }
}
