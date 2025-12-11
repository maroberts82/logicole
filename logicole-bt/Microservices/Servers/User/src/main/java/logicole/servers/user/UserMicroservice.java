package logicole.servers.user;

import logicole.apis.user.IUserMicroserviceApi;
import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.system.InitializationRoutineResult;
import logicole.common.datamodels.user.AdminProfileUpdate;
import logicole.common.datamodels.user.AssignableRolesCleanupResponseWrapper;
import logicole.common.datamodels.user.BusinessIntelligenceRolesEmailWrapper;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.Endpoint;
import logicole.common.datamodels.user.FMUserOrganizationConversionResponse;
import logicole.common.datamodels.user.FMUserOrganizationWrapper;
import logicole.common.datamodels.user.FunctionalArea;
import logicole.common.datamodels.user.MyProfileUpdate;
import logicole.common.datamodels.user.OrgFeatureFlag;
import logicole.common.datamodels.user.ProfileFeatureFlag;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.UserProfileWrapper;
import logicole.common.servers.servers.Microservice;
import logicole.servers.user.business.CurrentUserManager;
import logicole.servers.user.business.EndpointManager;
import logicole.servers.user.business.FunctionalAreaManager;
import logicole.servers.user.business.PkiDnManager;
import logicole.servers.user.business.ProfileStatusManager;
import logicole.servers.user.business.UserAssignableRolesCleanupManager;
import logicole.servers.user.business.UserManager;
import logicole.servers.user.business.UserProfileOrganizationConversionManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.Date;
import java.util.List;
import java.util.Map;


@ApplicationScoped
public class UserMicroservice extends Microservice implements IUserMicroserviceApi {

    @Inject
    private UserManager userManager;
    @Inject
    private PkiDnManager pkiDnManager;
    @Inject
    private ProfileStatusManager profileStatusManager;
    @Inject
    private CurrentUserManager currentUserManager;
    @Inject
    private EndpointManager endpointManager;
    @Inject
    private FunctionalAreaManager functionalAreaManager;
    @Inject
    private UserAssignableRolesCleanupManager cleanupManager;
    @Inject
    private UserProfileOrganizationConversionManager organizationConversionManager;

    public UserMicroservice() {
        super("User");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = userManager;
    }

    @Override
    public UserProfile getUserProfileById(@QueryParam("id") String id) {
        return userManager.getUserProfileById(id);
    }

    @Override
    public UserProfile getBackupUserProfileById(@QueryParam("id") String id) {
        return userManager.getBackupUserProfileById(id);
    }

    @Override
    public UserProfile getUserProfileByUserRequestId(@QueryParam("id") String id) {
        return userManager.getUserProfileByUserRequestId(id);
    }

    @Override
    public CurrentUser getUsersCurrentProfile(String pkiDn, Map<String, FeatureFlag> featureFlagMap) {
        return currentUserManager.getUsersCurrentProfile(pkiDn, featureFlagMap);
    }

    @Override
    public UserProfile setUserLoginIpAndDate(@QueryParam("profileId") String profileId,
                                             @QueryParam("ipAddress") String ipAddress,
                                             @QueryParam("loginDate") Date loginDate) {
        return userManager.setUserLoginIpAndDate(profileId, ipAddress, loginDate);
    }

    @Override
    public CurrentUser getCurrentUserByProfileId(String profileId, Map<String, FeatureFlag> featureFlagMap) {
        return currentUserManager.getCurrentUserByProfileId(profileId, featureFlagMap);
    }

    @Override
    public Boolean cleanUpDevProfiles() {
        return userManager.cleanUpDevProfiles();
    }

    @Override
    public List<UserProfile> getUsersForNodeId(String id) {
        return userManager.getUsersForNodeId(id);
    }

    @Override
    public List<UserProfile> getUsersForRoleId(String id) {
        return userManager.getUsersForRoleId(id);
    }

    @Override
    public void updateRoleRefs(UserProfile user) {
        userManager.updateRoleRefs(user);
    }

    @Override
    public void updateAssignableRoleRefs(RoleRef roleRef) {
        userManager.updateAssignableRoleRefs(roleRef);
    }

    @Override
    public String getCntActiveUserProfiles(String pkiDn) {
        Integer count = userManager.getCntActiveUserProfiles(pkiDn);
        return count.toString();
    }

    @Override
    public UserProfileWrapper requestPkiDnUpdate(String userEmail) {
        return pkiDnManager.requestPkiDnUpdate(userEmail);
    }

    @Override
    public List<UserProfile> getActiveUserProfiles(String pkiDn) {
        return userManager.getActiveUserProfiles(pkiDn);
    }

    @Override
    public List<UserProfile> getUserProfilesByPkiDn(@QueryParam("pkiDn") String pkiDn) {
        return userManager.getUserProfilesByPkiDn(pkiDn);
    }

