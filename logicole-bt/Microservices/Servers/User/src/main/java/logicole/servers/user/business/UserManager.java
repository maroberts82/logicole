package logicole.servers.user.business;

import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.ENodeScope;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.system.InitializationRoutineResult;
import logicole.common.datamodels.user.AdminProfileUpdate;
import logicole.common.datamodels.user.BusinessIntelligenceRolesEmailWrapper;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.EInvitationStatus;
import logicole.common.datamodels.user.EInvitationType;
import logicole.common.datamodels.user.EProfileSection;
import logicole.common.datamodels.user.EUserStatus;
import logicole.common.datamodels.user.FilterRolesFromFeaturesWrapper;
import logicole.common.datamodels.user.Invitation;
import logicole.common.datamodels.user.MyProfileUpdate;
import logicole.common.datamodels.user.OrgFeatureFlag;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.ProfileFeatureFlag;
import logicole.common.datamodels.user.ProfileUpdateReason;
import logicole.common.datamodels.user.Role;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.UserProfileWrapper;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.DBConstants;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.user.dao.UserBackupDao;
import logicole.servers.user.dao.UserDao;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static logicole.common.datamodels.user.RoleConstants.PRE_ACCESS_ROLE_ID;
import static logicole.common.datamodels.user.RoleConstants.USER_ADMIN_MANAGER_ROLE_ID;
import static logicole.common.datamodels.user.RoleConstants.USER_MANAGER_ROLE_ID;

@ApplicationScoped
public class UserManager extends BaseManager {

    static final Integer PROFILE_EXPIRATION_DAYS = 10;
    static final Integer DAYS_UNTIL_PROFILE_EXPIRATION = 30;
    static final String UNREGISTERED_USER_PKIDN = "Unregistered Profile";
    static final String USER_ADMIN_MANAGER_ROLE_NAME = "JMLFDC Support - User Admin Manager";


    @Inject
    ListUtil listUtil;
    @Inject
    private UserDao userDao;
    @Inject
    private UserBackupDao userBackupDao;
    @Inject
    private RoleManager roleManager;
    @Inject
    private RoleUtil roleUtil;
    @Inject
    private UserUtil userUtil;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private UserEmailManager userEmailManager;
    @Inject
    private InvitationManager invitationManager;
    @Inject
    private ObjectMapper objectMapper;
    @Inject
    private ConfigurationManagerFactory configurationManagerFactory;
    @Inject
    private CurrentUserManager currentUserManager;
    @Inject
    private ProfileStatusManager profileStatusManager;
    @Inject
    private BusinessEventProcessor businessEventProcessor;

    private UserConfigurationManager userConfigurationManager;

    @PostConstruct
    public void postConstruct() {
        baseMongoDao = userDao;
        userConfigurationManager = configurationManagerFactory.buildConfigurationManager();
        setDatabaseProperties("dmlesUser");
    }


    public List<UserProfile> getUserByPkiDn(@NotNull String pkiDn) {
        return userDao.getActiveProfilesByPkiDn(pkiDn, getCurrentUser().currentOrgId,
                userConfigurationManager.getLoginLockDays(), userConfigurationManager.getLoginReLockDays());
    }

    public UserProfile getUserProfileById(@NotNull String id) {
        return userDao.findById(id);
    }

    public UserProfile getBackupUserProfileById(@NotNull String id) {
        return userBackupDao.findBackupById(id);
    }

    public UserProfile getUserProfileByUserRequestId(@NotNull String id) {
        return userDao.getUserProfileByUserRequestId(id);
    }

    public Boolean cleanUpDevProfiles() {

        RoleRef roleRef = new RoleRef();
        roleRef.id = "59f78b7c4c105535f770bb4b";
        roleRef.name = USER_ADMIN_MANAGER_ROLE_NAME;

        List<UserProfile> devProfiles = userDao.getUsersForNodeId(OrganizationConstants.DEV_ORG_ID);
        for (UserProfile devProfile : devProfiles) {
            devProfile.isAllAssignableRoles = true;
            boolean isAdminManager = doesProfileContainAdminManager(devProfile);
            if (!isAdminManager) {
                devProfile.roleRefs.add(roleRef);
            }
            devProfile.assignableRoleRefs = new ArrayList<>();

            if(StringUtil.isEmptyOrNull(devProfile.invitation.status)){
                devProfile.invitation.status = EInvitationStatus.USER_ACCEPTED.toString();
            }

            if (null != devProfile.unlockedDate) {
                devProfile.lastLoginDate = new Date();
                devProfile.previousLoginDate = new Date();
                devProfile.unlockedDate = null;
                devProfile.userProfileStatus = profileStatusManager.determineProfileStatus(devProfile);
            }
            
            userDao.update(devProfile);
        }

        return true;
    }

