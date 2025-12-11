package logicole.servers.user.business.user;

import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.featureflag.FeatureFlagRef;
import logicole.common.datamodels.organization.ENodeScope;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.user.AdminProfileUpdate;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.ElementRef;
import logicole.common.datamodels.user.EndpointRef;
import logicole.common.datamodels.user.Invitation;
import logicole.common.datamodels.user.EInvitationStatus;
import logicole.common.datamodels.user.MyProfileUpdate;
import logicole.common.datamodels.user.Permission;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.PhoneNumber;
import logicole.common.datamodels.user.Role;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.StateRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.EUserStatus;
import logicole.common.datamodels.user.OrgFeatureFlag;
import logicole.common.datamodels.user.ProfileFeatureFlag;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.servers.user.business.UserManager;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserManagerTest extends BaseUserManagmentTest {
    @InjectMocks
    UserManager userManager;

    @Test
    public void getUsersForRoleId() {
        String roleId = "1";
        List<UserProfile> profileDOs = new ArrayList<>();
        when(userDao.getUsersForRoleId(roleId)).thenReturn(profileDOs);

        userManagerSpy.getUsersForRoleId(roleId);
    }

    @Test
    public void getUsersForNodeId() {
        String nodeId = "1";
        List<UserProfile> profileDOs = new ArrayList<>();
        when(userDao.getUsersForNodeId(nodeId)).thenReturn(profileDOs);

        userManagerSpy.getUsersForNodeId(nodeId);
    }

    @Test
    public void getCntActiveUserProfiles() {
        int days = 30;
        Integer returnCount = 1;

        getCurrentUser(false);

        doReturn(days).when(userConfigurationManager).getLoginLockDays();
        doReturn(days).when(userConfigurationManager).getLoginReLockDays();
        doReturn(returnCount).when(userDao).getCntActiveProfilesByPkiDn(currentUserPkiDn, "currentOrgId", days, days);

        Integer count = userManager.getCntActiveUserProfiles(currentUserPkiDn);
        Assert.assertEquals(returnCount.longValue(), count.longValue());

        String roleId = "roleId";
        List<UserProfile> returnedProfiles = new ArrayList<>();
        doReturn(returnedProfiles).when(userDao).findActiveProfilesWithRoleRef(roleId, currentUserCurrentOrgId, days, days, null);
        returnedProfiles = userManager.findActiveProfilesWithRoleRef(roleId, null);
        Assert.assertNotNull(returnedProfiles);
    }

    @Test
    public void getActiveUserProfiles() {
        List<UserProfile> profileDOs = new ArrayList<>();
        String pkiDn = "1";
        int days = 30;

        doReturn(days).when(userConfigurationManager).getLoginLockDays();
        doReturn(days).when(userConfigurationManager).getLoginReLockDays();
        doReturn(profileDOs).when(userDao).getActiveProfilesByPkiDn(any(String.class), any(String.class), anyInt(), anyInt());

        getCurrentUser(false);
        userManager.getActiveUserProfiles(pkiDn);
    }

    @Test
    public void deleteUserProfileTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String userProfileId = "id";
        String reason = "reason";
        profileDo.pkiDn = "pkiDn";
        when(userDao.findById(userProfileId)).thenReturn(profileDo);
        when(userDao.update(profileDo)).thenReturn(profileDo);
        doReturn("fullname").when(profileStatusManagerSpy).getFullName();

        profileStatusManagerSpy.deleteUserProfile(userProfileId, reason);

        verify(userDao).findById(userProfileId);
        verify(userDao).update(profileDo);
    }

    @Test
    public void batchUpdateProfileStatusTest() {
        List<UserProfile> profileDOs = new ArrayList<>();
        profileDOs.add(profileDo);
        profileStatusManager.batchUpdateProfileStatus(profileDOs);
    }

    @Test
    public void isProfileDeletedTest() {
        doReturn(true).when(profileDo).get_isDeleted();
        profileStatusManagerSpy.isProfileDeleted(profileDo);
        verify(profileDo).get_isDeleted();
    }

    @Test
    public void isProfileLockedTest() {
        Assert.assertFalse(profileStatusManager.isProfileLocked(profileDo));
    }

    @Test
    public void isProfilePendingTest() {
        profileDo.userProfileStatus = "PENDING";
        Assert.assertEquals(true, profileStatusManagerSpy.isProfilePending(profileDo));

        profileDo.userProfileStatus = "TEST";
        Assert.assertEquals(false, profileStatusManagerSpy.isProfilePending(profileDo));
    }

    @Test
    public void isProfileSuspendedTest() {
        profileStatusManager.isProfileSuspended(profileDo);
    }

    @Test
    public void generateStatusDescriptionTest() {
        List<String> statues = new ArrayList<>();
        statues.add("ACTIVE");
        Assert.assertEquals("Your profile is currently active.", profileStatusManagerSpy.generateStatusDescription(statues));

        List<String> statues2 = new ArrayList<>();
        statues2.add("Test");
        Assert.assertEquals("Your profile is currently Test Please contact your local Access Manager.", profileStatusManagerSpy.generateStatusDescription(statues2));
    }

    @Test
    public void logStatusesTest() {
        List<String> statuses = new ArrayList<>();
        statuses.add("test");
        profileStatusManagerSpy.logStatuses(statuses);
        verify(profileStatusManagerSpy).logStatuses(statuses);
    }

    @Test
    public void suspendUserProfileTest() {


        String userProfileId = "profileId";
        String reason = "reason";
        String status = EUserStatus.SUSPENDED.toString();

        Date currDate = new Date();

        long minusDaysMillis = TimeUnit.DAYS.toMillis(-5);
        long plusDaysMillis = TimeUnit.DAYS.toMillis(5);
        long currDateMillis = currDate.getTime();
        long startDateMills = currDateMillis + minusDaysMillis;
        long endDateMills = currDateMillis + plusDaysMillis;

        Date startDate = new Date(startDateMills);
        Date endDate = new Date(endDateMills);

        when(userDao.findById(userProfileId)).thenReturn(profileDo);
        doReturn("FullName").when(profileStatusManagerSpy).getFullName();
        profileStatusManagerSpy.suspendUserProfile(userProfileId, startDate, endDate);

        verify(userDao).findById(userProfileId);
        Assert.assertEquals(profileDo.lockStartDate, startDate);
        Assert.assertEquals(profileDo.lockEndDate, endDate);
        verify(userDao).update(profileDo);
    }

    @Test
    public void suspendUserProfileNullDatesTest() {


        String userProfileId = "profileId";

        Date currDate = new Date();

        when(userDao.findById(userProfileId)).thenReturn(profileDo);
        doReturn("FullName").when(profileStatusManagerSpy).getFullName();
        profileDo = profileStatusManagerSpy.suspendUserProfile(userProfileId, null, null);

        verify(userDao).findById(userProfileId);

        verify(userDao).update(profileDo);
    }

    @Test
    public void lockUserProfileTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String userProfileId = "profileId";
        Invitation invitation = new Invitation();
        invitation.status = EInvitationStatus.ACTIVE.toString();
        profileDo.invitation = invitation;
        profileDo.pkiDn = "pkiDn";

        when(userDao.findById(userProfileId)).thenReturn(profileDo);
        String status = EUserStatus.LOCKED.toString();
        doReturn("FullName").when(profileStatusManagerSpy).getFullName();
        profileStatusManagerSpy.lockUserProfile(userProfileId);

        verify(userDao).findById(userProfileId);
        Assert.assertNotNull(profileDo.lockStartDate);
        Assert.assertEquals(profileDo.userProfileStatus, status.toString());
        verify(userDao).update(profileDo);
    }

    @Test(expected = ApplicationException.class)
    public void lockUserProfileDeclinedInvitationTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String userProfileId = "profileId";
        Invitation invitation = new Invitation();
        invitation.status = EInvitationStatus.MNG_DECLINED.toString();
        profileDo.invitation = invitation;
        profileDo.pkiDn = "pkiDn";

        when(userDao.findById(userProfileId)).thenReturn(profileDo);
        profileStatusManagerSpy.lockUserProfile(userProfileId);
    }

    @Test
    public void unlockUserProfileTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String userProfileId = "profileId";
        Invitation invitation = new Invitation();
        invitation.status = EInvitationStatus.ACTIVE.toString();
        profileDo.invitation = invitation;
        profileDo.pkiDn = "pkiDn";
        when(userDao.findById(userProfileId)).thenReturn(profileDo);
        when(userDao.update(profileDo)).thenReturn(profileDo);
        EUserStatus status = EUserStatus.ACTIVE;
        doReturn("FullName").when(profileStatusManagerSpy).getFullName();
        profileStatusManagerSpy.unlockUserProfile(userProfileId);

        verify(userDao).findById(userProfileId);
        Assert.assertNull(profileDo.lockStartDate);
        Assert.assertNull(profileDo.lockEndDate);
        Assert.assertEquals(profileDo.userProfileStatus, status.toString());
        verify(userDao).update(profileDo);
    }

    @Test(expected = ApplicationException.class)
    public void unlockUserProfileDeclinedInvitationTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String userProfileId = "profileId";
        Invitation invitation = new Invitation();
        invitation.status = EInvitationStatus.MNG_DECLINED.toString();
        profileDo.invitation = invitation;
        profileDo.pkiDn = "pkiDn";
        when(userDao.findById(userProfileId)).thenReturn(profileDo);
        profileStatusManagerSpy.unlockUserProfile(userProfileId);
    }

    @Test
    public void renewUserProfileTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String userProfileId = "profileId";
        Date newExpirationDate = new Date();
        Invitation invitation = new Invitation();
        invitation.status = EInvitationStatus.ACTIVE.toString();
        profileDo.invitation = invitation;
        profileDo.pkiDn = "pkiDn";
        when(userDao.findById(userProfileId)).thenReturn(profileDo);
        when(userDao.update(profileDo)).thenReturn(profileDo);
        EUserStatus status = EUserStatus.INACTIVE;

        doReturn(status.toString()).when(profileStatusManagerSpy).determineProfileStatus(profileDo);
        doReturn("FullName").when(profileStatusManagerSpy).getFullName();
        profileStatusManagerSpy.renewUserProfile(userProfileId, newExpirationDate);

        verify(userDao).findById(userProfileId);
        Assert.assertEquals("FullName", profileDo.updatedBy);
        Assert.assertEquals(profileDo.profileExpirationDate, newExpirationDate);
        Assert.assertEquals(profileDo.userProfileStatus, status.toString());
        verify(userDao, times(1)).update(profileDo);
    }

    @Test
    public void renewUserProfileDifferentPrevStatusTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String userProfileId = "profileId";
        Date newExpirationDate = new Date();
        Invitation invitation = new Invitation();
        invitation.status = EInvitationStatus.ACTIVE.toString();
        profileDo.invitation = invitation;
        profileDo.pkiDn = "pkiDn";
        when(userDao.findById(userProfileId)).thenReturn(profileDo);
        when(userDao.update(profileDo)).thenReturn(profileDo);
        EUserStatus status = EUserStatus.INACTIVE;
        profileDo.userProfileStatus = EUserStatus.ACTIVE.toString();

        doReturn(status.toString()).when(profileStatusManagerSpy).determineProfileStatus(profileDo);
        doReturn("FullName").when(profileStatusManagerSpy).getFullName();
        profileStatusManagerSpy.renewUserProfile(userProfileId, newExpirationDate);

        verify(userDao).findById(userProfileId);
        Assert.assertEquals("FullName", profileDo.updatedBy);
        Assert.assertEquals(profileDo.profileExpirationDate, newExpirationDate);
        Assert.assertEquals(profileDo.userProfileStatus, status.toString());
        verify(userDao, times(2)).update(profileDo);
    }

    @Test(expected = ApplicationException.class)
    public void renewUserProfileDeclinedInvitationTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String userProfileId = "profileId";
        Date newExpirationDate = new Date();
        Invitation invitation = new Invitation();
        invitation.status = EInvitationStatus.MNG_DECLINED.toString();
        profileDo.invitation = invitation;
        profileDo.pkiDn = "pkiDn";
        when(userDao.findById(userProfileId)).thenReturn(profileDo);
        EUserStatus status = EUserStatus.INACTIVE;
        profileDo.userProfileStatus = EUserStatus.ACTIVE.toString();

        profileStatusManagerSpy.renewUserProfile(userProfileId, newExpirationDate);
    }

    @Test
    public void determineProfileStatusTest() {
        String userProfileId = "profileId";
        Date newExpirationDate = new Date();
        Calendar calOld = Calendar.getInstance();
        calOld.set(2000,2,2);
        Calendar calFuture = Calendar.getInstance();
        calFuture.set(2030,2,2);

        profileDo.profileExpirationDate = new Date();
        profileDo.profileExpirationDate.setTime(calOld.getTimeInMillis());
        profileDo.isSystemProfile = null;
        profileDo.userProfileStatus = "EXPIRED";

        getCurrentUser(false);

        EUserStatus status = EUserStatus.EXPIRED;

        // check for Expired
        String profileStatus = profileStatusManagerSpy.determineProfileStatus(profileDo);
        Assert.assertEquals("EXPIRED", profileStatus);

        // check for Locked and Relocked
        profileDo.profileExpirationDate.setTime(calFuture.getTimeInMillis());
        profileDo.isSystemProfile = null;
        profileDo.lockStartDate = new Date();
        profileDo.lockStartDate.setTime(calOld.getTimeInMillis());
        profileDo.userProfileStatus = "LOCKED";
        profileDo.unlockedDate = new Date();
        profileDo.unlockedDate.setTime(calOld.getTimeInMillis());
        profileStatus = profileStatusManagerSpy.determineProfileStatus(profileDo);
        Assert.assertEquals("RELOCKED", profileStatus);

        profileDo.profileExpirationDate.setTime(calFuture.getTimeInMillis());
        profileDo.isSystemProfile = null;
        profileDo.lockStartDate = new Date();
        profileDo.userProfileStatus = "LOCKED";
        profileDo.unlockedDate = new Date();
        profileDo.unlockedDate.setTime(calOld.getTimeInMillis());
        profileStatus = profileStatusManagerSpy.determineProfileStatus(profileDo);
        Assert.assertEquals("RELOCKED", profileStatus);

        profileDo.profileExpirationDate.setTime(calFuture.getTimeInMillis());
        profileDo.isSystemProfile = null;
        profileDo.lockStartDate = new Date();
        profileDo.lockStartDate.setTime(calFuture.getTimeInMillis());
        profileDo.userProfileStatus = "LOCKED";
        profileDo.unlockedDate = new Date();
        profileDo.unlockedDate.setTime(calOld.getTimeInMillis());
        profileStatus = profileStatusManagerSpy.determineProfileStatus(profileDo);
        Assert.assertEquals("RELOCKED", profileStatus);

        // check for Inactive
        profileDo.profileExpirationDate.setTime(calFuture.getTimeInMillis());
        profileDo.isSystemProfile = null;
        profileDo.lockStartDate = new Date();
        profileDo.lockStartDate.setTime(calFuture.getTimeInMillis());
        profileDo.userProfileStatus = "LOCKED";
        profileDo.unlockedDate = null;
        profileStatus = profileStatusManagerSpy.determineProfileStatus(profileDo);
        Assert.assertEquals("INACTIVE", profileStatus);

        profileDo.profileExpirationDate.setTime(calFuture.getTimeInMillis());
        profileDo.isSystemProfile = null;
        profileDo.lockStartDate = new Date();
        profileDo.lockStartDate.setTime(calFuture.getTimeInMillis());
        profileDo.userProfileStatus = "LOCKED";
        profileDo.unlockedDate = null;
        profileDo.lastLoginDate = new Date();
        profileDo.lastLoginDate.setTime(calOld.getTimeInMillis());
        profileStatus = profileStatusManagerSpy.determineProfileStatus(profileDo);
        Assert.assertEquals("INACTIVE", profileStatus);

        // check for Suspended
        profileDo.profileExpirationDate.setTime(calFuture.getTimeInMillis());
        profileDo.isSystemProfile = null;
        profileDo.lockStartDate = new Date();
        profileDo.lockStartDate.setTime(calOld.getTimeInMillis());
        profileDo.lockEndDate = new Date();
        profileDo.lockEndDate.setTime(calFuture.getTimeInMillis());
        profileDo.userProfileStatus = "SUSPENDED";
        profileDo.unlockedDate = new Date();
        profileDo.unlockedDate.setTime(calFuture.getTimeInMillis());
        profileStatus = profileStatusManagerSpy.determineProfileStatus(profileDo);
        Assert.assertEquals("SUSPENDED", profileStatus);

        // check for Pending
        profileDo.profileExpirationDate.setTime(calFuture.getTimeInMillis());
        profileDo.isSystemProfile = null;
        profileDo.lockStartDate = null;
        profileDo.lockEndDate = null;
        profileDo.userProfileStatus = "PENDING";
        profileDo.unlockedDate = new Date();
        profileDo.unlockedDate.setTime(calFuture.getTimeInMillis());
        profileStatus = profileStatusManagerSpy.determineProfileStatus(profileDo);
        Assert.assertEquals("PENDING", profileStatus);

        // check for Deleted
        profileDo.profileExpirationDate.setTime(calFuture.getTimeInMillis());
        profileDo.isSystemProfile = null;
        profileDo.lockStartDate = null;
        profileDo.lockEndDate = null;
        profileDo.userProfileStatus = "DELETED";
        profileDo.unlockedDate = new Date();
        profileDo.unlockedDate.setTime(calFuture.getTimeInMillis());
        when(profileDo.get_isDeleted()).thenReturn(true);
        profileStatus = profileStatusManagerSpy.determineProfileStatus(profileDo);
        Assert.assertEquals("DELETED", profileStatus);

        // check as System Profile and null current user
        getNullCurrentUser();
        profileDo.profileExpirationDate.setTime(calFuture.getTimeInMillis());
        profileDo.isSystemProfile = true;
        profileDo.lockStartDate = null;
        profileDo.lockEndDate = null;
        profileDo.userProfileStatus = "DELETED";
        profileDo.unlockedDate = new Date();
        profileDo.unlockedDate.setTime(calFuture.getTimeInMillis());

        when(profileDo.get_isDeleted()).thenReturn(true);
        profileStatus = profileStatusManagerSpy.determineProfileStatus(profileDo);
        Assert.assertEquals("ACTIVE", profileStatus);

        List<UserProfile> profileListIn = new ArrayList<>();
        profileListIn.add(profileDo);
        List<UserProfile> profileListOut = profileStatusManagerSpy.batchUpdateProfileStatus(profileListIn);
        Assert.assertEquals(profileListOut.size(), 1);
    }

    @Test
    public void updateProfilePermissionsTest() {
        Role persistedRole = new Role();
        persistedRole.assignedPermissions = new ArrayList<>();
        List<PermissionRef> perms = new ArrayList<>();
        PermissionRef permRef = new PermissionRef();
        perms.add(permRef);
        persistedRole.assignedPermissions.add(permRef);

        roleUtil.updatePermissions(persistedRole, perms);
    }

    @Test
    public void allowActiveRolesFromProfilesTest() {
        List<UserProfile> profiles = new ArrayList<>();
        UserProfile userProfile = new UserProfile();
        List<RoleRef> roleRefs = new ArrayList<>();
        RoleRef refActive = new RoleRef();
        refActive.id = "59723d10c657cd24542a5b5b";
        refActive.isActive = true;
        roleRefs.add(refActive);
        RoleRef refInActive = new RoleRef();
        refInActive.id = "59723d10c657cd24542a6b6b";
        refInActive.isActive = false;
        roleRefs.add(refInActive);
        userProfile.roleRefs = roleRefs;
        profiles.add(userProfile);

        List<Role> roles = new ArrayList<>();
        Role roleActive = new Role();
        roleActive.setId("59723d10c657cd24542a5b5b");
        roleActive.isActive = true;
        roles.add(roleActive);
        Role roleInActive = new Role();
        roleInActive.setId("59723d10c657cd24542a6b6b");
        roleInActive.isActive = false;
        roles.add(roleInActive);

        List<String> ids = new ArrayList<>();
        ids.add("59723d10c657cd24542a5b5b");
        ids.add("59723d10c657cd24542a6b6b");
        when(roleDao.findByIds(ids.toArray(new String[ids.size()]))).thenReturn(roles);

        roleUtil.allowActiveRolesFromProfile(profiles);
    }

    @Test
    public void allowActiveRolesFromProfileTest() {
        UserProfile userProfile = new UserProfile();
        List<RoleRef> roleRefs = new ArrayList<>();
        RoleRef refActive = new RoleRef();
        refActive.id = "59723d10c657cd24542a5b5b";
        refActive.isActive = true;
        roleRefs.add(refActive);
        RoleRef refInActive = new RoleRef();
        refInActive.id = "59723d10c657cd24542a6b6b";
        refInActive.isActive = false;
        roleRefs.add(refInActive);
        userProfile.roleRefs = roleRefs;

        List<Role> roles = new ArrayList<>();
        Role roleActive = new Role();
        roleActive.setId("59723d10c657cd24542a5b5b");
        roleActive.isActive = true;
        roles.add(roleActive);
        Role roleInActive = new Role();
        roleInActive.setId("59723d10c657cd24542a6b6b");
        roleInActive.isActive = false;
        roles.add(roleInActive);

        List<String> ids = new ArrayList<>();
        ids.add("59723d10c657cd24542a5b5b");
        ids.add("59723d10c657cd24542a6b6b");
        when(roleDao.findByIds(ids.toArray(new String[ids.size()]))).thenReturn(roles);

        roleUtil.allowActiveRoles(userProfile);
    }

    @Test
    public void getUserProfilesTest() {

        getCurrentUser(false);

        String pkiDn = "pkiDn";
        String userProfileId = "userProfileId";
        List<UserProfile> profiles = new ArrayList<>();
        UserProfile userProfile = new UserProfile();
        profiles.add(userProfile);
        List<UserProfile> profilesAll = new ArrayList<>();
        UserProfile userProfileAll = new UserProfile();
        profilesAll.add(userProfileAll);
        UserProfile userProfile333 = new UserProfile();

        when(userDao.findById(userProfileId)).thenReturn(userProfile);
        when(userDao.getProfilesByPkiDnDescendingLastLogin(pkiDn)).thenReturn(profilesAll);
        when(userDao.findById(currentUserId)).thenReturn(userProfile333);

        List<UserProfile> returnedProfiles = userManager.getUserByPkiDn(pkiDn);
        UserProfile returnedProfile = userManager.getUserProfileById(userProfileId);
        List<UserProfile> returnedProfilesAll = userManager.getUserProfilesByPkiDn(pkiDn);
        UserProfile returnedProfile2 = userManager.getUserProfile();
        Assert.assertNotNull(returnedProfiles);
        Assert.assertNotNull(returnedProfile);
        Assert.assertNotNull(returnedProfilesAll);
        Assert.assertNotNull(returnedProfile2);
    }

    @Test
    public void getUserProfileNullTest() {
        getCurrentUser(true);
        UserProfile returnedProfileNull = userManager.getUserProfile();
        Assert.assertNull(returnedProfileNull);

    }

    @Test
    public void getPendingUserProfilesTest() {
        getCurrentUser(false);

        List<UserProfile> profiles = new ArrayList<>();
        UserProfile userProfile = new UserProfile();
        userProfile.currentNodeRef = new OrganizationRef();
        when(userDao.findById(currentUserId)).thenReturn(userProfile);

        List<UserProfile> returnedProfiles = userManager.getPendingUserProfiles();
        Assert.assertEquals(returnedProfiles, profiles);
    }

    @Test
    public void findAtLevelAndNotManagedHereTest() {
        String levelId = "levelId";
        String currentNodeId = "currentNodeId";
        boolean getPending = false;
        String userStatus = "userStatus";
        List<UserProfile> profiles = new ArrayList<>();

        when(userDao.findAtLevelAndNotManagedHere(levelId, currentNodeId, getPending, userStatus)).thenReturn(profiles);

        List<UserProfile> returnedProfiles = userManager.findAtLevelAndNotManagedHere(levelId, currentNodeId, getPending, userStatus);
        Assert.assertEquals(returnedProfiles, profiles);
    }

    @Test
    public void getApprovedUserProfilesTest() {
        List<UserProfile> profiles = new ArrayList<>();

        when(profileStatusManager.batchUpdateProfileStatus(profiles)).thenReturn(profiles);

        List<UserProfile> returnedProfiles = userManager.getApprovedUserProfiles("blah", "blah",
                "blah", "HERE");
        Assert.assertEquals(returnedProfiles, profiles);
    }

    @Test
    public void getProfilesByEmailMissingEmailTest() {
        List<UserProfile> returnedProfilesEmpty = userManager.getProfilesByEmailPattern("");
        Assert.assertEquals(returnedProfilesEmpty.size(), 0);
    }

    @Test
    public void getProfilesByEmailPatternTest() {
        String email = "email";
        List<UserProfile> profiles = new ArrayList<>();
        UserProfile profile = new UserProfile();
        profile.email = "profileEmail";
        profile.setId("");
        profile.firstName = "firstName";
        profile.lastName = "lastName";
        profile.profileExpirationDate = new Date();
        profile.phoneNumbers = new ArrayList<>();
        PhoneNumber phoneNumber = new PhoneNumber();
        phoneNumber.value = "333-333-3333";
        profile.phoneNumbers.add(phoneNumber);
        profile.profileName = "profileName";
        profile.pkiDn = "pkiDn";
        profile.userProfileStatus = "userProfileStatus";
        profiles.add(profile);

        getCurrentUser(false);

        when(userDao.getActiveProfilesByEmailPattern(currentUserCurrentOrgId, email)).thenReturn(profiles);

        List<UserProfile> returnedProfiles = userManager.getProfilesByEmailPattern(email);
        Assert.assertNotNull(returnedProfiles);
        Assert.assertEquals(returnedProfiles.size(), 1);
    }

    @Test
    public void getUsersWithRoleRefsTest() {
        List<UserProfile> profiles = new ArrayList<>();
        List<UserProfile> profilesWithRoles = new ArrayList<>();
        UserProfile profile = new UserProfile();
        profile.roleRefs = new ArrayList<>();
        RoleRef ref = new RoleRef();
        ref.id = "roleId1";
        profile.roleRefs.add(ref);
        profiles.add(profile);

        List<String> roleIds = new ArrayList<>();
        roleIds.add("roleId1");

        OrganizationRef organizationRef = new OrganizationRef();

        when(userDao.getUserProfilesWithStatus(organizationRef, ENodeScope.HERE_OR_ABOVE, EUserStatus.ACTIVE)).thenReturn(profiles);

        List<UserProfile> returnedProfiles = userManager.getUsersWithRoleRefs(roleIds, organizationRef);
        Assert.assertNotNull(returnedProfiles);
        Assert.assertEquals(returnedProfiles.size(), 1);
    }

    @Test
    public void getCurrentProfileTest() {
        UserProfile userProfile = new UserProfile();
        userProfile.setId(currentUserId);
        userProfile.assignedPermissions = new ArrayList<>();
        userProfile.roleRefs = new ArrayList<>();
        CurrentUser currentUser = new CurrentUser();
        currentUser.states = new ArrayList<>();
        currentUser.elements = new ArrayList<>();
        currentUser.profile = new UserProfile();
        currentUser.profile.currentNodeRef = new OrganizationRef();
        currentUser.profile.currentNodeRef.ancestry = "";
        List<Role> roles = new ArrayList<>();
        Role role = new Role();
        role.assignedPermissions = new ArrayList<>();
        PermissionRef permRef = new PermissionRef();
        permRef.id = "permRefId";
        permRef.name = "permRefName";
        role.assignedPermissions.add(permRef);
        roles.add(role);

        getCurrentUser(false);

        when(userDao.findById(currentUserId)).thenReturn(userProfile);
        when(objectMapper.getObject(any(), any(UserProfile.class))).thenReturn(currentUser);
        when(roleManager.getRolesFromRoleRefs(userProfile.roleRefs)).thenReturn(roles);
        Map<String, FeatureFlag> map = new HashMap<>();

        CurrentUser currentUserReturned = userManager.getCurrentProfile(map);
    }

    @Test
    public void getCurrentProfileMissingAssignedPermissionsTest() {
        UserProfile userProfile = new UserProfile();
        userProfile.setId(currentUserId);
        userProfile.assignedPermissions = new ArrayList<>();
        userProfile.roleRefs = new ArrayList<>();
        CurrentUser currentUser = new CurrentUser();
        currentUser.states = new ArrayList<>();
        currentUser.elements = new ArrayList<>();
        currentUser.profile = new UserProfile();
        currentUser.profile.currentNodeRef = new OrganizationRef();
        currentUser.profile.currentNodeRef.ancestry = "";
        List<Role> roles = new ArrayList<>();
        Role role = new Role();
        role.assignedPermissions = new ArrayList<>();
        PermissionRef permRef = new PermissionRef();
        permRef.id = "permRefId";
        permRef.name = "permRefName";
        role.assignedPermissions.add(permRef);
        userProfile.assignedPermissions.add(permRef);
        roles.add(role);

        getCurrentUser(false);

        when(userDao.findById(currentUserId)).thenReturn(userProfile);
        when(objectMapper.getObject(any(), any(UserProfile.class))).thenReturn(currentUser);
        when(roleManager.getRolesFromRoleRefs(userProfile.roleRefs)).thenReturn(roles);
        when(permissionDao.findById(permRef.id)).thenReturn(null);
        Map<String, FeatureFlag> map = new HashMap<>();

        CurrentUser currentUserReturned = userManager.getCurrentProfile(map);
    }

    @Test
    public void getCurrentProfileAssignedPermissionsWithFlaggedItemsTest() {
        UserProfile userProfile = new UserProfile();
        userProfile.setId(currentUserId);
        userProfile.assignedPermissions = new ArrayList<>();
        userProfile.roleRefs = new ArrayList<>();
        CurrentUser currentUser = new CurrentUser();
        currentUser.states = new ArrayList<>();
        currentUser.elements = new ArrayList<>();
        currentUser.profile = new UserProfile();
        currentUser.profile.currentNodeRef = new OrganizationRef();
        currentUser.profile.currentNodeRef.ancestry = "";
        List<Role> roles = new ArrayList<>();
        Role role = new Role();
        role.assignedPermissions = new ArrayList<>();
        PermissionRef permRef = new PermissionRef();
        permRef.id = "permRefId";
        permRef.name = "permRefName";
        role.assignedPermissions.add(permRef);
        userProfile.assignedPermissions.add(permRef);
        roles.add(role);

        Permission po = new Permission();
        po.elementRefs = new ArrayList<>();
        ElementRef elementRef = new ElementRef();
        elementRef.id = "elementRefId";
        elementRef.name = "elementRefName";
        po.elementRefs.add(elementRef);
        po.stateRefs = new ArrayList<>();
        StateRef stateRef = new StateRef();
        stateRef.id = "stateRefId";
        stateRef.name = "stateRefName";
        po.stateRefs.add(stateRef);


        getCurrentUser(false);

        when(userDao.findById(currentUserId)).thenReturn(userProfile);
        when(objectMapper.getObject(any(), any(UserProfile.class))).thenReturn(currentUser);
        when(roleManager.getRolesFromRoleRefs(userProfile.roleRefs)).thenReturn(roles);
        when(permissionDao.findById(permRef.id)).thenReturn(po);
        Map<String, FeatureFlag> map = new HashMap<>();

        CurrentUser currentUserReturned = userManager.getCurrentProfile(map);
    }

    @Test
    public void setUserLoginIpAndDateTest() {
        UserProfile userProfile = new UserProfile();
        userProfile.setId(currentUserId);
        userProfile.lastLoginDate = new Date();
        String ip = "ip";
        profileDo.lastLoginIP = ip;
        Date loginDate = new Date();
        userProfile.unlockedDate = new Date();

        when(userDao.findById(currentUserId)).thenReturn(userProfile);
        userManager.setUserLoginIpAndDate(currentUserId, ip, loginDate);
    }

