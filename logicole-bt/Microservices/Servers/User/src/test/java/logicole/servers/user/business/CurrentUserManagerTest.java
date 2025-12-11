package logicole.servers.user.business;

import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.*;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.InvalidCredentialsException;
import logicole.common.general.logging.ILogger;
import logicole.servers.user.dao.UserDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CurrentUserManagerTest {

    @Mock
    private UserDao userDao;
    @Mock
    private ILogger logger;
    @Mock
    private RoleUtil roleUtil;
    @Mock
    private UserUtil userUtil;
    @Mock
    private RoleManager roleManager;
    @Mock
    private ProfileStatusManager profileStatusManager;
    @Mock
    private ConfigurationManager configurationManager;

  @InjectMocks @Spy private CurrentUserManager currentUserManager;

    @Test
    public void getUsersCurrentProfileTest() throws ApplicationException {
        String pkiDn = "pkiDn";
        List<UserProfile> profiles = new ArrayList<>();
        UserProfile profile = new UserProfile();
        profile.userProfileStatus = EUserStatus.ACTIVE.toString();
        profiles.add(profile);

        when(userDao.getProfilesByPkiDnDescendingLastLogin(pkiDn)).thenReturn(profiles);
        CurrentUser currentUser = new CurrentUser();
        Map<String, FeatureFlag> map = new HashMap<>();
        doReturn(currentUser).when(currentUserManager).buildCurrentUser(profile, map);

        currentUserManager.getUsersCurrentProfile(pkiDn, map);
        currentUserManager.setCurrentUser("id");

        verify(userDao).getProfilesByPkiDnDescendingLastLogin(pkiDn);
        verify(currentUserManager).buildCurrentUser(profile, map);
        verify(currentUserManager, times(1)).setCurrentUser("id");
    }

    @Test
    public void getUsersCurrentProfileBuildCurrentUserTest() throws ApplicationException {
        String pkiDn = "pkiDn";
        List<UserProfile> profiles = new ArrayList<>();
        UserProfile profile = new UserProfile();
        List<RoleRef> roleRefs = new ArrayList<>();
        List<Role> listRoles = new ArrayList<>();
        Role role = new Role();
        role.assignedPermissions = new ArrayList<>();
        listRoles.add(role);
        profile.roleRefs = roleRefs;
        PermissionRef permissionRef = new PermissionRef();
        profile.assignedPermissions = new ArrayList<>();
        profile.assignedPermissions.add(permissionRef);
        profile.userProfileStatus = EUserStatus.ACTIVE.toString();
        profiles.add(profile);

        when(userDao.getProfilesByPkiDnDescendingLastLogin(pkiDn)).thenReturn(profiles);
        String userProfileStatus = "";
        when(profileStatusManager.determineProfileStatus(profile)).thenReturn(userProfileStatus);
//        when(roleManager.getRolesFromRoleRefs(roleRefs)).thenReturn(listRoles);
        Map<String, FeatureFlag> map = new HashMap<>();

        currentUserManager.getUsersCurrentProfile(pkiDn, map);

        verify(userDao).getProfilesByPkiDnDescendingLastLogin(pkiDn);
        verify(currentUserManager).buildCurrentUser(profile, map);

        // test the path where the ancestry is given
        profile.currentNodeRef = new OrganizationRef();
        profile.currentNodeRef.ancestry = "";

        currentUserManager.getUsersCurrentProfile(pkiDn, map);
    }

    @Test
    public void getCurrentUserByProfileIdTest() throws ApplicationException {
        String profileId = "profileId";
        UserProfile userProfile = new UserProfile();
        CurrentUser currentUser = new CurrentUser();
        when(userDao.findById(profileId)).thenReturn(userProfile);
        Map<String, FeatureFlag> map = new HashMap<>();

        doReturn(currentUser).when(currentUserManager).buildCurrentUser(userProfile, map);

        currentUserManager.getCurrentUserByProfileId(profileId, map);

        verify(userDao, times(1)).findById(profileId);
        verify(currentUserManager, times(1)).buildCurrentUser(any(UserProfile.class), eq(map));
    }

    @Test(expected = InvalidCredentialsException.class)
    public void getCurrentUserByProfileIdNullTest() throws ApplicationException {
        String profileId = "profileId";
        UserProfile userProfile = null;
        when(userDao.findById(profileId)).thenReturn(userProfile);
        Map<String, FeatureFlag> map = new HashMap<>();

        currentUserManager.getCurrentUserByProfileId(profileId, map);

        verify(userDao, times(1)).findById(profileId);
        verify(currentUserManager, times(0)).buildCurrentUser(any(UserProfile.class), eq(map));
    }

}
