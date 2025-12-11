package logicole.common.general.security.token;

import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.security.SecurityConstants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Base64;

import static junit.framework.TestCase.assertNotNull;
import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class KeyUtilTest {

    private static final String DUMMY_SALT_STRING = "ciVdsGzoNISIObxGJMi0Nfe0HiXRYuXQHfy6JfbGs7HUhkEkAQfk6HFBZNu1dGMK";
    private static final String DUMMY_CLIENT_ID = SecurityConstants.CLIENT_ID_LOGICOLE;
    private static final String DUMMY_BOGUS_CLIENT_ID = "Oatmeal";
    private Key dummyKey;

    @Mock
    private ConfigurationManager configurationManager;

    @Spy
    @InjectMocks
    private KeyUtil spy;

    @Before
    public void before() {
        setDummyKey();
    }

    @After
    public void after() {
    }

    private void setDummyKey() {
        byte[] secretKeyBase64Bytes = org.apache.commons.codec.binary.Base64.encodeBase64(DUMMY_SALT_STRING.getBytes());
        this.dummyKey = new SecretKeySpec(secretKeyBase64Bytes, 0, secretKeyBase64Bytes.length, SecurityConstants.KEY_HASHING_ALGORITHM);
    }

    @Test
    public void testThatEachGeneratedKeyIsIdentical() {

        // Since the KeyGenerator is using our baseline salt string, generated keys should be identical--need to verify
        when(configurationManager.getJwtSecretKeySaltString()).thenReturn(DUMMY_SALT_STRING);

        Key key1 = spy.generateKey();
        Key key2 = spy.generateKey();
        Key key3 = spy.generateKey();

        String key1String = Base64.getEncoder().encodeToString(key1.getEncoded());
        String key2String = Base64.getEncoder().encodeToString(key2.getEncoded());
        String key3String = Base64.getEncoder().encodeToString(key3.getEncoded());

        assertEquals(key1, key2);
        assertEquals(key1, key3);
        assertEquals(key2, key3);

        assertEquals(key1String, key2String);
        assertEquals(key1String, key3String);
        assertEquals(key2String, key3String);
    }

    @Test
    public void testGetKeyForValidClientId() {

        doReturn(this.dummyKey).when(spy).generateKey();

        spy.postConstruct();
        Key key = spy.getKeyForClient(DUMMY_CLIENT_ID);

        assertNotNull(key);
        assertEquals(key, this.dummyKey);
    }

    @Test
    public void testGetKeyForInvalidClientId() {

        doReturn(this.dummyKey).when(spy).generateKey();

        boolean exceptionWasThrownForBadClientId = false;

        try {
            spy.postConstruct();
            Key key = spy.getKeyForClient(DUMMY_BOGUS_CLIENT_ID);
        } catch (RuntimeException e) {
            exceptionWasThrownForBadClientId = true;
        }

        assertTrue(exceptionWasThrownForBadClientId);
    }


}