//    @Test
//    public void updateNodeRefsTest() {
//        UserProfile userProfile = new UserProfile();
//        userProfile.setId(currentUserId);
//        getCurrentUser(false);
//        when(userDao.findById(currentUserId)).thenReturn(userProfile);
//        userManager.updateNodeRefs(userProfile);
//    }

    @Test
    public void updateRoleRefsTest() {
        UserProfile userProfile = new UserProfile();
        userProfile.setId(currentUserId);
        getCurrentUser(false);
        when(userDao.findById(currentUserId)).thenReturn(userProfile);
        userManager.updateRoleRefs(userProfile);
    }

    @Test
    public void updateCurrentOrganizationRefTest() {
        OrganizationRef organizationRef = new OrganizationRef();
        CurrentUser currentUser = new CurrentUser();
        currentUser.profile = new UserProfile();

        getCurrentUser(false);
        Map<String, FeatureFlag> map = new HashMap<>();

        when(currentUserManager.getUsersCurrentProfile(currentUserPkiDn, map)).thenReturn(currentUser);
        OrgFeatureFlag dto = new OrgFeatureFlag();
        dto.organizationRef = organizationRef;
        dto.featureFlagMap = new HashMap<>();

        CurrentUser returnedCurrentUser = userManager.updateCurrentOrganizationRef(dto);

    }

    @Test
    public void updateCurrentOrganizationRefNoUserProfileTest() {
        OrganizationRef organizationRef = new OrganizationRef();
        CurrentUser currentUser = new CurrentUser();
        currentUser.profile = null;

        getCurrentUser(false);
        Map<String, FeatureFlag> map = new HashMap<>();

        when(currentUserManager.getUsersCurrentProfile(currentUserPkiDn, map)).thenReturn(currentUser);
        OrgFeatureFlag dto = new OrgFeatureFlag();
        dto.organizationRef = organizationRef;
        dto.featureFlagMap = new HashMap<>();
        CurrentUser returnedCurrentUser = userManager.updateCurrentOrganizationRef(dto);
        Assert.assertNull(returnedCurrentUser);

    }

    @Test
    public void addProfileWithInvitationManagerTest() {
        UserProfile userProfile = new UserProfile();
        userProfile.setId(currentUserId);
        OrganizationTypeRef nodeTypeRef = new OrganizationTypeRef();
        List<OrganizationRef> scopeNodeRefs = new ArrayList<>();
        OrganizationRef scopeNodeRef = new OrganizationRef();

        nodeTypeRef.id = "5dd5a1d76dbc5ca964512345";
        nodeTypeRef.name = "Root";
        nodeTypeRef.level = 1;
        scopeNodeRef.name = "Test Org";
        scopeNodeRef.nodeIdentifier = "identifier";
        scopeNodeRef.ancestry = "12345";
        scopeNodeRefs.add(scopeNodeRef);

        userProfile.profileName = "Test Profile";
        userProfile.profileExpirationDate = new Date();
        userProfile.firstName = "First";
        userProfile.lastName = "Last";
        userProfile.email = "Email";
        userProfile.phoneNumbers = new ArrayList<>();
        userProfile.phoneNumbers.add(new PhoneNumber());
        userProfile.reasonForAccess = "Test";
        userProfile.nodeTypeRef = nodeTypeRef;
        userProfile.scopeNodeRefs = scopeNodeRefs;

        getCurrentUser(false);
        userManager.addProfile(userProfile);
    }

    @Test
    public void addProfileWithInvitationManagerForceExceptionTest() {
        UserProfile userProfile = new UserProfile();
        OrganizationTypeRef nodeTypeRef = new OrganizationTypeRef();
        List<OrganizationRef> scopeNodeRefs = new ArrayList<>();
        OrganizationRef scopeNodeRef = new OrganizationRef();

        nodeTypeRef.id = "5dd5a1d76dbc5ca964512345";
        nodeTypeRef.name = "Root";
        nodeTypeRef.level = 1;
        scopeNodeRef.name = "Test Org";
        scopeNodeRef.nodeIdentifier = "identifier";
        scopeNodeRef.ancestry = "12345";
        scopeNodeRefs.add(scopeNodeRef);


        userProfile.setId(currentUserId);
        userProfile.invitation = new Invitation();
        userProfile.invitation.id = "userProfileInvitationId";
        userProfile.profileName = "Test Profile";
        userProfile.profileExpirationDate = new Date();
        userProfile.firstName = "First";
        userProfile.lastName = "Last";
        userProfile.email = "Email";
        userProfile.phoneNumbers = new ArrayList<>();
        userProfile.phoneNumbers.add(new PhoneNumber());
        userProfile.reasonForAccess = "Test";
        userProfile.nodeTypeRef = nodeTypeRef;
        userProfile.scopeNodeRefs = scopeNodeRefs;

        String invalidUrl = "http:/\\??()/misc.mil";

        getCurrentUser(false);
        when(invitationManager.getInvitationUrl(null, "SINGLE")).thenReturn(invalidUrl);
        when(userEmailManager.buildSingleInvitationEmail(any(), anyString(), anyString())).thenThrow(new ApplicationException("test"));

        // test the Exception catch
        userManager.addProfile(userProfile);
    }

    @Test(expected = FatalProcessingException.class)
    public void updateProfileByAdminMissingDataTest() {
        AdminProfileUpdate adminProfileUpdate = new AdminProfileUpdate();
        adminProfileUpdate.id = null;
        adminProfileUpdate.profileName =  null;
        adminProfileUpdate.firstName = null;
        adminProfileUpdate.lastName = null;
        adminProfileUpdate.email = null;
        adminProfileUpdate.phone = null;
        adminProfileUpdate.pkiDn = null;
        adminProfileUpdate.reasonForAccess = null;
        userManager.updateProfileByAdmin(adminProfileUpdate);
    }

    @Test(expected = FatalProcessingException.class)
    public void updateProfileByAdminMissingPhoneDataTest() {
        AdminProfileUpdate adminProfileUpdate = new AdminProfileUpdate();
        adminProfileUpdate.id = null;
        adminProfileUpdate.profileName =  null;
        adminProfileUpdate.firstName = null;
        adminProfileUpdate.lastName = null;
        adminProfileUpdate.email = null;
        adminProfileUpdate.phone = new ArrayList<>();
        adminProfileUpdate.pkiDn = null;
        adminProfileUpdate.reasonForAccess = null;
        userManager.updateProfileByAdmin(adminProfileUpdate);
    }

    @Test
    public void updateProfileByAdminTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        AdminProfileUpdate adminProfileUpdate = new AdminProfileUpdate();
        adminProfileUpdate.id = currentUserId;
        adminProfileUpdate.profileName =  "profileName";
        adminProfileUpdate.firstName = "firstName";
        adminProfileUpdate.lastName = "lastName";
        adminProfileUpdate.email = "email";
        adminProfileUpdate.phone = new ArrayList<>();
        adminProfileUpdate.phone.add(new PhoneNumber());
        adminProfileUpdate.pkiDn = "pkiDn";
        adminProfileUpdate.reasonForAccess = "reasonForAccess";
        adminProfileUpdate.profileName = "profileName";
        adminProfileUpdate.expirationDate = new Date();

        UserProfile userProfile = new UserProfile();
        userProfile.setId(currentUserId);
        userProfile.pkiDn = "pkiDn";
        when(userDao.findById(currentUserId)).thenReturn(userProfile);
        userManager.updateProfileByAdmin(adminProfileUpdate);
    }

    @Test
    public void saveUserPermissionsTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        UserProfile userProfile = new UserProfile();
        userProfile.setId(currentUserId);
        userProfile.assignedPermissions = null;

        UserProfile persistedProfile = new UserProfile();
        persistedProfile.setId(currentUserId);
        persistedProfile.assignedPermissions = null;

        when(userDao.findById(currentUserId)).thenReturn(userProfile);
        userManager.saveUserPermissions(userProfile);

    }

    @Test
    public void saveUserRolesTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.id = currentUserId;
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        UserProfile userProfile = new UserProfile();
        userProfile.setId("59723d10c657cd24542a5b5a");
        userProfile.roleRefs = new ArrayList<>();
        userProfile.pkiDn = "pkiDn";
        RoleRef roleRef = new RoleRef();
        roleRef.id = "roleRefId";
        roleRef.name = "roleRefName";
        roleRef.isActive = true;
        userProfile.roleRefs.add(roleRef);

        UserProfile currentUser = new UserProfile();
        currentUser.isAllAssignableRoles = true;
        getCurrentUser(false);