    private boolean doesProfileContainAdminManager(UserProfile devProfile) {
        List<RoleRef> roleRefs = devProfile.roleRefs;
        boolean isAdminManager = false;
        for (RoleRef roleRef : roleRefs) {
            if (roleRef.id.equals(USER_ADMIN_MANAGER_ROLE_ID)) {
                isAdminManager = true;
                break;
            }
        }
        return isAdminManager;
    }

    public UserProfile setUserLoginIpAndDate(String profileId, String ipAddress, Date loginDate) {

        UserProfile profile = userDao.findById(profileId);

        profile.previousLoginDate = profile.lastLoginDate;
        profile.previousLoginIP = profile.lastLoginIP;

        profile.lastLoginDate = loginDate;
        profile.lastLoginIP = ipAddress;

        if (null != profile.unlockedDate) {
            profile.unlockedDate = null;
        }

        profile.userProfileStatus = profileStatusManager.determineProfileStatus(profile);
        return userDao.updateSuper(profile);
    }

    public void updateRoleRefs(UserProfile user) {
        UserProfile u = userDao.findById(user.getId());
        u.roleRefs = user.roleRefs;
        u.updatedBy = DBConstants.DB_SYNC;
        u.updatedDate = new Date();
        userDao.updateSuper(u);
    }

    public void updateAssignableRoleRefs(RoleRef roleRef) {
        userDao.updateAssignableRoleRefs(roleRef);
    }

    public List<UserProfile> getUsersForRoleId(String id) {
        return userDao.getUsersForRoleId(id);
    }

    public List<UserProfile> getUsersForNodeId(String id) {
        return userDao.getUsersForNodeId(id);
    }

    public List<UserProfile> getUsersByNodeTypeId(String nodeTypeId) {
        return userDao.getUsersByNodeTypeId(nodeTypeId);
    }


    public Integer getCntActiveUserProfiles(String pkiDn) {
        return userDao.getCntActiveProfilesByPkiDn(pkiDn,
                getCurrentUser().currentOrgId,
                userConfigurationManager.getLoginLockDays(),
                userConfigurationManager.getLoginReLockDays());
    }

    public List<UserProfile> getActiveUserProfiles(String pkiDn) {
        return userDao.getActiveProfilesByPkiDn(pkiDn, getCurrentUser().currentOrgId,
                userConfigurationManager.getLoginLockDays(), userConfigurationManager.getLoginReLockDays());
    }

    public List<UserProfile> getUserProfilesByPkiDn(String pkiDn) {
        List<UserProfile> userProfileDOs = userDao.getProfilesByPkiDnDescendingLastLogin(pkiDn);
        return profileStatusManager.batchUpdateProfileStatus(userProfileDOs);
    }

    public CurrentUser setCurrentProfile(String id,
                                         Map<String, FeatureFlag> featureFlagMap) {
        currentUserManager.setCurrentUser(id);
        return currentUserManager.getCurrentUserByProfileId(id, featureFlagMap);
    }

    public CurrentUser updateCurrentOrganizationRef(OrgFeatureFlag dto) {

        CurrentUserBtRef currentUserBtRef = getCurrentUser();
        String pkiDn = currentUserBtRef.pkiDn;
        CurrentUser currentUser = currentUserManager.getUsersCurrentProfile(pkiDn, dto.featureFlagMap);
        UserProfile currentUserProfile = currentUser.profile;

        if (currentUserProfile == null) {
            this.logger.error("Unable to find currentUser");
            return null;
        }

        currentUserProfile.currentNodeRef = dto.organizationRef;
        currentUserProfile.updatedBy = getFullName();
        userDao.update(currentUserProfile);
        return currentUserManager.getUsersCurrentProfile(pkiDn, dto.featureFlagMap);
    }

    public List<UserProfile> getPendingUserProfiles() {
        Date now = new Date();
        List<UserProfile> profiles;
        UserProfile currentUserProfile = userDao.findById(getCurrentUser().id);
        profiles = userDao.getUserProfilesWithStatus(currentUserProfile.currentNodeRef, ENodeScope.VISIBLE, EUserStatus.PENDING);
        for (UserProfile p: profiles) {
            if (p.invitation.expirationDate.before(now)) {
                p.invitationExpired = "Yes";
            } else {
                p.invitationExpired = "No";
            }
        }
        return profiles;
    }

