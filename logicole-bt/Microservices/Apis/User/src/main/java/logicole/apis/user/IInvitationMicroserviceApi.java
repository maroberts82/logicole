package logicole.apis.user;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.*;
import logicole.common.general.exception.ApplicationException;

import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/invitation")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IInvitationMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/acceptGroupInvitation")
    UserProfile acceptGroupInvitation(UserProfile userProfile) throws ApplicationException;

    @POST
    @Path("/acceptInvitationByPendingUser")
    UserProfile acceptInvitationByPendingUser(UserProfile userProfile) throws ApplicationException;

    @POST
    @Path("/approveInvitationByManager")
    UserProfile approveInvitationByManager(UserProfile userProfile);

    @POST
    @Path("/createInvitation")
    GroupInvitation createInvitation(GroupInvitation groupInvitation) throws ApplicationException;

    @GET
    @Path("/denyGroupInvitationByManager")
    UserProfile denyGroupInvitationByManager(@QueryParam("userProfileId") String userProfileId, @QueryParam("reason") String reason) throws ApplicationException;

    @GET
    @Path("/denyGroupInvitationByUser")
    boolean denyGroupInvitationByUser(@QueryParam("invitationId") String userProfileId);

    @GET
    @Path("/denySingleInvitationByAdmin")
    UserProfile denySingleInvitationByAdmin(@QueryParam("invitationId") String invitationId, @QueryParam("reason") String reason) throws ApplicationException;

    @GET
    @Path("/denySingleInvitationByUser")
    boolean denySingleInvitationByUser(@QueryParam("invitationId") String invitationId);

    @POST
    @Path("/getAllGroupInvitations")
    List<GroupInvitation> getAllGroupInvitations(OrganizationRef organizationRef);

    @GET
    @Path("/getGroupInvitation")
    GroupInvitation getGroupInvitation(@QueryParam("invitationId") String invitationId);

    @GET
    @Path("/getGroupInvitationCounts")
    Integer getGroupInvitationCounts(@QueryParam("groupInvitationId") String groupInvitationId, @QueryParam("status") EUserStatus userProfileStatus);

    @Produces(MediaType.TEXT_PLAIN)
    @GET
    @Path("/getGroupInvitationUrl")
    String getGroupInvitationUrl(@QueryParam("invitationId") String invitationId) throws ApplicationException;

    @GET
    @Path("/getProfilesByGroupInvitationId")
    List<GroupInvitationProfileTableData> getProfilesByGroupInvitationId(@QueryParam("groupInvitationId") String groupInvitationId);

    @GET
    @Path("/getProfileByInvitationId")
    UserProfile getProfileByInvitationId(@QueryParam("invitationId") String invitationId);

    @GET
    @Path("/resendInvitation")
    UserProfileWrapper resendInvitation(@QueryParam("invitationId") String invitationId) throws ApplicationException;

    @POST
    @Path("/updateGroupInvitation")
    GroupInvitation updateGroupInvitation(@QueryParam("isUserRequestFeatureFlagActive") boolean isUserRequestFeatureFlagActive,
                                          GroupInvitation groupInvitation) throws ApplicationException;

    @POST
    @Path("/saveGroupInvitationAssignableRoles")
    GroupInvitation saveGroupInvitationAssignableRoles(GroupInvitation groupInvitation);

    @POST
    @Path("/findAtLevelAndNotManagedHere")
    List<GroupInvitation> findAtLevelAndNotManagedHere(@QueryParam("levelId") String levelId, @QueryParam("currentNodeId") String currentNodeId);

    @POST
    @Path("/updateProfileInvitationByAdmin")
    UserProfile updateProfileInvitationByAdmin(AdminProfileUpdate profile);

    @GET
    @Path("/getProfileByGroupInvitationId")
    UserProfile getProfileByGroupInvitationId(@QueryParam("groupInvitationId") String groupInvitationId) throws ApplicationException;

    @GET
    @Path("/sendUserInvitationDecisionEmail")
    EmailMessage sendUserInvitationDecisionEmail(@QueryParam("userProfileId") String userProfileId, @QueryParam("isSingleInvite") boolean isSingleInvite) throws ApplicationException;

    @GET
    @Path("/sendActivatedByManagerEmail")
    EmailMessage sendActivatedByManagerEmail(@QueryParam("userProfileId") String userProfileId) throws ApplicationException;

    @GET
    @Path("/sendManagerDeniedEmail")
    EmailMessage sendManagerDeniedEmail(@QueryParam("userProfileId") String userProfileId) throws ApplicationException;

    @GET
    @Path("/sendManagerApprovedEmail")
    EmailMessage sendManagerApprovedEmail(@QueryParam("userProfileId") String userProfileId) throws ApplicationException;

    @GET
    @Path("/getInvitationDashboardStats")
    InvitationDashboardInfo getInvitationDashboardStats() throws ApplicationException;

    @GET
    @Path("/getGroupInvitationsForNodeId")
    List<GroupInvitation> getGroupInvitationsForNodeId(@QueryParam("id") String id);

}
