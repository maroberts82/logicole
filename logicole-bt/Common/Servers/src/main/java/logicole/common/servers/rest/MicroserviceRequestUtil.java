package logicole.common.servers.rest;

import logicole.common.cache.CurrentUserCache;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.InvalidCredentialsException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.security.SecurityConstants;
import logicole.common.general.security.token.Token;
import logicole.common.general.security.token.TokenUtil;
import logicole.common.general.security.token.TokenValidator;
import logicole.common.general.util.JSONUtil;
import logicole.common.restserver.http.RequestUtil;
import logicole.common.servers.business.RequestData;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class MicroserviceRequestUtil {

    @Inject
    private RequestData requestData;
    @Inject
    private RequestUtil requestUtil;
    @Inject
    private TokenUtil tokenUtil;
    @Inject
    private TokenValidator tokenValidator;
    @Inject
    private CurrentUserCache cache;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private ILogger logger;


    public void processHeaderValues() throws IOException {

        String clientIdHeader = requestUtil.getHeaderValue(SecurityConstants.CLIENT_ID);
        if (!clientIdHeaderIsValid(clientIdHeader)) {
            throw new InvalidCredentialsException(
                    String.format("Missing or invalid %s.", SecurityConstants.CLIENT_ID));
        }
        String correlationId = requestUtil.getHeaderValue(SecurityConstants.CORRELATION_ID);
        setCurrentUserRefFromRequest(correlationId);
    }

    public void setCurrentUserRefFromRequest(String correlationId) throws IOException {
        CurrentUserBtRef currentUserBtRef = null;

        String authHeader = requestUtil.getHeaderValue(SecurityConstants.AUTHORIZATION);
        if (!tokenValidator.authorizationHeaderIsJwt(authHeader)) {
            return;
        }

        String jwtString = tokenUtil.stripPrefixFromJsonWebToken(authHeader);

        if (cache.exists(jwtString)) {
            currentUserBtRef = convertJsonToCurrentUserBtRef(cache.getObject(jwtString));
        } else {

            Token token = tokenUtil.parseJwt(jwtString);

            if (token.getPkiDn() != null && isSystemUserProfileId(token.getUserProfileId())) {
                currentUserBtRef = generateSystemUserBtRef(token);
            }
        }
        if (currentUserBtRef != null) {
            currentUserBtRef.correlationId = correlationId;
            requestData.setCurrentUserRef(currentUserBtRef);
        }
    }

    protected boolean isSystemUserProfileId(String profileId) {

        boolean retval = false;

        if (profileId != null &&
                (profileId.equals(SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY) ||
                        profileId.equals(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY))) {
            retval = true;
        }
        return retval;
    }

    protected CurrentUserBtRef convertJsonToCurrentUserBtRef(String currentUserJsonString) throws IOException {

        CurrentUser currentUser = jsonUtil.deserialize(currentUserJsonString, CurrentUser.class);
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.id = currentUser.profile.getId();
        currentUserBtRef.fullName = currentUser.profile.getFullName();
        currentUserBtRef.pkiDn = currentUser.profile.pkiDn;
        currentUserBtRef.currentOrgId = currentUser.profile.currentNodeRef.id;
        currentUserBtRef.orgTypeId = currentUser.profile.nodeTypeRef.id;

        return currentUserBtRef;
    }

    protected CurrentUserBtRef generateSystemUserBtRef(Token token) {

        String firstName = null;
        String lastName = null;
        String profileId = token.getUserProfileId();
        String pkiDn = token.getPkiDn();

        if (SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY.equalsIgnoreCase(profileId)) {
            firstName = SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_FIRST_NAME;
            lastName = SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_LAST_NAME;
        } else if (SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY.equalsIgnoreCase(profileId)) {
            firstName = SecurityConstants.MDB_SPECIAL_USER_PROFILE_FIRST_NAME;
            lastName = SecurityConstants.MDB_SPECIAL_USER_PROFILE_LAST_NAME;
        } else {
            throw new RuntimeException(
                    String.format("UserProfileId must be %s or %s",
                            SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY,
                            SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY));
        }

        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.pkiDn = pkiDn;
        currentUserBtRef.fullName = String.format("%s, %s", lastName, firstName);

        return currentUserBtRef;
    }

    protected boolean clientIdHeaderIsValid(String clientIdHeader) {

        boolean isValid = false;
        if (clientIdHeader != null && (
                clientIdHeader.equals(SecurityConstants.CLIENT_ID_LOGICOLE)
             || clientIdHeader.equals(SecurityConstants.CLIENT_ID_LOGICOLE_LEGACY)
        )) {
            isValid = true;
        }
        return isValid;
    }

}
