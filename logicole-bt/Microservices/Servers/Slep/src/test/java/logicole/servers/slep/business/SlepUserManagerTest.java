package logicole.servers.slep.business;

import static org.mockito.Mockito.*;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.slep.*;
import logicole.common.datamodels.user.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.restserver.http.RequestUtil;
import logicole.common.servers.business.RequestData;
import logicole.servers.slep.dao.UserProfileDao;
import logicole.servers.slep.utils.ErrMsgStr;
import org.bson.types.ObjectId;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class SlepUserManagerTest {
	private static final String ROLE_PM_ID = "5b033f872166030c9647f9d1";
	private static final String ROLE_RO_ID = "5ea84cf17bdb340c49a366d7";
	private static final String ROLE_SPM_ID = "5b033eadab7f21646b0bd9dc";
	private static final String ROLE_SR_ID = "5b033e382166030c9647f9ce";
	private static final String ROLE_UM_ID = "5b033dd3a46c8405dabb71fc";

	private static final String PM_PROFILE_ID = "59e10e33277fa602ee70265d";
	private static final String SPM_PROFILE_ID = "69e10e33277fa602ee70265d";
	private static final String SR_PROFILE_ID = "79e10e33277fa602ee70265d";
	private static final String UM_PROFILE_ID = "89e10e33277fa602ee70265d";
	
	private static final String PERMISSION_ERR = SlepUserManager.ERR_PARAM_TX + " " + ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION;
	private static final String ASSERT_FAIL_PRIVILEGES = "Should have thrown exception due to user privileges";
	
	@Mock
	private UserProfileDao userProfileDao;
	
	@Mock
	private CommonManager commonService;
	
	@Mock
    private DodaacManager dodaacService;
	
	@Mock
    private CurrentUserBT currentUserBT;
	
	@Mock
	private RequestData requestData;
	
	@Mock
	private RequestDataInSlep requestDataInSlep;
	
	@Mock
	private RequestUtil requestUtil;
	
	@Mock
	private JSONUtil jsonUtil;

		
	@Mock
    private ILogger logger;

	
	@InjectMocks
	@Spy
    private SlepUserManager userManager;
	
	List<Role> slepRoles = new ArrayList<>();
	
	@Before
	public void setUp() throws Exception {
		MockitoAnnotations.initMocks(this);
		
		slepRoles.add(createRole(ROLE_PM_ID));
		slepRoles.add(createRole(ROLE_RO_ID));
		slepRoles.add(createRole(ROLE_SPM_ID));
		slepRoles.add(createRole(ROLE_SR_ID));
		slepRoles.add(createRole(ROLE_UM_ID));
	}
	
	private void setCurrentProfileRoleRef(String roleId) {
		List<RoleRef> currRoleRefs = new ArrayList<>();
		RoleRef roleRef = mock(RoleRef.class);
		roleRef.id = roleId;
		currRoleRefs.add(roleRef);
	}
	
	private UserProfile setAppUserServiceGetUserProfileById(String roleId, String profileId) {
		UserProfile userProfile = mock(UserProfile.class);
		List<RoleRef> currRoleRefs = new ArrayList<>();
		RoleRef roleRef = mock(RoleRef.class);
		roleRef.id = roleId;
		currRoleRefs.add(roleRef);
		userProfile.roleRefs = currRoleRefs;
		userProfile.setId(profileId);
		
		return userProfile;
	}
	
	private void setAppUserServiceMethodReturns(String roleId) {
		
		// below this role
		List<UserProfile> userProfileList = new ArrayList<>();
		if( ROLE_PM_ID.equals(roleId)) {
			userProfileList.add(setAppUserServiceGetUserProfileById(ROLE_SPM_ID, SPM_PROFILE_ID));
			userProfileList.add(setAppUserServiceGetUserProfileById(ROLE_SR_ID, SR_PROFILE_ID));
			userProfileList.add(setAppUserServiceGetUserProfileById(ROLE_UM_ID, UM_PROFILE_ID));
		}
		else if( ROLE_SPM_ID.equals(roleId)) {
			userProfileList.add(setAppUserServiceGetUserProfileById(ROLE_SR_ID, SR_PROFILE_ID));
			userProfileList.add(setAppUserServiceGetUserProfileById(ROLE_UM_ID, UM_PROFILE_ID));
		}
		else if( ROLE_SR_ID.equals(roleId)) {
			userProfileList.add(setAppUserServiceGetUserProfileById(ROLE_UM_ID, UM_PROFILE_ID));
		}
	}
	
	private Role createRole(String roleId) {
		Role role = new Role();
		role.setId(roleId);
		return role;
	}
	
	private SlepUserProfile setUserProfileByAppUserProfileId() {
		SlepUserProfile slepUserDO = mock(SlepUserProfile.class);
		List<SlepDodaacRef> dodaacRefList = new ArrayList<>();
		SlepDodaacRef dodaacRef = new SlepDodaacRef();
		dodaacRef.dodaacId = "W23L16";
		dodaacRefList.add(dodaacRef);
		slepUserDO.slepDodaacRefs=dodaacRefList;
		slepUserDO.customer="ARMY";

		when(userProfileDao.getUserProfileByAppUserProfileId(any())).thenReturn(slepUserDO);
		return slepUserDO;
	}
	
	private void setDoDAACListByService() {
		List<SlepDodaac> dodaacList = new ArrayList<>();
		SlepDodaac SlepDodaac = new SlepDodaac();
		SlepDodaac.customerId = "ARMY";
		SlepDodaac.dodaacId = "W23L16";
		dodaacList.add(SlepDodaac);
		when(dodaacService.getDoDAACListByService(any())).thenReturn(dodaacList);
	}
	
	@Test
	public void testGetRoleList() throws ApplicationException {
		List<Role> allowedRoles = slepRoles;
		setCurrentProfileRoleRef(ROLE_PM_ID);
		
		AppUserProfile userProfile = new AppUserProfile();
		userProfile.slepRoleId = ROLE_PM_ID;
		userProfile.id = ObjectId.get().toHexString();


		RoleRef slepRoleRef = new RoleRef();
		slepRoleRef.id = ObjectId.get().toHexString();
		doReturn(slepRoleRef).when(userManager).checkCurrentProfileSlepRole();

		List<SlepRole> result = userManager.getRoleList(allowedRoles);
		Assert.assertEquals(5, result.size());
	}
	
	@Test
	public void testGetUserList() throws ApplicationException {
		setCurrentProfileRoleRef(ROLE_PM_ID);
		setAppUserServiceMethodReturns(ROLE_PM_ID);
		
		when(userProfileDao.getUserProfileByAppUserProfileId(any())).thenReturn(null);

		AppUserProfile appUser = mock(AppUserProfile.class);
		appUser.slepRoleId = ROLE_PM_ID;
		List<AppUserProfile> appUsers = new ArrayList<>(1);
		appUsers.add(appUser);
		
		when(requestDataInSlep.hasCurrentSlepUserRef()).thenReturn(false);
		when(requestDataInSlep.getCurrentSlepUserRef()).thenReturn(appUser);
		
		SlepUserProfile profileDO = new SlepUserProfile();
		profileDO.customer = "ARMY";
		when(userProfileDao.getUserProfileByAppUserProfileId(any())).thenReturn(profileDO);
		
		List<UserProfileInfo> result = userManager.getUserList(appUsers);
		Assert.assertNotNull(result);
		
		
		setCurrentProfileRoleRef(ROLE_SPM_ID);
		setAppUserServiceMethodReturns(ROLE_SPM_ID);
		setDoDAACListByService();
		setUserProfileByAppUserProfileId();

		appUser.slepRoleId = ROLE_SPM_ID;
		
		result = userManager.getUserList(appUsers);
		Assert.assertNotNull(result);

		
		setCurrentProfileRoleRef(ROLE_SR_ID);
		setAppUserServiceMethodReturns(ROLE_SR_ID);

		appUser.slepRoleId = ROLE_SR_ID;
		
		result = userManager.getUserList(appUsers);
		Assert.assertNotNull(result);
		
		setAppUserServiceMethodReturns(ROLE_UM_ID);
		appUser.slepRoleId = ROLE_UM_ID;
		
		try {
			userManager.getUserList(appUsers);
			Assert.fail(ASSERT_FAIL_PRIVILEGES);
		} catch(ApplicationException e) {
			Assert.assertEquals(PERMISSION_ERR, e.getMessage());
		}
		
		setCurrentProfileRoleRef(ROLE_UM_ID);
		
		try {
			userManager.getUserList(appUsers);
			Assert.fail(ASSERT_FAIL_PRIVILEGES);
		} catch(ApplicationException e) {
			Assert.assertEquals(PERMISSION_ERR, e.getMessage());
		}
	}
	
	
	@Test
	public void testGetUser() throws ApplicationException {
		AppUserProfile appUser = mock(AppUserProfile.class);
		appUser.slepRoleId = PM_PROFILE_ID;
		
		AppUserProfile userProfile = new AppUserProfile();
		userProfile.slepRoleId = ROLE_PM_ID;
		userProfile.id = "";
		when(requestDataInSlep.hasCurrentSlepUserRef()).thenReturn(false);
		when(requestDataInSlep.getCurrentSlepUserRef()).thenReturn(userProfile);
		
		setCurrentProfileRoleRef(ROLE_PM_ID);
		setAppUserServiceMethodReturns(ROLE_PM_ID);
		when(userProfileDao.getUserProfileByAppUserProfileId(any())).thenReturn(null);
		UserProfileInfo result = userManager.getUser(userProfile);
		Assert.assertNotNull(result);
		
		setCurrentProfileRoleRef(ROLE_SPM_ID);
		setAppUserServiceMethodReturns(ROLE_SPM_ID);
		when(userProfileDao.getUserProfileByAppUserProfileId(any())).thenReturn(null);
		result = userManager.getUser(userProfile);
		Assert.assertNotNull(result);
		
		setCurrentProfileRoleRef(ROLE_SR_ID);
		setAppUserServiceMethodReturns(ROLE_SR_ID);
		appUser.slepRoleId = SR_PROFILE_ID;
		
		result = userManager.getUser(appUser);
		Assert.assertNotNull(result);

	}
	
	@Test 
	public void testUpdateUser() throws ApplicationException {
		List<String> services = new ArrayList<>();
		services.add("ARMY");

		SlepUserProfile slepUserInfo = new SlepUserProfile();
		List<SlepDodaac> dodaacList = new ArrayList<>();
		List<SlepDodaacRef> dodaacRefList = new ArrayList<>();

		SlepDodaac slepDodaac = new SlepDodaac();
		slepDodaac._id = ObjectId.get();
		slepDodaac.customerId = "ARMY";
		slepDodaac.dodaacId = "W23L16";
		dodaacList.add(slepDodaac);
		dodaacRefList.add((SlepDodaacRef)slepDodaac.getRef());
		slepUserInfo.slepDodaacRefs = dodaacRefList;
		slepUserInfo.customer = "ARMY";
		slepUserInfo.appUserProfileRef = new AppUserProfileRef();
		slepUserInfo.appUserProfileRef.id = PM_PROFILE_ID;
		
		UserProfileInfo userProfile = new UserProfileInfo();
		userProfile.setSlepUserProfile(slepUserInfo);
		
		AppUserProfile appProfile = new AppUserProfile();
		appProfile.slepRoleId = ROLE_SPM_ID;
		appProfile.id = "";
		userProfile.setAppUserProfile(appProfile);
		when(requestDataInSlep.hasCurrentSlepUserRef()).thenReturn(false);
		when(requestDataInSlep.getCurrentSlepUserRef()).thenReturn(appProfile);
		
		when(userProfileDao.getUserProfileByAppUserProfileId(any())).thenReturn(null);
		
		CurrentUserBtRef userRef = new CurrentUserBtRef();
		userRef.id = "";
		when(dodaacService.getDoDAACListByService(any())).thenReturn(dodaacList);
		
		try {
			userManager.updateUser(userProfile);
			Assert.fail(ASSERT_FAIL_PRIVILEGES);
		} catch(ApplicationException e) {
			Assert.assertEquals(PERMISSION_ERR, e.getMessage());
		}
		
		setCurrentProfileRoleRef(ROLE_PM_ID);
		try {
			userManager.updateUser(userProfile);
			Assert.fail(ASSERT_FAIL_PRIVILEGES);
		} catch(ApplicationException e) {
			Assert.assertEquals(PERMISSION_ERR, e.getMessage());
		}
	
		slepUserInfo.appUserProfileRef = new AppUserProfileRef();
		slepUserInfo.appUserProfileRef.id = SPM_PROFILE_ID;
		setAppUserServiceMethodReturns(ROLE_PM_ID);
		setAppUserServiceMethodReturns(ROLE_SPM_ID);

		setDoDAACListByService();
		SlepUserProfile profileDO = new SlepUserProfile();
		profileDO.customer= "ARMY";
		when(userProfileDao.getUserProfileByAppUserProfileId(any())).thenReturn(profileDO);
		
		when(userProfileDao.updateUser(any())).thenReturn(null);
		Assert.assertEquals(0,  userManager.updateUser(userProfile));
	}
	
	@Test
	public void testIsPMRole() throws IOException {
		setCurrentProfileRoleRef(ROLE_PM_ID);
		setAppUserServiceMethodReturns(ROLE_PM_ID);
		
		AppUserProfile userProfile = new AppUserProfile();
		userProfile.slepRoleId = ROLE_PM_ID;
		when(requestDataInSlep.hasCurrentSlepUserRef()).thenReturn(false);
		when(requestDataInSlep.getCurrentSlepUserRef()).thenReturn(userProfile);
		when(requestUtil.getHeaderValue(any())).thenReturn("username");
		when(jsonUtil.deserialize(any(), any())).thenReturn(userProfile);
		
		boolean result1 = userManager.isPMRole();
		
		boolean result2 = userManager.isPMRole(ROLE_PM_ID);
		
		Assert.assertSame(result1, result2 );
	}
	
	@Test
	public void testIsSPMRole() {
		Assert.assertFalse(userManager.isSPMRole(ROLE_PM_ID));
		Assert.assertTrue(userManager.isSPMRole(ROLE_SPM_ID));

	}
	
	@Test
	public void testIsSRRole() {
		Assert.assertFalse(userManager.isSRRole(ROLE_PM_ID));
		Assert.assertTrue(userManager.isSRRole(ROLE_SR_ID));
	}
	
	@Test
	public void testGetCurrentUserProfile() throws ApplicationException {
		AppUserProfile userProfile = new AppUserProfile();
		userProfile.slepRoleId = ROLE_PM_ID;
		userProfile.id = "";
		when(requestDataInSlep.hasCurrentSlepUserRef()).thenReturn(false);
		when(requestDataInSlep.getCurrentSlepUserRef()).thenReturn(userProfile);
		
		Assert.assertEquals(userProfile, userManager.getCurrentUserProfile().getAppUserProfile());
	}
	
	@Test
	public void testGetSlepRoleId() {
		Assert.assertNull(userManager.getSlepRoleId(null));

		UserProfileInfo user = mock(UserProfileInfo.class);
		AppUserProfile appUser = mock(AppUserProfile.class);
		appUser.slepRoleId = ROLE_PM_ID;
		when(user.getAppUserProfile()).thenReturn(appUser);
		
		Assert.assertEquals(ROLE_PM_ID, userManager.getSlepRoleId(user));
	}
	
	@Test
	public void testGetUserSlepService() {
		Assert.assertNull(userManager.getUserSlepService(null));

		UserProfileInfo user = mock(UserProfileInfo.class);
		SlepUserProfile slepUserInfo = new SlepUserProfile();
		slepUserInfo.customer = "ARMY";
		when(user.getSlepUserProfile()).thenReturn(slepUserInfo);
		
		Assert.assertEquals("ARMY", userManager.getUserSlepService(user));
		
	}
	
	@Test
	public void testGetUserSlepDodaacs(){
		Assert.assertNull(userManager.getUserSlepDodaacs(null));
		
		UserProfileInfo user = mock(UserProfileInfo.class);
		SlepUserProfile slepUserInfo = new SlepUserProfile();
		List<SlepDodaacRef> dodaacList = new ArrayList<>();
		SlepDodaacRef SlepDodaac = new SlepDodaacRef();
		SlepDodaac.dodaacId = "W23L16";
		dodaacList.add(SlepDodaac);
		slepUserInfo.slepDodaacRefs = dodaacList;
		when(user.getSlepUserProfile()).thenReturn(slepUserInfo);
		
		Assert.assertEquals(dodaacList, userManager.getUserSlepDodaacs(user));

	}
}

