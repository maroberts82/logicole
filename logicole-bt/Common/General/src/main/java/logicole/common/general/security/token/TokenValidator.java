package logicole.common.general.security.token;

import io.jsonwebtoken.*;
import logicole.common.general.logging.ILogger;
import logicole.common.general.security.SecurityConstants;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class TokenValidator {

    @Inject
    private ILogger logger;
    @Inject
    private KeyUtil keyUtil;
    @Inject
    private TokenUtil tokenUtil;
    @Inject
    private StringUtil stringUtil;

    public boolean authorizationHeaderIsJwt(final String authorization) {

        boolean isJwt = false;
        if (authorization != null && authorization.length() >= SecurityConstants.AUTH_JWT_MIN_LENGTH) {

            long numberOfPeriods = stringUtil.getNumberOfOccurrencesWithinString('.', authorization);

            if (numberOfPeriods == SecurityConstants.NUMBER_OF_PERIODS_IN_JWT_STRING &&
                    (authStartsWithJwtPrefix(authorization) ||
                            authStartsWithJwtPrefix(authorization.trim()))) {

                isJwt = true;
            }
        }

        boolean isValidJwt = jwtIsValidAndCurrent(authorization, SecurityConstants.CLIENT_ID_LOGICOLE);

        boolean isValid = false;
        if(isJwt && isValidJwt){
            isValid = true;
        }

        return isValid;
    }

    public boolean jwtIsValidAndCurrent(final String jsonWebToken, final String clientId) {

        boolean isValid = false;

        if (jsonWebToken == null || clientId == null) {
            logger.warn("Unable to validate this JsonWebToken. Either JsonWebToken or ClientId not provided.");
        } else {
            String jwtMinusPrefix = tokenUtil.stripPrefixFromJsonWebToken(jsonWebToken);

            try {
                Jws<Claims> claims = tokenUtil.getClaims(jwtMinusPrefix, clientId);
                if (claims != null && jwsFullyPopulated(claims) && jwsIssuerValid(claims, clientId) && jwsContainsValidAlgorithm(claims)) {
                    isValid = true;
                }
            } catch (PrematureJwtException | ExpiredJwtException e) {
                // These exceptions WILL be thrown if token is premature or expired (contrary to SonarLint)
                logger.warn("Jwts parsing reveals this JsonWebToken is not current: " + e.getMessage());
            }
        }

        if (!isValid) {
            logger.warn("This JsonWebToken is not valid/current.");
        }
        return isValid;
    }

    /**
     LEGACY logic is here to support CERNER.
     **/
    protected boolean jwtIsValidAndCurrent(final String token) {
        boolean isValid = false;
        if(jwtIsValidAndCurrent(token, SecurityConstants.CLIENT_ID_LOGICOLE) ||
                jwtIsValidAndCurrent(token, SecurityConstants.CLIENT_ID_LOGICOLE_LEGACY)){
           isValid = true;
        }
        return isValid;
    }

    /**
     LEGACY logic is here to support CERNER.
     **/
    protected boolean authStartsWithJwtPrefix(final String authorization) {
        boolean retval = false;
        if (authorization.startsWith(SecurityConstants.AUTH_JWT_PREFIX) ||
                authorization.startsWith(StringUtil.safeToUppercase(SecurityConstants.AUTH_JWT_PREFIX)) ||
                authorization.startsWith(StringUtil.safeToLowercase(SecurityConstants.AUTH_JWT_PREFIX)) ||
                authorization.startsWith(SecurityConstants.AUTH_JWT_PREFIX_LEGACY) ||
                authorization.startsWith(StringUtil.safeToUppercase(SecurityConstants.AUTH_JWT_PREFIX_LEGACY)) ||
                authorization.startsWith(StringUtil.safeToLowercase(SecurityConstants.AUTH_JWT_PREFIX_LEGACY))
        ) {
            retval = true;
        }
        return retval;
    }

    protected boolean jwsContainsValidAlgorithm(final Jws<Claims> claimsJws) {

        boolean isValidAlgorithm = false;

        if (claimsJws != null && claimsJws.getHeader() != null) {

            if(!StringUtil.isEmptyOrNull(claimsJws.getHeader().getAlgorithm())){

                if(SignatureAlgorithm.HS256.getValue().equals(claimsJws.getHeader().getAlgorithm())){
                    isValidAlgorithm = true;
                }else{
                    logger.warn("This JsonWebToken does not contain the correct algorithm");
                }

            } else{
                logger.warn("This JsonWebToken does not contain an algorithm");
            }

        } else {
            logger.warn("This JsonWebToken does not contain a claim header");
        }

        return isValidAlgorithm;
    }

    protected boolean jwsFullyPopulated(final Jws<Claims> claimsJws) {

        boolean fullyPopulated = false;

        if (claimsJws != null &&
                claimsJws.getHeader() != null &&
                claimsJws.getBody() != null &&
                claimsJws.getSignature() != null &&
                claimsJws.getBody().getId() != null &&
                claimsJws.getBody().getIssuer() != null &&
                claimsJws.getBody().getSubject() != null &&
                claimsJws.getBody().getIssuedAt() != null &&
                claimsJws.getBody().getNotBefore() != null &&
                claimsJws.getBody().getExpiration() != null &&
                claimsJws.getBody().get(SecurityConstants.JWT_CLAIM_NAME_USER_PROFILE_ID) != null) {
            fullyPopulated = true;
        }

        if (!fullyPopulated) {
            logger.info("This JsonWebToken is not fully populated with required data.");
        }
        return fullyPopulated;
    }

    protected boolean jwsIssuerValid(final Jws<Claims> claimsJws, final String clientId) {

        boolean issuerValid = false;
        String issuer = claimsJws.getBody().getIssuer();

        if (issuer.equals(clientId)) {
            issuerValid = true;
        }

        if (!issuerValid) {
            logger.info("This JsonWebToken Issuer does not match specified ClientId.");
        }
        return issuerValid;
    }

    public String convertJwtToJsonString(final String jsonWebToken, final String clientId) {

        // Utility method...use for troubleshooting as needed...prints a JSON string (minus quotes)
        String retval = null;

        if (jsonWebToken == null || clientId == null) {
            retval = "Invalid parameters...could not generate String";
        } else {
            String headerString = null;
            String bodyString = null;
            String signatureString = null;
            Jws<Claims> claims = null;
            String tokenMinusPrefix = tokenUtil.stripPrefixFromJsonWebToken(jsonWebToken);

            try {
                claims = Jwts.parser()
                        .setSigningKey(keyUtil.getKeyForClient(clientId))
                        .parseClaimsJws(tokenMinusPrefix);
            } catch (PrematureJwtException | ExpiredJwtException e) {
                // These exceptions WILL be thrown if token is premature or expired (contrary to SonarLint)
                claims = null;
                retval = "Jwts parsing reveals this JsonWebToken is not current: " + e.getMessage();
            }

            if (claims != null) {
                if (claims.getHeader() != null) {
                    headerString = "{header: " + claims.getHeader().toString() + "}";
                } else {
                    headerString = "{header: null}";
                }
                if (claims.getBody() != null) {
                    bodyString = "{body: " + claims.getBody().toString() + "}";
                } else {
                    bodyString = "{body: null}";
                }
                if (claims.getSignature() != null) {
                    signatureString = "{signature: " + claims.getSignature() + "}";
                } else {
                    signatureString = "{signature: null}";
                }

                retval = "{ " + headerString + ", " + bodyString + ", " + signatureString + " }";
            }
        }
        return retval;
    }

}
