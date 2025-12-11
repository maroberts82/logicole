package logicole.servers.user.business.user;

import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.FeatureFlagUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.common.servers.persistence.BaseConfigurationDao;
import logicole.servers.user.business.*;
import logicole.servers.user.dao.PermissionDao;
import logicole.servers.user.dao.RoleDao;
import logicole.servers.user.dao.UserDao;
import logicole.servers.user.dao.UserRequestDao;
import logicole.servers.user.dao.UserRequirementsDao;
import org.junit.Before;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import static org.mockito.Mockito.when;

class BaseUserManagmentTest {


    @Mock
    BaseConfigurationDao baseConfigurationDao;
    @Mock
    ConfigurationManager configurationManager;
    @Mock
    UserConfigurationManager userConfigurationManager;
    @Mock
    ConfigurationManagerFactory configurationManagerFactory;
    @Mock
    UserProfile profileDo;
    @Mock
    UserDao userDao;
    @Mock
    ProfileStatusManager profileStatusManager;
    @Mock
    UserEmailManager userEmailManager;
    @Mock
    DateUtil dateUtil;
    @Mock
    StringUtil stringUtil;
    @Mock
    protected ILogger logger;
    @Mock
    RequestData requestData;
    @Mock
    UserRequestDao userRequestDao;
    @Mock
    UserRequirementsDao userRequirementsDao;
    @Mock
    BusinessEventProcessor businessEventProcessor;

    @InjectMocks
    @Spy
    ProfileStatusManager profileStatusManagerSpy;

    @InjectMocks
    @Spy
    PkiDnManager pkiDnManagerSpy;

    @InjectMocks
    @Spy
    UserManager userManagerSpy;

    @Spy
    @InjectMocks
    RoleUtil roleUtil;

    @Mock
    RoleDao roleDao;

    @Mock
    RoleManager roleManager;

    @Mock
    PermissionDao permissionDao;

    @Spy
    @InjectMocks
    FeatureFlagUtil featureFlagUtil;

    @Spy
    @InjectMocks
    UserUtil userUtil;

    @Mock
    protected ObjectMapper objectMapper;

    @Mock
    CurrentUserManager currentUserManager;

    @Mock
    InvitationManager invitationManager;

    @Spy
    @InjectMocks
    ListUtil listUtil;

    public String currentUserPkiDn = "BaseUserManagmentTest";
    public String currentUserId = "59723d10c657cd24542a5b5b";
    public String currentUserCurrentOrgId = "currentOrgId";
    public String currentUserFullName = "Test, User";

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    public String getCurrentUserPkiDn() {
        return currentUserPkiDn;
    }
    public void getCurrentUser(boolean setNullId) {
        String pkiDn = "BaseUserManagmentTest";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = currentUserFullName;
        if (setNullId) {
            currentUserBtRef.id = null;
        } else {
            currentUserBtRef.id = currentUserId;
        }
        currentUserBtRef.pkiDn = pkiDn;
        currentUserBtRef.currentOrgId = currentUserCurrentOrgId;
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

    }
    public void getNullCurrentUser() {
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(null);

    }

}
