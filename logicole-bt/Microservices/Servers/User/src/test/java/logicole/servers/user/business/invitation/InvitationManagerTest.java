package logicole.servers.user.business.invitation;

import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.ENodeScope;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.user.AdminProfileUpdate;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.EInvitationStatus;
import logicole.common.datamodels.user.EInvitationType;
import logicole.common.datamodels.user.EUserStatus;
import logicole.common.datamodels.user.GroupInvitation;
import logicole.common.datamodels.user.GroupInvitationProfileTableData;
import logicole.common.datamodels.user.Invitation;
import logicole.common.datamodels.user.InvitationDashboardInfo;
import logicole.common.datamodels.user.PhoneNumber;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.UserProfileTemplate;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateFormat;
import logicole.servers.user.business.CurrentUserManager;
import logicole.servers.user.business.InvitationManager;
import logicole.servers.user.business.RoleUtil;
import logicole.servers.user.business.UserConfigurationManager;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static logicole.common.datamodels.user.RoleConstants.AUTHORIZED_ROLE_ID;
import static logicole.common.datamodels.user.RoleConstants.PRE_ACCESS_ROLE_ID;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class InvitationManagerTest extends BaseInvitationManagmentTest {
    @Mock
    UserConfigurationManager userConfigurationManager;
    @InjectMocks
    @Spy
    private InvitationManager invitationManager;
    @InjectMocks
    @Spy
    private CurrentUserManager currentUserManager;
    @Mock
    private RoleUtil roleUtil;

    @Test(expected = NullPointerException.class)
    public void approveInvitationByManagerTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        UserProfile updatedProfile = invitationManagerSpy.approveInvitationByManager(userProfile);
    }

    @Test
    public void approveInvitationByManagerWithRolRefsTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        UserProfile userProfile = new UserProfile();
        userProfile.roleRefs = new ArrayList<>();
        RoleRef roleRef = new RoleRef();
        roleRef.id = AUTHORIZED_ROLE_ID;
        userProfile.roleRefs.add(roleRef);
        userProfile.invitation = new Invitation();
        userProfile.pkiDn = "pkiDn";
        when(roleManager.isRoleRefFound(AUTHORIZED_ROLE_ID, userProfile.roleRefs)).thenReturn(true);
        UserProfile updatedProfile = invitationManagerSpy.approveInvitationByManager(userProfile);
    }

    @Test
    public void approveInvitationByManagerWithoutRolRefsTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        UserProfile userProfile = new UserProfile();
        userProfile.roleRefs = new ArrayList<>();
        userProfile.invitation = new Invitation();
        userProfile.pkiDn = "pkiDn";
        when(roleManager.isRoleRefFound(AUTHORIZED_ROLE_ID, userProfile.roleRefs)).thenReturn(false);
        UserProfile updatedProfile = invitationManagerSpy.approveInvitationByManager(userProfile);
    }

    @Test
    public void getGroupInvitationCountsTest() {
        String invitationId = "inv";
        EUserStatus userProfileStatus = EUserStatus.ACTIVE;
        Integer integer = 0;
        Assert.assertEquals(integer, invitationManagerSpy.getGroupInvitationCounts(invitationId, userProfileStatus));
    }

    @Test
    public void getProfilesByGroupInvitationIdTest() {
        String groupInvitationId = "group";
        Invitation invitation = new Invitation();
        OrganizationRef organizationRef = new OrganizationRef();
        String status = "ACTIVE";
        userProfileDO.invitation = invitation;
        userProfileDO.invitation.status = status;
        userProfileDO.managedByNodeRef = organizationRef;
        userProfileDO.managedByNodeRef.name = status;
        userProfileDO.pkiDn = "pkiDn1,pkiDn2";
        List<UserProfile> userP = new ArrayList<>();
        List<GroupInvitationProfileTableData> groupInvitationProfileTableData;
        userP.add(userProfileDO);
        when(userProfileDO.getId()).thenReturn("group");
        when(userDao.getAllProfilesByInvitationId(groupInvitationId)).thenReturn(userP);
        groupInvitationProfileTableData = invitationManagerSpy.getProfilesByGroupInvitationId(groupInvitationId);
        Assert.assertEquals(1, groupInvitationProfileTableData.size());
        verify(userDao).getAllProfilesByInvitationId(groupInvitationId);
    }

    @Test
    public void getProfileByInvitationIdTest() {
        String invitationId = "user";
        Invitation invitation = new Invitation();
        OrganizationRef organizationRef = new OrganizationRef();
        String status = "ACTIVE";
        userProfileDO.invitation = invitation;
        userProfileDO.invitation.status = status;
        userProfileDO.managedByNodeRef = organizationRef;
        userProfileDO.managedByNodeRef.name = status;
        userProfileDO.pkiDn = "pkiDn1";
        when(userDao.getUserByInvitationId(invitationId)).thenReturn(userProfileDO);
        userProfile = invitationManagerSpy.getProfileByInvitationId(invitationId);
        verify(userDao).getUserByInvitationId(invitationId);
    }

    @Test
    public void updateGroupInvitationTest() throws ApplicationException {
        GroupInvitation groupinv = mock(GroupInvitation.class);
        GroupInvitation updatedGroupinv = new GroupInvitation();
        updatedGroupinv.userProfileTemplate = new UserProfileTemplate();
        updatedGroupinv.userProfileTemplate.roleRefs = new ArrayList<>();
        OrganizationTypeRef nodeTypeRef = new OrganizationTypeRef();
        nodeTypeRef.id = "1234";
        updatedGroupinv.setId("5c54b58a7ab0c73f8c41cbcc");
        updatedGroupinv.userProfileTemplate.nodeTypeRef = nodeTypeRef;

        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "5c54b58a7ab0c73f8c41cbcd";
        currentUserBtRef.pkiDn = "pkiDn";
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        UserProfile userProfileDO = mock(UserProfile.class);
        userProfileDO.setId("5c54b58a7ab0c73f8c41cbcd");
        userProfileDO.isAllAssignableRoles = true;
        when(userDao.findById("5c54b58a7ab0c73f8c41cbcd")).thenReturn(userProfileDO);

        doReturn("FullName").when(invitationManagerSpy).getFullName();
        when(groupInvitationDao.findById("5c54b58a7ab0c73f8c41cbcc")).thenReturn(updatedGroupinv);
        invitationManagerSpy.updateGroupInvitation(false, updatedGroupinv);
        Assert.assertEquals(groupinv.name, updatedGroupinv.name);
    }

    @Test
    public void createInvitationTest() {
        GroupInvitation groupInvitation = mock(GroupInvitation.class);
        UserProfileTemplate userProfileTemplate = new UserProfileTemplate();
        groupInvitation.userProfileTemplate = userProfileTemplate;

        List<RoleRef> roleRefs = new ArrayList<>();
        userProfileTemplate.roleRefs = roleRefs;
        groupInvitation.userProfileTemplate.roleRefs = roleRefs;
        GroupInvitation newGroupInvitation = mock(GroupInvitation.class);
        newGroupInvitation.userProfileTemplate = userProfileTemplate;
        newGroupInvitation.userProfileTemplate.roleRefs = roleRefs;

        Assert.assertEquals(groupInvitation.userProfileTemplate, newGroupInvitation.userProfileTemplate);
        Assert.assertEquals(groupInvitation.getId(), newGroupInvitation.getId());
    }

    @Test
    public void createInvitationNoRoleRefsTest() throws ApplicationException {
        GroupInvitation groupInvitation = mock(GroupInvitation.class);
        UserProfileTemplate userProfileTemplate = new UserProfileTemplate();
        groupInvitation.userProfileTemplate = userProfileTemplate;
        OrganizationTypeRef nodeTypeRef = new OrganizationTypeRef();
        List<OrganizationRef> scopeNodeRefs = new ArrayList<>();
        OrganizationRef scopeNodeRef = new OrganizationRef();

        groupInvitation.name = "New Group Invitation";
        groupInvitation.reason = "Test";
        userProfileTemplate.profileExpirationDate = new Date();
        userProfileTemplate.profileExpirationDate = new Date();
        nodeTypeRef.id = "5dd5a1d76dbc5ca964512345";
        nodeTypeRef.name = "Root";
        nodeTypeRef.level = 1;
        scopeNodeRef.name = "Test Org";
        scopeNodeRef.nodeIdentifier = "identifier";
        scopeNodeRef.ancestry = "12345";
        scopeNodeRefs.add(scopeNodeRef);

        groupInvitation.userProfileTemplate = userProfileTemplate;
        groupInvitation.userProfileTemplate.nodeTypeRef = nodeTypeRef;
        groupInvitation.userProfileTemplate.scopeNodeRefs = scopeNodeRefs;

        List<RoleRef> roleRefs = new ArrayList<>();
        userProfileTemplate.roleRefs = roleRefs;
        groupInvitation.userProfileTemplate.roleRefs = roleRefs;

        GroupInvitation newGroupInvitation = mock(GroupInvitation.class);
        newGroupInvitation.userProfileTemplate = userProfileTemplate;
        newGroupInvitation.userProfileTemplate.roleRefs = roleRefs;

        Assert.assertEquals(groupInvitation.userProfileTemplate, newGroupInvitation.userProfileTemplate);
        Assert.assertEquals(groupInvitation.getId(), newGroupInvitation.getId());
        invitationManagerSpy.createInvitation(groupInvitation);

    }

    @Test
    public void createInvitationNotFoundTest() throws ApplicationException {
        // GroupInvitation groupInvitation = new GroupInvitation();
        GroupInvitation groupInvitation = mock(GroupInvitation.class);
        UserProfileTemplate userProfileTemplate = mock(UserProfileTemplate.class);
        OrganizationTypeRef nodeTypeRef = new OrganizationTypeRef();
        List<OrganizationRef> scopeNodeRefs = new ArrayList<>();
        OrganizationRef scopeNodeRef = new OrganizationRef();

        groupInvitation.name = "New Group Invitation";
        groupInvitation.reason = "Test";
        userProfileTemplate.profileExpirationDate = new Date();
        userProfileTemplate.profileExpirationDate = new Date();
        nodeTypeRef.id = "5dd5a1d76dbc5ca964512345";
        nodeTypeRef.name = "Root";
        nodeTypeRef.level = 1;
        scopeNodeRef.name = "Test Org";
        scopeNodeRef.nodeIdentifier = "identifier";
        scopeNodeRef.ancestry = "12345";
        scopeNodeRefs.add(scopeNodeRef);

        groupInvitation.userProfileTemplate = userProfileTemplate;
        groupInvitation.userProfileTemplate.nodeTypeRef = nodeTypeRef;
        groupInvitation.userProfileTemplate.scopeNodeRefs = scopeNodeRefs;
        List<RoleRef> roleRefs = new ArrayList<>();
        userProfileTemplate.roleRefs = roleRefs;
        when(roleManager.isRoleRefFound(PRE_ACCESS_ROLE_ID, roleRefs)).thenReturn(true);
        GroupInvitation newGroupInvitation = mock(GroupInvitation.class);
        when(groupInvitationDao.insert(groupInvitation)).thenReturn(newGroupInvitation);

        invitationManagerSpy.createInvitation(groupInvitation);

        Assert.assertNotEquals(groupInvitation.userProfileTemplate, newGroupInvitation.userProfileTemplate);
        Assert.assertEquals(groupInvitation.getId(), newGroupInvitation.getId());
        verify(roleManager).isRoleRefFound(PRE_ACCESS_ROLE_ID, roleRefs);
        verify(roleManager, times(0)).getPreAccessRoleRef();
        verify(groupInvitationDao).insert(groupInvitation);
    }

    @Test
    public void denyGroupInvitationByUserTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String userProfileId = "userProfileId";
        UserProfile userProfileDO = mock(UserProfile.class);
        when(userDao.findById(userProfileId)).thenReturn(userProfileDO);

        Invitation invitationDO = mock(Invitation.class);
        userProfileDO.invitation = invitationDO;
        userProfileDO.updatedBy = "Test, User";

        when(userDao.update(userProfileDO)).thenReturn(userProfileDO);

        Assert.assertTrue(invitationManagerSpy.denyGroupInvitationByUser(userProfileId));

        verify(userDao, times(1)).findById(userProfileId);
        Assert.assertNotNull(userProfileDO.invitation.deniedDate);
        Assert.assertEquals("User Declined", userProfileDO.invitation.status);
        Assert.assertEquals("DENIED", userProfileDO.userProfileStatus);
    }

    @Test
    public void denyGroupInvitationByManagerTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String userProfileId = "userProfileId";
        String reason = "reason";
        UserProfile userProfileDO = mock(UserProfile.class);
        when(userDao.findById(userProfileId)).thenReturn(userProfileDO);

        Invitation invitationDO = mock(Invitation.class);
        userProfileDO.invitation = invitationDO;
        userProfileDO.updatedBy = "Test, User";
        userProfileDO.pkiDn = "pkiDn";

        when(userDao.update(userProfileDO)).thenReturn(userProfileDO);

        invitationManagerSpy.denyGroupInvitationByManager(userProfileId, reason);

        verify(userDao, times(1)).findById(userProfileId);
        Assert.assertNotNull(userProfileDO.invitation.deniedDate);
        Assert.assertEquals(EInvitationStatus.MNG_DECLINED.toString(), userProfileDO.invitation.status);
        Assert.assertEquals("DENIED", userProfileDO.userProfileStatus);
        Assert.assertEquals(reason, userProfileDO.invitation.deniedReason);
    }


    @Test
    public void denySingleInvitationByAdminTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String invitationId = "invId";
        String reason = "test";
        UserProfile userProfileDO = mock(UserProfile.class);
        when(userDao.getUserByInvitationId(invitationId)).thenReturn(userProfileDO);

        Invitation invitationDO = mock(Invitation.class);
        userProfileDO.invitation = invitationDO;
        userProfileDO.updatedBy = "Test, User";
        userProfileDO.pkiDn = "pkiDn";

        when(userDao.update(userProfileDO)).thenReturn(userProfileDO);

        userProfile = invitationManagerSpy.denySingleInvitationByAdmin(invitationId, reason);

        Assert.assertNotNull(userProfileDO.invitation.deniedDate);
        Assert.assertEquals("Cancelled", userProfileDO.invitation.status);

        Assert.assertEquals("CANCELLED", userProfileDO.userProfileStatus);
    }


    @Test
    public void denySingleInvitationByUserTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String invitationId = "invId";
        UserProfile userProfileDO = mock(UserProfile.class);
        when(userDao.getUserByInvitationId(invitationId)).thenReturn(userProfileDO);

        Invitation invitationDO = mock(Invitation.class);
        userProfileDO.invitation = invitationDO;
        userProfileDO.updatedBy = "Test, User";

        when(userDao.update(userProfileDO)).thenReturn(userProfileDO);

        Assert.assertTrue(invitationManagerSpy.denySingleInvitationByUser(invitationId));

        Assert.assertNotNull(userProfileDO.invitation.deniedDate);
        Assert.assertEquals("User Declined", userProfileDO.invitation.status);
        Assert.assertEquals("REJECTED", userProfileDO.userProfileStatus);
        verify(userDao, times(1)).update(userProfileDO);
    }

    @Test
    public void getGroupInvitationByIdTest() {
        String invitationId = "invitationId";
        GroupInvitation groupDO = mock(GroupInvitation.class);
        when(groupInvitationDao.findById(invitationId)).thenReturn(groupDO);

        invitationManagerSpy.getGroupInvitation(invitationId);

        verify(groupInvitationDao, times(1)).findById(invitationId);
    }

    @Test
    public void getAllGroupInvitationsTest() {
        List<GroupInvitation> groupInvitations = new ArrayList<>();
        OrganizationRef orgRef = new OrganizationRef();
        when(groupInvitationDao.getAllGroupInvitations(orgRef)).thenReturn(groupInvitations);

        groupInvitations = invitationManagerSpy.getAllGroupInvitations(orgRef);

        verify(groupInvitationDao, times(1)).getAllGroupInvitations(orgRef);
    }

    @Test
    public void getGroupInvitationUrlTest() throws ApplicationException {
        String invitationId = "invId";
        String url = "url";
        doReturn(url).when(invitationManagerSpy).getInvitationUrl(invitationId, EInvitationType.GROUP.toString());

        invitationManagerSpy.getGroupInvitationUrl(invitationId);

        verify(invitationManagerSpy, times(1)).getInvitationUrl(invitationId, EInvitationType.GROUP.toString());
    }

    @Test
    public void resendInvitationTest() throws ApplicationException {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String invitationId = "invitationId";
        UserProfile userProfileDO = mock(UserProfile.class);
        when(userDao.getUserByInvitationId(invitationId)).thenReturn(userProfileDO);
        doReturn("URL").when(invitationManagerSpy).getInvitationUrl(invitationId, "SINGLE");

        Invitation invitationDO = mock(Invitation.class);
        userProfileDO.invitation = invitationDO;
        userProfileDO.updatedBy = "Test, User";
        userProfileDO.pkiDn = "pkiDn";

        when(userDao.update(userProfileDO)).thenReturn(userProfileDO);

        invitationManagerSpy.resendInvitation(invitationId);

        verify(userDao, times(1)).getUserByInvitationId(invitationId);
        Assert.assertNotNull(invitationDO.sentDate);
        Assert.assertEquals("PENDING", userProfileDO.userProfileStatus);

        verify(userDao, times(1)).update(userProfileDO);
        verify(userEmailManager).buildSingleInvitationEmail(userProfileDO, invitationDO.status, "URL");
    }

    @Test
    public void resendInvitationExceptionTest() throws ApplicationException {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String invitationId = "invitationId";
        UserProfile userProfileDO = mock(UserProfile.class);
        when(userDao.getUserByInvitationId(invitationId)).thenReturn(userProfileDO);
        doReturn("URL").when(invitationManagerSpy).getInvitationUrl(invitationId, "SINGLE");

        Invitation invitationDO = mock(Invitation.class);
        userProfileDO.invitation = invitationDO;
        userProfileDO.updatedBy = "Test, User";
        userProfileDO.pkiDn = "pkiDn";

        when(userEmailManager.buildSingleInvitationEmail(any(UserProfile.class), anyString(), anyString())).thenThrow(new ApplicationException("exception"));
        when(userDao.update(userProfileDO)).thenReturn(userProfileDO);

        invitationManagerSpy.resendInvitation(invitationId);

    }

    @Test
    public void updateProfileInvitationByAdminTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        AdminProfileUpdate profile = new AdminProfileUpdate();
        String id = "id";
        profile.id = id;
        Date expiration = new Date();
        profile.invitationExpiration = expiration;
        Invitation invitationDO = mock(Invitation.class);
        profileDo.invitation = invitationDO;
        profileDo.pkiDn = "pkiDn";
        UserProfile updated = mock(UserProfile.class);
        when(userDao.update(profileDo)).thenReturn(updated);

        when(userDao.findById(id)).thenReturn(profileDo);

        invitationManagerSpy.updateProfileInvitationByAdmin(profile);

        verify(userDao, times(1)).findById(id);
        verify(userDao, times(1)).update(profileDo);
    }

    @Test(expected = RuntimeException.class)
    public void acceptInvitationByPendingUserNomatchTest() throws ApplicationException {
        UserProfile userProfile = new UserProfile();

        invitationManagerSpy.acceptInvitationByPendingUser(userProfile);
    }

    @Test(expected = ApplicationException.class)
    public void acceptInvitationByPendingUserNotPendingTest() throws ApplicationException {
        UserProfile userProfile = new UserProfile();

        UserProfile persistedProfile = mock(UserProfile.class);
        persistedProfile.userProfileStatus = "";
        when(userDao.findById(null)).thenReturn(persistedProfile);

        invitationManagerSpy.acceptInvitationByPendingUser(userProfile);
    }

    @Test(expected = ApplicationException.class)
    public void acceptInvitationByPendingUserNullInvTest() throws ApplicationException {
        UserProfile userProfile = new UserProfile();

        UserProfile persistedProfile = mock(UserProfile.class);
        persistedProfile.userProfileStatus = EUserStatus.PENDING.toString();
        persistedProfile.invitation = null;
        when(userDao.findById(null)).thenReturn(persistedProfile);

        invitationManagerSpy.acceptInvitationByPendingUser(userProfile);
    }

    @Test(expected = ApplicationException.class)
    public void acceptInvitationByPendingUserExpiredPastInvTest() throws ApplicationException {
        UserProfile userProfile = new UserProfile();

        UserProfile persistedProfile = mock(UserProfile.class);
        persistedProfile.userProfileStatus = EUserStatus.PENDING.toString();
        Invitation invitationDO = mock(Invitation.class);
        persistedProfile.invitation = invitationDO;
        String strDate = "January 1, 2010";
        //DateFormat format = new SimpleDateFormat("MMMM d, yyyy", Locale.ENGLISH);
        EDateFormat format = EDateFormat.STRING_FORMAT;

        try {
            invitationDO.expirationDate = format.parse(strDate);
        } catch (ParseException pe) {
        }
        when(userDao.findById(null)).thenReturn(persistedProfile);
        when(dateUtil.isDateInPast(invitationDO.expirationDate)).thenReturn(true);

        invitationManagerSpy.acceptInvitationByPendingUser(userProfile);
    }

    @Test
    public void acceptInvitationByPendingUserRoleRefNotFoundTest() throws ApplicationException {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        UserProfile userProfile = new UserProfile();

        UserProfile persistedProfile = mock(UserProfile.class);
        persistedProfile.userProfileStatus = EUserStatus.PENDING.toString();
        Invitation invitationDO = mock(Invitation.class);
        persistedProfile.invitation = invitationDO;
        invitationDO.expirationDate = new Date();

        RoleRef roleRef = new RoleRef();
        roleRef.id = "roleRef";
        persistedProfile.roleRefs = new ArrayList<>();
        persistedProfile.roleRefs.add(roleRef);

        when(userDao.findById(null)).thenReturn(persistedProfile);
        when(dateUtil.isDateInPast(invitationDO.expirationDate)).thenReturn(false);
        when(roleManager.isRoleRefFound(AUTHORIZED_ROLE_ID, persistedProfile.roleRefs)).thenReturn(false);

        invitationManagerSpy.acceptInvitationByPendingUser(userProfile);
    }


    @Test(expected = RuntimeException.class)
    public void acceptInvitationByPendingUserRefNotfoundTest() throws ApplicationException {
        UserProfile userProfile = new UserProfile();
        String profileId = "profileId";

        UserProfile persistedProfile = mock(UserProfile.class);
        String userStatus = EUserStatus.PENDING.toString();
        persistedProfile.userProfileStatus = userStatus;
        Invitation invitationDO = mock(Invitation.class);
        persistedProfile.invitation = invitationDO;
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        Date expirationDate = cal.getTime();
        invitationDO.expirationDate = expirationDate;

        UserProfile profileDo = mock(UserProfile.class);
        String fn = "fn";
        profileDo.firstName = fn;
        String ln = "ln";
        profileDo.lastName = ln;
        List<PhoneNumber> phoneNumbers = new ArrayList<>();
        profileDo.phoneNumbers = phoneNumbers;
        List<RoleRef> persistedRoleRefs = new ArrayList<>();
        persistedProfile.roleRefs = persistedRoleRefs;

        UserProfile updatedProfile = mock(UserProfile.class);

        when(userProfile.getId()).thenReturn(profileId);
        when(userDao.findById(null)).thenReturn(persistedProfile);
        invitationManagerSpy.acceptInvitationByPendingUser(userProfile);

    }

    @Test
    public void getInvitationUrl2Test() throws ApplicationException {
        String invitationId = "invId";
        String url = "http://misc.mil";
        String invitationType = EInvitationType.GROUP.toString();
        when(configurationManager.getGroupMailInviteURL()).thenReturn(url);

        invitationManagerSpy.getInvitationUrl(invitationId, invitationType);

        verify(configurationManager, times(1)).getGroupMailInviteURL();
        verify(configurationManager, times(0)).getMailInviteURL();
    }

    @Test
    public void getInvitationUrl2SingleTest() throws ApplicationException {
        String invitationId = "invId";
        String url = "http://misc.mil";
        String invitationType = EInvitationType.SINGLE.toString();
        when(configurationManager.getMailInviteURL()).thenReturn(url);

        invitationManagerSpy.getInvitationUrl(invitationId, invitationType);

        verify(configurationManager, times(0)).getGroupMailInviteURL();
        verify(configurationManager, times(1)).getMailInviteURL();
    }

    @Test
    public void getInvitationUrlExceptionTest() throws ApplicationException {
        String invitationId = "invId";
        String url = "http:/\\??()/misc.mil";
        String invitationType = EInvitationType.GROUP.toString();
        when(configurationManager.getGroupMailInviteURL()).thenReturn(url);

        invitationManagerSpy.getInvitationUrl(invitationId, invitationType);

        verify(configurationManager, times(1)).getGroupMailInviteURL();
        verify(configurationManager, times(0)).getMailInviteURL();
    }

    @Test
    public void getGroupInvitationsManagedAboveTest() {
        String nodeTypeId = "ntid";
        String nodeId = "nid";
        List<GroupInvitation> groupInvitations = new ArrayList<>();
        when(groupInvitationDao.findAtLevelAndNotManagedHere(nodeTypeId, nodeId)).thenReturn(groupInvitations);
        GroupInvitation profileDO = mock(GroupInvitation.class);
        groupInvitations.add(profileDO);
        UserProfileTemplate profileTemplate = mock(UserProfileTemplate.class);
        profileDO.userProfileTemplate = profileTemplate;
        OrganizationTypeRef organizationTypeRef = mock(OrganizationTypeRef.class);
        profileTemplate.nodeTypeRef = organizationTypeRef;
        organizationTypeRef.id = "ntrid";
        profileTemplate.scopeNodeRefs = new ArrayList<>();
        List<OrganizationRef> nodeAccess = new ArrayList<>();
        OrganizationRef organizationRef1 = new OrganizationRef();
        OrganizationRef organizationRef2 = new OrganizationRef();
        nodeAccess.add(organizationRef1);
        nodeAccess.add(organizationRef2);

        organizationRef2.id = nodeId;
        doReturn(nodeId).when(invitationManagerSpy).getCurrentOrgId();
        doReturn(nodeTypeId).when(invitationManagerSpy).getOrgTypeId();

        List<GroupInvitation> result = invitationManagerSpy.getGroupInvitationsManagedAbove(nodeAccess);

        Assert.assertEquals(1, result.size());
        verify(groupInvitationDao, times(1)).findAtLevelAndNotManagedHere(nodeTypeId, nodeId);
    }

    @Test
    public void findAtLevelAndNotManagedHereTest() {
        String nodeTypeId = "ntid";
        String nodeId = "nid";
        List<GroupInvitation> groupInvitations = new ArrayList<>();
        when(groupInvitationDao.findAtLevelAndNotManagedHere(nodeTypeId, nodeId)).thenReturn(groupInvitations);

        List<GroupInvitation> result = invitationManagerSpy.findAtLevelAndNotManagedHere(nodeTypeId, nodeId);

        Assert.assertEquals(0, result.size());
        verify(groupInvitationDao, times(1)).findAtLevelAndNotManagedHere(nodeTypeId, nodeId);
    }

    @Test(expected = ApplicationException.class)
    public void acceptGroupInvitationByPendingUserExpiredPastInvTest() throws ApplicationException {
        UserProfile userProfile = new UserProfile();

        UserProfile persistedProfile = mock(UserProfile.class);
        persistedProfile.userProfileStatus = EUserStatus.PENDING.toString();
        Invitation invitationDO = mock(Invitation.class);
        persistedProfile.invitation = invitationDO;
        String strDate = "January 1, 2010";
        //DateFormat format = new SimpleDateFormat("MMMM d, yyyy", Locale.ENGLISH);
        EDateFormat format = EDateFormat.STRING_FORMAT;
        try {
            invitationDO.expirationDate = format.parse(strDate);
        } catch (ParseException pe) {
        }
        when(dateUtil.isDateInPast(invitationDO.expirationDate)).thenReturn(true);

        invitationManagerSpy.acceptGroupInvitationByPendingUser(persistedProfile);
    }

    @Test
    public void acceptGroupInvitationByPendingUserRoleRefNotFoundTest() throws ApplicationException {
        UserProfile userProfile = new UserProfile();

        UserProfile persistedProfile = mock(UserProfile.class);
        persistedProfile.userProfileStatus = EUserStatus.PENDING.toString();
        Invitation invitationDO = mock(Invitation.class);
        persistedProfile.invitation = invitationDO;
        invitationDO.expirationDate = new Date();

        RoleRef roleRef = new RoleRef();
        roleRef.id = "roleRef";
        persistedProfile.roleRefs = new ArrayList<>();
        persistedProfile.roleRefs.add(roleRef);

        when(dateUtil.isDateInPast(invitationDO.expirationDate)).thenReturn(false);
        when(roleManager.isRoleRefFound(AUTHORIZED_ROLE_ID, persistedProfile.roleRefs)).thenReturn(false);
        doReturn("FullName").when(invitationManagerSpy).getFullName();

        invitationManagerSpy.acceptGroupInvitationByPendingUser(persistedProfile);
    }

    @Test
    public void getProfileByGroupInvitationIdInsertTest() {
        String groupInvitationId = "groupInvitationId";
        String pkiDn = "pkiDn";
        GroupInvitation groupInvitation = new GroupInvitation();
        groupInvitation.expirationDate = new Date();
        groupInvitation.userProfileTemplate = new UserProfileTemplate();
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        currentUserBtRef.pkiDn = pkiDn;
        UserProfile newUserProfile = new UserProfile();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        when(userDao.findPendingOrActiveUserByGroupInvitationId(groupInvitationId, pkiDn)).thenReturn(null);
        when(groupInvitationDao.findById(groupInvitationId)).thenReturn(groupInvitation);

        userProfile = invitationManagerSpy.getProfileByGroupInvitationId(groupInvitationId);
    }

    @Test
    public void getProfileByGroupInvitationIdInsertExistingProfileTest() {
        String groupInvitationId = "groupInvitationId";
        String pkiDn = "pkiDn";
        GroupInvitation groupInvitation = new GroupInvitation();
        groupInvitation.expirationDate = new Date();
        groupInvitation.userProfileTemplate = new UserProfileTemplate();
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        currentUserBtRef.pkiDn = pkiDn;
        UserProfile existingUserProfile = new UserProfile();
        existingUserProfile.setId("59723d10c657cd24542a5b5b");
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        when(userDao.findPendingOrActiveUserByGroupInvitationId(groupInvitationId, pkiDn)).thenReturn(null);
        when(userDao.getPendingUserByGroupInvitationId(groupInvitationId, pkiDn)).thenReturn(existingUserProfile);
        when(groupInvitationDao.findById(groupInvitationId)).thenReturn(groupInvitation);

        userProfile = invitationManagerSpy.getProfileByGroupInvitationId(groupInvitationId);
    }

    @Test
    public void getProfileByGroupInvitationIdFoundTest() {
        String groupInvitationId = "groupInvitationId";
        String pkiDn = "pkiDn";
        GroupInvitation groupInvitation = new GroupInvitation();
        groupInvitation.expirationDate = new Date();
        groupInvitation.userProfileTemplate = new UserProfileTemplate();
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        currentUserBtRef.pkiDn = pkiDn;
        UserProfile newUserProfile = new UserProfile();
        UserProfile foundUserProfile = new UserProfile();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        when(userDao.findPendingOrActiveUserByGroupInvitationId(groupInvitationId, pkiDn)).thenReturn(foundUserProfile);

        userProfile = invitationManagerSpy.getProfileByGroupInvitationId(groupInvitationId);
    }

    @Test
    public void getProfileByGroupInvitationIdUpdateTest() {
        String groupInvitationId = "groupInvitationId";
        String pkiDn = "pkiDn";
        GroupInvitation groupInvitation = new GroupInvitation();
        groupInvitation.expirationDate = new Date();
        groupInvitation.userProfileTemplate = new UserProfileTemplate();
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        currentUserBtRef.pkiDn = pkiDn;
        UserProfile newUserProfile = new UserProfile();
        UserProfile foundUserProfile = new UserProfile();
        newUserProfile.setId("59723d10c657cd24542a5b5b");
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        when(userDao.findPendingOrActiveUserByGroupInvitationId(groupInvitationId, pkiDn)).thenReturn(foundUserProfile);

        userProfile = invitationManagerSpy.getProfileByGroupInvitationId(groupInvitationId);
    }

    @Test
    public void getProfileByGroupInvitationIdWithPendingCountTest() {
        String groupInvitationId = "groupInvitationId";
        String pkiDn = "pkiDn";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        currentUserBtRef.pkiDn = pkiDn;
        UserProfile foundUserProfile = new UserProfile();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        when(userDao.findPendingOrActiveUserByGroupInvitationId(groupInvitationId, pkiDn)).thenReturn(foundUserProfile);

        userProfile = invitationManagerSpy.getProfileByGroupInvitationId(groupInvitationId);
    }

    @Test(expected = ApplicationException.class)
    public void sendUserInvitationDecisionEmailNoUserProfileTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        boolean isSingleInvite = true;
        when(userDao.findById(userProfileId)).thenReturn(null);

        EmailMessage emailMessage = invitationManagerSpy.sendUserInvitationDecisionEmail(userProfileId, isSingleInvite);
    }

    @Test(expected = ApplicationException.class)
    public void sendUserInvitationDecisionEmailNoCreatedByIdTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        boolean isSingleInvite = true;
        UserProfile userProfile = new UserProfile();
        userProfile.createdById = null;
        when(userDao.findById(userProfileId)).thenReturn(userProfile);

        EmailMessage emailMessage = invitationManagerSpy.sendUserInvitationDecisionEmail(userProfileId, isSingleInvite);
    }

    @Test(expected = ApplicationException.class)
    public void sendUserInvitationDecisionEmailNoProfileTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        boolean isSingleInvite = true;
        UserProfile userProfile = new UserProfile();
        userProfile.createdById = "managerId";
        when(userDao.findById(userProfileId)).thenReturn(userProfile);
        when(userDao.findById("managerId")).thenReturn(null);

        EmailMessage emailMessage = invitationManagerSpy.sendUserInvitationDecisionEmail(userProfileId, isSingleInvite);
    }

    @Test(expected = ApplicationException.class)
    public void sendUserInvitationDecisionEmailInvitationExceptionTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        boolean isSingleInvite = true;
        EmailMessage emailMessage = new EmailMessage();
        UserProfile userProfile = new UserProfile();
        userProfile.createdById = "managerId";
        userProfile.firstName = null;
        userProfile.lastName = null;
        userProfile.invitation = null;
        UserProfile managerProfile = new UserProfile();
        managerProfile.firstName = null;
        managerProfile.lastName = null;
        when(userDao.findById(userProfileId)).thenReturn(userProfile);
        when(userDao.findById("managerId")).thenReturn(managerProfile);
        when(userEmailManager.buildUserInvitationDecision(userProfile, managerProfile, isSingleInvite)).thenThrow(new ApplicationException("exception"));

        emailMessage = invitationManagerSpy.sendUserInvitationDecisionEmail(userProfileId, isSingleInvite);
    }

    @Test
    public void sendUserInvitationDecisionEmailTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        boolean isSingleInvite = true;
        UserProfile userProfile = new UserProfile();
        userProfile.createdById = "managerId";
        UserProfile managerProfile = new UserProfile();
        when(userDao.findById(userProfileId)).thenReturn(userProfile);
        when(userDao.findById("managerId")).thenReturn(managerProfile);

        EmailMessage emailMessage = invitationManagerSpy.sendUserInvitationDecisionEmail(userProfileId, isSingleInvite);
    }

    @Test(expected = ApplicationException.class)
    public void sendActivatedByManagerEmailNoUserProfileTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        when(userDao.findById(userProfileId)).thenReturn(null);

        EmailMessage emailMessage = invitationManagerSpy.sendActivatedByManagerEmail(userProfileId);
    }

    @Test(expected = ApplicationException.class)
    public void sendActivatedByManagerEmailNotifyExceptionTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        UserProfile userProfile = new UserProfile();
        userProfile.firstName = null;
        userProfile.lastName = null;
        when(userDao.findById(userProfileId)).thenReturn(userProfile);
        when(userEmailManager.notifyOfManagerActivatedProfile(userProfile)).thenThrow(new ApplicationException("exception"));

        EmailMessage emailMessage = invitationManagerSpy.sendActivatedByManagerEmail(userProfileId);
    }

    @Test
    public void sendActivatedByManagerEmailTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        UserProfile userProfile = new UserProfile();
        userProfile.firstName = null;
        userProfile.lastName = null;
        when(userDao.findById(userProfileId)).thenReturn(userProfile);

        EmailMessage emailMessage = invitationManagerSpy.sendActivatedByManagerEmail(userProfileId);
    }

    @Test(expected = ApplicationException.class)
    public void sendManagerDeniedEmailNoUserProfileTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        when(userDao.findById(userProfileId)).thenReturn(null);

        EmailMessage emailMessage = invitationManagerSpy.sendManagerDeniedEmail(userProfileId);
    }

    @Test(expected = ApplicationException.class)
    public void sendManagerDeniedEmailNotifyExceptionTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        UserProfile userProfile = new UserProfile();
        userProfile.firstName = null;
        userProfile.lastName = null;
        when(userDao.findById(userProfileId)).thenReturn(userProfile);
        when(userEmailManager.notifyOfManagerDeclinedInvitation(userProfile)).thenThrow(new ApplicationException("exception"));

        EmailMessage emailMessage = invitationManagerSpy.sendManagerDeniedEmail(userProfileId);
    }

    @Test
    public void sendManagerDeniedEmailTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        UserProfile userProfile = new UserProfile();
        userProfile.firstName = null;
        userProfile.lastName = null;
        when(userDao.findById(userProfileId)).thenReturn(userProfile);

        EmailMessage emailMessage = invitationManagerSpy.sendManagerDeniedEmail(userProfileId);
    }

    @Test(expected = ApplicationException.class)
    public void sendManagerApprovedEmailNoUserProfileTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        when(userDao.findById(userProfileId)).thenReturn(null);

        EmailMessage emailMessage = invitationManagerSpy.sendManagerApprovedEmail(userProfileId);
    }

    @Test(expected = ApplicationException.class)
    public void sendManagerApprovedEmailNotifyExceptionTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        UserProfile userProfile = new UserProfile();
        userProfile.firstName = null;
        userProfile.lastName = null;
        when(userDao.findById(userProfileId)).thenReturn(userProfile);
        when(userEmailManager.notifyOfManagerApprovedInvitation(userProfile)).thenThrow(new ApplicationException("exception"));

        EmailMessage emailMessage = invitationManagerSpy.sendManagerApprovedEmail(userProfileId);
    }

    @Test
    public void sendManagerApprovedEmailTest() throws ApplicationException {
        String userProfileId = "userProfileId";
        UserProfile userProfile = new UserProfile();
        userProfile.firstName = null;
        userProfile.lastName = null;
        when(userDao.findById(userProfileId)).thenReturn(userProfile);

        EmailMessage emailMessage = invitationManagerSpy.sendManagerApprovedEmail(userProfileId);
    }

    @Test
    public void getCurrentOrgIdTest() {
        String currentOrgId = "currentOrgId";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        currentUserBtRef.currentOrgId = currentOrgId;
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String currOrg = invitationManagerSpy.getCurrentOrgId();
        Assert.assertEquals(currOrg, currentOrgId);
    }

    @Test
    public void getFullNameTest() {
        String fullName = "fullName";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        currentUserBtRef.fullName = fullName;
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String full = invitationManagerSpy.getFullName();
        Assert.assertEquals(full, fullName);
    }

    @Test
    public void getOrgTypeIdTest() {
        String orgTypeId = "orgTypeId";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        currentUserBtRef.orgTypeId = orgTypeId;
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String type = invitationManagerSpy.getOrgTypeId();
        Assert.assertEquals(type, orgTypeId);
    }

    @Test
    public void getInvitationDashboardStatsTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        UserProfile userProfile = new UserProfile();
        userProfile.currentNodeRef = new OrganizationRef();

        when(userDao.findById(currentUserBtRef.id)).thenReturn(userProfile);
        when(userDao.getCntUserProfilesWithProfileStatusAndInvitationStatus(any(OrganizationRef.class), any(ENodeScope.class), any(EUserStatus.class), anyString(), anyBoolean(), anyBoolean(), any(Date.class))).thenReturn(1);
        InvitationDashboardInfo dashInfo = invitationManagerSpy.getInvitationDashboardStats();
        Assert.assertEquals(dashInfo.expiredSingleInvitationProfiles, 1);
        Assert.assertEquals(dashInfo.pendingSingleInvitationProfiles, 1);
        Assert.assertEquals(dashInfo.expiredGroupInvitationProfiles, 1);
        Assert.assertEquals(dashInfo.pendingGroupInvitationProfiles, 2);
        Assert.assertEquals(dashInfo.declinedGroupInvitationProfiles, 2);
    }

//    @Test
//    public void getCurrentOrgIdTest() {
//        String currentId = "ntid";
//        CurrentUser currentUser = new CurrentUser();
//        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
//        currentUserBtRef.currentOrgId = "orgid";
//        when(invitationManager.getCurrentUser()).thenReturn(currentUserBtRef);
//        currentUserBT.getCurrentUser()
//        invitationManagerSpy.getCurrentOrgId();
//    }
}

