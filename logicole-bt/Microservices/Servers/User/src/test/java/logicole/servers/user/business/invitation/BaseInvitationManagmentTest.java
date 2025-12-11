package logicole.servers.user.business.invitation;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.user.GroupInvitation;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.constants.DateAndTime;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.DateUtil;
import logicole.common.servers.business.RequestData;
import logicole.servers.user.business.*;
import logicole.servers.user.dao.GroupInvitationDao;
import logicole.servers.user.dao.UserDao;
import org.junit.Before;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

class BaseInvitationManagmentTest {

    @Mock
    ConfigurationManager configurationManager;
    @Mock
     CurrentUserBT currentUserBt;
    @Mock
    DateUtil dateUtil;
    @Mock
    GroupInvitationDao groupInvitationDao;
    @Mock
    UserProfile profileDo;
    @Mock
    RoleManager roleManager;
//    @Mock
//    RoleUtil roleUtil;
    @Mock
    UserDao userDao;
    @Mock
    UserManager userManager;

    @Mock
    UserEmailManager userEmailManager;

    @Mock
    protected ILogger logger;

    @Mock
     UserProfile userProfile;
//    @Mock
//    UserUtil userUtil;
    @Mock
    UserProfile userProfileDO;
//    @Mock
//    MatchingStrategies matchingStrategies;
//    @Mock
//     StringUtil stringUtil;
    @Mock
     GroupInvitation groupInvitation;
//    @Mock
//    RoleRef roleRef;
//    @Mock
//    InvitationManager invitationManager;

    @Mock
    RequestData requestData;

    @InjectMocks
    @Spy
     InvitationManager invitationManagerSpy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

}
