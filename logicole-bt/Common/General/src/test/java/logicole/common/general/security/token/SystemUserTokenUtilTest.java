package logicole.common.general.security.token;

import logicole.common.general.security.SecurityConstants;
import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.concurrent.TimeUnit;

import static junit.framework.TestCase.assertNotNull;
import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@Ignore
public class SystemUserTokenUtilTest {

    private static final String DUMMY_SALT_STRING = "ciVdsGzoNISIObxGJMi0Nfe0HiXRYuXQHfy6JfbGs7HUhkEkAQfk6HFBZNu1dGMK";
    private static final String DUMMY_PKI_DN = "Dummy_Pki_Dn";
    private Key dummyKey;

    @Mock
    private TokenUtil tokenUtil;

    @Spy
    @InjectMocks
    private SystemUserTokenUtil spy;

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
    public void testGenerateNewTokenForGeneralSystemUser() {

        when(tokenUtil.getKeyForClient(anyString())).thenReturn(this.dummyKey);
        when(tokenUtil.generateJsonWebToken(anyString(), anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.parseJwt(anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.stripPrefixFromJsonWebToken(anyString())).thenCallRealMethod();

        doCallRealMethod().when(spy).generateNewTokenForGeneralSystemUser(anyString());
        doCallRealMethod().when(spy).generateNewTokenForGeneralSystemUser(anyString());
        doCallRealMethod().when(spy).isTokenCurrent(any(Token.class));

        Token token = spy.generateNewTokenForGeneralSystemUser(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY);
        String jwtString = token.getJwtString();

        assertNotNull(token);
        assertTrue(spy.isTokenCurrent(token));
    }

    @Test
    public void testGenerateNewTokenForLoginUserWithPkiDn() {

        when(tokenUtil.getKeyForClient(anyString())).thenReturn(this.dummyKey);
        when(tokenUtil.generateJsonWebToken(anyString(), anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.parseJwt(anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.stripPrefixFromJsonWebToken(anyString())).thenCallRealMethod();

        doCallRealMethod().when(spy).isTokenCurrent(any(Token.class));

        Token token = spy.generateNewTokenForLoginUser(DUMMY_PKI_DN);
        String jwtString = token.getJwtString();

        assertNotNull(token);
        assertTrue(spy.isTokenCurrent(token));
        assertEquals(DUMMY_PKI_DN, token.getPkiDn());
    }

    @Test
    public void testGenerateNewTokenForLoginUserWithoutPkiDn() {

        when(tokenUtil.getKeyForClient(anyString())).thenReturn(this.dummyKey);
        when(tokenUtil.generateJsonWebToken(anyString(), anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.parseJwt(anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.stripPrefixFromJsonWebToken(anyString())).thenCallRealMethod();

        doCallRealMethod().when(spy).isTokenCurrent(any(Token.class));

        Token token = spy.generateNewTokenForLoginUser(null);
        String jwtString = token.getJwtString();

        assertNotNull(token);
        assertTrue(spy.isTokenCurrent(token));
        assertEquals(SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY, token.getPkiDn());
    }

    @Test
    public void testGetTokenForGeneralSystemUser() {

        when(tokenUtil.getKeyForClient(anyString())).thenReturn(this.dummyKey);
        when(tokenUtil.generateJsonWebToken(anyString(), anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.parseJwt(anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.stripPrefixFromJsonWebToken(anyString())).thenCallRealMethod();

        doCallRealMethod().when(spy).generateNewTokenForGeneralSystemUser(anyString());
        doCallRealMethod().when(spy).generateNewTokenForGeneralSystemUser(anyString());
        doCallRealMethod().when(spy).getTokenForSystemUserProfile(anyString(), anyString());
        doCallRealMethod().when(spy).isTokenCurrent(any(Token.class));

        String mdbJwt1 = spy.getTokenForSystemUserProfile(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, "").getJwtString();
        String mdbJwt2 = spy.getTokenForSystemUserProfile(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, "").getJwtString();
        String mdbJwt3 = spy.getTokenForSystemUserProfile(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, "").getJwtString();

        String mdbJwt4 = spy.getJwtForSystemUserProfile(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, "");
        String mdbJwt5 = spy.getJwtForSystemUserProfile(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, "");
        String mdbJwt6 = spy.getJwtForSystemUserProfile(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, "");

        assertEquals(mdbJwt1, mdbJwt2);
        assertEquals(mdbJwt2, mdbJwt3);
        assertEquals(mdbJwt3, mdbJwt4);
        assertEquals(mdbJwt4, mdbJwt5);
        assertEquals(mdbJwt5, mdbJwt6);

        verify(spy, times(1)).generateNewTokenForGeneralSystemUser(
                SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);
        verify(spy, times(1)).generateNewTokenForGeneralSystemUser(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY);
    }

    @Test
    public void testGetTokenForLoginUser() {

        when(tokenUtil.getKeyForClient(anyString())).thenReturn(this.dummyKey);
        when(tokenUtil.generateJsonWebToken(anyString(), anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.parseJwt(anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.stripPrefixFromJsonWebToken(anyString())).thenCallRealMethod();

        doCallRealMethod().when(spy).getTokenForSystemUserProfile(anyString(), anyString());

        String loginUserJwt1 = spy.getTokenForSystemUserProfile(SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY, "").getJwtString();
        String loginUserJwt2 = spy.getTokenForSystemUserProfile(SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY, "").getJwtString();
        String loginUserJwt3 = spy.getTokenForSystemUserProfile(SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY, "").getJwtString();

        String loginUserJwt4 = spy.getJwtForSystemUserProfile(SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY, "");
        String loginUserJwt5 = spy.getJwtForSystemUserProfile(SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY, "");
        String loginUserJwt6 = spy.getJwtForSystemUserProfile(SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY, "");

        assertNotEquals(loginUserJwt1, loginUserJwt2);
        assertNotEquals(loginUserJwt2, loginUserJwt3);
        assertNotEquals(loginUserJwt3, loginUserJwt4);
        assertNotEquals(loginUserJwt4, loginUserJwt5);
        assertNotEquals(loginUserJwt5, loginUserJwt6);

    }

    @Test
    public void testNewTokenGeneratedUponExpiration() throws InterruptedException {

        when(tokenUtil.getKeyForClient(anyString())).thenReturn(this.dummyKey);
        when(tokenUtil.generateJsonWebToken(anyString(), anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.parseJwt(anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.stripPrefixFromJsonWebToken(anyString())).thenCallRealMethod();

        doCallRealMethod().when(spy).generateNewTokenForGeneralSystemUser(anyString());

        // Create custom duration of 2 seconds and create token with that duration
        Long customDurationMillis = new Long(2000);
        Token token = spy.generateNewTokenForGeneralSystemUser(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, customDurationMillis);

        assertNotNull(token);

        // Now sleep 3 seconds so JWT goes invalid
        TimeUnit.SECONDS.sleep(3);
        assertFalse(spy.isTokenCurrent(token));

        // Now call to get the token...a new one should get created
        Token newToken = spy.getTokenForSystemUserProfile(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, "");

        // Assert that new, current token was created and behavior was as expected
        assertNotNull(newToken);
        assertTrue(spy.isTokenCurrent(newToken));
        verify(spy, times(1)).generateNewTokenForGeneralSystemUser(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY);
    }

    @Test
    public void testNewTokenGeneratedUponBufferedExpiration() {

        when(tokenUtil.getKeyForClient(anyString())).thenReturn(this.dummyKey);
        when(tokenUtil.generateJsonWebToken(anyString(), anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.parseJwt(anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.stripPrefixFromJsonWebToken(anyString())).thenCallRealMethod();

        doCallRealMethod().when(spy).generateNewTokenForGeneralSystemUser(anyString());

        // Create custom duration of 4 seconds and create token with that duration
        Long customDurationMillis = new Long(4000);
        Token token = spy.generateNewTokenForGeneralSystemUser(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, customDurationMillis);

        assertNotNull(token);

        // Now verify token is considered invalid, because it is inside the 5-second buffer
        assertFalse(spy.isTokenCurrent(token));

        // Now call to get the token...a new one should get created
        Token newToken = spy.getTokenForSystemUserProfile(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, "");

        // Assert that new, current token was created and behavior was as expected
        assertNotNull(newToken);
        assertTrue(spy.isTokenCurrent(newToken));
        verify(spy, times(1)).generateNewTokenForGeneralSystemUser(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY);
    }

    @Test
    public void testTokenStillValidJustBeforeBufferedExpiration() {

        when(tokenUtil.getKeyForClient(anyString())).thenReturn(this.dummyKey);
        when(tokenUtil.generateJsonWebToken(anyString(), anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.parseJwt(anyString(), anyString())).thenCallRealMethod();
        when(tokenUtil.stripPrefixFromJsonWebToken(anyString())).thenCallRealMethod();

        doCallRealMethod().when(spy).generateNewTokenForGeneralSystemUser(anyString());

        // Create custom duration of 10 seconds and create token with that duration
        Long customDurationMillis = new Long(10000);
        Token token = spy.generateNewTokenForGeneralSystemUser(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, customDurationMillis);

        assertNotNull(token);

        // Now verify token is considered invalid, because it is inside the 5-second buffer
        assertTrue(spy.isTokenCurrent(token));

        // Now call to get the token...you should get the same token
        Token newToken = spy.getTokenForSystemUserProfile(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY, "");

        // Assert that the new token is good, but that it is the same token
        assertNotNull(newToken);
        assertEquals(newToken, token);
        verify(spy, times(0)).generateNewTokenForGeneralSystemUser(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY);
    }

}