    @Override
    public CurrentUser setCurrentProfile(String id,
                                         Map<String, FeatureFlag> featureFlagMap) {
        return userManager.setCurrentProfile(id, featureFlagMap);
    }

    @Override
    public CurrentUser updateCurrentOrganizationRef(OrgFeatureFlag dto) {
        return userManager.updateCurrentOrganizationRef(dto);
    }

    @Override
    public List<UserProfile> getPendingUserProfiles() {
        return userManager.getPendingUserProfiles();
    }

    @Override
    public List<UserProfile> getApprovedUserProfiles(String currentNodeRefId, String ancestry, String userStatus,
                                                     String managedByOption) {
        return userManager.getApprovedUserProfiles(currentNodeRefId, ancestry, userStatus, managedByOption);
    }

    @Override
    public UserProfileWrapper addProfile(UserProfile userProfile) {
        return userManager.addProfile(userProfile);
    }

    @Override
    public UserProfile deleteUserProfile(@QueryParam("userProfileId") String userProfileId, @QueryParam("reason") String reason) {
        return profileStatusManager.deleteUserProfile(userProfileId, reason);
    }

    @Override
    public UserProfile renewUserProfile(String userProfileId, Date newExpirationDate) {
        return profileStatusManager.renewUserProfile(userProfileId, newExpirationDate);
    }

    @Override
    public CurrentUser getCurrentProfile(Map<String, FeatureFlag> featureFlagMap) {
        return userManager.getCurrentProfile(featureFlagMap);
    }

    @Override
    public List<UserProfile> getProfilesByEmail(@QueryParam("email") String email) {
        return userManager.getProfilesByEmailPattern(email);
    }

    @Override
    public UserProfile getUserProfile() {
        return userManager.getUserProfile();
    }


    @Override
    public UserProfile lockUserProfile(@QueryParam("userProfileId") String userProfileId) {
        return profileStatusManager.lockUserProfile(userProfileId);
    }

    @Override
    public UserProfile unlockUserProfile(@QueryParam("userProfileId") String userProfileId) {
        return profileStatusManager.unlockUserProfile(userProfileId);
    }

    @Override
    public UserProfile updateProfileByAdmin(AdminProfileUpdate profile) {
        return userManager.updateProfileByAdmin(profile);
    }

    @Override
    public boolean isOwnProfileEditingAllowed() {
        return userManager.isOwnProfileEditingAllowed();
    }

    @Override
    public UserProfile saveUserPermissions(UserProfile userProfile) {
        return userManager.saveUserPermissions(userProfile);
    }

    @Override
    public UserProfile saveUserRoles(@QueryParam("isUserRequestFeatureFlagActive") boolean isUserRequestFeatureFlagActive,
                                     ProfileFeatureFlag dto) {
        return userManager.saveUserRoles(isUserRequestFeatureFlagActive, dto);
    }

    @Override
    public UserProfile saveUserAssignableRoles(UserProfile userProfile) {
        return userManager.saveUserAssignableRoles(userProfile);
    }

    @Override
    public List<String> getRoleIdsWithAssignableRoles(@QueryParam("isUserRequestFeatureFlagActive") boolean isUserRequestFeatureFlagActive) {
        return userManager.getRoleIdsWithAssignableRoles(isUserRequestFeatureFlagActive);
    }

    @Override
    public List<String> getRoleIdsExcludedFromBiEmail() {
        return userManager.getRoleIdsExcludedFromBiEmail();
    }

    @Override
    public String getEmailToAddressForBiEmail() {
        return userManager.getEmailToAddressForBiEmail();
    }

    @Override
    public EmailMessage buildBusinessIntelligenceRoleAddedEmail(BusinessIntelligenceRolesEmailWrapper emailWrapper) {
        return userManager.buildBusinessIntelligenceRoleAddedEmail(emailWrapper);
    }

    @Override
    public UserProfile suspendUserProfile(@QueryParam("userProfileId") String userProfileId,
                                          @QueryParam("startDate") Date startDate, @QueryParam("endDate") Date endDate) {
        return profileStatusManager.suspendUserProfile(userProfileId, startDate, endDate);
    }

    @Override
    public UserProfile updateProfileAccess(UserProfile userProfile) {
        return userManager.updateProfileAccess(userProfile);
    }

    @Override
    public UserProfile updateMyProfileInfo(MyProfileUpdate profile) {
        return userManager.updateMyProfileInfo(profile);
    }

    @Override
    public List<UserProfile> getUserByPkiDn(@QueryParam("pkiDn") String pkiDn) {
        return userManager.getUserByPkiDn(pkiDn);
    }

    @Override
    public UserProfile updateUserProfilePKIDN(UserProfile userProfile) {
        return userManager.updateUserProfilePKIDN(userProfile);
    }

    @Override
    public UserProfile updateUserProfileBusinessIntelligenceId(UserProfile userProfile) {
        return userManager.updateUserProfileBusinessIntelligenceId(userProfile);
    }

