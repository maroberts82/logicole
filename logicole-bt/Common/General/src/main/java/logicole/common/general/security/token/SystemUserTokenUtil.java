package logicole.common.general.security.token;


import logicole.common.general.security.SecurityConstants;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@ApplicationScoped
public class SystemUserTokenUtil {

    @Inject
    private TokenUtil tokenUtil;
    private Map<String, Token> systemUserTokenMap = new HashMap<>();

    public Token getTokenForSystemUserProfile(String systemUserProfileKey, String pkiDn) {

        Token token = null;

        if (SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY.equals(systemUserProfileKey)) {
            token = generateNewTokenForLoginUser(pkiDn);
        } else if (systemUserTokenMap.containsKey(systemUserProfileKey) && isTokenCurrent(systemUserTokenMap.get(systemUserProfileKey))) {
            token = systemUserTokenMap.get(systemUserProfileKey);
        } else {
            token = generateNewTokenForGeneralSystemUser(systemUserProfileKey);
        }
        return token;
    }

    public Token getTokenForSystemUserProfile(String systemUserProfileKey) {
        return getTokenForSystemUserProfile(systemUserProfileKey, null);
    }

    public String getJwtForSystemUserProfile(String systemUserProfileKey, String pkiDn) {
        Token token = this.getTokenForSystemUserProfile(systemUserProfileKey, pkiDn);
        return token.getJwtString();
    }

    public String getJwtForSystemUserProfile(String systemUserProfileKey) {
        Token token = this.getTokenForSystemUserProfile(systemUserProfileKey);
        return token.getJwtString();
    }

    protected boolean isTokenCurrent(Token token) {
        // Quick way to check that it is current without having to actually parse the JWT string
        boolean retval = false;
        Date now = new Date();

        Date actualExpirationDate = token.getExpirationDate();
        Date bufferedExpirationDate = new Date(
                actualExpirationDate.getTime() - SecurityConstants.SYSTEM_USER_JWT_BUFFER_DURATION_MILLIS);

        if (now.before(bufferedExpirationDate) &&
                (now.equals(token.getNotBefore()) || now.after(token.getNotBefore()))) {
            retval = true;
        }
        return retval;
    }

    protected Token generateNewTokenForGeneralSystemUser(String systemUserProfileKey, Long durationMillis) {

        String profileId = systemUserProfileKey;

        String jwt = tokenUtil.generateJsonWebToken(
                systemUserProfileKey, profileId, SecurityConstants.CLIENT_ID_LOGICOLE, durationMillis);
        Token token = tokenUtil.parseJwt(jwt, SecurityConstants.CLIENT_ID_LOGICOLE);
        systemUserTokenMap.put(systemUserProfileKey, token);
        return token;
    }

    protected Token generateNewTokenForGeneralSystemUser(String systemUserProfileKey) {

        return generateNewTokenForGeneralSystemUser(systemUserProfileKey, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);
    }

    protected Token generateNewTokenForLoginUser(String pkiDn) {

        String profileId = SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY;
        String thePkiDn;

        if (pkiDn != null) {
            thePkiDn = pkiDn;
        } else {
            thePkiDn = profileId;
        }

        String jwt = tokenUtil.generateJsonWebToken(
                thePkiDn, profileId, SecurityConstants.CLIENT_ID_LOGICOLE, SecurityConstants.DEFAULT_JWT_DURATION_MILLIS);
        Token token = tokenUtil.parseJwt(jwt, SecurityConstants.CLIENT_ID_LOGICOLE);
        return token;
    }

}
