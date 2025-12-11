package logicole.servers.user.business.permission;

import logicole.common.servers.business.RequestData;
import logicole.servers.user.business.*;
import logicole.servers.user.dao.*;
import org.junit.Before;
import org.mockito.*;

class BasePermissionTest {

    @Mock
    PermissionDao permissionDao;
    @Mock
    ElementDao elementDao;
    @Mock
    EndpointDao endpointDao;
    @Mock
    StateDao stateDao;
    @Mock
    RequestData requestData;
    @Spy
    @InjectMocks
    PermissionManager permissionManager;
    @Spy
    @InjectMocks
    RoleManager roleManager;
    @Spy
    @InjectMocks
    PermissionMapper permissionMapper;

    @Before
    public void setup() {
        // this must be called for the @Mock annotations above to be processed.
        MockitoAnnotations.initMocks(this);
    }

}
