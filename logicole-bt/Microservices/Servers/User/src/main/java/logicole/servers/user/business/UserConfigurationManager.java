package logicole.servers.user.business;

import logicole.common.datamodels.Configuration;
import logicole.common.servers.business.BaseConfigurationManager;
import logicole.servers.user.dao.ConfigurationDao;

import java.util.Arrays;
import java.util.List;


public class UserConfigurationManager extends BaseConfigurationManager<ConfigurationDao> {

    private static final String LOGIN_LOCK_DAYS = "loginLockDays";
    private static final String PROFILE_EXPIRATION_DAYS = "profileExpirationDays";
    private static final String LOGIN_RE_LOCK_DAYS = "loginRelockedDays";
    private static final String INVITATION_EXPIRATION_DAYS = "invitationExpirationDays";
    private static final String PERMISSION_CHECK = "permissionCheck";
    private static final String ALLOW_OWN_PROFILE_EDITING = "allowOwnProfileEditing";
    private static final String USER_REQUEST_EXPIRATION_DAYS = "userRequestExpirationDays";
    private static final String PROFILE_EXPIRATION_WARNING_DAYS = "profileExpirationWarningDays";

    private static final String[] userEditableValues = {
            INVITATION_EXPIRATION_DAYS,
            LOGIN_LOCK_DAYS,
            LOGIN_RE_LOCK_DAYS,
            PROFILE_EXPIRATION_DAYS,
            USER_REQUEST_EXPIRATION_DAYS,
            ALLOW_OWN_PROFILE_EDITING,
            PROFILE_EXPIRATION_WARNING_DAYS
    };

    private static final List<String> userEditableItems = Arrays.asList(userEditableValues);


    UserConfigurationManager(ConfigurationDao dao) {
        super(dao);
    }

    public int getLoginLockDays() {
        String rawValue = getValue(LOGIN_LOCK_DAYS);
        return Integer.parseInt(rawValue);
    }

    public int getLoginReLockDays() {
        String rawValue = getValue(LOGIN_RE_LOCK_DAYS);
        return Integer.parseInt(rawValue);
    }

    public int getProfileExpirationDays() {
        String rawValue = getValue(PROFILE_EXPIRATION_DAYS);
        return Integer.parseInt(rawValue);
    }

    public int getInvitationExpirationDays() {
        String rawValue = getValue(INVITATION_EXPIRATION_DAYS);
        return Integer.parseInt(rawValue);
    }

    public int getUserRequestExpirationDays() {
        String rawValue = getValue(USER_REQUEST_EXPIRATION_DAYS);
        return Integer.parseInt(rawValue);
    }

    String getPermissionCheck() {
        return getValue(PERMISSION_CHECK);
    }

    public boolean isOwnProfileEditingAllowed() {
        String rawValue = getValue(ALLOW_OWN_PROFILE_EDITING);
        return Boolean.parseBoolean(rawValue);
    }

    public int getUserExpirationWarningDays() {
        String rawValue = getValue(PROFILE_EXPIRATION_WARNING_DAYS);
        return Integer.parseInt(rawValue);
    }

    public boolean isUserEditable(Configuration configuration) {
        return userEditableItems.contains(configuration.name);

    }
}