    public List<UserProfile> findAtLevelAndNotManagedHere(String levelId, String currentNodeId, boolean getPending, String userStatus) {
        return userDao.findAtLevelAndNotManagedHere(levelId, currentNodeId, getPending, userStatus);
    }

    public List<UserProfile> getApprovedUserProfiles(String currentNodeRefId, String ancestry, String userStatus,
                                                     String managedByOption) {
        List<UserProfile> profiles;
        ENodeScope nodeScope;
        nodeScope = ENodeScope.valueOf(managedByOption);

        profiles = userDao.getAllApprovedUsers(currentNodeRefId, ancestry, userStatus, nodeScope);
        return profileStatusManager.batchUpdateProfileStatus(profiles);
    }

    public UserProfileWrapper addProfile(UserProfile userProfile) {
        validateUserProfileFields(userProfile);

        Date currDate = new Date();
        userProfile.userProfileStatus = EUserStatus.PENDING.toString();
        userProfile.pkiDn = UNREGISTERED_USER_PKIDN;

        Invitation invitation = new Invitation();
        invitation.expirationDate = dateUtil.manipulateDate(currDate, Calendar.DATE, PROFILE_EXPIRATION_DAYS);
        invitation.id = (stringUtil.getUUID());
        invitation.status = EInvitationStatus.PENDING_USER_ACCEPTANCE.toString();

        userProfile.invitation = invitation;
        userProfile.isSystemProfile = false;
        userProfile.createdDate = new Date();
        userProfile.createdBy = getFullName();
        userProfile.createdById = getCurrentUser().getId();

        UserProfileWrapper wrapper = new UserProfileWrapper();
        // Add Pre Access Role so that user can accept the invitation
        if (!roleManager.isRoleRefFound(PRE_ACCESS_ROLE_ID, userProfile.roleRefs)) {
            userProfile.roleRefs.add(roleManager.getPreAccessRoleRef());
        }

        try {
            String urlString = invitationManager.getInvitationUrl(userProfile.invitation.id, EInvitationType.SINGLE.toString());
            wrapper.messages.add(userEmailManager.buildSingleInvitationEmail(userProfile, userProfile.invitation.status, urlString));
            invitation.sentDate = currDate;
        } catch (ApplicationException e) {
            invitation.sentDate = null;
            logger.error("Error unable to send invitation email. Exception reason: " + e.getMessage());
        }
        wrapper.profile = userDao.insert(userProfile);
        return wrapper;
    }

    private String getFullName() {
        return getCurrentUser().fullName;
    }

    public CurrentUser getCurrentProfile(Map<String, FeatureFlag> featureFlagMap) {
        String id = getCurrentUser().id;

        UserProfile profile = userDao.findById(id);
        roleUtil.allowActiveRoles(profile);

        CurrentUser currentUser = objectMapper.getObject(CurrentUser.class, profile);
        currentUser.effectiveEndpoints = userUtil.getEffectiveEndpoints(profile, currentUser, featureFlagMap);
        logger.info("effectiveEndpoints.size = " + currentUser.effectiveEndpoints.size());
        userUtil.mapElementsAndStates(profile, currentUser, featureFlagMap);
        return currentUser;
    }

    public boolean isOwnProfileEditingAllowed() {
        return userConfigurationManager.isOwnProfileEditingAllowed();
    }

    public List<UserProfile> getProfilesByEmailPattern(@NotNull String email) {
        List<UserProfile> refDataList = new ArrayList<>();

        // Don't perform search if email string is null or empty
        if (email.trim().length() == 0) {
            return refDataList;
        }

        List<UserProfile> userProfileDOs = userDao.getActiveProfilesByEmailPattern(getCurrentUser().currentOrgId, email);

        for (UserProfile userProfileDO : userProfileDOs) {
            UserProfile refData = new UserProfile();
            refData.email = userProfileDO.email;
            refData.setId(userProfileDO.getId());
            refData.firstName = userProfileDO.firstName;
            refData.lastName = userProfileDO.lastName;
            refData.profileExpirationDate = userProfileDO.profileExpirationDate;

            if (null != userProfileDO.phoneNumbers && !userProfileDO.phoneNumbers.isEmpty()) {
                refData.phoneNumbers = new ArrayList<>(userProfileDO.phoneNumbers);
            }

            refData.profileName = userProfileDO.profileName;
            refData.pkiDn = userProfileDO.pkiDn;

            refData.userProfileStatus = userProfileDO.userProfileStatus;
            refDataList.add(refData);
        }
        return refDataList;
    }


