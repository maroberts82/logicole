package logicole.servers.user.business;

import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.userRequest.UserRequest;
import logicole.common.datamodels.userRequest.EUserRequestEmailType;
import logicole.common.datamodels.userRequest.UserRequestEmailWrapper;
import logicole.common.datamodels.user.UserRequirement;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.FileUtil;
import logicole.common.servers.business.RequestData;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.Date;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserRequestEmailManagerTest {

    @InjectMocks
    @Spy
    private UserRequestEmailManager userRequestEmailManager;

    @Mock
    private FileUtil fileUtil;
    @Mock
    private ConfigurationManager configurationManager;
    @Mock
    private UserRequestManager userRequestManager;
    @Mock
    RequestData requestData;
    @Mock
    protected ILogger logger;
    @Mock
    private UserRequest userRequest;
    @Mock
    private CurrentUserManager currentUserManager;

    static final String TEMPLATE_REPLACE_TOKEN = "@";
    static final String USER_REQUEST_SUBJECT = "LogiCole - User Request: @";

    private static final String COULD_NOT_LOAD = "Could not load ";
    static final String UNABLE_TO_SEND = "Unable to send email.";
    private static final String FROM_CLASS_PATH = " from class path";

    static final String TEMPLATE_VAR_NAME = "@NAME";
    static final String TEMPLATE_VAR_TITLE = "@TITLE";
    static final String TEMPLATE_VAR_MANAGED_BY = "@MANAGED_BY";
    static final String TEMPLATE_VAR_LC_URL = "@LC_URL";

    static final String TEMPLATE_VAR_APPROVED_BY = "@APPROVED_BY";
    static final String TEMPLATE_VAR_APPROVED_ON = "@APPROVED_ON";
    static final String TEMPLATE_VAR_EXPIRES = "@EXPIRES";
    static final String TEMPLATE_VAR_EXPIRE = "@EXPIRE";

    static final String TEMPLATE_VAR_DENIED_BY = "@DENIED_BY";
    static final String TEMPLATE_VAR_DENIED_ON = "@DENIED_ON";
    static final String TEMPLATE_VAR_REASON = "@REASON";

    @Before
    public void setUp() throws Exception {
        userRequest = new UserRequest();
        userRequest.email = "test@mail.mil";
        userRequest.lastName = "Test";
        userRequest.firstName = "Test";
        userRequest.profileName = "Test";
        userRequest.pkiDn = "Test";
    }

    @After
    public void tearDown() throws Exception {

    }

    @Test
    public void buildSentToCandidateEmailTest() throws IOException, ApplicationException {
        String id = "1";
        UserRequestEmailWrapper userRequestEmailWrapper = new UserRequestEmailWrapper();
        userRequestEmailWrapper.userRequestId = id;
        userRequestEmailWrapper.userRequestEmailType = EUserRequestEmailType.USER_REQUEST_SENT_TO_CANDIDATE;
        when(userRequestManager.getUserRequestById(id)).thenReturn(userRequest);
        when(fileUtil.getClasspathFileString(EUserRequestEmailType.USER_REQUEST_SENT_TO_CANDIDATE.fileName)).thenReturn("Test");
        when(configurationManager.getUserRequestURL()).thenReturn("https://localhost//url");

        EmailMessage emailMessage = userRequestEmailManager.buildUserRequestEmail("Name", "Email", userRequestEmailWrapper);

        Assert.assertEquals(emailMessage.subject, "LogiCole - User Request: " + EUserRequestEmailType.USER_REQUEST_SENT_TO_CANDIDATE.subject);
    }

    @Test
    public void buildReturnToCandidateEmailTest() throws IOException, ApplicationException {
        String id = "1";
        UserRequestEmailWrapper userRequestEmailWrapper = new UserRequestEmailWrapper();
        userRequestEmailWrapper.userRequestId = id;
        userRequestEmailWrapper.userRequestEmailType = EUserRequestEmailType.USER_REQUEST_RETURNED_TO_CANDIDATE;
        when(userRequestManager.getUserRequestById(id)).thenReturn(userRequest);
        when(fileUtil.getClasspathFileString(EUserRequestEmailType.USER_REQUEST_RETURNED_TO_CANDIDATE.fileName)).thenReturn("Test");
        when(configurationManager.getUserRequestURL()).thenReturn("https://localhost//url");

        EmailMessage emailMessage = userRequestEmailManager.buildUserRequestEmail("Name", "Email", userRequestEmailWrapper);

        Assert.assertEquals(emailMessage.subject, "LogiCole - User Request: " + EUserRequestEmailType.USER_REQUEST_RETURNED_TO_CANDIDATE.subject);
    }

    @Test
    public void buildWithdrawnToCandidateEmailTest() throws IOException, ApplicationException {
        String id = "1";
        UserRequestEmailWrapper userRequestEmailWrapper = new UserRequestEmailWrapper();
        userRequestEmailWrapper.userRequestId = id;
        userRequestEmailWrapper.userRequestEmailType = EUserRequestEmailType.USER_REQUEST_WITHDRAWN_FROM_CANDIDATE;
        when(userRequestManager.getUserRequestById(id)).thenReturn(userRequest);
        when(fileUtil.getClasspathFileString(EUserRequestEmailType.USER_REQUEST_WITHDRAWN_FROM_CANDIDATE.fileName)).thenReturn("Test");

        EmailMessage emailMessage = userRequestEmailManager.buildUserRequestEmail("Name", "Email", userRequestEmailWrapper);

        Assert.assertEquals(emailMessage.subject, "LogiCole - User Request: " + EUserRequestEmailType.USER_REQUEST_WITHDRAWN_FROM_CANDIDATE.subject);
    }

    @Test
    public void buildCandidateActivatedEmailTest() throws IOException, ApplicationException {
        String id = "1";
        UserRequestEmailWrapper userRequestEmailWrapper = new UserRequestEmailWrapper();
        userRequestEmailWrapper.userRequestId = id;
        userRequestEmailWrapper.userRequestEmailType = EUserRequestEmailType.USER_REQUEST_ACTIVATED;
        CurrentUser currentUser = new CurrentUser();
        currentUser.profile = new UserProfile();
        currentUser.profile.profileName = "Test";
        currentUser.profile.managedByNodeRef = new OrganizationRef();
        currentUser.profile.managedByNodeRef.name = "Test";
        currentUser.profile.profileExpirationDate = new Date();

        getCurrentUser();

        when(userRequestManager.getUserRequestById(id)).thenReturn(userRequest);
        when(fileUtil.getClasspathFileString(EUserRequestEmailType.USER_REQUEST_ACTIVATED.fileName)).thenReturn("Test");
        when(configurationManager.getAppBaseUrl()).thenReturn("https://localhost//url");

        EmailMessage emailMessage = userRequestEmailManager.buildUserRequestEmail("Name", "Email", userRequestEmailWrapper);

        Assert.assertEquals(emailMessage.subject, "LogiCole - User Request: " + EUserRequestEmailType.USER_REQUEST_ACTIVATED.subject);
    }

    @Test
    public void buildCandidateRejectedEmailTest() throws IOException, ApplicationException {
        String id = "1";
        UserRequestEmailWrapper userRequestEmailWrapper = new UserRequestEmailWrapper();
        userRequestEmailWrapper.userRequestId = id;
        userRequestEmailWrapper.userRequestEmailType = EUserRequestEmailType.USER_REQUEST_REJECTED;

        when(userRequestManager.getUserRequestById(id)).thenReturn(userRequest);
        when(fileUtil.getClasspathFileString(EUserRequestEmailType.USER_REQUEST_REJECTED.fileName)).thenReturn("Test");
        when(configurationManager.getUserRequestURL()).thenReturn("https://localhost//url");

        EmailMessage emailMessage = userRequestEmailManager.buildUserRequestEmail("Name", "Email", userRequestEmailWrapper);

        Assert.assertEquals(emailMessage.subject, "LogiCole - User Request: " + EUserRequestEmailType.USER_REQUEST_REJECTED.subject);
    }

    @Test
    public void buildCandidateCancelledEmailTest() throws IOException, ApplicationException {
        String id = "1";
        UserRequestEmailWrapper userRequestEmailWrapper = new UserRequestEmailWrapper();
        userRequestEmailWrapper.userRequestId = id;
        userRequestEmailWrapper.userRequestEmailType = EUserRequestEmailType.USER_REQUEST_CANCELLED;

        when(userRequestManager.getUserRequestById(id)).thenReturn(userRequest);
        when(fileUtil.getClasspathFileString(EUserRequestEmailType.USER_REQUEST_CANCELLED.fileName)).thenReturn("Test");
        when(configurationManager.getUserRequestURL()).thenReturn("https://localhost//url");

        EmailMessage emailMessage = userRequestEmailManager.buildUserRequestEmail("Name", "Email", userRequestEmailWrapper);

        Assert.assertEquals(emailMessage.subject, "LogiCole - User Request: " + EUserRequestEmailType.USER_REQUEST_CANCELLED.subject);
    }

    @Test
    public void buildRequirementReworkEmailTest() throws IOException, ApplicationException {
        String id = "1";
        UserRequestEmailWrapper userRequestEmailWrapper = new UserRequestEmailWrapper();
        userRequestEmailWrapper.userRequestId = id;
        userRequestEmailWrapper.userRequestEmailType = EUserRequestEmailType.USER_REQUEST_REQUIREMENT_REWORK;
        UserRequirement userRequirement = new UserRequirement();
        userRequirement.name = "Test";
        userRequirement.requirementType = UserRequirement.ERequirementType.FILE_UPLOAD;
        userRequestEmailWrapper.requirement = userRequirement;

        when(userRequestManager.getUserRequestById(id)).thenReturn(userRequest);
        when(fileUtil.getClasspathFileString(EUserRequestEmailType.USER_REQUEST_REQUIREMENT_REWORK.fileName)).thenReturn("Test");
        when(configurationManager.getUserRequestURL()).thenReturn("https://localhost//url");

        EmailMessage emailMessage = userRequestEmailManager.buildUserRequestEmail("Name", "Email", userRequestEmailWrapper);

        Assert.assertEquals(emailMessage.subject, "LogiCole - User Request: " + EUserRequestEmailType.USER_REQUEST_REQUIREMENT_REWORK.subject);
    }

    @Test
    public void buildRequirementAddedEmailTest() throws IOException, ApplicationException {
        String id = "1";
        UserRequestEmailWrapper userRequestEmailWrapper = new UserRequestEmailWrapper();
        userRequestEmailWrapper.userRequestId = id;
        userRequestEmailWrapper.userRequestEmailType = EUserRequestEmailType.USER_REQUEST_REQUIREMENT_ADDED;
        UserRequirement userRequirement = new UserRequirement();
        userRequirement.name = "Test";
        userRequirement.requirementType = UserRequirement.ERequirementType.FILE_UPLOAD;
        userRequestEmailWrapper.requirement = userRequirement;

        when(userRequestManager.getUserRequestById(id)).thenReturn(userRequest);
        when(fileUtil.getClasspathFileString(EUserRequestEmailType.USER_REQUEST_REQUIREMENT_ADDED.fileName)).thenReturn("Test");
        when(configurationManager.getUserRequestURL()).thenReturn("https://localhost//url");

        EmailMessage emailMessage = userRequestEmailManager.buildUserRequestEmail("Name", "Email", userRequestEmailWrapper);

        Assert.assertEquals(emailMessage.subject, "LogiCole - User Request: " + EUserRequestEmailType.USER_REQUEST_REQUIREMENT_ADDED.subject);
    }

    @Test
    public void buildRequirementUpdatedEmailTest() throws IOException, ApplicationException {
        String id = "1";
        UserRequestEmailWrapper userRequestEmailWrapper = new UserRequestEmailWrapper();
        userRequestEmailWrapper.userRequestId = id;
        userRequestEmailWrapper.userRequestEmailType = EUserRequestEmailType.USER_REQUEST_REQUIREMENT_UPDATED;
        UserRequirement userRequirement = new UserRequirement();
        userRequirement.name = "Test";
        userRequirement.requirementType = UserRequirement.ERequirementType.FILE_UPLOAD;
        userRequestEmailWrapper.requirement = userRequirement;

        when(userRequestManager.getUserRequestById(id)).thenReturn(userRequest);
        when(fileUtil.getClasspathFileString(EUserRequestEmailType.USER_REQUEST_REQUIREMENT_UPDATED.fileName)).thenReturn("Test");
        when(configurationManager.getUserRequestURL()).thenReturn("https://localhost//url");

        EmailMessage emailMessage = userRequestEmailManager.buildUserRequestEmail("Name", "Email", userRequestEmailWrapper);

        Assert.assertEquals(emailMessage.subject, "LogiCole - User Request: " + EUserRequestEmailType.USER_REQUEST_REQUIREMENT_UPDATED.subject);
    }

    @Test(expected = ApplicationException.class)
    public void buildEmailNoValidEmailTypeTest() throws ApplicationException {
        String id = "1";
        UserRequestEmailWrapper userRequestEmailWrapper = new UserRequestEmailWrapper();
        userRequestEmailWrapper.userRequestId = id;
        userRequestEmailWrapper.userRequestEmailType = null;
        when(userRequestManager.getUserRequestById(id)).thenReturn(userRequest);

        userRequestEmailManager.buildUserRequestEmail("Name", "Email", userRequestEmailWrapper);
    }

    @Test(expected = ApplicationException.class)
    public void buildEmailNoValidHtmlTest() throws IOException, ApplicationException {
        String id = "1";
        UserRequestEmailWrapper userRequestEmailWrapper = new UserRequestEmailWrapper();
        userRequestEmailWrapper.userRequestId = id;
        userRequestEmailWrapper.userRequestEmailType = EUserRequestEmailType.USER_REQUEST_RETURNED_TO_CANDIDATE;

        when(userRequestManager.getUserRequestById(id)).thenReturn(userRequest);
        when(fileUtil.getClasspathFileString(EUserRequestEmailType.USER_REQUEST_RETURNED_TO_CANDIDATE.fileName)).thenThrow(new IOException("Error"));

        userRequestEmailManager.buildUserRequestEmail("Name", "Email", userRequestEmailWrapper);
    }

    private void getCurrentUser() {
        String pkiDn = "test";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "fullName";
        currentUserBtRef.id = "1";
        currentUserBtRef.pkiDn = pkiDn;
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
    }
}
