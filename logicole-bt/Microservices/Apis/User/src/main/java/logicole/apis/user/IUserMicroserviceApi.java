package logicole.apis.user;

import logicole.common.api.IConfigurationMicroserviceApi;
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

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Path("/user")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IUserMicroserviceApi extends IConfigurationMicroserviceApi {

    @GET
    @Path("/getUserProfileById")
    UserProfile getUserProfileById(@QueryParam("id") String id);

    @GET
    @Path("/getBackupUserProfileById")
    UserProfile getBackupUserProfileById(@QueryParam("id") String id);

    @GET
    @Path("/getUserProfileByUserRequestId")
    UserProfile getUserProfileByUserRequestId(@QueryParam("id") String id);

    @POST
    @Path("/getUsersCurrentProfile")
    CurrentUser getUsersCurrentProfile(@QueryParam("pkiDn") String pkiDn,
                                       Map<String, FeatureFlag> featureFlagMap);

    @POST
    @Path("/getCurrentUserByProfileId")
    CurrentUser getCurrentUserByProfileId(@QueryParam("profileId") String profileId,
                                          Map<String, FeatureFlag> featureFlagMap);

    @GET
    @Path("/cleanUpDevProfiles")
    Boolean cleanUpDevProfiles();

    @GET
    @Path("/getUsersForNodeId")
    List<UserProfile> getUsersForNodeId(@QueryParam("id") String id);

    @GET
    @Path("/getUsersForRoleId")
    List<UserProfile> getUsersForRoleId(@QueryParam("id") String id);

    @POST
    @Path("/updateRoleRefs")
    void updateRoleRefs(UserProfile user);

    @POST
    @Path("/updateAssignableRoleRefs")
    void updateAssignableRoleRefs(RoleRef roleRef);

    @GET
    @Path("/requestPkiDnUpdate")
    UserProfileWrapper requestPkiDnUpdate(@QueryParam("userEmail") String userEmail);

    @GET
    @Path("/getCntActiveUserProfiles")
    @Produces(MediaType.TEXT_PLAIN)
    String getCntActiveUserProfiles(@QueryParam("pkiDn") String pkiDn);

    @GET
    @Path("/getActiveUserProfiles")
    List<UserProfile> getActiveUserProfiles(@QueryParam("pkiDn") String pkiDn);

    @GET
    @Path("/getUserProfilesByPkiDn")
    List<UserProfile> getUserProfilesByPkiDn(@QueryParam("pkiDn") String pkiDn);

    @POST
    @Path("/setCurrentProfile")
    CurrentUser setCurrentProfile(@QueryParam("id") String id,
                                  Map<String, FeatureFlag> featureFlagMap);

    @GET
    @Path("/setUserLoginIpAndDate")
    UserProfile setUserLoginIpAndDate(@QueryParam("profileId") String profileId,
                                      @QueryParam("ipAddress") String ipAddress,
                                      @QueryParam("loginDate") Date loginDate);

    @POST
    @Path("/updateCurrentOrganizationRef")
    CurrentUser updateCurrentOrganizationRef(OrgFeatureFlag dto);

    @POST
    @Path("/getPendingUserProfiles")
    List<UserProfile> getPendingUserProfiles();

    @GET
    @Path("/getApprovedUserProfiles")
    List<UserProfile> getApprovedUserProfiles(@QueryParam("currentNodeRefId") String currentNodeRefId,
                                              @QueryParam("ancestry") String ancestry,
                                              @QueryParam("userStatus") String userStatus,
                                              @QueryParam("managedByOption") String managedByOption);

    @POST
    @Path("/addProfile")
    UserProfileWrapper addProfile(UserProfile userProfile);

    @GET
    @Path("/deleteUserProfile")
    UserProfile deleteUserProfile(@QueryParam("userProfileId") String userProfileId, @QueryParam("reason") String reason);

    @GET
    @Path("/renewUserProfile")
    UserProfile renewUserProfile(@QueryParam("userProfileId") String userProfileId,
                                 @QueryParam("newExpirationDate") Date newExpirationDate);

    @POST
    @Path("/getCurrentProfile")
    CurrentUser getCurrentProfile(Map<String, FeatureFlag> featureFlagMap);

    @GET
    @Path("/getProfilesByEmail")
    List<UserProfile> getProfilesByEmail(@QueryParam("email") String email);

    @GET
    @Path("/getUserProfile")
    UserProfile getUserProfile();

    @GET
    @Path("/lockUserProfile")
    UserProfile lockUserProfile(@QueryParam("userProfileId") String userProfileId);

    @GET
    @Path("/unlockUserProfile")
    UserProfile unlockUserProfile(@QueryParam("userProfileId") String userProfileId);

    @POST
    @Path("/updateProfileByAdmin")
    UserProfile updateProfileByAdmin(AdminProfileUpdate profile);

    @GET
    @Path("/isOwnProfileEditingAllowed")
    boolean isOwnProfileEditingAllowed();

    @POST
    @Path("/saveUserPermissions")
    UserProfile saveUserPermissions(UserProfile userProfile);

    @POST
    @Path("/saveUserRoles")
    UserProfile saveUserRoles(@QueryParam("isUserRequestFeatureFlagActive") boolean isUserRequestFeatureFlagActive,
                              ProfileFeatureFlag dto);

    @POST
    @Path("/saveUserAssignableRoles")
    UserProfile saveUserAssignableRoles(UserProfile userProfile);

    @GET
    @Path("/getRoleIdsWithAssignableRoles")
    List<String> getRoleIdsWithAssignableRoles(@QueryParam("isUserRequestFeatureFlagActive") boolean isUserRequestFeatureFlagActive);

    @GET
    @Path("/getRoleIdsExcludedFromBiEmail")
    List<String> getRoleIdsExcludedFromBiEmail();

    @GET
    @Path("/getEmailToAddressForBiEmail")
    String getEmailToAddressForBiEmail();

    @POST
    @Path("buildBusinessIntelligenceRoleAddedEmail")
    EmailMessage buildBusinessIntelligenceRoleAddedEmail(BusinessIntelligenceRolesEmailWrapper emailWrapper);

    @GET
    @Path("/suspendUserProfile")
    UserProfile suspendUserProfile(@QueryParam("userProfileId") String userProfileId,
                                   @QueryParam("startDate") Date startDate, @QueryParam("endDate") Date endDate);

    @POST
    @Path("/updateProfileAccess")
    UserProfile updateProfileAccess(UserProfile userProfile);

    @POST
    @Path("/updateMyProfileInfo")
    UserProfile updateMyProfileInfo(MyProfileUpdate profile);

    @GET
    @Path("/getUserByPkiDn")
    List<UserProfile> getUserByPkiDn(@QueryParam("pkiDn") String pkiDn);

    @POST
    @Path("/updateUserProfilePKIDN")
    UserProfile updateUserProfilePKIDN(UserProfile userProfile);

    @POST
    @Path("/updateUserProfileBusinessIntelligenceId")
    UserProfile updateUserProfileBusinessIntelligenceId(UserProfile userProfile);

    @GET
    @Path("/findAtLevelAndNotManagedHere")
    List<UserProfile> findAtLevelAndNotManagedHere(@QueryParam("levelId") String levelId, @QueryParam("currentNodeId") String currentNodeId,
                                                   @QueryParam("getPending") boolean getPending, @QueryParam("userStatus") String userStatus);

    @POST
    @Path("/updatePkiDnForUser")
    UserProfileWrapper updatePkiDnForUser(String updateId);

    @POST
    @Path("/cancelPkiDnUpdate")
    UserProfileWrapper cancelPkiDnUpdate(String updateId);

    @GET
    @Path("/getCurrentUserProfileByUpdateId")
    UserProfile getCurrentUserProfileByUpdateId(@QueryParam("updateId") String updateId);

    @POST
    @Path("/getProfileCountPerStatus")
    long getProfileCountPerStatus(OrganizationRef nodeRef,
                                  @QueryParam("managedBy") String managedBy,
                                  @QueryParam("status") String status);

    @POST
    @Path("/getAlmostExpiringProfileCount")
    long getAlmostExpiringProfileCount(OrganizationRef nodeRef,
                                  @QueryParam("managedBy") String managedBy);

    @POST
    @Path("/getUsersWithRoleRefs")
    List<UserProfile> getUsersWithRoleRefs(@QueryParam("roleIds") List<String> roleIds, OrganizationRef organizationRef,
                                           @QueryParam("excludePKIDns") List<String> excludePKIDns);

    @GET
    @Path("/findActiveProfilesWithRoleRef")
    List<UserProfile> findActiveProfilesWithRoleRef(@QueryParam("roleId") String roleId,@QueryParam("excludePkidns") List<String> excludePkidns);

    @GET
    @Path("/getCurrentUserProfileByPkiDn")
    UserProfile getCurrentUserProfileByPkiDn(@QueryParam("pkiDn") String pkiDn);

    @GET
    @Path("/findAllEndPoints")
    List<Endpoint> findAllEndPoints();

    @GET
    @Path("/getFunctionalAreaById")
    FunctionalArea getFunctionalAreaById(@QueryParam("id") String id);

    @POST
    @Path("/getFunctionalAreasByNames")
    List<FunctionalArea> getFunctionalAreasByNames(List<String> names);

    @POST
    @Path("/createBusinessIntelligenceIds")
    InitializationRoutineResult createBusinessIntelligenceIds();

    @GET
    @Path("/getUserEmailAndPhoneByName")
    List<String> getUserEmailAndPhoneByName(@QueryParam("name") String name);

    @GET
    @Path("/getUserExpirationWarningDays")
    int getUserExpirationWarningDays();

    @GET
    @Path("/cleanupAssignableRoles")
    AssignableRolesCleanupResponseWrapper cleanupAssignableRoles(@QueryParam("isRunBackup") boolean isRunBackup);

    @GET
    @Path("/revertAppUserProfileCollection")
    boolean revertAppUserProfileCollection();

    @POST
    @Path("/updateFMServiceUserOrganizations")
    void updateFMServiceUserOrganizations(@QueryParam("makeBackup") boolean makeBackup,
                                                                                 FMUserOrganizationWrapper organizationWrapper);

    @POST
    @Path("/updateFMInstallationUserOrganizations")
    void updateFMInstallationUserOrganizations(FMUserOrganizationWrapper organizationWrapper);

    @POST
    @Path("/updateFMSiteUserOrganizations")
    void updateFMSiteUserOrganizations(@QueryParam("makeBackup") boolean makeBackup, FMUserOrganizationWrapper organizationWrapper);

    @GET
    @Path("/getFMUserOrganizationConversions")
    List<FMUserOrganizationConversionResponse> getFMUserOrganizationConversions();

    @GET
    @Path("/clearConversionResults")
    Boolean clearConversionResults();

    @GET
    @Path("/clearUserBackup")
    Boolean clearUserBackup();
}
