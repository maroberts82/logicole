package logicole.servers.user;

import logicole.apis.user.IUserRequestMicroserviceApi;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserRequirement;
import logicole.common.datamodels.user.UserRequirementRef;
import logicole.common.datamodels.userRequest.*;
import logicole.common.servers.servers.Microservice;
import logicole.servers.user.business.UserRequestEmailManager;
import logicole.servers.user.business.UserRequestManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;


@ApplicationScoped
public class UserRequestMicroservice extends Microservice implements IUserRequestMicroserviceApi {
    @Inject
    private UserRequestManager userRequestManager;

    @Inject
    private UserRequestEmailManager userRequestEmailManager;

    public UserRequestMicroservice() {
        super("User Request");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = userRequestManager;
    }

    @Override
    public UserRequest getUserRequestById(String userRequestId) {
        return userRequestManager.getUserRequestById(userRequestId);
    }

    @Override
    public UserRequestDTO getUserRequestDetailsById(String userRequestId) {
        return userRequestManager.getUserRequestDetailsById(userRequestId);
    }

    @Override
    public UserRequestDTO getUserRequestDetailsByIdForCandidate(String userRequestId) {
        return userRequestManager.getUserRequestDetailsByIdForCandidate(userRequestId);
    }

    @Override
    public UserRequestDTO setUserRequestPkiDn(String userRequestId) {
        return userRequestManager.setUserRequestPkiDn(userRequestId);
    }

    @Override
    public UserRequest saveUserRequest(UserRequest userRequest) {
        return userRequestManager.saveUserRequest(userRequest);
    }

    @Override
    public UserRequest saveNewUserRequest(String userRequestId, UserRequest userRequest) {
        return userRequestManager.saveNewUserRequest(userRequestId, userRequest);
    }

    @Override
    public List<UserRequest> getAllUserRequests(String state, List<String> scopeOrgIds) {
        return userRequestManager.getAllUserRequests(state, scopeOrgIds);
    }

    @Override
    public UserRequestInfo getUserRequestDashboardStats(List<String> scopeOrgIds) {
        return userRequestManager.getUserRequestDashboardStats(scopeOrgIds);
    }

    @Override
    public String generateUserRequestId() {
        return userRequestManager.generateUserRequestId();
    }

    @Override
    public UserRequest saveUserRequestIdentification(String userRequestId, UserRequest userRequest) {
        return userRequestManager.saveUserRequestIdentification(userRequestId, userRequest);
    }

    @Override
    public UserRequestDTO saveUserRequestIdentificationForCandidate(String userRequestId, UserRequest userRequest) {
        return userRequestManager.saveUserRequestIdentificationForCandidate(userRequestId, userRequest);
    }

    @Override
    public List<ParticipantDetailsDTO> getParticipantsForUserRequest(String userRequestId) {
        return userRequestManager.getParticipantsForUserRequest(userRequestId);
    }

    @Override
    public EmailMessage buildUserRequestEmail(String name, String email, UserRequestEmailWrapper userRequestEmailWrapper) {
        return userRequestEmailManager.buildUserRequestEmail(name, email, userRequestEmailWrapper);
    }

    @Override
    public UserRequest saveUserRequestExpirationDate(String userRequestId, @NotNull Date expirationDate) {
        return userRequestManager.saveUserRequestExpirationDate(userRequestId, expirationDate);
    }

    @Override
    public UserRequest assignPrimaryAccessManager(String userRequestId) {
        return userRequestManager.assignPrimaryAccessManager(userRequestId);
    }

    @Override
    public UserRequest unassignPrimaryAccessManager(String userRequestId) {
        return userRequestManager.unassignPrimaryAccessManager(userRequestId);
    }

    @Override
    public UserRequest cancelUserRequest(String userRequestId, @NotNull String reason) {
        return userRequestManager.cancelUserRequest(userRequestId, reason);
    }

    @Override
    public UserRequestDTO declineUserRequestByCandidate(String userRequestId, String reason) {
        return userRequestManager.declineUserRequestByCandidate(userRequestId, reason);
    }

