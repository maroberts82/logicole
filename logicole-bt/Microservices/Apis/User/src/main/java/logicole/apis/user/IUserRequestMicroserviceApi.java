package logicole.apis.user;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserRequirement;
import logicole.common.datamodels.user.UserRequirementRef;
import logicole.common.datamodels.userRequest.UserRequestInfo;
import logicole.common.datamodels.userRequest.*;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.Date;
import java.util.List;

@Path("/userRequest")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IUserRequestMicroserviceApi extends IMicroserviceApi {

    // Get Existing Requests
    @GET
    @Path("/getUserRequestById")
    UserRequest getUserRequestById(@QueryParam("userRequestId") String userRequestId);

    @GET
    @Path("/getUserRequestDetailsById")
    UserRequestDTO getUserRequestDetailsById(@QueryParam("userRequestId") String userRequestId);

    @GET
    @Path("/getUserRequestDetailsByIdForCandidate")
    UserRequestDTO getUserRequestDetailsByIdForCandidate(@QueryParam("userRequestId") String userRequestId);

    @GET
    @Path("/setUserRequestPkiDn")
    UserRequestDTO setUserRequestPkiDn(@QueryParam("userRequestId") String userRequestId);

    @POST
    @Path("/saveUserRequest")
    UserRequest saveUserRequest(UserRequest userRequest);

    @POST
    @Path("/saveNewUserRequest")
    UserRequest saveNewUserRequest(@QueryParam("userRequestId") String userRequestId, UserRequest userRequest);

    @POST
    @Path("/getAllUserRequests")
    List<UserRequest> getAllUserRequests(@QueryParam("userRequestState") String userRequestState, List<String> scopeOrgIds) throws IllegalAccessException;

    @POST
    @Path("/getUserRequestDashboardStats")
    UserRequestInfo getUserRequestDashboardStats(List<String> scopeOrgIds);

    @GET
    @Path("/generateUserRequestId")
    String generateUserRequestId();

    @POST
    @Path("/saveUserRequestIdentification")
    UserRequest saveUserRequestIdentification(@QueryParam("userRequestId") String userRequestId, UserRequest userRequest);

    @POST
    @Path("/saveUserRequestIdentificationForCandidate")
    UserRequestDTO saveUserRequestIdentificationForCandidate(@QueryParam("userRequestId") String userRequestId, UserRequest userRequest);

    @GET
    @Path("/getParticipantsForUserRequest")
    List<ParticipantDetailsDTO> getParticipantsForUserRequest(@QueryParam("userRequestId") String userRequestId);

    @POST
    @Path("/buildUserRequestEmail")
    EmailMessage buildUserRequestEmail(@QueryParam("name") String name, @QueryParam("email") String email, UserRequestEmailWrapper userRequestEmailWrapper);

    @POST
    @Path("/saveUserRequestExpirationDate")
    UserRequest saveUserRequestExpirationDate(@QueryParam("userRequestId") String userRequestId, @NotNull Date expirationDate);

    @GET
    @Path("/assignPrimaryAccessManager")
    UserRequest assignPrimaryAccessManager(@QueryParam("userRequestId") String userRequestId);

    @GET
    @Path("/unassignPrimaryAccessManager")
    UserRequest unassignPrimaryAccessManager(@QueryParam("userRequestId") String userRequestId);

    @GET
    @Path("/cancelUserRequest")
    UserRequest cancelUserRequest(@QueryParam("userRequestId") String userRequestId, @NotNull @QueryParam("reason") String reason);

    @GET
    @Path("/declineUserRequestByCandidate")
    UserRequestDTO declineUserRequestByCandidate(@QueryParam("userRequestId") String userRequestId, @QueryParam("reason") String reason);

    @POST
    @Path("/saveUserRequestAccess")
    UserRequest saveUserRequestAccess(@QueryParam("isUserRequestFeatureFlagActive") boolean isUserRequestFeatureFlagActive,
                                      @QueryParam("userRequestId") String userRequestId, UserRequest userRequest);

    @POST
    @Path("/saveUserRequestRoles")
    UserRequest saveUserRequestRoles(@QueryParam("isUserRequestFeatureFlagActive") boolean isUserRequestFeatureFlagActive,
                                     @QueryParam("userRequestId") String userRequestId, UserRequest userRequest);

    @POST
    @Path("/saveUserRequestAssignableRoles")
    UserRequest saveUserRequestAssignableRoles(@QueryParam("userRequestId") String userRequestId, UserRequest userRequest);

    @POST
    @Path("/saveUserRequestRequirementAttachment")
    UserRequirement saveUserRequestRequirementAttachment(@QueryParam("userRequestId") String userRequestId, UserRequirement requirement);

    @POST
    @Path("/saveUserRequestRequirementAttachmentForCandidate")
    UserRequirement saveUserRequestRequirementAttachmentForCandidate(@QueryParam("userRequestId") String userRequestId, UserRequirement requirement);

    @GET
    @Path("/removeUserRequestRequirementAttachment")
    UserRequirement removeUserRequestRequirementAttachment(@QueryParam("userRequestId") String userRequestId, @QueryParam("requirementId") String requirementId, @QueryParam("fileId") String fileId);

    @GET
    @Path("/removeUserRequestRequirementAttachmentForCandidate")
    UserRequirement removeUserRequestRequirementAttachmentForCandidate(@QueryParam("userRequestId") String userRequestId, @QueryParam("requirementId") String requirementId, @QueryParam("fileId") String fileId);

    @POST
    @Path("/addUserRequestComment")
    UserRequest addUserRequestComment(@QueryParam("userRequestId") String userRequestId,
                                      String comment);

    @GET
    @Path("/removeUserRequestComment")
    UserRequest removeUserRequestComment(@QueryParam("userRequestId") String userRequestId,
                                         @QueryParam("commentId") String commentId);

    // START State Transitions

    @GET
    @Path("/sendToAccessManagerForReview")
    UserRequest sendToAccessManagerForReview(@QueryParam("userRequestId") String userRequestId);

    @GET
    @Path("/sendToSupervisorForRework")
    UserRequest sendToSupervisorForRework(@QueryParam("userRequestId") String userRequestId);

    @GET
    @Path("/withdrawFromAccessManagerForSupervisorRework")
    UserRequest withdrawFromAccessManagerForSupervisorRework(@QueryParam("userRequestId") String userRequestId);

    @GET
    @Path("/sendToCandidateForCompletion")
    UserRequest sendToCandidateForCompletion(@QueryParam("userRequestId") String userRequestId);

    @GET
    @Path("/withdrawFromCandidate")
    UserRequest withdrawFromCandidate(@QueryParam("userRequestId") String userRequestId);

    @GET
    @Path("/sendToAccessManagerForRequirementVerification")
    UserRequestDTO sendToAccessManagerForRequirementVerification(@QueryParam("userRequestId") String userRequestId);

    @GET
    @Path("/rejectByAccessManager")
    UserRequest rejectByAccessManager(@QueryParam("userRequestId") String userRequestId, @NotNull @QueryParam("reason") String reason);

    @GET
    @Path("/approveByAccessManager")
    UserRequest approveByAccessManager(@QueryParam("userRequestId") String userRequestId);

    @GET
    @Path("/sendBackToRequirementVerification")
    UserRequest sendBackToRequirementVerification(@QueryParam("userRequestId") String userRequestId);

    @POST
    @Path("/activateBySupervisor")
    UserRequest activateBySupervisor(@QueryParam("userRequestId") String userRequestId, OrganizationRef firstScopedOrgRef);

    // END State Transitions

    @GET
    @Path("/getAvailableParticipants")
    List<ParticipantDetailsDTO> getAvailableParticipants(@QueryParam("userRequestId") String userRequestId,
                                                         @QueryParam("participantType") String participantType) throws IllegalAccessException ;

    @GET
    @Path("/saveNewParticipant")
    UserRequest saveNewParticipant(@QueryParam("userRequestId") String userRequestId,
                                          @QueryParam("participantType") String participantType,
                                          @QueryParam("userProfileId") String userProfileId) throws IllegalAccessException;

    @GET
    @Path("/removeParticipant")
    List<UserRequirement> removeParticipant(@QueryParam("userRequestId") String userRequestId,
                                            @QueryParam("userProfileId") String userProfileId);

    @GET
    @Path("/reassignRequirementsToPrimaryAccessManager")
    List<UserRequirement> reassignRequirementsToPrimaryAccessManager(@QueryParam("userRequestId") String userRequestId,
                                                                     @QueryParam("userProfileId") String userProfileId);

    @GET
    @Path("/deleteRequirementsAssignedToParticipant")
    List<UserRequirement> deleteRequirementsAssignedToParticipant(@QueryParam("userRequestId") String userRequestId,
                                                                  @QueryParam("userProfileId") String userProfileId);

    @POST
    @Path("/saveUserRequestRequirement")
    UserRequirement saveUserRequestRequirement(@QueryParam("userRequestId") String userRequestId, UserRequirement userRequirement);

    @POST
    @Path("/addUserRequestRequirement")
    UserRequirement addUserRequestRequirement(@QueryParam("userRequestId") String userRequestId, UserRequirement userRequirement);

    @GET
    @Path("/deleteUserRequestRequirement")
    UserRequest deleteUserRequestRequirement(@QueryParam("userRequestId") String userRequestId, @QueryParam("requirementId") String requirementId);

    @GET
    @Path("/acknowledgeTextRequirement")
    UserRequirement acknowledgeTextRequirement(@QueryParam("requirementId") String requirementId,
                                               @QueryParam("acknowledge") boolean acknowledge);

    @GET
    @Path("/acknowledgeTextRequirementForCandidate")
    UserRequirement acknowledgeTextRequirementForCandidate(@QueryParam("userRequestId") String userRequestId,
                                                           @QueryParam("requirementId") String requirementId, @QueryParam("acknowledge") boolean acknowledge);

    @GET
    @Path("/completeUserRequestRequirement")
    UserRequirement completeUserRequestRequirement(@QueryParam("userRequestId") String userRequestId,
                                                   @QueryParam("requirementId") String requirementId);

    @GET
    @Path("/completeUserRequestRequirementForCandidate")
    UserRequirement completeUserRequestRequirementForCandidate(@QueryParam("userRequestId") String userRequestId,
                                                               @QueryParam("requirementId") String requirementId);

    @GET
    @Path("/reworkUserRequestRequirement")
    UserRequirement reworkUserRequestRequirement(@QueryParam("userRequestId") String userRequestId,
                                                 @QueryParam("requirementId") String requirementId);

    @GET
    @Path("/reworkUserRequestRequirementForCandidate")
    UserRequirement reworkUserRequestRequirementForCandidate(@QueryParam("userRequestId") String userRequestId,
                                                             @QueryParam("requirementId") String requirementId);

    @GET
    @Path("/verifyUserRequestRequirement")
    UserRequirement verifyUserRequestRequirement(@QueryParam("userRequestId") String userRequestId,
                                                 @QueryParam("requirementId") String requirementId);

    @POST
    @Path("/addUserRequestRequirementComment")
    UserRequirement addUserRequestRequirementComment(@QueryParam("userRequestRequirementId") String userRequestRequirementId,
                                                     String comment);

    @POST
    @Path("/addUserRequestRequirementCommentForCandidate")
    UserRequirement addUserRequestRequirementCommentForCandidate(@QueryParam("userRequestRequirementId") String userRequestRequirementId,
                                                                 String comment);

    @POST
    @Path("/removeUserRequestRequirementComment")
    UserRequirement removeUserRequestRequirementComment(@QueryParam("userRequestRequirementId") String userRequestRequirementId,
                                                        @QueryParam("commentId") String commentId);

    @POST
    @Path("/removeUserRequestRequirementCommentForCandidate")
    UserRequirement removeUserRequestRequirementCommentForCandidate(@QueryParam("userRequestRequirementId") String userRequestRequirementId,
                                                                    @QueryParam("commentId") String commentId);

    @POST
    @Path("/updateUserRequestRequirementRefs")
    void updateUserRequestRequirementRefs(UserRequirementRef userRequirementRef);

    @POST
    @Path("/updateRoleRefs")
    void updateRoleRefs(RoleRef roleRef);

    @GET
    @Path("/getDocumentTypes")
    List<String> getDocumentTypes();
}
