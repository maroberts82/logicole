package logicole.common.general.security.token;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.SignatureAlgorithm;
import logicole.common.general.security.SecurityConstants;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Date;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TokenUtilTest {

    private static final String DUMMY_SALT_STRING = "ciVdsGzoNISIObxGJMi0Nfe0HiXRYuXQHfy6JfbGs7HUhkEkAQfk6HFBZNu1dGMK";
    private static final String DUMMY_PKI_DN = "CN=KIRK.JAMES.T.NCC1701,OU=USS ENTERPRISE,OU=PKI,OU=Starfleet,O=United Federation of Planets";
    private static final String DUMMY_USER_PROFILE_ID = "5c3653cb93f521351a7770ee";
    private static final String DUMMY_CLIENT_ID = SecurityConstants.CLIENT_ID_LOGICOLE;
    private static final String DUMMY_BOGUS_CLIENT_ID = "KlingonEmpire";

    private Key dummyKey;

    @Mock
    private KeyUtil keyUtil;
    @Mock
    private JwtBuilder builder;
    @Mock
    private JwtParser parser;
    @Spy
    @InjectMocks
    private TokenUtil spy;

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
    public void generateJsonWebTokenTest() {

        Key key = mock(Key.class);
        doReturn(key).when(spy).getKeyForClient(null);
        when(builder.setClaims(any(Map.class))).thenReturn(builder);
        when(builder.setId(any(String.class))).thenReturn(builder);
        when(builder.setIssuer(any())).thenReturn(builder);
        when(builder.setIssuedAt(any())).thenReturn(builder);
        when(builder.setNotBefore(any())).thenReturn(builder);
        when(builder.setExpiration(any())).thenReturn(builder);
        when(builder.setSubject(any())).thenReturn(builder);
        when(builder.signWith(SignatureAlgorithm.HS256,key)).thenReturn(builder);

        spy.generateJsonWebToken(DUMMY_PKI_DN, DUMMY_USER_PROFILE_ID, null, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);

        verify(spy).getKeyForClient(null);
        verify(builder).setClaims(any(Map.class));
        verify(builder).setId(any(String.class));
        verify(builder).setIssuer(any());
        verify(builder).setIssuedAt(any());
        verify(builder).setNotBefore(any());
        verify(builder).setExpiration(any());
        verify(builder).setSubject(any());
        verify(builder).signWith(SignatureAlgorithm.HS256,key);
    }

    @Test
    public void generateJsonWebToken2Test() {

        doReturn("").when(spy).generateJsonWebTokenIncludingPrefix(DUMMY_PKI_DN, DUMMY_USER_PROFILE_ID, null, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);

        spy.generateJsonWebTokenIncludingPrefix(DUMMY_PKI_DN, DUMMY_USER_PROFILE_ID, null);

        verify(spy).generateJsonWebTokenIncludingPrefix(DUMMY_PKI_DN, DUMMY_USER_PROFILE_ID, null, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);
    }

    @Test
    public void generateJsonWebTokenIncludingPrefixTest() {

        doReturn("").when(spy).generateJsonWebToken(DUMMY_PKI_DN, DUMMY_USER_PROFILE_ID, null, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);
        doReturn("").when(spy).appendPrefixToJsonWebToken(anyString());

        spy.generateJsonWebTokenIncludingPrefix(DUMMY_PKI_DN, DUMMY_USER_PROFILE_ID, null, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);

        verify(spy).generateJsonWebToken(DUMMY_PKI_DN, DUMMY_USER_PROFILE_ID, null, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);
        verify(spy).appendPrefixToJsonWebToken(anyString());
    }

    @Test
    public void generateJsonWebTokenIncludingPrefix2Test() {

        doReturn("").when(spy).generateJsonWebTokenIncludingPrefix(DUMMY_PKI_DN, DUMMY_USER_PROFILE_ID, null, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);

        spy.generateJsonWebTokenIncludingPrefix(DUMMY_PKI_DN, DUMMY_USER_PROFILE_ID, null);

        verify(spy).generateJsonWebTokenIncludingPrefix(DUMMY_PKI_DN, DUMMY_USER_PROFILE_ID, null, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);
    }

    @Test
    public void appendPrefixToJsonWebTokenTest() {

        String token = SecurityConstants.AUTH_JWT_PREFIX;
        String result = spy.appendPrefixToJsonWebToken(token);

        Assert.assertEquals(token, result);
    }

    @Test
    public void appendPrefixToJsonWebToken2Test() {

        String token = "abc";
        String result = spy.appendPrefixToJsonWebToken(token);

        Assert.assertEquals(SecurityConstants.AUTH_JWT_PREFIX + token, result);
    }

    @Test
    public void stripPrefixFromJsonWebTokenTest() {

        String token = SecurityConstants.AUTH_JWT_PREFIX;
        String result = spy.stripPrefixFromJsonWebToken(token);

        Assert.assertTrue(result.length() == 0);
    }

    @Test
    public void stripPrefixFromJsonWebToken2Test() {


        String expected = "abc";
        String token = SecurityConstants.AUTH_JWT_PREFIX + expected;
        String result = spy.stripPrefixFromJsonWebToken(token);

        Assert.assertEquals(expected, result);
    }

    @Test
    public void getKeyForClientTest() {
        spy.getKeyForClient("");
        verify(keyUtil).getKeyForClient("");
    }

    @Test
    public void parseJwtTest() {
        final String jsonWebToken = "token";
        final String clientId = "clientId";
        String jwtMinusPrefix = "min";

        doReturn(jwtMinusPrefix).when(spy).stripPrefixFromJsonWebToken(jsonWebToken);

        Jws<Claims> jwsClaims = mock(Jws.class);
        doReturn(jwsClaims).when(spy).getClaims(jsonWebToken, clientId);

        Token token = mock(Token.class);
        doReturn(token).when(spy).buildTokenfromClaims(jwsClaims, jwtMinusPrefix);

        spy.parseJwt(jsonWebToken, clientId);

        verify(spy).stripPrefixFromJsonWebToken(jsonWebToken);
        verify(spy).getClaims(jsonWebToken, clientId);
        verify(spy).buildTokenfromClaims(jwsClaims, jwtMinusPrefix);
    }

    @Test
    public void buildTokenfromClaimsTest() {
        Jws<Claims> jwsClaims = mock(Jws.class);
        Claims claim = mock(Claims.class);
        when(jwsClaims.getBody()).thenReturn(claim);

        String id = "id";
        when(claim.getId()).thenReturn(id);
        String issuer = "issuer";
        when(claim.getIssuer()).thenReturn(issuer);
        String pkiDn = "pkidn";
        when(claim.getSubject()).thenReturn(pkiDn);
        Date issuedAt = new Date();
        when(claim.getIssuedAt()).thenReturn(issuedAt);
        Date notBefore = new Date();
        when(claim.getNotBefore()).thenReturn(notBefore);
        Date expirationDate = new Date();
        when(claim.getExpiration()).thenReturn(expirationDate);
        String userProfileId = "userprofileid";
        when(claim.get(SecurityConstants.JWT_CLAIM_NAME_USER_PROFILE_ID)).thenReturn(userProfileId);

        String jwtMinusPrefix = "min";

        spy.buildTokenfromClaims(jwsClaims, jwtMinusPrefix);

        verify(claim).getId();
        verify(claim).getIssuer();
        verify(claim).getSubject();
        verify(claim).getIssuedAt();
        verify(claim).getNotBefore();
        verify(claim).getExpiration();
        verify(claim).get(SecurityConstants.JWT_CLAIM_NAME_USER_PROFILE_ID);

    }

    @Test
    public void parseJwTest() {
        final String jsonWebToken = "tok";

        doReturn(null).when(spy).parseJwt(jsonWebToken, SecurityConstants.CLIENT_ID_LOGICOLE);

        spy.parseJwt(jsonWebToken);

        verify(spy).parseJwt(jsonWebToken, SecurityConstants.CLIENT_ID_LOGICOLE);
    }

    @Test
    public void calcProperCacheEntryLifespanTest() {

        Token tokenObject = mock(Token.class);
        long cacheDefaultLifespanMillis= 5l;

        Date expDate = new Date();
        when(tokenObject.getExpirationDate()).thenReturn(expDate);

        spy.calcProperCacheEntryLifespan(tokenObject, cacheDefaultLifespanMillis);

        verify(tokenObject).getExpirationDate();
        
    }

}