    public UserProfile getUserProfile() {
        String id = getCurrentUser().id;

        if (id == null) {
            this.logger.error("CurrentUserBt Profile ID not found!");
            return null;
        }
        return userDao.findById(id);
    }

    public UserProfile updateProfileByAdmin(AdminProfileUpdate profileUpdate) {
        verifyAdminProfileUpdate(profileUpdate);

        UserProfile profile = userDao.findById(profileUpdate.id);

        if (!isOwnProfileEditingAllowed()
                && (profile.pkiDn.equals(getCurrentUser().pkiDn) || profileUpdate.pkiDn.equals(getCurrentUser().pkiDn))) {
            throw new ValidationException("Cannot edit your own profile");
        }

        profile.profileName = profileUpdate.profileName;
        profile.profileExpirationDate = profileUpdate.expirationDate;
        profile.firstName = profileUpdate.firstName;
        profile.lastName = profileUpdate.lastName;
        profile.email = profileUpdate.email;
        profile.phoneNumbers = profileUpdate.phone;
        profile.pkiDn = profileUpdate.pkiDn;
        profile.reasonForAccess = profileUpdate.reasonForAccess;
        profile.updatedBy = getFullName();
        profile.businessIntelligenceId = profileUpdate.businessIntelligenceId;

        return userDao.update(profile);
    }

    private void verifyAdminProfileUpdate(AdminProfileUpdate profileUpdate) {
        List<String> errors = new ArrayList<>();
        if (profileUpdate.id == null) {
            errors.add("Profile id must be provided");
        }
        if (profileUpdate.profileName == null) {
            errors.add("Profile name must be provided");
        }
        if (profileUpdate.firstName == null) {
            errors.add("First name must be provided");
        }
        if (profileUpdate.lastName == null) {
            errors.add("Last name must be provided");
        }
        if (profileUpdate.email == null) {
            errors.add("Email address must be provided");
        }
        if (profileUpdate.phone == null || profileUpdate.phone.isEmpty()) {
            errors.add("Phone number must be provided");
        }
        if (profileUpdate.pkiDn == null) {
            errors.add("PKIDN must be provided");
        }
        if (profileUpdate.reasonForAccess == null) {
            errors.add("Reason for access must be provided");
        }

        if (!errors.isEmpty()) {
            String message = String.join(". ", errors);
            throw new FatalProcessingException(message);
        }
    }

    public UserProfile saveUserPermissions(@NotNull @Valid UserProfile userProfile) {

        UserProfile persistedProfile = userDao.findById(userProfile.getId());

        List<PermissionRef> permIn = userProfile.assignedPermissions;
        List<PermissionRef> permDb = persistedProfile.assignedPermissions;

        if (permDb == null) {
            permDb = new ArrayList<>();
        }
        if (permIn == null) {
            permIn = new ArrayList<>();
        }
        List<PermissionRef> permsToUpdate = listUtil
                .getUpdatedItems(permDb,
                        permIn);

        listUtil.updateItems(permDb, permsToUpdate);

        List<PermissionRef> permsToAdd = listUtil.subtractList(
                permIn,
                permDb);

        permDb.addAll(permsToAdd);

        List<PermissionRef> permsToRemove = listUtil.subtractList(
                permDb,
                permIn);

        permDb.removeAll(permsToRemove);

        persistedProfile.assignedPermissions = permDb;
        persistedProfile.updatedBy = getFullName();

        return userDao.update(persistedProfile);
    }

    private boolean doesProfileContainUserManagementRoles(UserProfile userProfile) {
        boolean isFound = false;

        Predicate<RoleRef> userAdminPredicate = roleRef -> roleRef.id.equals(USER_ADMIN_MANAGER_ROLE_ID) || roleRef.id.equals(USER_MANAGER_ROLE_ID);
        List<RoleRef> userAdminRoleRefsFound = userProfile.roleRefs.stream().filter(userAdminPredicate).collect(Collectors.toList());


        if (userAdminRoleRefsFound.size() > 0) {
            isFound = true;
        }

        return isFound;
    }

