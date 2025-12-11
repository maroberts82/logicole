package logicole.servers.businessintelligence.business;

import com.crystaldecisions.sdk.exception.SDKException;
import com.crystaldecisions.sdk.framework.CrystalEnterprise;
import com.crystaldecisions.sdk.framework.IEnterpriseSession;
import com.crystaldecisions.sdk.framework.ISessionMgr;
import com.crystaldecisions.sdk.framework.ITrustedPrincipal;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.InvalidCredentialsException;
import logicole.common.general.security.SecurityConstants;
import logicole.common.general.security.token.TokenUtil;
import logicole.common.general.security.token.TokenValidator;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.restserver.http.RequestUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.businessintelligence.dao.ConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.*;


@ApplicationScoped
public class BIManager extends BaseManager {

    private static final int EXPIRATION_MILLIS = 300 * 1000;  // 5 mins 
    private static final int NOTBEFORE_MILLIS = 60000;  // 1 min 
    private static final String TOKEN_ISSUER = SecurityConstants.CLIENT_ID_LOGICOLE;
    
    @Inject
    private RequestUtil requestUtil;
    @Inject
    private TokenUtil tokenUtil;
    @Inject
    private TokenValidator tokenValidator;
    @Inject
    private ConfigurationDao configurationDao;

    public String getJmarToken() {
		CurrentUserBtRef currentUserBT = getCurrentUser();

		String dmlesToken = requestUtil.getHeaderValue(SecurityConstants.AUTHORIZATION);
		if ( StringUtil.isEmptyOrNull(dmlesToken))
			throw new ApplicationException("no dmles token found");

		if (!tokenValidator.authorizationHeaderIsJwt(dmlesToken)) {
			throw new InvalidCredentialsException("Missing or invalid JsonWebToken");
		}

		dmlesToken = tokenUtil.stripPrefixFromJsonWebToken(dmlesToken);

		String pkiDn = currentUserBT.pkiDn;
		
        final Date currentDate = new Date();
		String key = generateSecretKey(pkiDn, dmlesToken);
		
        final Date expirationDate = new Date(DateUtil.getMillis(currentDate) + EXPIRATION_MILLIS);
        final Date notBeforeDate = new Date(DateUtil.getMillis(currentDate) - NOTBEFORE_MILLIS);

        Map<String, Object> claims = new HashMap<>();
		claims.put("BIPermission", "true");
		claims.put("fullName", currentUserBT.fullName);
		claims.put("currentOrgId", currentUserBT.currentOrgId);
		

        String jwt = Jwts.builder()
                .setClaims(claims)
                .setId(UUID.randomUUID().toString())
                .setIssuer(TOKEN_ISSUER)
                .setIssuedAt(currentDate)
                .setNotBefore(notBeforeDate)
                .setExpiration(expirationDate)
                .setSubject(pkiDn)
                .signWith(SignatureAlgorithm.HS256, key)
                .compact();
    
		
		logger.debug("Token JWS for jmar login - " + jwt);
		return jwt;
	}
	
    public String getBcsToken(String bcsToken, String bcsUsername) {
        // Try to reuse the current token if it is still valid
        if (bcsToken != null && isValidBcsToken(bcsToken)) {
            return bcsToken;
        }
	
        String bcsIpAddresses = getConfigurationStringByName("bcsIpAddresses");
        String bcsSharedSecret = getConfigurationStringByName("bcsSharedSecret");


        if (!StringUtil.isEmptyOrNull(bcsIpAddresses)) {
            String[] ipAddresses = bcsIpAddresses.split(";");

            // Try each IP address (until one works)
            for (String ipAddress : ipAddresses) {
                try {
                    ISessionMgr sessionMgr = CrystalEnterprise.getSessionMgr();
                    ITrustedPrincipal trustedPrincipal = sessionMgr.createTrustedPrincipal(bcsUsername, ipAddress, bcsSharedSecret);
                    IEnterpriseSession enterpriseSession = sessionMgr.logon(trustedPrincipal);
                    bcsToken = enterpriseSession.getSerializedSession();

                    if (!StringUtil.isEmptyOrNull(bcsToken)) {
                        return bcsToken;
                    }
                } catch (SDKException e) {
                    logger.error(e);
                }
            }
        }

        return null;
    }

    public Boolean getBcsSsoEnabled() {
        return Boolean.parseBoolean(getConfigurationStringByName("bcsSsoEnabled"));
    }

    public String getBcsSsoUrl() {
        return getConfigurationStringByName("bcsSsoUrl");
    }

    public String getBcsLandingUrl() {
        return getConfigurationStringByName("bcsLandingUrl");
    }

    public Configuration addUpdateConfiguration(Configuration configuration) {
        Configuration persistedConfiguration;
        if (configuration.getId() != null) {
            persistedConfiguration = configurationDao.findById(configuration.getId());
            persistedConfiguration.name = configuration.name;
            persistedConfiguration.value = configuration.value;
            persistedConfiguration = configurationDao.update(persistedConfiguration);
        } else {
            Configuration newConfiguration = new Configuration();
            newConfiguration.name = configuration.name;
            newConfiguration.value = configuration.value;
            newConfiguration.owner = configurationDao.getDatabaseName();
            persistedConfiguration= configurationDao.insert(newConfiguration);
        }
        return persistedConfiguration;
    }

    public List<Configuration> getAllConfigurations() {
        return configurationDao.findAll();
    }

    public Configuration getConfigurationByName(String name) {
        return configurationDao.findByName(name);
    }

    private String getConfigurationStringByName(String name) {
        Configuration configuration = getConfigurationByName(name);
        String result = null;
        if (configuration != null) {
            result = configuration.value;
        }

        return result;
    }

	private String generateSecretKey(String pkiDn, String dmlesToken) {
		int hashcode = pkiDn.hashCode() ^ (pkiDn + dmlesToken.hashCode()).hashCode();
		return  Integer.toString(hashcode);
	}

    private boolean isValidBcsToken(String bcsToken) {
        try {
            ISessionMgr sessionMgr = CrystalEnterprise.getSessionMgr();
            IEnterpriseSession enterpriseSession = sessionMgr.getSession(bcsToken);

            // If we are able to retrieve these values from the session, it is still valid
            enterpriseSession.getService("InfoStore");
            enterpriseSession.getUserInfo().getUserName();

            return true;
        } catch (SDKException e) {
            // This exception is expected, if the session has expired
            logger.error("BCS Session is no longer valid");
            return false;
}
    }
}