//        when(userDao.findById("59723d10c657cd24542a5b5a")).thenReturn(userProfile);
        Map<String, FeatureFlag> map = new HashMap<>();

//        when(userDao.findById(currentUserId)).thenReturn(currentUser);
        ProfileFeatureFlag dto = new ProfileFeatureFlag();
        dto.userProfile = userProfile;
        dto.featureFlagMap = map;
        userManager.saveUserRoles(false, dto);
    }

    @Test
    public void saveUserAssignableRolesTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.id = currentUserId;
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        UserProfile userProfileSave = new UserProfile();
        userProfileSave.setId("59723d10c657cd24542a5b5a");
        userProfileSave.assignableRoleRefs = new ArrayList<>();
        RoleRef roleRef = new RoleRef();
        roleRef.id = "roleRefId";
        roleRef.name = "roleRefName";
        roleRef.isActive = true;
        userProfileSave.roleRefs.add(roleRef);
        userProfileSave.pkiDn = "pkiDn";
        userProfileSave.assignableRoleRefs.add(roleRef);

        UserProfile currentUser = new UserProfile();
        currentUser.isAllAssignableRoles = true;
        currentUser.pkiDn = "currUserPkiDn";
        getCurrentUser(false);

        when(userDao.findById(currentUserId)).thenReturn(currentUser);
        when(userManager.getUserProfileById("59723d10c657cd24542a5b5a")).thenReturn(userProfileSave);
        userManager.saveUserAssignableRoles(userProfileSave);
    }

    @Test
    public void updateProfileAccessTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.id = "id";
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        UserProfile userProfile = new UserProfile();
        userProfile.setId(currentUserId);
        userProfile.currentNodeRef = new OrganizationRef();
        userProfile.nodeTypeRef = new OrganizationTypeRef();
        userProfile.scopeNodeRefs = new ArrayList<>();

        UserProfile persistedProfile = new UserProfile();
        persistedProfile.setId(currentUserId);
        persistedProfile.pkiDn = "pkiDn";

        when(userManager.getCurrentUser()).thenReturn(currentUserBtRef);
        when(userDao.findById(anyString())).thenReturn(persistedProfile);
        UserProfile returnedProfile = userManager.updateProfileAccess(userProfile);
    }

    @Test(expected = FatalProcessingException.class)
    public void updateMyProfileInfoMissingDataTest() {
        MyProfileUpdate myProfileUpdate = new MyProfileUpdate();
        myProfileUpdate.id = null;
        myProfileUpdate.profileName = null;
        myProfileUpdate.firstName = null;
        myProfileUpdate.lastName = null;
        myProfileUpdate.email = null;
        myProfileUpdate.phoneNumbers = new ArrayList<>();

        userManager.updateMyProfileInfo(myProfileUpdate);
    }

    @Test
    public void updateMyProfileInfoTest() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        MyProfileUpdate myProfileUpdate = new MyProfileUpdate();
        myProfileUpdate.id = currentUserId;
        myProfileUpdate.profileName = "profileName";
        myProfileUpdate.firstName = "firstName";
        myProfileUpdate.lastName = "lastName";
        myProfileUpdate.email = "email";
        myProfileUpdate.phoneNumbers = new ArrayList<>();
        myProfileUpdate.phoneNumbers.add(new PhoneNumber());

        UserProfile persistedProfile = new UserProfile();
        persistedProfile.setId(currentUserId);

        when(userDao.findById(currentUserId)).thenReturn(persistedProfile);
        UserProfile returnedProfile = userManager.updateMyProfileInfo(myProfileUpdate);
    }

    @Test
    public void updateUserProfilePKIDN() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        UserProfile userProfile = new UserProfile();
        userProfile.setId(currentUserId);
        userProfile.pkiDn = currentUserPkiDn;

        UserProfile persistedProfile = new UserProfile();
        persistedProfile.setId(currentUserId);

        when(userDao.findById(currentUserId)).thenReturn(persistedProfile);
        UserProfile returnedProfile = userManager.updateUserProfilePKIDN(userProfile);
    }

    @Test
    public void getProfileCountPerStatusTest() {
        OrganizationRef organizationRef = new OrganizationRef();
        ENodeScope nodeScope = ENodeScope.HERE;
        String managedBy = "HERE";
        String userStatus = "userStatus";

        when(userDao.getProfileCountPerStatus(organizationRef, nodeScope, userStatus)).thenReturn((long)1);
        userManager.getProfileCountPerStatus(organizationRef, managedBy, userStatus);
    }

    @Test
    public void getAlmostExpiringProfileCountTest() {
        OrganizationRef organizationRef = new OrganizationRef();
        ENodeScope nodeScope = ENodeScope.HERE;
        String managedBy = "HERE";

        when(userDao.getAlmostExpiringProfileCount(organizationRef, nodeScope, 30)).thenReturn((long)1);
        userManager.getAlmostExpiringProfileCount(organizationRef, managedBy);
    }

    @Test
    public void getEffectiveEndpointsTest() {
        List<PermissionRef> permissionRefs = new ArrayList<>();
        PermissionRef permissionRef = new PermissionRef();
        permissionRef.id = "permissionRefId";
        Permission permission = new Permission();
        permission.endpointRefs = new ArrayList<>();
        EndpointRef endpointRef1 = new EndpointRef();
        endpointRef1.id = "endpointRef1Id";
        endpointRef1.name = "endpointRef1Name";
        endpointRef1.businessMethod = "endpointRef1BusMethod";
        EndpointRef endpointRef2 = new EndpointRef();
        endpointRef2.id = "endpointRef2Id";
        endpointRef2.name = "endpointRef2Name";
        endpointRef2.businessMethod = "endpointRef2BusMethod";
        permission.endpointRefs.add(endpointRef1);
        permission.endpointRefs.add(endpointRef1);
        permission.endpointRefs.add(endpointRef2);
        permissionRefs.add(permissionRef);
        String ancestry = "";

//        when(permissionDao.findById("permissionRefId")).thenReturn(permission);
        Map<String, FeatureFlag> map = new HashMap<>();

     //   List<String> returnedEndpoints = userUtil.getEffectiveEndpoints(permissionRefs, ancestry, map);
    }

    @Test
    public void setCurrentProfileTest() throws ApplicationException {
        String currentProfileId = "currentProfileId";
        Map<String, FeatureFlag> map = new HashMap<>();

        userManager.setCurrentProfile(currentProfileId, map);
    }
}