    public UserProfile saveUserRoles(boolean isUserRequestFeatureFlagActive, ProfileFeatureFlag dto) {
        return businessEventProcessor.handleEvent(this, businessEvent -> {
            businessEvent.microservice = EMicroservice.User;
            UserProfile currentUserProfile = userDao.findById(getCurrentUser().getId());
            UserProfile persistedProfile = userDao.findById(dto.userProfile.getId());

            if (!isOwnProfileEditingAllowed() && persistedProfile.pkiDn.equals(currentUserProfile.pkiDn)) {
                throw new ValidationException("Cannot edit your own profile roles");
            }

            // Current user must have assignableRoleRefs or isAllAssignableRoles to edit roles
            if (roleUtil.checkIfRoleRefsNotInCurrentUserAssignableRoles(dto.userProfile.roleRefs, currentUserProfile.assignableRoleRefs)
                    && BooleanUtils.isNotTrue(currentUserProfile.isAllAssignableRoles)) {
                throw new ApplicationException("No permission for this operation.");
            }

            boolean doesPreviousContainUserManager = doesProfileContainUserManagementRoles(persistedProfile);
            boolean doesNewContainUserManager = doesProfileContainUserManagementRoles(dto.userProfile);
            boolean canAssignUserManagerRoles = roleManager.userCanAssignManagerRoles(dto.organizationRef);
            if (!doesPreviousContainUserManager && doesNewContainUserManager && !canAssignUserManagerRoles) {
                throw new ValidationException("Cannot assign user management roles");
            }

            List<RoleRef> totalRoleRefs = new ArrayList<>();
            // get list of ids
            List<String> roleIds = getIdsFromRoleRefList(persistedProfile.roleRefs);
            // get list of system role refs and add to total list
            totalRoleRefs.addAll(roleManager.getSysRoles(roleIds));
            // add new roles to total list
            totalRoleRefs.addAll(dto.userProfile.roleRefs);

            // If current user has Assignable Roles and there are roles not in this scope,
            // add them bc we don't want to overwrite them. They're disabled in the UI
            if (BooleanUtils.isNotTrue(currentUserProfile.isAllAssignableRoles)) {
                totalRoleRefs = roleUtil.addRoleRefsNotInCurrentUserAssignableRoles(persistedProfile.roleRefs, totalRoleRefs,
                        currentUserProfile.assignableRoleRefs);
            }

            // add total roles to user's profile
            persistedProfile.roleRefs = totalRoleRefs;
            persistedProfile.updatedBy = getFullName();

            // Clear out assignableRoleRefs and isAllAssignableRoles if no roles w/Assignable Roles are assigned
            if (!roleManager.determineIfRoleWithAssignableRolesAssigned(isUserRequestFeatureFlagActive, dto.userProfile.roleRefs)) {
                persistedProfile.assignableRoleRefs = new ArrayList<>();
                persistedProfile.isAllAssignableRoles = false;
            }

            persistedProfile.profileUpdateReasons.add(addProfileUpdateReason(dto.userProfile, EProfileSection.ROLES));
            persistedProfile.recentProfileUpdateReason = null;

            UserProfile updated = userDao.update(persistedProfile);
            updateBusinessEvent(businessEvent, EBusinessEventType.UPDATE_ROLES, persistedProfile);
            return updated;
        });
    }

    void updateBusinessEvent(BusinessEventHistory businessEvent, EBusinessEventType eventType, UserProfile user) {
        businessEvent.businessEventType = eventType;
    }

    public UserProfile saveUserAssignableRoles(UserProfile userProfile) {
        UserProfile currentUserProfile = userDao.findById(getCurrentUser().getId());
        UserProfile userProfileSave = getUserProfileById(userProfile.getId());

        if (!isOwnProfileEditingAllowed() && userProfileSave.pkiDn.equals(currentUserProfile.pkiDn)) {
            throw new ValidationException("Cannot edit your own profile assignable roles");
        }

        // Current user must have assignableRoleRefs or isAllAssignableRoles to edit assignable roles
        if (roleUtil.checkIfRoleRefsNotInCurrentUserAssignableRoles(userProfile.assignableRoleRefs, currentUserProfile.assignableRoleRefs)
                && BooleanUtils.isNotTrue(currentUserProfile.isAllAssignableRoles)) {
            throw new ApplicationException("No permission for this operation.");
        }

        List<RoleRef> totalRoleRefs = new ArrayList<>();
        // get list of ids
        List<String> roleIds = getIdsFromRoleRefList(userProfileSave.assignableRoleRefs);
        // get list of system role refs and add to total list
        totalRoleRefs.addAll(roleManager.getSysRoles(roleIds));
        // add new roles to total list
        totalRoleRefs.addAll(userProfile.assignableRoleRefs);

        if (BooleanUtils.isTrue(currentUserProfile.isAllAssignableRoles)) {
            userProfileSave.isAllAssignableRoles = userProfile.isAllAssignableRoles;
        }

        if (BooleanUtils.isTrue(userProfileSave.isAllAssignableRoles)) {
            userProfileSave.assignableRoleRefs = new ArrayList<>();
        } else {
            // If current user has Assignable Roles and there are roles not in this scope,
            // add them bc we don't want to overwrite them. They're disabled in the UI
            if (BooleanUtils.isNotTrue(currentUserProfile.isAllAssignableRoles)) {
                totalRoleRefs = roleUtil.addRoleRefsNotInCurrentUserAssignableRoles(userProfileSave.assignableRoleRefs, totalRoleRefs,
                        currentUserProfile.assignableRoleRefs);
            }

            userProfileSave.assignableRoleRefs = totalRoleRefs;
        }

        userProfileSave.profileUpdateReasons.add(addProfileUpdateReason(userProfile, EProfileSection.ASSIGNABLE_ROLES));
        userProfileSave.recentProfileUpdateReason = null;

        userProfileSave.updatedBy = getFullName();
        return userDao.update(userProfileSave);
    }