    @Override
    public List<UserProfile> findAtLevelAndNotManagedHere(@QueryParam("levelId") String levelId, @QueryParam("currentNodeId") String currentNodeId,
                                                          @QueryParam("getPending") boolean getPending, @QueryParam("userStatus") String userStatus) {
        return userManager.findAtLevelAndNotManagedHere(levelId, currentNodeId, getPending, userStatus);
    }

    @Override
    public UserProfileWrapper updatePkiDnForUser(String updateId) {
        return pkiDnManager.updatePkiDnForUser(updateId);
    }

    @Override
    public UserProfileWrapper cancelPkiDnUpdate(String updateId) {
        return pkiDnManager.cancelPkiDnUpdate(updateId);
    }

    @Override
    public UserProfile getCurrentUserProfileByUpdateId(@QueryParam("updateId") String updateId) {
        return pkiDnManager.getCurrentUserProfileByUpdateId(updateId);
    }

    @Override
    public long getProfileCountPerStatus(OrganizationRef nodeRef, String managedBy, String userStatus) {
        return userManager.getProfileCountPerStatus(nodeRef, managedBy, userStatus);
    }

    @Override
    public long getAlmostExpiringProfileCount(OrganizationRef nodeRef,
                                         String managedBy) {
        return userManager.getAlmostExpiringProfileCount(nodeRef, managedBy);
    }

    @Override
    public List<UserProfile> getUsersWithRoleRefs(List<String> roleIds, OrganizationRef organizationRef,
                                                  List<String> excludePKIDns) {
        return userManager.getUsersWithRoleRefs(roleIds, organizationRef, excludePKIDns);
    }

    @Override
    public List<UserProfile> findActiveProfilesWithRoleRef(String roleId, List<String> excludePkidns) {
        return userManager.findActiveProfilesWithRoleRef(roleId, excludePkidns);
    }

    @Override
    public UserProfile getCurrentUserProfileByPkiDn(String pkiDn) {
        return currentUserManager.getLastUsedProfile(pkiDn);
    }

    @Override
    public List<Endpoint> findAllEndPoints() {
        return endpointManager.getAllEndpoints();
    }

    @Override
    public List<Configuration> getAllConfigurations() {
        return userManager.getAllConfigurations();
    }

    @Override
    public Configuration addUpdateConfiguration(Configuration configuration) {
        return userManager.addUpdateConfiguration(configuration);
    }

    @Override
    public Configuration getConfiguration(String id) {
        return userManager.getConfiguration(id);
    }

    @Override
    public Configuration getConfigurationByName(String name) {
        return userManager.getConfigurationByName(name);
    }

    @Override
    public FunctionalArea getFunctionalAreaById(String id){ return functionalAreaManager.getFunctionalAreaById(id); }

    @Override
    public List<FunctionalArea> getFunctionalAreasByNames(List<String> names){
        return functionalAreaManager.getFunctionalAreasByNames(names);
    }

    @Override
    public InitializationRoutineResult createBusinessIntelligenceIds() {
        return userManager.createBusinessIntelligenceIds();
    }

    @Override
    public List<String> getUserEmailAndPhoneByName(String name) {
        return userManager.getUserEmailAndPhoneByName(name);
    }

    @Override
    public int getUserExpirationWarningDays() {
        return userManager.getUserExpirationWarningDays();
    }

    @Override
    public AssignableRolesCleanupResponseWrapper cleanupAssignableRoles(boolean isRunBackup) {
        return cleanupManager.cleanupAssignableRoles(isRunBackup);
    }

    @Override
    public boolean revertAppUserProfileCollection() {
        return cleanupManager.revertAppUserProfileCollection();
    }

    @Override
    public void updateFMServiceUserOrganizations(@QueryParam("makeBackup") boolean makeBackup, FMUserOrganizationWrapper organizationWrapper) {
        organizationConversionManager.updateFMServiceUserOrganizations(makeBackup, organizationWrapper);
    }

    @Override
    public void updateFMInstallationUserOrganizations(FMUserOrganizationWrapper organizationWrapper) {
       organizationConversionManager.updateFMInstallationUserOrganizations(organizationWrapper);
    }

    @Override
    public void updateFMSiteUserOrganizations(@QueryParam("makeBackup") boolean makeBackup, FMUserOrganizationWrapper organizationWrapper) {
        organizationConversionManager.updateFMSiteUserOrganizations(makeBackup, organizationWrapper);
    }

    @Override
    public List<FMUserOrganizationConversionResponse> getFMUserOrganizationConversions() {
        return organizationConversionManager.getFMUserOrganizationConversions();
    }

    @Override
    public Boolean clearConversionResults() {
        return organizationConversionManager.clearConversionResults();
    }

    @Override
    public Boolean clearUserBackup() {
        return cleanupManager.clearUserBackup();
    }
}
