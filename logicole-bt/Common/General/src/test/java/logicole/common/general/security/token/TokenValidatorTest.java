package logicole.common.general.security.token;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import logicole.common.general.logging.ILogger;
import logicole.common.general.security.SecurityConstants;
import logicole.common.general.util.string.StringUtil;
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

import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.anyChar;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TokenValidatorTest {

    private static final String DUMMY_SALT_STRING = "ciVdsGzoNISIObxGJMi0Nfe0HiXRYuXQHfy6JfbGs7HUhkEkAQfk6HFBZNu1dGMK";
    private static final String DUMMY_PKI_DN = "CN=KIRK.JAMES.T.NCC1701,OU=USS ENTERPRISE,OU=PKI,OU=Starfleet,O=United Federation of Planets";
    private static final String DUMMY_USER_PROFILE_ID = "5c3653cb93f521351a7770ee";
    private static final String DUMMY_CLIENT_ID = SecurityConstants.CLIENT_ID_LOGICOLE;
    private static final String DUMMY_BOGUS_CLIENT_ID = "KlingonEmpire";

    private Key dummyKey;

    @Mock
    private ILogger logger;
    @Mock
    private KeyUtil keyUtil;
    @Mock
    private TokenUtil tokenUtil;
    @Mock
    private StringUtil stringUtil;

    @Spy
    @InjectMocks
    private TokenValidator spy;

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
    public void testAuthStartsWithJwtPrefix() {

        String auth1 = "Bearer yadayada";
        String auth2 = "BEARER yadayada";
        String auth3 = "bearer yadayada";
        String auth4 = "Basic yadayada";
        String auth5 = "yadayada";

        assertTrue(spy.authStartsWithJwtPrefix(auth1));
        assertTrue(spy.authStartsWithJwtPrefix(auth2));
        assertTrue(spy.authStartsWithJwtPrefix(auth3));
        assertFalse(spy.authStartsWithJwtPrefix(auth4));
        assertFalse(spy.authStartsWithJwtPrefix(auth5));
    }

    @Test
    public void testAuthIsJwt() {

        // Create valid jwt Auth string
        String jwtAuth = "Bearer eyJhbGciOiJIUzI1NiJ9.eyJDdXJyZW50T3JnSWQiOiI1OGQwNTgxNWRmMTIxZGNlNjExYWY5NDgiLCJzdWIiOiJDTj1DQU" +
                "dMQVJDQU4uREFWSUQuQS4xMDQ3ODkyMDYyLE9VPUNPTlRSQUNUT1IsT1U9UEtJLE9VPURvRCxPPVUuUy4gR292ZXJubWVudCxDPVV" +
                "TIiwiT3JnVHlwZUlkIjoiNThlZmQ4MzA0NGMwYTVlMTAzZDZmNTNmIiwibmJmIjoxNTUyOTI1NzI4LCJGdWxsTmFtZSI6IkRhdmUg" +
                "Q2FnbGFyY2FuIiwiaXNzIjoiTG9naUNvbGUiLCJVc2VyUHJvZmlsZUlkIjoiNTkzNmNmZmEyMTY2MDM0MDAzNDljZTMzIiwiZXhwI" +
                "joxNTUyOTY4OTI4LCJpYXQiOjE1NTI5MjU3MjgsImp0aSI6IjM4Mjk0ZjdlLWQwMmItNGZlZi05NDE5LTNjYjYxYjMxODBhYyJ9." +
                "Aqs5CJTPNehF0L-VAb1sEoQh1i11qZ4Bu-s7xbMRKRM";

        String jwtAuthMin = "eyJhbGciOiJIUzI1NiJ9.eyJDdXJyZW50T3JnSWQiOiI1OGQwNTgxNWRmMTIxZGNlNjExYWY5NDgiLCJzdWIiOiJDTj1DQU" +
                "dMQVJDQU4uREFWSUQuQS4xMDQ3ODkyMDYyLE9VPUNPTlRSQUNUT1IsT1U9UEtJLE9VPURvRCxPPVUuUy4gR292ZXJubWVudCxDPVV" +
                "TIiwiT3JnVHlwZUlkIjoiNThlZmQ4MzA0NGMwYTVlMTAzZDZmNTNmIiwibmJmIjoxNTUyOTI1NzI4LCJGdWxsTmFtZSI6IkRhdmUg" +
                "Q2FnbGFyY2FuIiwiaXNzIjoiTG9naUNvbGUiLCJVc2VyUHJvZmlsZUlkIjoiNTkzNmNmZmEyMTY2MDM0MDAzNDljZTMzIiwiZXhwI" +
                "joxNTUyOTY4OTI4LCJpYXQiOjE1NTI5MjU3MjgsImp0aSI6IjM4Mjk0ZjdlLWQwMmItNGZlZi05NDE5LTNjYjYxYjMxODBhYyJ9." +
                "Aqs5CJTPNehF0L-VAb1sEoQh1i11qZ4Bu-s7xbMRKRM";

        // Setup expected behavior
        when(stringUtil.getNumberOfOccurrencesWithinString(anyChar(), anyString())).thenCallRealMethod();
        when(tokenUtil.stripPrefixFromJsonWebToken(anyString())).thenReturn(jwtAuthMin);

        Jws<Claims> claims = mock(Jws.class);
        when(tokenUtil.getClaims(jwtAuthMin, DUMMY_CLIENT_ID)).thenReturn(claims);

        doReturn(true).when(spy).jwsFullyPopulated(claims);
        doReturn(true).when(spy).jwsIssuerValid(claims, DUMMY_CLIENT_ID);
        doReturn(true).when(spy).jwsContainsValidAlgorithm(claims);

        // Assert it is valid
        assertTrue(spy.authorizationHeaderIsJwt(jwtAuth));

        // Now, pad the good string with spaces
        String jwtAuthWithPadding = "  " + jwtAuth + "  ";

        // It should still be valid
        assertTrue(spy.authorizationHeaderIsJwt(jwtAuthWithPadding));
    }

    @Test
    public void testAuthIsNotJwt() {

        String nonJwtAuth1 = "Basic YWxsOnBhc3N3b3Jk.dafdasf.adfdadfdsa";
        String nonJwtAuth2 = "BASIC YWxsOnBhc3N3b3Jk.dafdasf.adfdadfdsa";
        String nonJwtAuth3 = "WxsOnBhc3N3b3Jk.dafdasf.adfdadfdsa";
        String nonJwtAuth4 = "Bearer dafdafdsafdsa.afdafdsafdsa";  // needs 2 periods, not just 1!

        assertFalse(spy.authorizationHeaderIsJwt(nonJwtAuth1));
        assertFalse(spy.authorizationHeaderIsJwt(nonJwtAuth2));
        assertFalse(spy.authorizationHeaderIsJwt(nonJwtAuth3));
        assertFalse(spy.authorizationHeaderIsJwt(nonJwtAuth4));
    }

    @Test
    public void testAuthIsNotJwtIfMissingPrefix() {

        // Setup expected behavior
        when(stringUtil.getNumberOfOccurrencesWithinString(anyChar(), anyString())).thenCallRealMethod();

        String authMissingPrefix = "eyJhbGciOiJIUzI1NiJ9.eyJDdXJyZW50T3JnSWQiOiI1OGQwNTgxNWRmMTIxZGNlNjExYWY5NDgiLCJzdWIiOiJDTj1DQU" +
                "dMQVJDQU4uREFWSUQuQS4xMDQ3ODkyMDYyLE9VPUNPTlRSQUNUT1IsT1U9UEtJLE9VPURvRCxPPVUuUy4gR292ZXJubWVudCxDPVV" +
                "TIiwiT3JnVHlwZUlkIjoiNThlZmQ4MzA0NGMwYTVlMTAzZDZmNTNmIiwibmJmIjoxNTUyOTI1NzI4LCJGdWxsTmFtZSI6IkRhdmUg" +
                "Q2FnbGFyY2FuIiwiaXNzIjoiTG9naUNvbGUiLCJVc2VyUHJvZmlsZUlkIjoiNTkzNmNmZmEyMTY2MDM0MDAzNDljZTMzIiwiZXhwI" +
                "joxNTUyOTY4OTI4LCJpYXQiOjE1NTI5MjU3MjgsImp0aSI6IjM4Mjk0ZjdlLWQwMmItNGZlZi05NDE5LTNjYjYxYjMxODBhYyJ9." +
                "Aqs5CJTPNehF0L-VAb1sEoQh1i11qZ4Bu-s7xbMRKRM";

        assertFalse(spy.authorizationHeaderIsJwt(authMissingPrefix));
    }

    @Test
    public void testAuthIsNotJwtIfNull() {

        assertFalse(spy.authorizationHeaderIsJwt(null));
    }

    @Test
    public void testAuthIsNotJwtIfTooShort() {

        String authTooShort = "Bearer eyJhbGciOiJIUzI1NiJ9.eyJDdXJyZW50T3JnSWQiOi.afdsafdsii43";
        assertFalse(spy.authorizationHeaderIsJwt(authTooShort));
    }

    @Test
    public void testValidateGoodTokenWithoutJwtPrefix() {

        String jsonWebToken = "token";
        String clientId = "client";
        String jwtMinusPrefix = "jwt";
        when(tokenUtil.stripPrefixFromJsonWebToken(jsonWebToken)).thenReturn(jwtMinusPrefix);
        Jws<Claims> claims = mock(Jws.class);
//        when(tokenUtil.getClaims(clientId, jwtMinusPrefix)).thenReturn(claims);
        Key key = mock(Key.class);

//        doReturn(true).when(spy).jwsFullyPopulated(claims);
//        doReturn(true).when(spy).jwsIssuerValid(claims, clientId);

        spy.jwtIsValidAndCurrent(jsonWebToken, clientId);

        verify(tokenUtil).stripPrefixFromJsonWebToken(jsonWebToken);
        verify(tokenUtil).getClaims(jwtMinusPrefix, clientId);
    }

    @Test
    public void testValidateNullClientAppId() {

        // Setup mock behavior
        when(tokenUtil.generateJsonWebToken(DUMMY_PKI_DN, DUMMY_USER_PROFILE_ID, DUMMY_CLIENT_ID)).thenCallRealMethod();

        // Generate a good token
        String token = tokenUtil.generateJsonWebToken(DUMMY_PKI_DN, DUMMY_USER_PROFILE_ID, DUMMY_CLIENT_ID);

        // Test validation with NULL appClientId being passed in (should return false)
        assertFalse(spy.jwtIsValidAndCurrent(token, null));
    }

    @Test
    public void testValidateInvalidClientAppId() {

        // Setup mock behavior
        String min = "min";
        String token = "token";
        when(tokenUtil.stripPrefixFromJsonWebToken(token)).thenReturn(min);

        Jws<Claims> claims = mock(Jws.class);
        when(tokenUtil.getClaims(min, DUMMY_CLIENT_ID)).thenReturn(claims);

        doReturn(false).when(spy).jwsFullyPopulated(claims);

        // Test validation of good token---validate it both ways (pass in clientAppId, and not)
        assertFalse(spy.jwtIsValidAndCurrent(token, DUMMY_CLIENT_ID));
        assertFalse(spy.jwtIsValidAndCurrent(token));

        verify(tokenUtil, times(3)).stripPrefixFromJsonWebToken(token);

        verify(tokenUtil, times(2)).getClaims(min, DUMMY_CLIENT_ID);

        verify(spy, times(2)).jwsFullyPopulated(claims);
        verify(spy, times(0)).jwsIssuerValid(claims, DUMMY_CLIENT_ID);
    }

    @Test
    public void testValidateExpiredJwt() throws InterruptedException {


        // Setup mock behavior
        String min = "min";
        String token = "token";
        when(tokenUtil.stripPrefixFromJsonWebToken(token)).thenReturn(min);

        Jws<Claims> claims = mock(Jws.class);
        when(tokenUtil.getClaims(min, DUMMY_CLIENT_ID)).thenReturn(claims);

        doReturn(true).when(spy).jwsFullyPopulated(claims);
        doReturn(false).when(spy).jwsIssuerValid(claims, DUMMY_CLIENT_ID);

        // Test validation of good token---validate it both ways (pass in clientAppId, and not)
        assertFalse(spy.jwtIsValidAndCurrent(token, DUMMY_CLIENT_ID));
        assertFalse(spy.jwtIsValidAndCurrent(token));

        verify(tokenUtil, times(3)).stripPrefixFromJsonWebToken(token);

        verify(tokenUtil, times(2)).getClaims(min,DUMMY_CLIENT_ID);

        verify(spy, times(2)).jwsFullyPopulated(claims);
        verify(spy, times(2)).jwsIssuerValid(claims, DUMMY_CLIENT_ID);
    }

}