    private ProfileUpdateReason addProfileUpdateReason(UserProfile userProfile, EProfileSection eProfileSection) {
        ProfileUpdateReason profileUpdateReason = new ProfileUpdateReason();
        profileUpdateReason.profileSection = eProfileSection;
        profileUpdateReason.reason = userProfile.recentProfileUpdateReason;
        UserProfile currUserProfile = userDao.findById(getCurrentUser().id);
        profileUpdateReason.updatedBy = currUserProfile.getRef();
        profileUpdateReason.updatedDate = new Date();
        return profileUpdateReason;
    }

    public List<String> getRoleIdsWithAssignableRoles(boolean isUserRequestFeatureFlagActive) {
        return roleManager.getRoleIdsWithCreateEditProfilePermission(isUserRequestFeatureFlagActive);
    }

    public List<String> getRoleIdsExcludedFromBiEmail() {
        Configuration config = getConfigurationByName("roleIdsExcludedFromBiEmail");
        List<String> roleIds = new ArrayList<>();
        if (config != null) {
            roleIds = StringUtil.convertCsvToList(config.value, StringUtil.EIncludeEmpty.Yes);
        }
        return roleIds;
    }

    public String getEmailToAddressForBiEmail() {
        Configuration config = getConfigurationByName("emailToAddressForBiEmail");
        String emailToAddress = null;
        if (config != null) {
            emailToAddress = config.value;
        }
        return emailToAddress;
    }

    public EmailMessage buildBusinessIntelligenceRoleAddedEmail(BusinessIntelligenceRolesEmailWrapper emailWrapper) {
        return userEmailManager.buildBusinessIntelligenceRoleAddedEmail(emailWrapper);
    }

    private List<String> getIdsFromRoleRefList(List<RoleRef> roleRefs) {
        return roleRefs.stream().map(RoleRef::getId).collect(Collectors.toList());
    }

    public UserProfile updateProfileAccess(@NotNull UserProfile userProfile) {
        UserProfile persistedProfile = userDao.findById(userProfile.getId());

        if (!isOwnProfileEditingAllowed() && persistedProfile.pkiDn.equals(getCurrentUser().pkiDn)) {
            throw new ValidationException("Cannot edit your own profile access");
        }

        persistedProfile.currentNodeRef = userProfile.currentNodeRef;
        persistedProfile.nodeTypeRef = userProfile.nodeTypeRef;
        persistedProfile.scopeNodeRefs = userProfile.scopeNodeRefs;
        persistedProfile.updatedBy = getFullName();
        persistedProfile.profileUpdateReasons.add(addProfileUpdateReason(userProfile, EProfileSection.ORGANIZATION_ACCESS));
        persistedProfile.recentProfileUpdateReason = null;

        return userDao.update(persistedProfile);
    }

    public UserProfile updateMyProfileInfo(MyProfileUpdate profile) {
        verifyMyProfileUpdate(profile);
        UserProfile persistedProfile = userDao.findById(profile.id);
        persistedProfile.profileName = profile.profileName;
        persistedProfile.firstName = profile.firstName;
        persistedProfile.lastName = profile.lastName;
        persistedProfile.email = profile.email;
        persistedProfile.phoneNumbers = profile.phoneNumbers;
        persistedProfile.updatedBy = getFullName();
        persistedProfile.dashboardConfiguration = profile.dashboardConfiguration;
        return userDao.update(persistedProfile);
    }

