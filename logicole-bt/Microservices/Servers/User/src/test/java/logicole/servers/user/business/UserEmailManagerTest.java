package logicole.servers.user.business;

import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.*;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.FileUtil;
import logicole.common.servers.business.RequestData;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.Date;

import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserEmailManagerTest {

    @InjectMocks
    @Spy
    private UserEmailManager spy;

    @Mock
    private FileUtil fileUtil;
    @Mock
    private ConfigurationManager configurationManager;
    @Mock
    RequestData requestData;
    @Mock
    protected ILogger logger;

    private static final String NAME = "@NAME";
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

    static final String ACCEPT_TEMPLATE_FILE_NAME = "AcceptInvitation.html";
    static final String ACCEPT_TEMPLATE = "@NAME @LINKURL @EXPIRE";
    static final String PKIDN_UPDATE_NOTIFICATION_FILE_NAME = "PkiDnUpdateNotification.html";
    static final String PKIDN_UPDATE_NOTIFICATION_FILE_NAME_TEMPLATE = NAME + " " + TEMPLATE_VAR_LC_URL + " " + TEMPLATE_VAR_EXPIRE;
    static final String PKIDN_UPDATE_SUCCESS_NOTIFICATION_FILE_NAME = "PkiDnUpdateSuccessNotification.html";
    static final String PKIDN_UPDATE_SUCCESS_NOTIFICATION_FILE_NAME_TEMPLATE = NAME;
    static final String PKIDN_CANCEL_SUCCESS_NOTIFICATION_FILE_NAME = "PkiDnCancelSuccessNotification.html";
    static final String PKIDN_CANCEL_SUCCESS_NOTIFICATION_FILE_NAME_TEMPLATE = NAME;

    static final String INVITATION_UPDATE_TEMPLATE_FILE_NAME = "InvitationUpdate.html";
    static final String INVITATION_ACTIVATED_TEMPLATE_FILE_NAME = "ActivatedInvitation.html";
    static final String INVITATION_DENIED_TEMPLATE_FILE_NAME = "DeniedInvitation.html";
    static final String INVITATION_APPROVED_TEMPLATE_FILE_NAME = "ApprovedInvitation.html";
    static final String INVITATION_DENIED_TEMPLATE_FILE_NAME_TEMPLATE = TEMPLATE_VAR_DENIED_BY + " " + TEMPLATE_VAR_DENIED_ON + " " + TEMPLATE_VAR_REASON;

    static final String TEMPLATE_VAR_GROUP_INVITE_INSTRUCTIONS = "@GROUP_INVITE_INSTRUCTIONS";
    static final String TEMPLATE_VAR_DATE_OF_ACTION = "@DATE_OF_ACTION";
    static final String TEMPLATE_VAR_USERS_NAME = "@USERS_NAME";
    static final String TEMPLATE_VAR_USERS_DECISION = "@USERS_DECISION";

    static final String INVITATION_UPDATE_TEMPLATE_FILE_NAME_TEMPLATE = TEMPLATE_VAR_GROUP_INVITE_INSTRUCTIONS + " " + TEMPLATE_VAR_DATE_OF_ACTION + " " + TEMPLATE_VAR_USERS_NAME;

    @Test
    public void validateEmailAddressTest() {

        String goodAddress1 = "abc@mail.mil";
        String goodAddress2 = "a@b.ce";

        String badAddress1 = "abc";
        String badAddress2 = "a@mail";
        String badAddress3 = "a.mil";
        String badAddress4 = "a@b.d";
        String badAddress5 = "a@b.d ";
        String badAddress6 = "a@mail .mil";
        String badAddress7 = " ";
        String badAddress8 = null;

        assertTrue(spy.validateEmailAddress(goodAddress1));
        assertTrue(spy.validateEmailAddress(goodAddress2));

        assertFalse(spy.validateEmailAddress(badAddress1));
        assertFalse(spy.validateEmailAddress(badAddress2));
        assertFalse(spy.validateEmailAddress(badAddress3));
        assertFalse(spy.validateEmailAddress(badAddress4));
        assertFalse(spy.validateEmailAddress(badAddress5));
        assertFalse(spy.validateEmailAddress(badAddress6));
        assertFalse(spy.validateEmailAddress(badAddress7));
        assertFalse(spy.validateEmailAddress(badAddress8));
    }

    @Test
    public void buildSingleInvitationEmailTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.invitation = new Invitation();
        profile.invitation.expirationDate = new Date();
        String invitationStatus = "invitationStatus";
        String invitationURL = "invitationURL";

        when(fileUtil.getClasspathFileString(ACCEPT_TEMPLATE_FILE_NAME)).thenReturn(ACCEPT_TEMPLATE);
        EmailMessage message = spy.buildSingleInvitationEmail(profile, invitationStatus, invitationURL);
        Assert.assertNotNull(message);
    }

    @Test(expected = ApplicationException.class)
    public void buildSingleInvitationEmailNoTemplateTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "firstName";
        profile.lastName = "lastName";
        profile.invitation = new Invitation();
        profile.invitation.expirationDate = new Date();
        String invitationStatus = "invitationStatus";
        String invitationURL = "invitationURL";

        when(fileUtil.getClasspathFileString(ACCEPT_TEMPLATE_FILE_NAME)).thenThrow(new IOException());
        EmailMessage message = spy.buildSingleInvitationEmail(profile, invitationStatus, invitationURL);
    }

    @Test
    public void buildUpdateEmailNotificationActiveTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.invitation = new Invitation();
        profile.pkiDnUpdate = new PkiDnUpdate();
        profile.pkiDnUpdate.expirationDate = new Date();
        String userEmail = "userEmail";
        String resetId = "resetId";
        EPkiDnUpdateStatus updateStatus = EPkiDnUpdateStatus.ACTIVE;

        when(fileUtil.getClasspathFileString(PKIDN_UPDATE_NOTIFICATION_FILE_NAME)).thenReturn(PKIDN_UPDATE_NOTIFICATION_FILE_NAME_TEMPLATE);
        when(configurationManager.getPkiDnUpdateURL()).thenReturn("https://localhost//url");
        EmailMessage message = spy.buildUpdateEmailNotification(profile, userEmail, resetId, updateStatus);
        Assert.assertNotNull(message);
    }

    @Test
    public void buildUpdateEmailNotificationCompletedTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.invitation = new Invitation();
        profile.pkiDnUpdate = new PkiDnUpdate();
        profile.pkiDnUpdate.expirationDate = new Date();
        String userEmail = "userEmail";
        String resetId = "resetId";
        EPkiDnUpdateStatus updateStatus = EPkiDnUpdateStatus.COMPLETED;

        when(fileUtil.getClasspathFileString(PKIDN_UPDATE_SUCCESS_NOTIFICATION_FILE_NAME)).thenReturn(PKIDN_UPDATE_SUCCESS_NOTIFICATION_FILE_NAME_TEMPLATE);
        EmailMessage message = spy.buildUpdateEmailNotification(profile, userEmail, resetId, updateStatus);
        Assert.assertNotNull(message);
    }

    @Test
    public void buildUpdateEmailNotificationCancelledTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.invitation = new Invitation();
        profile.pkiDnUpdate = new PkiDnUpdate();
        profile.pkiDnUpdate.expirationDate = new Date();
        String userEmail = "userEmail";
        String resetId = "resetId";
        EPkiDnUpdateStatus updateStatus = EPkiDnUpdateStatus.CANCELLED;

        when(fileUtil.getClasspathFileString(PKIDN_CANCEL_SUCCESS_NOTIFICATION_FILE_NAME)).thenReturn(PKIDN_CANCEL_SUCCESS_NOTIFICATION_FILE_NAME_TEMPLATE);
        EmailMessage message = spy.buildUpdateEmailNotification(profile, userEmail, resetId, updateStatus);
        Assert.assertNotNull(message);
    }

    @Test(expected = ApplicationException.class)
    public void buildUserInvitationDecisionInvalidProfileInputTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "";

        UserProfile managerProfile = new UserProfile();
        EmailMessage message = spy.buildUserInvitationDecision(profile, managerProfile, true);
        Assert.assertNotNull(message);
    }

    @Test(expected = ApplicationException.class)
    public void buildUserInvitationDecisionTemplateFileNotFoundTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.profileName = "profileName";
        profile.managedByNodeRef = new OrganizationRef();
        profile.managedByNodeRef.name = "managedByNodeRefName";
        profile.email = "email";

        profile.invitation = new Invitation();
        profile.invitation.status = "invitationStatus";

        UserProfile managerProfile = new UserProfile();
        managerProfile.firstName = "managerFirstName";
        managerProfile.lastName = "managerLastName";

        profile.pkiDnUpdate = new PkiDnUpdate();
        profile.pkiDnUpdate.expirationDate = new Date();
        String userEmail = "userEmail";
        String resetId = "resetId";
        EPkiDnUpdateStatus updateStatus = EPkiDnUpdateStatus.CANCELLED;

        getCurrentUser();

        when(fileUtil.getClasspathFileString(INVITATION_UPDATE_TEMPLATE_FILE_NAME)).thenThrow(new IOException());
        EmailMessage message = spy.buildUserInvitationDecision(profile, managerProfile, true);
    }

    @Test
    public void buildUserInvitationDecisionSingleTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.profileName = "profileName";
        profile.managedByNodeRef = new OrganizationRef();
        profile.managedByNodeRef.name = "managedByNodeRefName";
        profile.email = "email";

        profile.invitation = new Invitation();
        profile.invitation.status = "invitationStatus";

        UserProfile managerProfile = new UserProfile();
        managerProfile.firstName = "managerFirstName";
        managerProfile.lastName = "managerLastName";

        profile.pkiDnUpdate = new PkiDnUpdate();
        profile.pkiDnUpdate.expirationDate = new Date();
        String userEmail = "userEmail";
        String resetId = "resetId";
        EPkiDnUpdateStatus updateStatus = EPkiDnUpdateStatus.CANCELLED;

        getCurrentUser();

        when(fileUtil.getClasspathFileString(INVITATION_UPDATE_TEMPLATE_FILE_NAME)).thenReturn(INVITATION_UPDATE_TEMPLATE_FILE_NAME_TEMPLATE);
        EmailMessage message = spy.buildUserInvitationDecision(profile, managerProfile, true);
        Assert.assertNotNull(message);
    }

    @Test
    public void buildUserInvitationDecisionGroupTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.profileName = "profileName";
        profile.managedByNodeRef = new OrganizationRef();
        profile.managedByNodeRef.name = "managedByNodeRefName";
        profile.email = "email";

        profile.invitation = new Invitation();
        profile.invitation.status = "User Accepted";

        UserProfile managerProfile = new UserProfile();
        managerProfile.firstName = "managerFirstName";
        managerProfile.lastName = "managerLastName";

        profile.pkiDnUpdate = new PkiDnUpdate();
        profile.pkiDnUpdate.expirationDate = new Date();
        String userEmail = "userEmail";
        String resetId = "resetId";
        EPkiDnUpdateStatus updateStatus = EPkiDnUpdateStatus.CANCELLED;

        getCurrentUser();

        when(fileUtil.getClasspathFileString(INVITATION_UPDATE_TEMPLATE_FILE_NAME)).thenReturn(INVITATION_UPDATE_TEMPLATE_FILE_NAME_TEMPLATE);
        EmailMessage message = spy.buildUserInvitationDecision(profile, managerProfile, false);
        Assert.assertNotNull(message);
    }

    @Test
    public void notifyOfManagerActivatedProfileTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.profileName = "profileName";
        profile.managedByNodeRef = new OrganizationRef();
        profile.managedByNodeRef.name = "managedByNodeRefName";
        profile.email = "email";
        profile.profileExpirationDate = new Date();

        profile.invitation = new Invitation();
        profile.invitation.status = "Manager Accepted";

        getCurrentUser();

        when(fileUtil.getClasspathFileString(INVITATION_ACTIVATED_TEMPLATE_FILE_NAME)).thenReturn(INVITATION_UPDATE_TEMPLATE_FILE_NAME_TEMPLATE);
        when(configurationManager.getAppBaseUrl()).thenReturn("https://localhost//");
        EmailMessage message = spy.notifyOfManagerActivatedProfile(profile);
        Assert.assertNotNull(message);
    }

    @Test
    public void notifyOfManagerDeclinedInvitationTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.profileName = "profileName";
        profile.managedByNodeRef = new OrganizationRef();
        profile.managedByNodeRef.name = "managedByNodeRefName";
        profile.email = "email";
        profile.profileExpirationDate = new Date();
        profile.invitation = new Invitation();
        profile.invitation.status = "Manager Declined";
        profile.invitation.deniedReason = "deniedReason";

        getCurrentUser();

        when(fileUtil.getClasspathFileString(INVITATION_DENIED_TEMPLATE_FILE_NAME)).thenReturn(INVITATION_DENIED_TEMPLATE_FILE_NAME_TEMPLATE);
        when(configurationManager.getAppBaseUrl()).thenReturn("https://localhost//");
        EmailMessage message = spy.notifyOfManagerDeclinedInvitation(profile);
        Assert.assertNotNull(message);
    }

    @Test
    public void notifyOfManagerApprovedInvitationTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.profileName = "profileName";
        profile.managedByNodeRef = new OrganizationRef();
        profile.managedByNodeRef.name = "managedByNodeRefName";
        profile.email = "email";
        profile.profileExpirationDate = new Date();
        profile.invitation = new Invitation();
        profile.invitation.status = "Manager Accepted";
        profile.invitation.deniedReason = "";

        getCurrentUser();

        when(fileUtil.getClasspathFileString(INVITATION_APPROVED_TEMPLATE_FILE_NAME)).thenReturn(INVITATION_APPROVED_TEMPLATE_FILE_NAME);
        when(configurationManager.getAppBaseUrl()).thenReturn("https://localhost//");
        EmailMessage message = spy.notifyOfManagerApprovedInvitation(profile);
        Assert.assertNotNull(message);
    }

    @Test(expected = ApplicationException.class)
    public void notifyOfManagerApprovedInvitationNoTemplateTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.profileName = "profileName";
        profile.managedByNodeRef = new OrganizationRef();
        profile.managedByNodeRef.name = "managedByNodeRefName";
        profile.email = "email";
        profile.profileExpirationDate = new Date();
        profile.invitation = new Invitation();
        profile.invitation.status = "Manager Accepted";
        profile.invitation.deniedReason = "";

        getCurrentUser();

        when(fileUtil.getClasspathFileString(INVITATION_APPROVED_TEMPLATE_FILE_NAME)).thenThrow(new IOException());
        EmailMessage message = spy.notifyOfManagerApprovedInvitation(profile);
        Assert.assertNotNull(message);
    }

    @Test
    public void notifyOfPkiDnUpdateActiveTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.profileName = "profileName";
        profile.managedByNodeRef = new OrganizationRef();
        profile.managedByNodeRef.name = "managedByNodeRefName";
        profile.email = "email";
        profile.profileExpirationDate = new Date();
        profile.invitation = new Invitation();
        profile.invitation.status = "Manager Accepted";
        profile.invitation.deniedReason = "";
        profile.pkiDnUpdate.expirationDate = new Date();
        String resetId = "resetId";

        getCurrentUser();

        when(fileUtil.getClasspathFileString(PKIDN_UPDATE_NOTIFICATION_FILE_NAME)).thenReturn(PKIDN_UPDATE_NOTIFICATION_FILE_NAME);
        when(configurationManager.getPkiDnUpdateURL()).thenReturn("https://localhost//url");
        EmailMessage message = spy.notifyOfPkiDnUpdate(profile, resetId, EPkiDnUpdateStatus.ACTIVE);
        Assert.assertNotNull(message);
    }

    @Test
    public void notifyOfPkiDnUpdateCompletedTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.profileName = "profileName";
        profile.managedByNodeRef = new OrganizationRef();
        profile.managedByNodeRef.name = "managedByNodeRefName";
        profile.email = "email";
        profile.profileExpirationDate = new Date();
        profile.invitation = new Invitation();
        profile.invitation.status = "Manager Accepted";
        profile.invitation.deniedReason = "";
        profile.pkiDnUpdate.expirationDate = new Date();
        String resetId = "resetId";

        getCurrentUser();

        EmailMessage message = spy.notifyOfPkiDnUpdate(profile, resetId, EPkiDnUpdateStatus.COMPLETED);
        Assert.assertNotNull(message);
    }

    @Test
    public void notifyOfPkiDnUpdateCancelledTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.profileName = "profileName";
        profile.managedByNodeRef = new OrganizationRef();
        profile.managedByNodeRef.name = "managedByNodeRefName";
        profile.email = "email";
        profile.profileExpirationDate = new Date();
        profile.invitation = new Invitation();
        profile.invitation.status = "Manager Accepted";
        profile.invitation.deniedReason = "";
        profile.pkiDnUpdate.expirationDate = new Date();
        String resetId = "resetId";

        getCurrentUser();

        EmailMessage message = spy.notifyOfPkiDnUpdate(profile, resetId, EPkiDnUpdateStatus.CANCELLED);
        Assert.assertNotNull(message);
    }


    @Test(expected = ApplicationException.class)
    public void notifyOfPkiDnUpdateInvalidValueTest() throws IOException, ApplicationException {
        UserProfile profile = new UserProfile();
        profile.firstName = "FirstName";
        profile.lastName = "LastName";
        profile.profileName = "profileName";
        profile.managedByNodeRef = new OrganizationRef();
        profile.managedByNodeRef.name = "managedByNodeRefName";
        profile.email = "email";
        profile.profileExpirationDate = new Date();
        profile.invitation = new Invitation();
        profile.invitation.status = "Manager Accepted";
        profile.invitation.deniedReason = "";
        profile.pkiDnUpdate.expirationDate = new Date();
        String resetId = "resetId";

        getCurrentUser();

        EmailMessage message = spy.notifyOfPkiDnUpdate(profile, resetId, null);
    }
    private void getCurrentUser() {
        String pkiDn = "pkiDn";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "UserEmailManagerTest, User";
        currentUserBtRef.id = "3333333333";
        currentUserBtRef.pkiDn = pkiDn;
        UserProfile foundUserProfile = new UserProfile();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

    }
}