    @Override
    public UserRequest saveUserRequestAccess(boolean isUserRequestFeatureFlagActive,
                                             String userRequestId, UserRequest userRequest) {
        return userRequestManager.saveUserRequestAccess(isUserRequestFeatureFlagActive, userRequestId, userRequest);
    }

    @Override
    public UserRequest saveUserRequestRoles(boolean isUserRequestFeatureFlagActive,
                                            String userRequestId, UserRequest userRequest) {
        return userRequestManager.saveUserRequestRoles(isUserRequestFeatureFlagActive, userRequestId, userRequest);
    }

    @Override
    public UserRequest saveUserRequestAssignableRoles(String userRequestId, UserRequest userRequest) {
        return userRequestManager.saveUserRequestAssignableRoles(userRequestId, userRequest);
    }

    @Override
    public UserRequest sendToAccessManagerForReview(String userRequestId) {
        return userRequestManager.sendToAccessManagerForReview(userRequestId);
    }

    @Override
    public UserRequest sendToSupervisorForRework(String userRequestId) {
        return userRequestManager.sendToSupervisorForRework(userRequestId);
    }

    @Override
    public UserRequest withdrawFromAccessManagerForSupervisorRework(String userRequestId) {
        return userRequestManager.withdrawFromAccessManagerForSupervisorRework(userRequestId);
    }

    @Override
    public UserRequest sendToCandidateForCompletion(String userRequestId) {
        return userRequestManager.sendToCandidateForCompletion(userRequestId);
    }

    @Override
    public UserRequest withdrawFromCandidate(String userRequestId) {
        return userRequestManager.withdrawFromCandidate(userRequestId);
    }

    @Override
    public UserRequestDTO sendToAccessManagerForRequirementVerification(String userRequestId) {
        return userRequestManager.sendToAccessManagerForRequirementVerification(userRequestId);
    }

    @Override
    public UserRequest rejectByAccessManager(String userRequestId, @NotNull String reason) {
        return userRequestManager.rejectByAccessManager(userRequestId, reason);
    }

    @Override
    public UserRequest approveByAccessManager(String userRequestId) {
        return userRequestManager.approveByAccessManager(userRequestId);
    }

    @Override
    public UserRequest sendBackToRequirementVerification(String userRequestId) {
        return userRequestManager.sendBackToRequirementVerification(userRequestId);
    }

    @Override
    public UserRequest activateBySupervisor(String userRequestId, OrganizationRef firstScopedOrgRef) {
        return userRequestManager.activateBySupervisor(userRequestId, firstScopedOrgRef);
    }

    @Override
    public UserRequest addUserRequestComment(String userRequestId, String comment) {
        return userRequestManager.addUserRequestComment(userRequestId, comment);
    }

    @Override
    public UserRequest removeUserRequestComment(String userRequestId, String commentId) {
        return userRequestManager.removeUserRequestComment(userRequestId, commentId);
    }

    @Override
    public UserRequirement saveUserRequestRequirementAttachment(String userRequestId, UserRequirement requirement) {
        return userRequestManager.saveUserRequestRequirementAttachment(userRequestId, requirement);
    }

    @Override
    public UserRequirement saveUserRequestRequirementAttachmentForCandidate(String userRequestId, UserRequirement requirement) {
        return userRequestManager.saveUserRequestRequirementAttachmentForCandidate(userRequestId, requirement);
    }

    @Override
    public UserRequirement removeUserRequestRequirementAttachment(String userRequestId, String userRequestRequirementId, String fileId) {
        return userRequestManager.removeUserRequestRequirementAttachment(userRequestId, userRequestRequirementId, fileId);
    }

    @Override
    public UserRequirement removeUserRequestRequirementAttachmentForCandidate(String userRequestId, String userRequestRequirementId, String fileId) {
        return userRequestManager.removeUserRequestRequirementAttachmentForCandidate(userRequestId, userRequestRequirementId, fileId);
    }

    @Override
    public List<ParticipantDetailsDTO> getAvailableParticipants(String userRequestId, String participantType) throws IllegalAccessException {
        return userRequestManager.getAvailableParticipants(userRequestId, participantType);
    }

    @Override
    public UserRequest saveNewParticipant(String userRequestId, String participantType, String userProfileId) throws IllegalAccessException {
        return userRequestManager.saveNewParticipant(userRequestId, participantType, userProfileId);
    }