    private void verifyMyProfileUpdate(MyProfileUpdate profileUpdate) {
        List<String> errors = new ArrayList<>();
        if (profileUpdate.id == null) {
            errors.add("Profile id must be provided");
        }
        if (profileUpdate.profileName == null) {
            errors.add("Profile name must be provided");
        }
        if (profileUpdate.firstName == null) {
            errors.add("First name must be provided");
        }
        if (profileUpdate.lastName == null) {
            errors.add("Last name must be provided");
        }
        if (profileUpdate.email == null) {
            errors.add("Email address must be provided");
        }
        if (profileUpdate.phoneNumbers.isEmpty()) {
            errors.add("Phone number must be provided");
        }

        if (!errors.isEmpty()) {
            String message = String.join(". ", errors);
            throw new FatalProcessingException(message);
        }
    }

    public UserProfile updateUserProfilePKIDN(UserProfile userProfile) {
        UserProfile profile = userDao.findById(userProfile.getId());
        profile.pkiDn = userProfile.pkiDn;
        profile.updatedBy = getFullName();
        return userDao.update(profile);
    }

    public UserProfile updateUserProfileBusinessIntelligenceId(UserProfile userProfile) {
        UserProfile profile = userDao.findById(userProfile.getId());
        profile.businessIntelligenceId = getBusinessIntelligenceId(profile.pkiDn);
        profile.updatedBy = getFullName();
        return userDao.update(profile);
    }

    public long getProfileCountPerStatus(OrganizationRef organizationRef, String managedBy, String userStatus) {
        ENodeScope nodeScope;
        nodeScope = ENodeScope.valueOf(managedBy);
        return userDao.getProfileCountPerStatus(organizationRef, nodeScope, userStatus);
    }

    public long getAlmostExpiringProfileCount(OrganizationRef organizationRef, String managedBy) {
        ENodeScope nodeScope;
        nodeScope = ENodeScope.valueOf(managedBy);
        return userDao.getAlmostExpiringProfileCount(organizationRef, nodeScope, DAYS_UNTIL_PROFILE_EXPIRATION);
    }

    public List<UserProfile> getUsersWithRoleRefs(List<String> roleIds, OrganizationRef organizationRef) {
        List<UserProfile> profileDOs;
        List<UserProfile> profilesWithRoleDOs = new ArrayList<>();

        profileDOs = userDao.getUserProfilesWithStatus(organizationRef, ENodeScope.HERE_OR_ABOVE, EUserStatus.ACTIVE);

        for (UserProfile profileDO : profileDOs) {
            List<String> profileRoleIds = profileDO.roleRefs.stream().map(RoleRef::getId).collect(Collectors.toList());
            if (listUtil.doesListContainValue(profileRoleIds, roleIds)) {
                profilesWithRoleDOs.add(profileDO);
            }
        }

        return profilesWithRoleDOs;

    }

    public List<UserProfile> getUsersWithRoleRefs(List<String> roleIds, OrganizationRef organizationRef, List<String> excludePKIDns) {
        return userDao.getUserProfilesWithRoleAndStatus(organizationRef, ENodeScope.HERE_OR_ABOVE, EUserStatus.ACTIVE, roleIds, excludePKIDns);
    }

    public List<UserProfile> findActiveProfilesWithRoleRef(String roleId, List<String> excludePkidns) {
        return userDao.findActiveProfilesWithRoleRef(roleId, getCurrentUser().currentOrgId,
                userConfigurationManager.getLoginLockDays(), userConfigurationManager.getLoginReLockDays(), excludePkidns);
    }

    public List<Configuration> getAllConfigurations() {
        List<Configuration> configs = configurationManagerFactory.buildConfigurationManager().getAllConfigurations();
        configs.forEach(c -> c.userEditable = userConfigurationManager.isUserEditable(c));
        return configs;
    }

    public Configuration addUpdateConfiguration(Configuration configuration) {
        return configurationManagerFactory.buildConfigurationManager().addUpdateConfiguration(configuration);
    }

    public Configuration getConfiguration(String id) {
        return configurationManagerFactory.buildConfigurationManager().getConfiguration(id);
    }

    public Configuration getConfigurationByName(String name) {
        return configurationManagerFactory.buildConfigurationManager().getConfigurationByName(name);
    }

    private void validateUserProfileFields(UserProfile profile) {
        if (StringUtil.isEmptyOrNull(profile.profileName)) {
            throw new ValidationException("Profile Name is required");
        } else if (profile.profileExpirationDate == null) {
            throw new ValidationException("Profile Expiration Date is required");
        } else if (StringUtil.isEmptyOrNull(profile.firstName)) {
            throw new ValidationException("First Name is required");
        } else if (StringUtil.isEmptyOrNull(profile.lastName)) {
            throw new ValidationException("Last Name is required");
        } else if (StringUtil.isEmptyOrNull(profile.email)) {
            throw new ValidationException("Email is required");
        } else if (profile.phoneNumbers.isEmpty()) {
            throw new ValidationException("Phone Number is required");
        } else if (StringUtil.isEmptyOrNull(profile.reasonForAccess)) {
            throw new ValidationException("Reason for Access is required");
        } else if (StringUtil.isEmptyOrNull(profile.nodeTypeRef.getId())) {
            throw new ValidationException("Organization Level is required");
        } else if (ListUtil.isEmpty(profile.scopeNodeRefs)) {
            throw new ValidationException("Organization is required");
        }
    }

