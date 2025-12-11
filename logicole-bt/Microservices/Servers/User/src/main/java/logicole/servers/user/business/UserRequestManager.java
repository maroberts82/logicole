package logicole.servers.user.business;

import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.EUserStatus;
import logicole.common.datamodels.user.Role;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.datamodels.user.UserRequirement;
import logicole.common.datamodels.user.UserRequirementRef;
import logicole.common.datamodels.userRequest.ParticipantDetailsDTO;
import logicole.common.datamodels.userRequest.UserRequest;
import logicole.common.datamodels.userRequest.UserRequestComment;
import logicole.common.datamodels.userRequest.UserRequestDTO;
import logicole.common.datamodels.userRequest.UserRequestInfo;
import logicole.common.datamodels.userRequest.UserRequestRequirementComment;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.user.dao.RoleDao;
import logicole.servers.user.dao.UserDao;
import logicole.servers.user.dao.UserRequestDao;
import logicole.servers.user.dao.UserRequirementsDao;
import org.apache.commons.lang3.BooleanUtils;
import org.bson.types.ObjectId;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static logicole.common.datamodels.user.RoleConstants.AUTHORIZED_ROLE_ID;
import static logicole.common.datamodels.user.RoleConstants.PRE_ACCESS_ROLE_ID;

@ApplicationScoped
public class UserRequestManager extends BaseManager {

    private static final String USER_REQUEST_DOES_NOT_EXIST = "User Request does not exist";
    private static final String USER_REQUEST_REQUIREMENT_DOES_NOT_EXIST = "User Request Requirement does not exist";
    private static final String USER_REQUEST_EXPIRED = "This User Request has expired";
    private static final String CANNOT_TRANSITION = "User Request cannot be transitioned to this state";
    private static final String REMOVE_YOUR_OWN_COMMENTS = "You can only remove your own comments";

    public static final String ACCESS_MANAGER_ROLE_ID = "5d8e0541b80fa0470040628e";
    public static final String SUPERVISOR_ROLE_ID = "5d8e05aab80fa0470040628f";
    public static final String ACCESS_REVIEWER_ROLE_ID = "5d9f37de5e5bba402bce6334";
    private static final String READ_ONLY_USER_REQUEST_MANAGEMENT_ROLE_ID = "5e5ead9a5ba9417fa8786cf3";

    @Inject
    private ConfigurationManagerFactory configurationManagerFactory;
    @Inject
    private UserRequestDao userRequestDao;
    @Inject
    private UserDao userDao;
    @Inject
    private RoleManager roleManager;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private RoleUtil roleUtil;
    @Inject
    private UserRequirementsDao userRequirementsDao;
    @Inject
    private RoleDao roleDao;

