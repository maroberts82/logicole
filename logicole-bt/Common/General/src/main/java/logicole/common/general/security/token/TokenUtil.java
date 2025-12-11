package logicole.common.general.security.token;

import io.jsonwebtoken.*;
import logicole.common.general.security.KeyStoreManager;
import logicole.common.general.security.SecurityConstants;
import logicole.common.general.util.DateUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.security.Key;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@ApplicationScoped
public class TokenUtil {

    @Inject
    private KeyUtil keyUtil;
    @Inject
    private JwtBuilder builder;
    @Inject
    private JwtParser parser;
    @Inject
    private KeyStoreManager keyStoreManager;

    public String generateJsonWebToken(final String pkiDn, final String userProfileId, final String clientId,
                                       final Long durationMillis) {

        final Date currentDate = new Date();
        final Date expirationDate = new Date(DateUtil.getMillis(currentDate) + durationMillis);
        Key key = getKeyForClient(clientId);

        Map<String, Object> claims = new HashMap<>();
        claims.put(SecurityConstants.JWT_CLAIM_NAME_USER_PROFILE_ID, userProfileId);

        String jwt = builder
                .setClaims(claims)
                .setId(UUID.randomUUID().toString())
                .setIssuer(clientId)
                .setIssuedAt(currentDate)
                .setNotBefore(currentDate)
                .setExpiration(expirationDate)
                .setSubject(pkiDn)
                .setAudience("logicole.health.mil")
                .signWith(SignatureAlgorithm.HS256, key)
                .compact();

        return jwt;
    }

    public String generateJsonWebToken(final String pkiDn, final String userProfileId, final String clientId) {

        return generateJsonWebToken(
                pkiDn, userProfileId, clientId, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);
    }

    public String generateJsonWebTokenIncludingPrefix(final String pkiDn, final String userProfileId,
                                                      final String clientId, final Long durationMillis) {

        String token = generateJsonWebToken(pkiDn, userProfileId, clientId, durationMillis);
        token = appendPrefixToJsonWebToken(token);
        return token;
    }

    public String generateJsonWebTokenIncludingPrefix(final String pkiDn, final String userProfileId,
                                                      final String clientId) {

        return generateJsonWebTokenIncludingPrefix(pkiDn, userProfileId, clientId, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);
    }

    public String appendPrefixToJsonWebToken(final String token) {

        return token.startsWith(SecurityConstants.AUTH_JWT_PREFIX) ? token : SecurityConstants.AUTH_JWT_PREFIX + token;
    }

    public String stripPrefixFromJsonWebToken(final String token) {

         int prefixLength = 0;

        if (token.startsWith(SecurityConstants.AUTH_JWT_PREFIX)) {
            prefixLength = SecurityConstants.AUTH_JWT_PREFIX.length();
        }
        else if ((token.startsWith(SecurityConstants.AUTH_JWT_PREFIX_LEGACY))){
            prefixLength = SecurityConstants.AUTH_JWT_PREFIX_LEGACY.length();
        }

        return token.substring(prefixLength);
    }

    public Key getKeyForClient(final String clientId) {
        // Broken out into separate method to facilitate Mockito unit testing
        return keyUtil.getKeyForClient(clientId);
    }

    public String getDnFromIasJwt(String jwt){
        try {
            X509Certificate cert = keyStoreManager.getIasX509Certificate(SecurityConstants.IAS_PUBLIC_KEY_CERT_ALIAS);

            PublicKey publicKey = cert.getPublicKey();

            Claims claims = Jwts.parser()
                    .setSigningKey(publicKey)
                    .parseClaimsJws(jwt)
                    .getBody();

            String initialDn = claims.get(SecurityConstants.CLIENT_CERT_DN, String.class);

            return initialDn.replace(", ",",");
        } catch(Exception e){
            throw new RuntimeException("IAS JWT Parsing Failure: " + e.getMessage());
        }

    }

    public Token parseJwt(final String jsonWebToken) {

        return parseJwt(jsonWebToken, SecurityConstants.CLIENT_ID_LOGICOLE);
    }

    public Token parseJwt(final String jsonWebToken, final String clientId) {

        String jwtMinusPrefix = stripPrefixFromJsonWebToken(jsonWebToken);
        Jws<Claims> jwsClaims;

        try {
            jwsClaims = getClaims(jsonWebToken, clientId);
        } catch (Exception e) {
            // Catching general Exception instead of specific PrematureJwtException or ExpiredJwtException
            // to avoid bogus WELD errors during deploy
            throw new RuntimeException("This JsonWebToken is not current: " + e.getMessage());
        }

        return buildTokenfromClaims(jwsClaims, jwtMinusPrefix);
    }

    public Jws<Claims> getClaims(String jwtMinusPrefix, String clientId) {
        return parser
                .setSigningKey(getKeyForClient(clientId))  // throws io.jsonwebtoken.SignatureException if JWT does not match
                .parseClaimsJws(jwtMinusPrefix);
    }

    Token buildTokenfromClaims(Jws<Claims> jwsClaims, String jwtMinusPrefix) {
        String id = jwsClaims.getBody().getId();
        String issuer = jwsClaims.getBody().getIssuer();
        String pkiDn = jwsClaims.getBody().getSubject();
        Date issuedAt = jwsClaims.getBody().getIssuedAt();
        Date notBefore = jwsClaims.getBody().getNotBefore();
        Date expirationDate = jwsClaims.getBody().getExpiration();
        String userProfileId = jwsClaims.getBody().get(SecurityConstants.JWT_CLAIM_NAME_USER_PROFILE_ID).toString();

        Token token = new Token(
                id, issuer, issuedAt, notBefore, expirationDate, pkiDn, userProfileId, jwtMinusPrefix);

        return token;
    }

    public long calcProperCacheEntryLifespan(Token tokenObject, long cacheDefaultLifespanMillis) {

        long properLifespanMillis;

        long nowMillis = (new Date()).getTime();
        long millisUntilTokenExpires = tokenObject.getExpirationDate().getTime() - nowMillis;

        properLifespanMillis = Math.min(cacheDefaultLifespanMillis, millisUntilTokenExpires);
        if (properLifespanMillis < 0) {
            properLifespanMillis = 0;
        }
        return properLifespanMillis;
    }

}