    @Override
    public List<UserRequirement> removeParticipant(String userRequestId, String userProfileId) {
        return userRequestManager.removeParticipant(userRequestId, userProfileId);
    }

    @Override
    public List<UserRequirement> reassignRequirementsToPrimaryAccessManager(String userRequestId, String userProfileId) {
        return userRequestManager.reassignRequirementsToPrimaryAccessManager(userRequestId, userProfileId);
    }

    @Override
    public List<UserRequirement> deleteRequirementsAssignedToParticipant(String userRequestId, String userProfileId) {
        return userRequestManager.deleteRequirementsAssignedToParticipant(userRequestId, userProfileId);
    }

    @Override
    public UserRequirement saveUserRequestRequirement(String userRequestId, UserRequirement userRequirement) {
        return userRequestManager.saveUserRequestRequirement(userRequestId, userRequirement);
    }

    @Override
    public UserRequirement addUserRequestRequirement(String userRequestId, UserRequirement userRequirement) {
        return userRequestManager.addUserRequestRequirement(userRequestId, userRequirement);
    }

    @Override
    public UserRequest deleteUserRequestRequirement(String userRequestId, String userRequestRequirementId) {
        return userRequestManager.deleteUserRequestRequirement(userRequestId, userRequestRequirementId);
    }

    @Override
    public UserRequirement acknowledgeTextRequirement(String requirementId, boolean acknowledge) {
        return userRequestManager.acknowledgeTextRequirement(requirementId, acknowledge);
    }

    @Override
    public UserRequirement acknowledgeTextRequirementForCandidate(String userRequestId, String requirementId, boolean acknowledge) {
        return userRequestManager.acknowledgeTextRequirementForCandidate(userRequestId, requirementId, acknowledge);
    }

    @Override
    public UserRequirement completeUserRequestRequirement(String userRequestId, String requirementId) {
        return userRequestManager.completeUserRequestRequirement(userRequestId, requirementId);
    }

    @Override
    public UserRequirement completeUserRequestRequirementForCandidate(String userRequestId, String requirementId) {
        return userRequestManager.completeUserRequestRequirementForCandidate(userRequestId, requirementId);
    }

    @Override
    public UserRequirement reworkUserRequestRequirement(String userRequestId, String requirementId) {
        return userRequestManager.reworkUserRequestRequirement(userRequestId, requirementId);
    }

    @Override
    public UserRequirement reworkUserRequestRequirementForCandidate(String userRequestId, String requirementId) {
        return userRequestManager.reworkUserRequestRequirementForCandidate(userRequestId, requirementId);
    }

    @Override
    public UserRequirement verifyUserRequestRequirement(String userRequestId, String requirementId) {
        return userRequestManager.verifyUserRequestRequirement(userRequestId, requirementId);
    }

    @Override
    public UserRequirement addUserRequestRequirementComment(String userRequestRequirementId, String comment) {
        return userRequestManager.addUserRequestRequirementComment(userRequestRequirementId, comment);
    }

    @Override
    public UserRequirement addUserRequestRequirementCommentForCandidate(String userRequestRequirementId, String comment) {
        return userRequestManager.addUserRequestRequirementCommentForCandidate(userRequestRequirementId, comment);
    }

    @Override
    public UserRequirement removeUserRequestRequirementComment(String userRequestRequirementId, String commentId) {
        return userRequestManager.removeUserRequestRequirementComment(userRequestRequirementId, commentId);
    }

    @Override
    public UserRequirement removeUserRequestRequirementCommentForCandidate(String userRequestRequirementId, String commentId) {
        return userRequestManager.removeUserRequestRequirementCommentForCandidate(userRequestRequirementId, commentId);
    }

    public void updateUserRequestRequirementRefs(UserRequirementRef userRequirementRef) {
        userRequestManager.updateUserRequestRequirementRefs(userRequirementRef);
    }

    @Override
    public void updateRoleRefs(RoleRef roleRef) {
        userRequestManager.updateRoleRefs(roleRef);
    }

    @Override
    public List<String> getDocumentTypes() {
        return userRequestManager.getDocumentTypes();
    }
}
