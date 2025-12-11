package logicole.servers.user.business.role;

import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.servers.business.RequestData;
import logicole.servers.user.business.RoleManager;
import logicole.servers.user.business.RoleUtil;
import logicole.servers.user.business.UserManager;
import logicole.servers.user.dao.PermissionDao;
import logicole.servers.user.dao.RoleDao;
import logicole.servers.user.dao.FunctionalAreaDao;
import logicole.servers.user.dao.UserDao;
import org.junit.Before;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import static org.mockito.Mockito.when;

class BaseRoleTest {

    @Mock
    RoleDao dao;
    @Mock
    PermissionDao permissionDao;
    @Spy
    @InjectMocks
    RoleUtil roleUtil;
    @Mock
    FunctionalAreaDao roleFunctionalAreaConfigDao;
    @Mock
    RequestData requestData;
    @Mock
    UserDao userDao;

    @Spy
    @InjectMocks
    RoleManager manager;

    @Spy
    @InjectMocks
    UserManager userManager;

    protected String currentUserBtRefId = "currentUserBtRefId";

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    public void getCurrentUser() {
        String pkiDn = "BaseRoleTest";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = currentUserBtRefId;
        currentUserBtRef.pkiDn = pkiDn;
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

    }

}