    public InitializationRoutineResult createBusinessIntelligenceIds() {
        List<UserProfile> userProfiles = userDao.findAll();

        for (UserProfile userProfile : userProfiles) {
            String pkiDn = userProfile.pkiDn;

            if (pkiDn != null) {
                userProfile.businessIntelligenceId = getBusinessIntelligenceId(pkiDn);
                userDao.update(userProfile);
            }
        }

        return new InitializationRoutineResult(InitializationRoutineResult.EStatus.Completed);
    }

    public String getBusinessIntelligenceId(String pkiDn) {
        if (pkiDn != null && !pkiDn.equalsIgnoreCase(UNREGISTERED_USER_PKIDN)) {
            String lastName = getLastName(pkiDn);
            String firstName = getFirstName(pkiDn);
            String dodedipnid = getDodedipnid(pkiDn);

            if (lastName != null && firstName != null && dodedipnid != null) {
                return lastName + "." + firstName + "." + dodedipnid;
            }
        }

        return null;
    }

    private String getDodedipnid(String pkiDn) {
        String dodedipnid = null;
        Pattern pattern = Pattern.compile("CN=.*?\\.(\\d*),");
        Matcher matcher = pattern.matcher(pkiDn);
        boolean matchFound = matcher.find();
        if (matchFound) {
            dodedipnid = matcher.group(1);
        }

        return dodedipnid;
    }

    private String getFirstName(String pkiDn) {
        String firstName = null;
        Pattern pattern = Pattern.compile("CN=([A-Za-z.s]+)[s.]*\\d*.*?,\\s*(OU\\s*=.*$)");
        Matcher matcher = pattern.matcher(pkiDn);
        boolean matchFound = matcher.find();
        if (matchFound) {
            firstName = matcher.group(1).trim();
            int index = firstName.indexOf(".");
            if (index > -1 && (index + 1 < firstName.length())) {
                firstName = firstName.substring(index + 1);
                index = firstName.indexOf(".");
                if (index > -1) {
                    firstName = firstName.substring(0, index);
                }
            }
        }

        return firstName;
    }

    private String getLastName(String pkiDn) {
        String lastName = null;
        Pattern pattern = Pattern.compile("CN=([A-Za-z.s]+)[s.]*\\d*.*?,\\s*(OU\\s*=.*$)");
        Matcher matcher = pattern.matcher(pkiDn);
        boolean matchFound = matcher.find();
        if (matchFound) {
            lastName = matcher.group(1).trim();
            int index = lastName.indexOf(".");
            if (index > -1) {
                lastName = lastName.substring(0, index);
            }
        }

        return lastName;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "OrganizationRef":
                OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                userDao.updateOrgRefs(organizationRef);
                break;
        }
    }

    public Boolean removeRoleFromProfiles(String roleId) {
        List<UserProfile> userProfiles = getUsersForRoleId(roleId);
        for (UserProfile userProfile : userProfiles) {
            userUtil.removeRoleFromProfile(userProfile, roleId);
            userProfile.updatedDate = new Date();
            userProfile.updatedBy = getFullName();
            userDao.update(userProfile);
        }
        return true;
    }

    public List<String> getUserEmailAndPhoneByName(String name) {
        List<String> info = new ArrayList<>();
        if (!StringUtil.isBlankOrNull(name)) {
            UserProfile userProfile = userDao.getUserInformationByName(StringUtils.substringBefore(name, " ").trim(), StringUtils.substringAfter(name, " ").trim());
            if (userProfile != null) {
                info.add(userProfile.email);
                info.add(userProfile.phoneNumbers.get(0).value);
            }
        }
        return info;
    }

    public int getUserExpirationWarningDays() {
        return this.userConfigurationManager.getUserExpirationWarningDays();
    }

    public List<Role> filterRolesFromFeatures(FilterRolesFromFeaturesWrapper filterRolesFromFeaturesWrapper) {
        return userUtil.filterRolesFromFeatures(filterRolesFromFeaturesWrapper);
    }

}