    private UserConfigurationManager userConfigurationManager;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = userRequestDao;
        userConfigurationManager = configurationManagerFactory.buildConfigurationManager();
    }

    public UserRequest getUserRequestById(String userRequestId) {
        UserRequest userRequest = userRequestDao.findById(userRequestId);

        if (userRequest == null) {
            throw new ApplicationException(USER_REQUEST_DOES_NOT_EXIST);
        }
        return userRequest;
    }

    public UserRequirement getUserRequestRequirementById(String userRequestRequirementId) {
        UserRequirement userRequirement = userRequirementsDao.findById(userRequestRequirementId);

        if (userRequirement == null) {
            throw new ApplicationException(USER_REQUEST_REQUIREMENT_DOES_NOT_EXIST);
        }
        return userRequirement;
    }

    public UserRequestDTO getUserRequestDetailsById(String userRequestId) {
        UserRequest userRequest = getUserRequestById(userRequestId);

        UserRequestDTO userRequestDTO = UserRequestDTO.getUserRequestDTO(userRequest);
        if (userRequest.userRequirementRefs != null && !userRequest.userRequirementRefs.isEmpty()) {
            userRequestDTO.requirements = getAllRequirementDetails(userRequest.userRequirementRefs);
        } else {
            userRequestDTO.requirements = new ArrayList<>();
        }

        return userRequestDTO;
    }

    public UserRequestDTO getUserRequestDetailsByIdForCandidate(String userRequestId) {
        UserRequest userRequest = getUserRequestById(userRequestId);

        if (dateUtil.isDateInPast(userRequest.expirationDate)) {
            throw new ApplicationException(USER_REQUEST_EXPIRED);
        }

        if (!StringUtil.isEmptyOrNull(userRequest.pkiDn)
                && !isCandidateOfCurrentUserRequest(userRequest)) {
            throw new ApplicationException("No permission to view User Request");
        }

        UserRequestDTO userRequestDTO = UserRequestDTO.getUserRequestDTOForCandidate(userRequest);
        if (userRequest.userRequirementRefs != null && !userRequest.userRequirementRefs.isEmpty()) {
            userRequestDTO.requirements = new ArrayList<>();
            List<UserRequirement> requirementDetails = getAllRequirementDetails(userRequest.userRequirementRefs);
            for (UserRequirement requirementDetail: requirementDetails) {
                if (requirementDetail.supplyingParty.participantType.equals(UserRequest.EParticipantType.CANDIDATE)) {
                    userRequestDTO.requirements.add(requirementDetail);
                }
            }
        } else {
            userRequestDTO.requirements = new ArrayList<>();
        }

        return userRequestDTO;
    }

    private List<UserRequirement> getAllRequirementDetails(List<UserRequirementRef> requirementRefs) {
        List<UserRequirement> requirementDetails = new ArrayList<>();

        for (UserRequirementRef requirementRef: requirementRefs) {
            UserRequirement requirementDetail = getUserRequestRequirementById(requirementRef.getId());
            requirementDetails.add(requirementDetail);
        }
        return requirementDetails;
    }

    public UserRequestDTO setUserRequestPkiDn(String userRequestId) {
        UserRequest userRequestSave = getUserRequestById(userRequestId);
        UserRequestDTO userRequestDTO = UserRequestDTO.getUserRequestDTOForCandidate(userRequestSave);

        // Don't save the pkiDn after the request has reached Requirement Verification
        if (userRequestDTO.state.equals(UserRequest.EState.REQUIREMENT_VERIFICATION)
                || userRequestDTO.state.equals(UserRequest.EState.ACCESS_MANAGER_APPROVED)
                || userRequestDTO.state.equals(UserRequest.EState.ACCESS_MANAGER_REJECTED)
                || userRequestDTO.state.equals(UserRequest.EState.ACTIVATED)
                || userRequestDTO.state.equals(UserRequest.EState.CANCELLED)
                || userRequestDTO.state.equals(UserRequest.EState.USER_DECLINED)) {
            return userRequestDTO;
        }

        userRequestSave.pkiDn = getCurrentUser().pkiDn;
        saveUserRequest(userRequestSave);
        userRequestDTO = UserRequestDTO.getUserRequestDTOForCandidate(userRequestSave);

        return userRequestDTO;
    }

    public UserRequest saveNewUserRequest(String userRequestId, UserRequest userRequest) {
        UserRequest userRequestUpdate = userRequestDao.findById(userRequestId);

        if (userRequestUpdate != null){
            userRequestUpdate.profileName = userRequest.profileName;
            userRequestUpdate.firstName = userRequest.firstName;
            userRequestUpdate.lastName = userRequest.lastName;
            userRequestUpdate.email = userRequest.email;
            userRequestUpdate.phoneNumbers = userRequest.phoneNumbers;
            userRequestUpdate.profileExpirationDate = userRequest.profileExpirationDate;
            userRequestUpdate.reasonForAccess = userRequest.reasonForAccess;

            return saveUserRequest(userRequestUpdate);
        } else {

            userRequest._id = new ObjectId(userRequestId);
            userRequest._metadata.createdDate = new Date();
            userRequest.expirationDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, userConfigurationManager.getUserRequestExpirationDays());
            userRequest.state = UserRequest.EState.PRESUBMITTAL;

            UserProfileRef userProfileRef = new UserProfileRef();
            userProfileRef.id = getCurrentUser().getId();
            userProfileRef.fullName = getCurrentUser().fullName;

            UserRequest.Participant participant = new UserRequest.Participant();
            participant.userProfileRef = userProfileRef;
            participant.participantType = UserRequest.EParticipantType.SUPERVISOR;
            userRequest.participants.add(participant);

            return userRequestDao.insert(userRequest, false);
        }
    }

    public UserRequest saveUserRequest (UserRequest userRequest) {
        return userRequestDao.update(userRequest);
    }

    public List<UserRequest> getAllUserRequests(String state, List<String> scopeOrgIds) {
        List<UserRequest> userRequests = new ArrayList<>();
        UserProfile profile = userDao.findById(getCurrentUser().getId());

        if (profile != null) {
            if (roleManager.isRoleRefFound(ACCESS_MANAGER_ROLE_ID, profile.roleRefs)
                    || roleManager.isRoleRefFound(READ_ONLY_USER_REQUEST_MANAGEMENT_ROLE_ID, profile.roleRefs)) {
                userRequests = userRequestDao.getAllUserRequestsByNodeScope(scopeOrgIds, UserRequest.EState.fromString(state));
            } else if (roleManager.isRoleRefFound(SUPERVISOR_ROLE_ID, profile.roleRefs)) {
                userRequests = userRequestDao.getAllUserRequestByUser(profile.getId(), profile.currentNodeRef.getId(),
                        UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.fromString(state));
            } else if (roleManager.isRoleRefFound(ACCESS_REVIEWER_ROLE_ID, profile.roleRefs)) {
                userRequests = userRequestDao.getAllUserRequestByUserAndNodeScope(profile.getId(), scopeOrgIds,
                        UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.fromString(state));
            }
        } else {
            throw new ApplicationException("Cannot retrieve User Requests");
        }

        return userRequests;
    }

    public UserRequestInfo getUserRequestDashboardStats(List<String> scopeNodeIds) {
        UserRequestInfo info = new UserRequestInfo();
        UserProfile profile = userDao.findById(getCurrentUser().getId());

        if (roleManager.isRoleRefFound(ACCESS_MANAGER_ROLE_ID, profile.roleRefs)
                || roleManager.isRoleRefFound(READ_ONLY_USER_REQUEST_MANAGEMENT_ROLE_ID, profile.roleRefs)) {
            info.preSubmittalRequests = userRequestDao.getAllUserRequestsByNodeScopeCount(scopeNodeIds, UserRequest.EState.PRESUBMITTAL);
            info.sentToSupervisorForReworkRequests = userRequestDao.getAllUserRequestsByNodeScopeCount(scopeNodeIds, UserRequest.EState.SENT_TO_SUPERVISOR_FOR_REWORK);
            info.withdrawnFromAccessManagerRequests = userRequestDao.getAllUserRequestsByNodeScopeCount(scopeNodeIds, UserRequest.EState.WITHDRAWN_FROM_ACCESS_MANAGER);
            info.sentToAccessManagerForReviewRequests = userRequestDao.getAllUserRequestsByNodeScopeCount(scopeNodeIds, UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW);
            info.withdrawnFromCandidateRequests = userRequestDao.getAllUserRequestsByNodeScopeCount(scopeNodeIds, UserRequest.EState.WITHDRAWN_FROM_CANDIDATE);
            info.sentToCandidateForCompletionRequests = userRequestDao.getAllUserRequestsByNodeScopeCount(scopeNodeIds, UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION);
            info.requirementVerificationRequests = userRequestDao.getAllUserRequestsByNodeScopeCount(scopeNodeIds, UserRequest.EState.REQUIREMENT_VERIFICATION);
            info.approvedRequests = userRequestDao.getAllUserRequestsByNodeScopeCount(scopeNodeIds, UserRequest.EState.ACCESS_MANAGER_APPROVED);
            info.rejectedRequests = userRequestDao.getAllUserRequestsByNodeScopeCount(scopeNodeIds, UserRequest.EState.ACCESS_MANAGER_REJECTED);
            info.activatedRequests = userRequestDao.getAllUserRequestsByNodeScopeCount(scopeNodeIds, UserRequest.EState.ACTIVATED);
            info.cancelledRequests = userRequestDao.getAllUserRequestsByNodeScopeCount(scopeNodeIds, UserRequest.EState.CANCELLED);
            info.userDeclinedRequests = userRequestDao.getAllUserRequestsByNodeScopeCount(scopeNodeIds, UserRequest.EState.USER_DECLINED);
        } else if (roleManager.isRoleRefFound(SUPERVISOR_ROLE_ID, profile.roleRefs)) {
            info.preSubmittalRequests = userRequestDao.getAllUserRequestByUserCount(profile.getId(), profile.currentNodeRef.getId(),
                    UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.PRESUBMITTAL);
            info.sentToSupervisorForReworkRequests = userRequestDao.getAllUserRequestByUserCount(profile.getId(), profile.currentNodeRef.getId(),
                    UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.SENT_TO_SUPERVISOR_FOR_REWORK);
            info.withdrawnFromAccessManagerRequests = userRequestDao.getAllUserRequestByUserCount(profile.getId(), profile.currentNodeRef.getId(),
                    UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.WITHDRAWN_FROM_ACCESS_MANAGER);
            info.sentToAccessManagerForReviewRequests = userRequestDao.getAllUserRequestByUserCount(profile.getId(), profile.currentNodeRef.getId(),
                    UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW);
            info.withdrawnFromCandidateRequests = userRequestDao.getAllUserRequestByUserCount(profile.getId(), profile.currentNodeRef.getId(),
                    UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.WITHDRAWN_FROM_CANDIDATE);
            info.sentToCandidateForCompletionRequests = userRequestDao.getAllUserRequestByUserCount(profile.getId(), profile.currentNodeRef.getId(),
                    UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION);
            info.requirementVerificationRequests = userRequestDao.getAllUserRequestByUserCount(profile.getId(), profile.currentNodeRef.getId(),
                    UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.REQUIREMENT_VERIFICATION);
            info.approvedRequests = userRequestDao.getAllUserRequestByUserCount(profile.getId(), profile.currentNodeRef.getId(),
                    UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.ACCESS_MANAGER_APPROVED);
            info.rejectedRequests = userRequestDao.getAllUserRequestByUserCount(profile.getId(), profile.currentNodeRef.getId(),
                    UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.ACCESS_MANAGER_REJECTED);
            info.activatedRequests = userRequestDao.getAllUserRequestByUserCount(profile.getId(), profile.currentNodeRef.getId(),
                    UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.ACTIVATED);
            info.cancelledRequests = userRequestDao.getAllUserRequestByUserCount(profile.getId(), profile.currentNodeRef.getId(),
                    UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.CANCELLED);
            info.userDeclinedRequests = userRequestDao.getAllUserRequestByUserCount(profile.getId(), profile.currentNodeRef.getId(),
                    UserRequest.EParticipantType.SUPERVISOR, UserRequest.EState.USER_DECLINED);
        } else if (roleManager.isRoleRefFound(ACCESS_REVIEWER_ROLE_ID, profile.roleRefs)) {
            info.preSubmittalRequests = userRequestDao.getAllUserRequestByUserAndNodeScopeCount(profile.getId(), scopeNodeIds,
                    UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.PRESUBMITTAL);
            info.sentToSupervisorForReworkRequests = userRequestDao.getAllUserRequestByUserAndNodeScopeCount(profile.getId(), scopeNodeIds,
                    UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.SENT_TO_SUPERVISOR_FOR_REWORK);
            info.withdrawnFromAccessManagerRequests = userRequestDao.getAllUserRequestByUserAndNodeScopeCount(profile.getId(), scopeNodeIds,
                    UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.WITHDRAWN_FROM_ACCESS_MANAGER);
            info.sentToAccessManagerForReviewRequests = userRequestDao.getAllUserRequestByUserAndNodeScopeCount(profile.getId(), scopeNodeIds,
                    UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW);
            info.withdrawnFromCandidateRequests = userRequestDao.getAllUserRequestByUserAndNodeScopeCount(profile.getId(), scopeNodeIds,
                    UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.WITHDRAWN_FROM_CANDIDATE);
            info.sentToCandidateForCompletionRequests = userRequestDao.getAllUserRequestByUserAndNodeScopeCount(profile.getId(), scopeNodeIds,
                    UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION);
            info.requirementVerificationRequests = userRequestDao.getAllUserRequestByUserAndNodeScopeCount(profile.getId(), scopeNodeIds,
                    UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.REQUIREMENT_VERIFICATION);
            info.approvedRequests = userRequestDao.getAllUserRequestByUserAndNodeScopeCount(profile.getId(), scopeNodeIds,
                    UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.ACCESS_MANAGER_APPROVED);
            info.rejectedRequests = userRequestDao.getAllUserRequestByUserAndNodeScopeCount(profile.getId(), scopeNodeIds,
                    UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.ACCESS_MANAGER_REJECTED);
            info.activatedRequests = userRequestDao.getAllUserRequestByUserAndNodeScopeCount(profile.getId(), scopeNodeIds,
                    UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.ACTIVATED);
            info.cancelledRequests = userRequestDao.getAllUserRequestByUserAndNodeScopeCount(profile.getId(), scopeNodeIds,
                    UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.CANCELLED);
            info.userDeclinedRequests = userRequestDao.getAllUserRequestByUserAndNodeScopeCount(profile.getId(), scopeNodeIds,
                    UserRequest.EParticipantType.ACCESS_REVIEWER, UserRequest.EState.USER_DECLINED);
        }

        info.calculateTotal();

        return info;
    }

    public String generateUserRequestId() {
        return userRequestDao.generateUserRequestId();
    }

    public UserRequest saveUserRequestIdentification(String userRequestId, UserRequest userRequest) {
        UserRequest userRequestSave = getUserRequestById(userRequestId);
        boolean nameChanged = false;
        String previousFullName = null;

        if (!isSupervisorOfCurrentUserRequest(userRequestSave)) {
            throw new ApplicationException("No permission to save User Request Identification information");
        }

        if (!userRequestSave.state.equals(UserRequest.EState.PRESUBMITTAL)
                && !userRequestSave.state.equals(UserRequest.EState.SENT_TO_SUPERVISOR_FOR_REWORK)
                && !userRequestSave.state.equals(UserRequest.EState.WITHDRAWN_FROM_ACCESS_MANAGER)) {
            throw new ApplicationException("User Request is not in correct state to save Identification information");
        }

        if (!userRequestSave.firstName.equals(userRequest.firstName)
                || !userRequestSave.firstName.equals(userRequest.lastName)) {
            nameChanged = true;
            previousFullName = userRequestSave.lastName + ", " + userRequestSave.firstName;
        }

        userRequestSave = saveNewUserRequest(userRequestId, userRequest);

        if (nameChanged) {
            updateCandidateNameInRequirementsAndComments(userRequestSave, previousFullName);
        }

        return userRequestSave;
    }

    public UserRequestDTO saveUserRequestIdentificationForCandidate(String userRequestId, UserRequest userRequest) {
        UserRequest userRequestSave = getUserRequestById(userRequestId);
        boolean nameChanged = false;
        String previousFullName = null;

        if (!isCandidateOfCurrentUserRequest(userRequestSave)) {
            throw new ApplicationException("No permission to save User Request Identification information");
        }

        if (!userRequestSave.state.equals(UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION)) {
            throw new ApplicationException("User Request is not in correct state to save Identification information");
        }

        if (!userRequestSave.firstName.equals(userRequest.firstName)
                || !userRequestSave.firstName.equals(userRequest.lastName)) {
            nameChanged = true;
            previousFullName = userRequestSave.lastName + ", " + userRequestSave.firstName;
        }

        validateIdentificationFields(userRequest);
        userRequestSave = saveNewUserRequest(userRequestId, userRequest);

        if (nameChanged) {
            updateCandidateNameInRequirementsAndComments(userRequestSave, previousFullName);
        }

        return UserRequestDTO.getUserRequestDTOForCandidate(userRequestSave);
    }

    private void updateCandidateNameInRequirementsAndComments(UserRequest userRequest, String previousFullName) {
        List<UserRequirement> requirementDetails = getAllRequirementDetails(userRequest.userRequirementRefs);
        boolean updateNeeded = false;
        if (!ListUtil.isEmpty(requirementDetails)) {
            for (UserRequirement requirementDetail : requirementDetails) {
                /*Set name for requirements assigned to the Candidate*/
                if (requirementDetail.supplyingParty.participantType.equals(UserRequest.EParticipantType.CANDIDATE)) {
                    requirementDetail.supplyingParty.userProfileRef.fullName = userRequest.lastName + ", " + userRequest.firstName;
                    updateNeeded = true;
                }

                if (!ListUtil.isEmpty(requirementDetail.comments)) {
                    /*Set name for requirement comments added by the Candidate*/
                    for (UserRequestRequirementComment comment : requirementDetail.comments) {
                        if (comment.fullName.equals(previousFullName)
                                && StringUtil.isEmptyOrNull(comment.userId)) {
                            comment.fullName = userRequest.lastName + ", " + userRequest.firstName;
                            updateNeeded = true;
                        }
                    }
                }

                if (updateNeeded) {
                    userRequirementsDao.update(requirementDetail);
                }
            }
        }
    }

    public List<ParticipantDetailsDTO> getParticipantsForUserRequest(String userRequestId) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        List<ParticipantDetailsDTO> details = new ArrayList<>();
        if (userRequest.participants != null) {
            for (UserRequest.Participant participant : userRequest.participants) {
                UserProfile userProfile = userDao.findById(participant.userProfileRef.getId());
                if (userProfile != null) {
                    ParticipantDetailsDTO participantDetail = new ParticipantDetailsDTO();
                    participantDetail.id = participant.userProfileRef.getId();
                    participantDetail.participantType = participant.participantType;
                    participantDetail.fullName = participant.userProfileRef.fullName;
                    participantDetail.email = userProfile.email;
                    participantDetail.profileName = userProfile.profileName;
                    participantDetail.workPhoneNumber = ListUtil.isEmpty(userProfile.phoneNumbers) ? null : userProfile.phoneNumbers.get(0).value;
                    details.add(participantDetail);
                }
            }
        }
        return details;
    }

    public UserRequest saveUserRequestExpirationDate(String userRequestId, @NotNull Date expirationDate) {
        UserRequest userRequest = getUserRequestById(userRequestId);

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequest) && !isSupervisorOfCurrentUserRequest(userRequest)) {
            throw new ApplicationException("No permission to save User Request Expiration Date");
        } else if (userRequestIsInApprovedOrTerminalState(userRequest)) {
            throw new ApplicationException("User Request is not in correct state to add Requirement");
        } else if (dateUtil.isDateInPast(expirationDate)) {
            throw new ApplicationException("User Request Expiration Date must not be a past date");
        }

        userRequest.expirationDate = expirationDate;

        return saveUserRequest(userRequest);
    }

    public UserRequest assignPrimaryAccessManager(String userRequestId) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        UserProfile profile = userDao.findById(getCurrentUser().getId());
        boolean hasScope = false;
        boolean isParticipant = false;

        for (OrganizationRef org : profile.scopeNodeRefs) {
            if (userRequest.managedByNodeRef.ancestry.contains(org.getId())) {
                hasScope = true;
            }
        }

        if (!hasScope) {
            throw new ApplicationException("No scope to assign the Primary Access Manager for this User Request");
        }

        for (UserRequest.Participant participant : userRequest.participants) {
            if (participant.userProfileRef.getId().equals(profile.getId())
                    && participant.participantType.equals(UserRequest.EParticipantType.ACCESS_MANAGER)) {
                participant.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
                isParticipant = true;
            } else if (participant.participantType.equals(UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER)) {
                participant.participantType = UserRequest.EParticipantType.ACCESS_MANAGER;
            }
        }

        if (!isParticipant) {
            UserRequest.Participant participant = new UserRequest.Participant();
            UserProfileRef userProfileRef = new UserProfileRef();
            userProfileRef.id = profile.getId();
            userProfileRef.fullName = profile.getFullName();
            participant.userProfileRef = userProfileRef;
            participant.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
            userRequest.participants.add(participant);
        }

        return saveUserRequest(userRequest);
    }

    public UserRequest unassignPrimaryAccessManager(String userRequestId) {
        UserRequest userRequest = getUserRequestById(userRequestId);

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequest)) {
            throw new ApplicationException("No permission to unassign Primary Access Manager");
        }

        for (UserRequest.Participant participant : userRequest.participants) {
            if (participant.userProfileRef.getId().equals(getCurrentUser().getId()) &&
                    participant.participantType.equals(UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER)) {
                participant.participantType = UserRequest.EParticipantType.ACCESS_MANAGER;
                break;
            }
        }

        return saveUserRequest(userRequest);
    }

    public UserRequest cancelUserRequest(String userRequestId, @NotNull String reason) {
        UserRequest userRequestUpdate = getUserRequestById(userRequestId);

        if (userRequestUpdate.state.equals(UserRequest.EState.ACCESS_MANAGER_REJECTED)
                || userRequestUpdate.state.equals(UserRequest.EState.USER_DECLINED)
                || userRequestUpdate.state.equals(UserRequest.EState.ACTIVATED)) {
            throw new ApplicationException(CANNOT_TRANSITION);
        }

        transitionState(userRequestUpdate, userRequestUpdate.state, UserRequest.EState.CANCELLED);
        userRequestUpdate.cancelReason = reason;

        return saveUserRequest(userRequestUpdate);
    }

    public UserRequestDTO declineUserRequestByCandidate(String userRequestId, String reason) {
        UserRequest userRequestUpdate = getUserRequestById(userRequestId);

        if (!isCandidateOfCurrentUserRequest(userRequestUpdate)) {
            throw new ApplicationException("No permission to decline User Request");
        }

        if (!userRequestUpdate.state.equals(UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION)
                && !userRequestUpdate.state.equals(UserRequest.EState.REQUIREMENT_VERIFICATION)) {
            throw new ApplicationException(CANNOT_TRANSITION);
        }

        transitionState(userRequestUpdate, userRequestUpdate.state, UserRequest.EState.USER_DECLINED);
        if (!StringUtil.isEmptyOrNull(reason)) {
            userRequestUpdate.userDeclineReason = reason;
        }
        saveUserRequest(userRequestUpdate);

        return UserRequestDTO.getUserRequestDTOForCandidate(userRequestUpdate);
    }

    public UserRequest saveUserRequestAccess(boolean isUserRequestFeatureFlagActive,
                                             String userRequestId, UserRequest userRequest) {
        UserRequest userRequestSave = getUserRequestById(userRequestId);

        // If user changes the Level (nodeTypeRef), delete all saved roleRefs, assignableRoleRefs,
        // and isAllAssignableRoles because different Levels can have different roles
        if (!userRequest.nodeTypeRef.getId().equals(userRequestSave.nodeTypeRef.getId())) {

            if (userRequestSave.roleRefs != null && !userRequestSave.roleRefs.isEmpty()) {
                userRequestSave.roleRefs = new ArrayList<>();
            }

            if (userRequestSave.assignableRoleRefs != null && !userRequestSave.assignableRoleRefs.isEmpty()) {
                userRequestSave.assignableRoleRefs = new ArrayList<>();
            }

            userRequestSave.isAllAssignableRoles = false;

            saveUserRequestRoles(isUserRequestFeatureFlagActive, userRequestId, userRequestSave);
        }

        userRequestSave.nodeTypeRef = userRequest.nodeTypeRef;
        userRequestSave.scopeNodeRefs = userRequest.scopeNodeRefs;

        return saveUserRequest(userRequestSave);
    }

    public UserRequest saveUserRequestRoles(boolean isRequestFeatureFlagActive,
                                            String userRequestId, UserRequest userRequest) {
        UserProfile currentUserProfile = userDao.findById(getCurrentUser().getId());
        UserRequest userRequestSave = getUserRequestById(userRequestId);

        // Current user must have assignableRoleRefs or isAllAssignableRoles to edit roles
        if (roleUtil.checkIfRoleRefsNotInCurrentUserAssignableRoles(userRequest.roleRefs, currentUserProfile.assignableRoleRefs)
                && BooleanUtils.isNotTrue(currentUserProfile.isAllAssignableRoles)) {
            throw new ApplicationException("No permission for this operation.");
        }

        List<RoleRef> totalRoleRefs = new ArrayList<>();
        if (userRequest.roleRefs != null && !userRequest.roleRefs.isEmpty()) {
            totalRoleRefs.addAll(userRequest.roleRefs);
        }

        // If current user has Assignable Roles and there are roles not in this scope,
        // add them bc we don't want to overwrite them. They're disabled in the UI
        if (BooleanUtils.isNotTrue(currentUserProfile.isAllAssignableRoles)) {
            totalRoleRefs = roleUtil.addRoleRefsNotInCurrentUserAssignableRoles(userRequestSave.roleRefs, totalRoleRefs,
                    currentUserProfile.assignableRoleRefs);
        }

        // add total roles to user's profile
        userRequestSave.roleRefs = totalRoleRefs;

        // Clear out assignableRoleRefs and isAllAssignableRoles if no roles w/Assignable Roles are assigned
        if (!roleManager.determineIfRoleWithAssignableRolesAssigned(isRequestFeatureFlagActive, userRequest.roleRefs)) {
            userRequestSave.assignableRoleRefs = new ArrayList<>();
            userRequestSave.isAllAssignableRoles = false;
        }

        return saveUserRequest(userRequestSave);
    }

    public UserRequest saveUserRequestAssignableRoles(String userRequestId, UserRequest userRequest) {
        UserProfile currentUserProfile = userDao.findById(getCurrentUser().getId());
        UserRequest userRequestSave = getUserRequestById(userRequestId);

        // Current user must have assignableRoleRefs or isAllAssignableRoles to edit assignable roles
        if (roleUtil.checkIfRoleRefsNotInCurrentUserAssignableRoles(userRequest.assignableRoleRefs, currentUserProfile.assignableRoleRefs)
                && BooleanUtils.isNotTrue(currentUserProfile.isAllAssignableRoles)) {
            throw new ApplicationException("No permission for this operation.");
        }

        List<RoleRef> totalRoleRefs = new ArrayList<>();
        if (userRequest.assignableRoleRefs != null && !userRequest.assignableRoleRefs.isEmpty()) {
            totalRoleRefs.addAll(userRequest.assignableRoleRefs);
        }

        if (BooleanUtils.isTrue(currentUserProfile.isAllAssignableRoles)) {
            userRequestSave.isAllAssignableRoles = userRequest.isAllAssignableRoles;
        }

        if (BooleanUtils.isTrue(userRequestSave.isAllAssignableRoles)) {
            userRequestSave.assignableRoleRefs = new ArrayList<>();
        } else {
            // If current user has Assignable Roles and there are roles not in this scope,
            // add them bc we don't want to overwrite them. They're disabled in the UI
            if (BooleanUtils.isNotTrue(currentUserProfile.isAllAssignableRoles)) {
                totalRoleRefs = roleUtil.addRoleRefsNotInCurrentUserAssignableRoles(userRequestSave.assignableRoleRefs, totalRoleRefs,
                        currentUserProfile.assignableRoleRefs);
            }
            userRequestSave.assignableRoleRefs = totalRoleRefs;
        }

        return saveUserRequest(userRequestSave);
    }

    public UserRequest addUserRequestComment(String userRequestId, String comment) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        UserRequestComment userRequestComment = buildUserRequestComment(comment);
        userRequest.comments.add(userRequestComment);
        userRequest = saveUserRequest(userRequest);

        return userRequest;
    }

    public UserRequest removeUserRequestComment(String userRequestId, String commentId) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        for (UserRequestComment comment : userRequest.comments) {
            if (comment.commentId.equals(commentId)) {
                if (comment.userId.equals(getCurrentUser().getId())) {
                    userRequest.comments.remove(comment);
                    userRequest = saveUserRequest(userRequest);
                    break;
                } else {
                    throw new ApplicationException(REMOVE_YOUR_OWN_COMMENTS);
                }
            }
        }

        return userRequest;
    }

    public UserRequest sendToAccessManagerForReview(String userRequestId) {
        UserRequest userRequestUpdate = getUserRequestById(userRequestId);

        if (!isSupervisorOfCurrentUserRequest(userRequestUpdate)) {
            throw new ApplicationException("No permission to send User Request to Access Manager");
        }

        if (!userRequestUpdate.state.equals(UserRequest.EState.PRESUBMITTAL)
                && !userRequestUpdate.state.equals(UserRequest.EState.SENT_TO_SUPERVISOR_FOR_REWORK)
                && !userRequestUpdate.state.equals(UserRequest.EState.WITHDRAWN_FROM_ACCESS_MANAGER)) {
            throw new ApplicationException(CANNOT_TRANSITION);
        }

        transitionState(userRequestUpdate, userRequestUpdate.state, UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW);
        validateUserRequestFields(userRequestUpdate);

        return saveUserRequest(userRequestUpdate);
    }

    public UserRequest sendToSupervisorForRework(String userRequestId) {
        UserRequest userRequestUpdate = getUserRequestById(userRequestId);

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequestUpdate)) {
            throw new ApplicationException("No permission to send User Request to Supervisor for Rework");
        }

        if (!userRequestUpdate.state.equals(UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW)
                && !userRequestUpdate.state.equals(UserRequest.EState.WITHDRAWN_FROM_CANDIDATE)) {
            throw new ApplicationException(CANNOT_TRANSITION);
        }

        transitionState(userRequestUpdate, userRequestUpdate.state, UserRequest.EState.SENT_TO_SUPERVISOR_FOR_REWORK);
        validateUserRequestFields(userRequestUpdate);

        return saveUserRequest(userRequestUpdate);
    }

    public UserRequest withdrawFromAccessManagerForSupervisorRework(String userRequestId) {
        UserRequest userRequestUpdate = getUserRequestById(userRequestId);

        if (!isSupervisorOfCurrentUserRequest(userRequestUpdate)) {
            throw new ApplicationException("No permission to withdraw User Request for Supervisor Rework");
        }

        if (!userRequestUpdate.state.equals(UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW)
                && !userRequestUpdate.state.equals(UserRequest.EState.WITHDRAWN_FROM_CANDIDATE)) {
            throw new ApplicationException(CANNOT_TRANSITION);
        }

        transitionState(userRequestUpdate, userRequestUpdate.state, UserRequest.EState.WITHDRAWN_FROM_ACCESS_MANAGER);
        validateUserRequestFields(userRequestUpdate);

        return saveUserRequest(userRequestUpdate);
    }

    public UserRequest sendToCandidateForCompletion(String userRequestId) {
        UserRequest userRequestUpdate = getUserRequestById(userRequestId);

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequestUpdate)) {
            throw new ApplicationException("No permission to send User Request to Candidate");
        } else if (!userRequestUpdate.state.equals(UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW)
                && !userRequestUpdate.state.equals(UserRequest.EState.WITHDRAWN_FROM_CANDIDATE)) {
            throw new ApplicationException(CANNOT_TRANSITION);
        } else if (dateUtil.isDateInPast(userRequestUpdate.expirationDate)) {
            throw new ApplicationException(USER_REQUEST_EXPIRED);
        }

        transitionState(userRequestUpdate, userRequestUpdate.state, UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION);
        validateUserRequestFields(userRequestUpdate);

        return saveUserRequest(userRequestUpdate);
    }

    public UserRequest withdrawFromCandidate(String userRequestId) {
        UserRequest userRequestUpdate = getUserRequestById(userRequestId);

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequestUpdate)) {
            throw new ApplicationException("No permission to withdraw User Request from Candidate");
        }

        if (!userRequestUpdate.state.equals(UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION)) {
            throw new ApplicationException(CANNOT_TRANSITION);
        }

        transitionState(userRequestUpdate, userRequestUpdate.state, UserRequest.EState.WITHDRAWN_FROM_CANDIDATE);
        validateUserRequestFields(userRequestUpdate);

        return saveUserRequest(userRequestUpdate);
    }

    public UserRequestDTO sendToAccessManagerForRequirementVerification(String userRequestId) {
        UserRequest userRequestUpdate = getUserRequestById(userRequestId);

        if (!isCandidateOfCurrentUserRequest(userRequestUpdate)) {
            throw new ApplicationException("No permission to send User Request to Access Manager for Requirement Verification");
        }

        if (!userRequestUpdate.state.equals(UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION)) {
            throw new ApplicationException(CANNOT_TRANSITION);
        }

        transitionState(userRequestUpdate, userRequestUpdate.state, UserRequest.EState.REQUIREMENT_VERIFICATION);
        UserRequest.Transition lastTransition = userRequestUpdate.transitions.get(userRequestUpdate.transitions.size() - 1);
        lastTransition.initiatorFullName = userRequestUpdate.lastName + ", " + userRequestUpdate.firstName;
        validateUserRequestFields(userRequestUpdate);

        saveUserRequest(userRequestUpdate);
        return UserRequestDTO.getUserRequestDTOForCandidate(userRequestUpdate);
    }

    public UserRequest rejectByAccessManager(String userRequestId, @NotNull String reason) {
        UserRequest userRequestUpdate = getUserRequestById(userRequestId);

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequestUpdate)) {
            throw new ApplicationException("No permission to reject User Request");
        }

        if (userRequestUpdate.state.equals(UserRequest.EState.CANCELLED)
                || userRequestUpdate.state.equals(UserRequest.EState.USER_DECLINED)
                || userRequestUpdate.state.equals(UserRequest.EState.ACTIVATED)) {
            throw new ApplicationException(CANNOT_TRANSITION);
        }

        transitionState(userRequestUpdate, userRequestUpdate.state, UserRequest.EState.ACCESS_MANAGER_REJECTED);
        userRequestUpdate.rejectReason = reason;

        return saveUserRequest(userRequestUpdate);
    }

    public UserRequest approveByAccessManager(String userRequestId) {
        UserRequest userRequestUpdate = getUserRequestById(userRequestId);

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequestUpdate)) {
            throw new ApplicationException("No permission to approve User Request");
        }

        if (!userRequestUpdate.state.equals(UserRequest.EState.REQUIREMENT_VERIFICATION)) {
            throw new ApplicationException(CANNOT_TRANSITION);
        }

        transitionState(userRequestUpdate, userRequestUpdate.state, UserRequest.EState.ACCESS_MANAGER_APPROVED);
        validateUserRequestFields(userRequestUpdate);

        return saveUserRequest(userRequestUpdate);
    }

    public UserRequest sendBackToRequirementVerification(String userRequestId) {
        UserRequest userRequestUpdate = getUserRequestById(userRequestId);

        if (!isSupervisorOfCurrentUserRequest(userRequestUpdate)
                && !isPrimaryAccessManagerOfCurrentUserRequest(userRequestUpdate)) {
            throw new ApplicationException("No permission to send User Request back to Access Manager for Requirement Verification");
        }

        if (!userRequestUpdate.state.equals(UserRequest.EState.ACCESS_MANAGER_APPROVED)) {
            throw new ApplicationException(CANNOT_TRANSITION);
        }

        transitionState(userRequestUpdate, userRequestUpdate.state, UserRequest.EState.REQUIREMENT_VERIFICATION);

        return saveUserRequest(userRequestUpdate);
    }

    public UserRequest activateBySupervisor(String userRequestId, OrganizationRef firstScopedOrgRef) {
        UserRequest userRequestUpdate = getUserRequestById(userRequestId);

        if (!isSupervisorOfCurrentUserRequest(userRequestUpdate)) {
            throw new ApplicationException("No permission to activate User Request");
        }

        if (!userRequestUpdate.state.equals(UserRequest.EState.ACCESS_MANAGER_APPROVED)) {
            throw new ApplicationException(CANNOT_TRANSITION);
        }

        transitionState(userRequestUpdate, userRequestUpdate.state, UserRequest.EState.ACTIVATED);
        validateUserRequestFields(userRequestUpdate);

        convertUserRequestToUserProfile(userRequestUpdate, firstScopedOrgRef);

        return saveUserRequest(userRequestUpdate);
    }

    private void transitionState(UserRequest userRequestUpdate, UserRequest.EState oldState, UserRequest.EState newState) {
        userRequestUpdate.transitions.add(buildTransition(oldState, newState));
        userRequestUpdate.state = newState;
    }

    private UserRequest.Transition buildTransition(UserRequest.EState oldState, UserRequest.EState newState) {
        UserRequest.Transition transition = new UserRequest.Transition();

        transition.initiatorFullName = getCurrentUser().fullName;
        transition.transitionDate = new Date();
        transition.fromState = oldState;
        transition.toState = newState;

        return transition;
    }

    private UserRequestComment buildUserRequestComment(String comment) {
        UserRequestComment userRequestComment = new UserRequestComment();
        userRequestComment.comment = comment;
        userRequestComment.createdDate = new Date();
        userRequestComment.fullName = getCurrentUser().fullName;
        userRequestComment.userId = getCurrentUser().getId();
        userRequestComment.commentId = stringUtil.getUUID();
        return userRequestComment;
    }

    private void convertUserRequestToUserProfile(UserRequest userRequest, OrganizationRef firstScopedOrgRef) {
        UserRequest persistedUserRequest = getUserRequestById(userRequest.getId());
        UserProfile newUserProfile = new UserProfile();
        UserRequest.Participant supervisor = new UserRequest.Participant();

        for (UserRequest.Participant participant : userRequest.participants) {
            if (participant.participantType.equals(UserRequest.EParticipantType.SUPERVISOR)) {
                supervisor = participant;
            }
        }

        newUserProfile.createdDate = new Date();
        newUserProfile.createdBy = supervisor.userProfileRef.fullName;
        newUserProfile.createdById = getCurrentUser().getId();
        newUserProfile.currentNodeRef = firstScopedOrgRef;
        newUserProfile.email = userRequest.email;
        newUserProfile.firstName = userRequest.firstName;
        newUserProfile.isSystemProfile = false;
        newUserProfile.lastName = userRequest.lastName;
        newUserProfile.managedByNodeRef = userRequest.managedByNodeRef;
        newUserProfile.nodeTypeRef = userRequest.nodeTypeRef;
        newUserProfile.phoneNumbers = userRequest.phoneNumbers;
        newUserProfile.pkiDn = userRequest.pkiDn;
        newUserProfile.profileExpirationDate = userRequest.profileExpirationDate;
        newUserProfile.profileName = userRequest.profileName;
        newUserProfile.reasonForAccess = userRequest.reasonForAccess;
        newUserProfile.roleRefs = userRequest.roleRefs;
        newUserProfile.assignableRoleRefs = userRequest.assignableRoleRefs;
        newUserProfile.isAllAssignableRoles = userRequest.isAllAssignableRoles;
        newUserProfile.scopeNodeRefs = userRequest.scopeNodeRefs;
        newUserProfile.updatedBy = supervisor.userProfileRef.fullName;
        newUserProfile.updatedDate = new Date();
        newUserProfile.userProfileStatus = EUserStatus.ACTIVE.toString();
        newUserProfile.userRequestRef = userRequest.getRef();
        newUserProfile.userRequirementRefs = userRequest.userRequirementRefs;
        newUserProfile.businessIntelligenceId = getBusinessIntelligenceId(newUserProfile.pkiDn);

        // Add Pre Access Role if it's missing
        if (!roleManager.isRoleRefFound(PRE_ACCESS_ROLE_ID, userRequest.roleRefs)) {
            newUserProfile.roleRefs.add(roleManager.getPreAccessRoleRef());
        }

        // Add Authorized if it's missing
        if (!roleManager.isRoleRefFound(AUTHORIZED_ROLE_ID, userRequest.roleRefs)) {
            newUserProfile.roleRefs.add(roleManager.getAuthRoleRef());
        }

        userDao.insert(newUserProfile);

        List<UserRequirement> requirementDetails = getAllRequirementDetails(persistedUserRequest.userRequirementRefs);
        boolean updateNeeded = false;
        for (UserRequirement requirementDetail : requirementDetails) {
            /*Use the new profile id to set userProfileRef.id for requirements assigned to the Candidate*/
            if (requirementDetail.supplyingParty.participantType.equals(UserRequest.EParticipantType.CANDIDATE)) {
                requirementDetail.supplyingParty.userProfileRef.id = newUserProfile.getId();
                updateNeeded = true;
            }

            /*Use the new profile id to set comment.userId for requirements assigned to the Candidate*/
            for (UserRequestRequirementComment comment : requirementDetail.comments) {
                if (comment.fullName.equals(userRequest.lastName + ", " + userRequest.firstName)
                        && StringUtil.isEmptyOrNull(comment.userId)) {
                    comment.userId = newUserProfile.getId();
                    updateNeeded = true;
                }
            }

            if (updateNeeded) {
                userRequirementsDao.update(requirementDetail);
            }
        }
    }

    public UserRequirement saveUserRequestRequirementAttachment(String userRequestId, UserRequirement requirement) {
        UserRequirement userRequirementSave;
        UserRequest userRequest = getUserRequestById(userRequestId);

        if (!StringUtil.isEmptyOrNull(requirement.getId())) {
            userRequirementSave = getUserRequestRequirementById(requirement.getId());

            if (requirement.requirementType == UserRequirement.ERequirementType.TEXT_ACKNOWLEDGEMENT
                    && requirement.acknowledgementContentType == UserRequirement.EAcknowledgementContentType.FILE) {
                userRequirementSave.acknowledgementContentType = UserRequirement.EAcknowledgementContentType.FILE;
                userRequirementSave.acceptanceUrl = "";
                userRequirementSave.attachment = null;
            }
        } else {
            return addUserRequestRequirement(userRequestId, requirement);
        }

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequest) && !isRequiringPartyOfRequirement(userRequirementSave)
                && !isSupplyingPartyOfRequirement(userRequirementSave)) {
            throw new ApplicationException("No permission to add an attachment to this User Request");
        }

        if (requirement.attachment != null && !StringUtil.isEmptyOrNull(requirement.attachment.fileRef.fileId)) {
            userRequirementSave.attachment = requirement.attachment;
        }

        if (requirement.completionTemplateAttachment != null && !StringUtil.isEmptyOrNull(requirement.completionTemplateAttachment.fileRef.fileId)) {
            userRequirementSave.completionTemplateAttachment = requirement.completionTemplateAttachment;
        }

        userRequirementsDao.update(userRequirementSave);

        return userRequirementSave;
    }

    public UserRequirement saveUserRequestRequirementAttachmentForCandidate(String userRequestId, UserRequirement requirement) {
        UserRequirement userRequirementSave;
        UserRequest userRequest = getUserRequestById(userRequestId);

        if (StringUtil.isEmptyOrNull(requirement.getId())) {
            throw new ApplicationException("Requirement does not exist");
        }

        userRequirementSave = getUserRequestRequirementById(requirement.getId());

        if (!isCandidateOfCurrentUserRequest(userRequest)) {
            throw new ApplicationException("No permission to add an attachment to this User Request");
        }

        if (requirement.attachment != null && !StringUtil.isEmptyOrNull(requirement.attachment.fileRef.fileId)) {
            userRequirementSave.attachment = requirement.attachment;
        } else {
            throw new ApplicationException("No attached file. Please upload a file");
        }

        userRequirementsDao.update(userRequirementSave);

        return userRequirementSave;
    }

    public UserRequirement removeUserRequestRequirementAttachment(String userRequestId, String userRequestRequirementId, String fileId) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        UserRequirement userRequirementSave = getUserRequestRequirementById(userRequestRequirementId);

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequest) && !isRequiringPartyOfRequirement(userRequirementSave)
                && !isSupplyingPartyOfRequirement(userRequirementSave)) {
            throw new ApplicationException("No permission to remove attachment from this User Request");
        }

        if (userRequirementSave.completionTemplateAttachment != null && userRequirementSave.completionTemplateAttachment.fileRef.fileId.equals(fileId)) {
            userRequirementSave.completionTemplateAttachment = null;
        } else if (userRequirementSave.attachment != null && userRequirementSave.attachment.fileRef.fileId.equals(fileId)) {
            userRequirementSave.attachment = null;
        } else {
            throw new ApplicationException("Cannot find the file to remove");
        }

        userRequirementsDao.update(userRequirementSave);

        return userRequirementSave;
    }

    public UserRequirement removeUserRequestRequirementAttachmentForCandidate(String userRequestId, String userRequestRequirementId, String fileId) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        UserRequirement userRequirementSave = getUserRequestRequirementById(userRequestRequirementId);

        if (!isCandidateOfCurrentUserRequest(userRequest)) {
            throw new ApplicationException("No permission to remove attachment from this User Request");
        }

        if (userRequirementSave.attachment != null && userRequirementSave.attachment.fileRef.fileId.equals(fileId)) {
            userRequirementSave.attachment = null;
        } else {
            throw new ApplicationException("Cannot find the file to remove");
        }

        userRequirementsDao.update(userRequirementSave);

        return userRequirementSave;
    }

    public List<ParticipantDetailsDTO> getAvailableParticipants(String userRequestId, String participantType) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        List<ParticipantDetailsDTO> details = new ArrayList<>();
        String requestManagedByAncestry = userRequest.managedByNodeRef.ancestry;
        List<Role> roles = roleDao.findByName(participantType);

        for (Role role : roles) {
            String roleRefId = role.getId();
            List<UserProfile> profiles = userDao.getParticipantProfiles(requestManagedByAncestry, roleRefId);

            if (profiles != null) {
                for (UserProfile userProfile : profiles) {
                    boolean isExist = false;

                    for (UserRequest.Participant participant : userRequest.participants){
                        if (participant.userProfileRef.getId().equals(userProfile.getId())) {
                            isExist = true;
                            break;
                        }
                    }
                    if (!isExist) {
                        ParticipantDetailsDTO participantDetail = new ParticipantDetailsDTO();
                        participantDetail.id = userProfile.getId();
                        participantDetail.participantType = UserRequest.EParticipantType.fromString(participantType);
                        participantDetail.fullName = userProfile.getFullName();
                        participantDetail.email = userProfile.email;
                        participantDetail.profileName = userProfile.profileName;
                        participantDetail.workPhoneNumber = ListUtil.isEmpty(userProfile.phoneNumbers) ? null : userProfile.phoneNumbers.get(0).value;
                        details.add(participantDetail);
                    }
                }
            }
        }
        return details;
    }

    public UserRequest saveNewParticipant(String userRequestId, String participantType, String userProfileId) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        boolean isExist = false;

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequest)) {
            throw new ApplicationException("No permission to add new User Request Participant");
        }

        for (UserRequest.Participant participant : userRequest.participants){
            if (participant.userProfileRef.getId().equals(userProfileId)) {
                isExist = true;
                break;
            }
        }
        if (!isExist) {
            UserProfile userProfile = userDao.findById(userProfileId);
            UserProfileRef userProfileRef = new UserProfileRef();
            userProfileRef.id = userProfile.getId();
            userProfileRef.fullName = userProfile.getFullName();

            UserRequest.Participant newParticipant = new UserRequest.Participant();
            newParticipant.userProfileRef = userProfileRef;
            newParticipant.participantType = UserRequest.EParticipantType.fromString(participantType);
            userRequest.participants.add(newParticipant);
        }
        saveUserRequest(userRequest);
        return userRequest;
    }

    public List<UserRequirement> removeParticipant(String userRequestId, String userProfileId) {
        UserRequest userRequest = getUserRequestById(userRequestId);

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequest)) {
            throw new ApplicationException("No permission to remove User Request Participant");
        }

        for (UserRequest.Participant participant : userRequest.participants) {
            if (participant.userProfileRef.getId().equals(userProfileId) && (!participant.participantType.equals(UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER))
                    && (!participant.participantType.equals(UserRequest.EParticipantType.SUPERVISOR))) {
                userRequest.participants.remove(participant);
                break;
            }
        }

        List<UserRequirement> requirementDetails = getAllRequirementDetails(userRequest.userRequirementRefs);
        List<Integer> indices = new ArrayList<>();

        int index = 0;
        for (UserRequirement requirementDetail : requirementDetails) {
            if (!StringUtil.isEmptyOrNull(requirementDetail.supplyingParty.userProfileRef.getId()) && requirementDetail.supplyingParty.userProfileRef.getId().equals(userProfileId)) {
                userRequirementsDao.deleteById(requirementDetail.getId());
                indices.add(index);
            }
            index++;
        }

        Collections.sort(indices, Collections.reverseOrder());
        for (int i : indices) {
            userRequest.userRequirementRefs.remove(i);
        }

        saveUserRequest(userRequest);
        requirementDetails = getAllRequirementDetails(userRequest.userRequirementRefs);

        return requirementDetails;
    }

    public List<UserRequirement> reassignRequirementsToPrimaryAccessManager(String userRequestId, String userProfileId) {
        UserRequest userRequest = getUserRequestById(userRequestId);

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequest)) {
            throw new ApplicationException("No permission to reassign Requirements to Primary Access Manager");
        }

        List<UserRequirement> requirementDetails = getAllRequirementDetails(userRequest.userRequirementRefs);

        for (UserRequirement requirementDetail : requirementDetails) {
            if (requirementDetail.requiringParty.userProfileRef.getId().equals(userProfileId)) {
                requirementDetail.requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;

                UserProfileRef requiringPartyUserProfileRef = new UserProfileRef();
                requiringPartyUserProfileRef.id = getCurrentUser().getId();
                requiringPartyUserProfileRef.fullName = getCurrentUser().fullName;
                requirementDetail.requiringParty.userProfileRef = requiringPartyUserProfileRef;
                userRequirementsDao.update(requirementDetail);
            }
        }
        saveUserRequest(userRequest);
        requirementDetails = getAllRequirementDetails(userRequest.userRequirementRefs);

        return requirementDetails;
    }

    public List<UserRequirement> deleteRequirementsAssignedToParticipant(String userRequestId, String userProfileId) {
        UserRequest userRequest = getUserRequestById(userRequestId);

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequest)) {
            throw new ApplicationException("No permission to delete Requirements");
        }

        List<UserRequirement> requirementDetails = getAllRequirementDetails(userRequest.userRequirementRefs);
        List<Integer> indices = new ArrayList<>();

        int index = 0;
        for (UserRequirement requirementDetail : requirementDetails) {
            if (requirementDetail.requiringParty.userProfileRef.getId().equals(userProfileId)) {
                userRequirementsDao.deleteById(requirementDetail.getId());
                indices.add(index);
            }
            index++;
        }

        Collections.sort(indices, Collections.reverseOrder());
        for (int i : indices) {
            userRequest.userRequirementRefs.remove(i);
        }

        saveUserRequest(userRequest);
        requirementDetails = getAllRequirementDetails(userRequest.userRequirementRefs);

        return requirementDetails;
    }

    public UserRequirement addUserRequestRequirement(String userRequestId, UserRequirement userRequirement) {
        UserRequest userRequestSave = getUserRequestById(userRequestId);

        if (!isParticipant(userRequestSave)) {
            throw new ApplicationException("No permission to add Requirement to this User Request");
        }

        if (userRequestIsInApprovedOrTerminalState(userRequestSave)) {
            throw new ApplicationException("User Request is not in correct state to add Requirement");
        }

        UserRequest.Participant requiringParty = new UserRequest.Participant();
        UserProfile profile = userDao.findById(getCurrentUser().getId());

        if (isPrimaryAccessManagerOfCurrentUserRequest(userRequestSave)) {
            requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        } else if (roleManager.isRoleRefFound(SUPERVISOR_ROLE_ID, profile.roleRefs)) {
            requiringParty.participantType = UserRequest.EParticipantType.SUPERVISOR;
        } else if (roleManager.isRoleRefFound(ACCESS_MANAGER_ROLE_ID, profile.roleRefs)) {
            requiringParty.participantType = UserRequest.EParticipantType.ACCESS_MANAGER;
        } else if (roleManager.isRoleRefFound(ACCESS_REVIEWER_ROLE_ID, profile.roleRefs)) {
            requiringParty.participantType = UserRequest.EParticipantType.ACCESS_REVIEWER;
        }

        UserProfileRef requiringPartyUserProfileRef = new UserProfileRef();
        requiringPartyUserProfileRef.id = getCurrentUser().getId();
        requiringPartyUserProfileRef.fullName = getCurrentUser().fullName;
        requiringParty.userProfileRef = requiringPartyUserProfileRef;

        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        setRequirementSupplyingPartyFields(userRequestSave, userRequirement, supplyingParty);

        userRequirement.status = UserRequirement.EStatus.PENDING_COMPLETION;
        userRequirement.isAcknowledged = false;
        userRequirement.requiringParty = requiringParty;
        userRequirement.supplyingParty = supplyingParty;
        userRequirement._metadata.createdDate = new Date();

        validateRequirementFields(userRequirement, true);

        UserRequirement userRequirementNew = userRequirementsDao.insert(userRequirement);
        userRequestSave.userRequirementRefs.add(0, userRequirementNew.getRef());
        saveUserRequest(userRequestSave);

        return userRequirementNew;
    }


    public UserRequirement saveUserRequestRequirement(String userRequestId, UserRequirement userRequirement) {
        if (StringUtil.isEmptyOrNull(userRequirement.getId())) {
            return addUserRequestRequirement(userRequestId, userRequirement);
        } else {
            UserRequest userRequestSave = getUserRequestById(userRequestId);

            if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequestSave) && !isRequiringPartyOfRequirement(userRequirement)) {
                throw new ApplicationException("No permission to save Requirement in this User Request");
            }

            if (userRequestSave.state.equals(UserRequest.EState.ACCESS_MANAGER_REJECTED)
                    || userRequestSave.state.equals(UserRequest.EState.CANCELLED)
                    || userRequestSave.state.equals(UserRequest.EState.USER_DECLINED)) {
                throw new ApplicationException("User Request is not in correct state to save Requirement");
            }

            UserRequirement userRequirementSave = userRequirement;

            if (userRequirement.requirementType == UserRequirement.ERequirementType.TEXT_ACKNOWLEDGEMENT) {
                if (userRequirement.acknowledgementContentType == UserRequirement.EAcknowledgementContentType.TEXT) {
                    userRequirementSave.acceptanceUrl = "";
                    userRequirementSave.attachment = null;
                } else if (userRequirement.acknowledgementContentType == UserRequirement.EAcknowledgementContentType.URL) {
                    userRequirementSave.acceptanceText = "";
                    userRequirementSave.attachment = null;
                } else if (userRequirement.acknowledgementContentType == UserRequirement.EAcknowledgementContentType.FILE) {
                    userRequirementSave.acceptanceText = "";
                    userRequirementSave.acceptanceUrl = "";
                }
            }

            UserRequest.Participant supplyingParty = new UserRequest.Participant();
            setRequirementSupplyingPartyFields(userRequestSave, userRequirement, supplyingParty);
            userRequirementSave.supplyingParty = supplyingParty;

            if (isSupplyingPartyOfRequirement(userRequirementSave)) {
                throw new ApplicationException("No permission to save Requirement in this User Request");
            }

            if (!userRequirementSave.isExpiringRequirement) {
                userRequirementSave.expirationDate = null;
            }

            validateRequirementFields(userRequirement, false);

            userRequirementsDao.update(userRequirementSave);

            return userRequirementSave;
        }
    }

    public void setRequirementSupplyingPartyFields(UserRequest userRequestSave, UserRequirement userRequirement, UserRequest.Participant supplyingParty) {
        if (userRequirement.supplyingParty.participantType == UserRequest.EParticipantType.CANDIDATE) {
            supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
            UserProfileRef supplyingPartyUserProfileRef = new UserProfileRef();
            supplyingPartyUserProfileRef.fullName = userRequestSave.lastName + ", " + userRequestSave.firstName;
            supplyingParty.userProfileRef = supplyingPartyUserProfileRef;
        } else {
            UserProfile supplyingPartyProfile = userDao.findById(userRequirement.supplyingParty.userProfileRef.getId());
            if (supplyingPartyProfile == null) {
                throw new ApplicationException("Supplying Party does not exist");
            }

            if (isPrimaryAccessManagerOfCurrentUserRequest(userRequestSave)) {
                supplyingParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
            } else if (roleManager.isRoleRefFound(SUPERVISOR_ROLE_ID, supplyingPartyProfile.roleRefs)) {
                supplyingParty.participantType = UserRequest.EParticipantType.SUPERVISOR;
            } else if (roleManager.isRoleRefFound(ACCESS_MANAGER_ROLE_ID, supplyingPartyProfile.roleRefs)) {
                supplyingParty.participantType = UserRequest.EParticipantType.ACCESS_MANAGER;
            } else if (roleManager.isRoleRefFound(ACCESS_REVIEWER_ROLE_ID, supplyingPartyProfile.roleRefs)) {
                supplyingParty.participantType = UserRequest.EParticipantType.ACCESS_REVIEWER;
            } else {
                throw new ApplicationException("Supplying Party does not have correct role");
            }

            UserProfileRef supplyingPartyUserProfileRef = new UserProfileRef();
            supplyingPartyUserProfileRef.id = supplyingPartyProfile.getId();
            supplyingPartyUserProfileRef.fullName = supplyingPartyProfile.lastName + ", " + supplyingPartyProfile.firstName;
            supplyingParty.userProfileRef = supplyingPartyUserProfileRef;
        }
    }

    public UserRequest deleteUserRequestRequirement(String userRequestId, String userRequestRequirementId) {
        UserRequest userRequestSave = getUserRequestById(userRequestId);
        UserRequirement requestRequirement = getUserRequestRequirementById(userRequestRequirementId);

        if ((!isPrimaryAccessManagerOfCurrentUserRequest(userRequestSave) && !isRequiringPartyOfRequirement(requestRequirement))
                || isSupplyingPartyOfRequirement(requestRequirement)) {
            throw new ApplicationException("No permission to remove Requirement in this User Request");
        } else if (userRequestIsInApprovedOrTerminalState(userRequestSave)) {
            throw new ApplicationException("User Request is not in correct state to remove Requirement");
        }

        int index = 0;
        boolean found = false;
        for (UserRequirementRef requirementRef : userRequestSave.userRequirementRefs) {
            if (requirementRef.getId().equals(requestRequirement.getId())) {
                found = true;
                break;
            } else {
                index++;
            }
        }
        if (found) {
            userRequestSave.userRequirementRefs.remove(index);
            userRequirementsDao.deleteById(userRequestRequirementId);
            saveUserRequest(userRequestSave);
        } else {
            throw new ApplicationException("Could not find the Requirement to remove");
        }
        return userRequestSave;
    }

    public UserRequirement acknowledgeTextRequirement(String requirementId, boolean acknowledge) {
        UserRequirement userRequirementSave = getUserRequestRequirementById(requirementId);

        if (!isSupplyingPartyOfRequirement(userRequirementSave)) {
            throw new ApplicationException("No permission to acknowledge this requirement");
        }

        if (acknowledge) {
            userRequirementSave.isAcknowledged = true;
        } else {
            userRequirementSave.isAcknowledged = false;
            userRequirementSave.status = UserRequirement.EStatus.PENDING_COMPLETION;
            userRequirementSave.completedDate = null;
        }

        userRequirementsDao.update(userRequirementSave);

        return userRequirementSave;
    }

    public UserRequirement acknowledgeTextRequirementForCandidate(String userRequestId, String requirementId, boolean acknowledge) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        UserRequirement userRequirementSave = getUserRequestRequirementById(requirementId);

        if (!isCandidateOfCurrentUserRequest(userRequest)) {
            throw new ApplicationException("No permission to acknowledge this requirement");
        }

        if (acknowledge) {
            userRequirementSave.isAcknowledged = true;
        } else {
            userRequirementSave.isAcknowledged = false;
            userRequirementSave.status = UserRequirement.EStatus.PENDING_COMPLETION;
            userRequirementSave.completedDate = null;
        }

        userRequirementsDao.update(userRequirementSave);

        return userRequirementSave;
    }

    public UserRequirement completeUserRequestRequirement(String userRequestId, String requirementId) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        UserRequirement userRequirementSave = getUserRequestRequirementById(requirementId);

        if (!isSupplyingPartyOfRequirement(userRequirementSave)) {
            throw new ApplicationException("No permission to complete this requirement");
        }

        if (userRequirementSave.status != UserRequirement.EStatus.PENDING_COMPLETION) {
            throw new ApplicationException("Requirement does not have the correct status to complete it");
        }

        if (userRequestIsInApprovedOrTerminalState(userRequest)
                || userRequest.state.equals(UserRequest.EState.PRESUBMITTAL)) {
            throw new ApplicationException("User Request is not in correct state to complete Requirement");
        }

        validateAndSetCompletedRequirementFields(userRequirementSave);

        userRequirementsDao.update(userRequirementSave);

        return userRequirementSave;
    }

    public UserRequirement completeUserRequestRequirementForCandidate(String userRequestId, String requirementId) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        UserRequirement userRequirementSave = getUserRequestRequirementById(requirementId);

        if (!isCandidateOfCurrentUserRequest(userRequest)) {
            throw new ApplicationException("No permission to complete this requirement");
        }

        if (userRequirementSave.status != UserRequirement.EStatus.PENDING_COMPLETION) {
            throw new ApplicationException("Requirement does not have the correct status to complete it");
        }

        if (!userRequest.state.equals(UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION)
                && !userRequest.state.equals(UserRequest.EState.REQUIREMENT_VERIFICATION)) {
            throw new ApplicationException("User Request is not in correct state to complete Requirement");
        }

        validateAndSetCompletedRequirementFields(userRequirementSave);

        userRequirementsDao.update(userRequirementSave);

        return userRequirementSave;
    }

    private void validateAndSetCompletedRequirementFields(UserRequirement userRequirementSave) {
        if (userRequirementSave.requirementType == UserRequirement.ERequirementType.TEXT_ACKNOWLEDGEMENT
                && !userRequirementSave.isAcknowledged) {
            throw new ApplicationException("Requirement must be acknowledged before you can complete it");
        }

        validateRequirementFields(userRequirementSave, false);

        userRequirementSave.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        userRequirementSave.completedDate = new Date();
    }

    public UserRequirement reworkUserRequestRequirement(String userRequestId, String requirementId) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        UserRequirement userRequirementSave = getUserRequestRequirementById(requirementId);

        if (!isPrimaryAccessManagerOfCurrentUserRequest(userRequest)
                && !isRequiringPartyOfRequirement(userRequirementSave)
                && !isSupplyingPartyOfRequirement(userRequirementSave)) {
            throw new ApplicationException("No permission to rework this requirement");
        }

        if (userRequirementSave.status != UserRequirement.EStatus.PENDING_VERIFICATION
                && userRequirementSave.status != UserRequirement.EStatus.VERIFIED) {
            throw new ApplicationException("Requirement does not have the correct status to rework it");
        }

        if (userRequestIsInApprovedOrTerminalState(userRequest)
                || userRequest.state.equals(UserRequest.EState.PRESUBMITTAL)) {
            throw new ApplicationException("User Request is not in correct state to rework Requirement");
        }

        userRequirementSave.status = UserRequirement.EStatus.PENDING_COMPLETION;
        userRequirementSave.completedDate = null;
        userRequirementSave.verifiedDate = null;
        userRequirementSave.isAcknowledged = false;

        userRequirementsDao.update(userRequirementSave);

        return userRequirementSave;
    }

    public UserRequirement reworkUserRequestRequirementForCandidate(String userRequestId, String requirementId) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        UserRequirement userRequirementSave = getUserRequestRequirementById(requirementId);

        if (!isCandidateOfCurrentUserRequest(userRequest)) {
            throw new ApplicationException("No permission to rework this requirement");
        }

        if (userRequirementSave.status == UserRequirement.EStatus.PENDING_COMPLETION) {
            throw new ApplicationException("Requirement does not have the correct status to rework it");
        }

        if (!userRequest.state.equals(UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION)
                && !userRequest.state.equals(UserRequest.EState.REQUIREMENT_VERIFICATION)) {
            throw new ApplicationException("User Request is not in correct state to rework Requirement");
        }

        userRequirementSave.status = UserRequirement.EStatus.PENDING_COMPLETION;
        userRequirementSave.completedDate = null;
        userRequirementSave.verifiedDate = null;
        userRequirementSave.isAcknowledged = false;

        userRequirementsDao.update(userRequirementSave);

        return userRequirementSave;
    }

    public UserRequirement verifyUserRequestRequirement(String userRequestId, String requirementId) {
        UserRequest userRequest = getUserRequestById(userRequestId);
        UserRequirement userRequirementSave = getUserRequestRequirementById(requirementId);

        if ((!isPrimaryAccessManagerOfCurrentUserRequest(userRequest) && !isRequiringPartyOfRequirement(userRequirementSave))
                || isSupplyingPartyOfRequirement(userRequirementSave)) {
            throw new ApplicationException("No permission to verify this Requirement");
        }

        if (userRequirementSave.status != UserRequirement.EStatus.PENDING_VERIFICATION) {
            throw new ApplicationException("Requirement does not have the correct status to verify it");
        }

        if (userRequestIsInApprovedOrTerminalState(userRequest)
                || userRequest.state.equals(UserRequest.EState.PRESUBMITTAL)) {
            throw new ApplicationException("User Request is not in correct state to verify Requirement");
        }

        if (userRequirementSave.requirementType == UserRequirement.ERequirementType.TEXT_ACKNOWLEDGEMENT
                && !userRequirementSave.isAcknowledged) {
            throw new ApplicationException("Requirement must be acknowledged before you can verify it");
        }

        if (userRequirementSave.requirementType != UserRequirement.ERequirementType.TEXT_ACKNOWLEDGEMENT
                && (userRequirementSave.attachment == null || StringUtil.isEmptyOrNull(userRequirementSave.attachment.fileRef.fileId))) {
            throw new ValidationException("Attached File is required");
        }

        if (userRequirementSave.isExpiringRequirement && userRequirementSave.expirationDate == null) {
            throw new ApplicationException("Expiration Date is required");
        }

        if (userRequirementSave.completedDate == null) {
            throw new ValidationException("Completed Date is required");
        }

        validateRequirementFields(userRequirementSave, false);

        userRequirementSave.status = UserRequirement.EStatus.VERIFIED;
        userRequirementSave.verifiedDate = new Date();

        userRequirementsDao.update(userRequirementSave);

        return userRequirementSave;
    }

    public UserRequirement addUserRequestRequirementComment(String userRequestRequirementId, String comment) {
        UserRequirement userRequirement = getUserRequestRequirementById(userRequestRequirementId);
        UserRequestRequirementComment userRequestRequirementComment = buildUserRequestRequirementComment(comment);
        userRequirement.comments.add(userRequestRequirementComment);
        userRequirementsDao.update(userRequirement);

        return userRequirement;
    }

    public UserRequirement removeUserRequestRequirementComment(String userRequestRequirementId, String commentId) {
        UserRequirement userRequirement = getUserRequestRequirementById(userRequestRequirementId);
        for (UserRequestRequirementComment comment : userRequirement.comments) {
            if (comment.commentId.equals(commentId)) {
                if (comment.userId.equals(getCurrentUser().getId())) {
                    userRequirement.comments.remove(comment);
                    userRequirementsDao.update(userRequirement);
                    break;
                } else {
                    throw new ApplicationException(REMOVE_YOUR_OWN_COMMENTS);
                }
            }
        }
        return userRequirement;
    }

    public UserRequirement addUserRequestRequirementCommentForCandidate(String userRequestRequirementId, String comment) {
        UserRequirement userRequirement = getUserRequestRequirementById(userRequestRequirementId);

        UserRequestRequirementComment userRequestRequirementComment = buildUserRequestRequirementCommentForCandidate(userRequirement, comment);
        userRequirement.comments.add(userRequestRequirementComment);
        userRequirementsDao.update(userRequirement);

        return userRequirement;
    }

    public UserRequirement removeUserRequestRequirementCommentForCandidate(String userRequestRequirementId, String commentId) {
        UserRequirement userRequirement = getUserRequestRequirementById(userRequestRequirementId);

        for (UserRequestRequirementComment comment : userRequirement.comments) {
            if (comment.commentId.equals(commentId)) {
                if (StringUtil.isEmptyOrNull(comment.userId)) {
                    userRequirement.comments.remove(comment);
                    userRequirementsDao.update(userRequirement);
                    break;
                } else {
                    throw new ApplicationException(REMOVE_YOUR_OWN_COMMENTS);
                }
            }
        }
        return userRequirement;
    }

    private UserRequestRequirementComment buildUserRequestRequirementComment(String comment) {
        UserRequestRequirementComment userRequestRequirementComment = new UserRequestRequirementComment();
        userRequestRequirementComment.comment = comment;
        userRequestRequirementComment.createdDate = new Date();
        userRequestRequirementComment.fullName = getCurrentUser().fullName;
        userRequestRequirementComment.fullName = getCurrentUser().fullName;
        userRequestRequirementComment.userId = getCurrentUser().getId();
        userRequestRequirementComment.commentId = stringUtil.getUUID();
        return userRequestRequirementComment;
    }

    private UserRequestRequirementComment buildUserRequestRequirementCommentForCandidate(UserRequirement userRequirement, String comment) {
        UserRequestRequirementComment userRequestRequirementComment = new UserRequestRequirementComment();
        userRequestRequirementComment.comment = comment;
        userRequestRequirementComment.createdDate = new Date();
        userRequestRequirementComment.fullName = userRequirement.supplyingParty.userProfileRef.fullName;
        userRequestRequirementComment.userId = null;
        userRequestRequirementComment.commentId = stringUtil.getUUID();
        return userRequestRequirementComment;
    }

    private void validateUserRequestFields(UserRequest userRequest) {
        validateIdentificationFields(userRequest);
        validateOrgAccessFields(userRequest);
        validateRequirements(userRequest);
    }

    private void validateIdentificationFields(UserRequest userRequest) {
        if (StringUtil.isEmptyOrNull(userRequest.profileName)) {
            throw new ValidationException("Profile Name is required");
        } else if (userRequest.profileExpirationDate == null) {
            throw new ValidationException("Profile Expiration Date is required");
        } else if (StringUtil.isEmptyOrNull(userRequest.firstName)) {
            throw new ValidationException("First Name is required");
        } else if (StringUtil.isEmptyOrNull(userRequest.lastName)) {
            throw new ValidationException("Last Name is required");
        } else if (StringUtil.isEmptyOrNull(userRequest.email)) {
            throw new ValidationException("Email is required");
        } else if (userRequest.phoneNumbers.isEmpty()) {
            throw new ValidationException("Phone Number is required");
        } else if (StringUtil.isEmptyOrNull(userRequest.reasonForAccess)) {
            throw new ValidationException("Reason for Access is required");
        } else if (userRequest.state != null
                && (userRequest.state.equals(UserRequest.EState.REQUIREMENT_VERIFICATION)
                || userRequest.state.equals(UserRequest.EState.ACCESS_MANAGER_APPROVED)
                || userRequest.state.equals(UserRequest.EState.ACTIVATED))
                && StringUtil.isEmptyOrNull(userRequest.pkiDn)) {
            throw new ValidationException("PKIDN is required");
        }
    }

    private void validateOrgAccessFields(UserRequest userRequest) {
        if (StringUtil.isEmptyOrNull(userRequest.managedByNodeRef.getId())) {
            throw new ValidationException("Managed By is required");
        } else if (StringUtil.isEmptyOrNull(userRequest.nodeTypeRef.getId())) {
            throw new ValidationException("Level is required");
        } else if (ListUtil.isEmpty(userRequest.scopeNodeRefs) || userRequest.scopeNodeRefs.isEmpty()) {
            throw new ValidationException("Organization is required");
        }
    }

    private void validateRequirements(UserRequest userRequest) {
        if (!userRequest.state.equals(UserRequest.EState.PRESUBMITTAL)
                && !userRequest.state.equals(UserRequest.EState.SENT_TO_SUPERVISOR_FOR_REWORK)
                && !userRequest.state.equals(UserRequest.EState.WITHDRAWN_FROM_ACCESS_MANAGER)
                && !userRequest.state.equals(UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW)
                && !userRequest.state.equals(UserRequest.EState.WITHDRAWN_FROM_CANDIDATE)
                && !userRequest.state.equals(UserRequest.EState.ACCESS_MANAGER_REJECTED)
                && !userRequest.state.equals(UserRequest.EState.CANCELLED)
                && !userRequest.state.equals(UserRequest.EState.USER_DECLINED)
                && !ListUtil.isEmpty(userRequest.userRequirementRefs)
                && !userRequest.userRequirementRefs.isEmpty()) {
            List<UserRequirement> requirementDetails = getAllRequirementDetails(userRequest.userRequirementRefs);

            if (userRequest.state.equals(UserRequest.EState.REQUIREMENT_VERIFICATION)) {
                for (UserRequirement requirementDetail : requirementDetails) {
                    if (requirementDetail.supplyingParty.participantType == UserRequest.EParticipantType.CANDIDATE
                            && requirementDetail.status != UserRequirement.EStatus.PENDING_VERIFICATION) {
                        throw new ValidationException("All Requirements assigned to the Candidate must be completed");
                    }
                }
            } else if (userRequest.state.equals(UserRequest.EState.ACCESS_MANAGER_APPROVED)
                    || userRequest.state.equals(UserRequest.EState.ACTIVATED)) {
                for (UserRequirement requirementDetail : requirementDetails) {
                    if (requirementDetail.status != UserRequirement.EStatus.VERIFIED) {
                        throw new ValidationException("All Requirements must be completed and verified");
                    }
                }
            }
        }
    }

    private void validateRequirementFields(UserRequirement requirement, boolean isNewRequirement) {
        if (requirement.status == null) {
            throw new ValidationException("Status is required");
        } else if (StringUtil.isEmptyOrNull(requirement.name)) {
            throw new ValidationException("Requirement Name is required");
        } else if (requirement.requirementType == null) {
            throw new ValidationException("Requirement Type is required");
        } else if (StringUtil.isEmptyOrNull(requirement.supplyingParty.userProfileRef.fullName)) {
            throw new ValidationException("Supplying Party is required");
        } else if (StringUtil.isEmptyOrNull(requirement.requiringParty.userProfileRef.fullName)) {
            throw new ValidationException("Requiring Party is required");
        } else if (StringUtil.isEmptyOrNull(requirement.instructions)) {
            throw new ValidationException("Requirement Instructions is required");
        }

        if (requirement.requirementType == UserRequirement.ERequirementType.TEXT_ACKNOWLEDGEMENT) {
            validateTextAcknowledgementRequirementFields(requirement);
        } else if (requirement.requirementType == UserRequirement.ERequirementType.DOCUMENT_COMPLETION
                && !isNewRequirement) {
            validateDocumentCompletionRequirementFields(requirement);
        }
    }

    private void validateTextAcknowledgementRequirementFields(UserRequirement requirement) {
        if (requirement.acknowledgementContentType == UserRequirement.EAcknowledgementContentType.TEXT
                && StringUtil.isEmptyOrNull(requirement.acceptanceText)) {
            throw new ValidationException("Acceptance Text is required");
        } else if (requirement.acknowledgementContentType == UserRequirement.EAcknowledgementContentType.URL
                && StringUtil.isEmptyOrNull(requirement.acceptanceUrl)) {
            throw new ValidationException("Acceptance URL is required");
        } else if (requirement.acknowledgementContentType == UserRequirement.EAcknowledgementContentType.FILE
                && (requirement.attachment == null || StringUtil.isEmptyOrNull(requirement.attachment.fileRef.fileId))) {
            throw new ValidationException("File to be reviewed is required");
        }
    }

    private void validateDocumentCompletionRequirementFields(UserRequirement requirement) {
        if (requirement.completionTemplateAttachment == null || StringUtil.isEmptyOrNull(requirement.completionTemplateAttachment.fileRef.fileId)) {
            throw new ValidationException("Document to be completed is required");
        }
    }

    private boolean isParticipant(UserRequest userRequest) {
        boolean isParticipant = false;

        for (UserRequest.Participant participant : userRequest.participants) {
            if (getCurrentUser().getId().equals(participant.userProfileRef.getId())) {
                isParticipant = true;
                break;
            }
        }
        return isParticipant;
    }

    private boolean isSupervisorOfCurrentUserRequest(UserRequest userRequest) {
        boolean isSupervisor = false;

        for (UserRequest.Participant participant : userRequest.participants) {
            if (participant.userProfileRef.getId().equals(getCurrentUser().getId()) &&
                    participant.participantType.equals(UserRequest.EParticipantType.SUPERVISOR)) {
                isSupervisor = true;
                break;
            }
        }

        return isSupervisor;
    }

    private boolean isPrimaryAccessManagerOfCurrentUserRequest(UserRequest userRequest) {
        boolean isPrimary = false;

        for (UserRequest.Participant participant : userRequest.participants) {
            if (getCurrentUser().getId().equals(participant.userProfileRef.getId()) &&
                    participant.participantType.equals(UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER)) {
                isPrimary = true;
                break;
            }
        }

        return isPrimary;
    }

    private boolean isCandidateOfCurrentUserRequest(UserRequest userRequest) {
        if (StringUtil.isEmptyOrNull(userRequest.pkiDn)) {
            return false;
        }
        return getCurrentUser().pkiDn.equals(userRequest.pkiDn);
    }

    private boolean userRequestIsInApprovedOrTerminalState(UserRequest userRequest) {
        return userRequest.state.equals(UserRequest.EState.ACCESS_MANAGER_APPROVED)
                || userRequest.state.equals(UserRequest.EState.ACTIVATED)
                || userRequest.state.equals(UserRequest.EState.ACCESS_MANAGER_REJECTED)
                || userRequest.state.equals(UserRequest.EState.CANCELLED)
                || userRequest.state.equals(UserRequest.EState.USER_DECLINED);
    }

    private boolean isRequiringPartyOfRequirement(UserRequirement requirement) {
        boolean isRequiringParty = false;

        if (getCurrentUser().getId().equals(requirement.requiringParty.userProfileRef.getId())) {
            isRequiringParty = true;
        }

        return isRequiringParty;
    }

    private boolean isSupplyingPartyOfRequirement(UserRequirement requirement) {
        boolean isSupplyingParty = false;

        if (getCurrentUser().getId().equals(requirement.supplyingParty.userProfileRef.getId())) {
            isSupplyingParty = true;
        }

        return isSupplyingParty;
    }

    public void updateUserRequestRequirementRefs(UserRequirementRef userRequirementRef) {
        userRequestDao.updateUserRequestRequirementRefs(userRequirementRef);
    }

    public void updateRoleRefs(RoleRef roleRef) {
        userRequestDao.updateRoleRefs(roleRef);
    }

    public Configuration getConfigurationByName(String name) {
        return userConfigurationManager.getConfigurationByName(name);
    }

    public List<String> getDocumentTypes() {
        Configuration config = getConfigurationByName("documentType");
        List<String> documentTypes = new ArrayList<>();
        if(config != null){
            documentTypes = StringUtil.convertCsvToList(config.value, StringUtil.EIncludeEmpty.Yes);
        }
        return documentTypes;
    }

    private String getBusinessIntelligenceId(String pkiDn) {
        if (pkiDn != null) {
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
        switch (dataReferenceUpdate.getRefObjectName()){
            case "OrganizationRef":
                OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                userRequestDao.updateOrganizationRefs(organizationRef);
                break;
        }
    }
}
