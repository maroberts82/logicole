package logicole.servers.user.business.user;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.user.*;
import logicole.common.datamodels.userRequest.*;
import logicole.common.general.exception.ApplicationException;
import logicole.servers.user.business.RoleUtil;
import logicole.servers.user.business.UserRequestManager;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static logicole.servers.user.business.UserRequestManager.ACCESS_MANAGER_ROLE_ID;
import static logicole.servers.user.business.UserRequestManager.ACCESS_REVIEWER_ROLE_ID;
import static logicole.servers.user.business.UserRequestManager.SUPERVISOR_ROLE_ID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class UserRequestManagerTest extends BaseUserManagmentTest {

    private static final String USER_REQUEST_ID = "5d9e01bab30fb653c0168e06";
    private static final String USER_ID = "5c9bdc4028d15100302d5993";
    private static final String USER_REQUIREMENT_ID = "5c9bdc4028d15100302d6432";

    private OrganizationRef orgRef1;
    private OrganizationRef orgRef2;

    private RoleRef roleRef1;
    private RoleRef roleRef2;

    @InjectMocks
    UserRequestManager userRequestManager;
    @Mock
    private CurrentUserBT currentUserBt;
    @Mock
    private RoleUtil roleUtil;


    @Test
    public void getUserRequestByIdTest() {
        UserRequest singleUserRequest = new UserRequest();
        String userRequestId = USER_REQUEST_ID;
        singleUserRequest.setId(USER_REQUEST_ID);
        when(userRequestDao.findById(userRequestId)).thenReturn(singleUserRequest);

        UserRequest foundUserRequest = userRequestManager.getUserRequestById(userRequestId);

        Assert.assertNotNull(foundUserRequest);
    }

    @Test(expected = ApplicationException.class)
    public void getUserRequestByIdNullTest() {
        String userRequestId = USER_REQUEST_ID;
        when(userRequestDao.findById(userRequestId)).thenReturn(null);

        userRequestManager.getUserRequestById(userRequestId);
    }

    @Test
    public void getUserRequestRequirementByIdTest() {
        UserRequirement userRequirement = new UserRequirement();
        String requirementId = USER_REQUIREMENT_ID;
        userRequirement.setId(requirementId);
        when(userRequirementsDao.findById(requirementId)).thenReturn(userRequirement);

        UserRequirement foundUserRequirement = userRequestManager.getUserRequestRequirementById(requirementId);

        Assert.assertNotNull(foundUserRequirement);
    }

    @Test(expected = ApplicationException.class)
    public void getUserRequestRequirementByIdNullTest() {
        String requirementId = USER_REQUIREMENT_ID;
        when(userRequirementsDao.findById(requirementId)).thenReturn(null);

        userRequestManager.getUserRequestRequirementById(requirementId);
    }

    @Test
    public void getUserRequestDetailsByIdTest() {
        UserRequest singleUserRequest = new UserRequest();
        String userRequestId = USER_REQUEST_ID;
        singleUserRequest.setId(USER_REQUEST_ID);
        when(userRequestDao.findById(userRequestId)).thenReturn(singleUserRequest);

        UserRequestDTO foundUserRequest = userRequestManager.getUserRequestDetailsById(userRequestId);

        Assert.assertNotNull(foundUserRequest);
    }

    @Test(expected = ApplicationException.class)
    public void getUserRequestDetailsByIdNullTest() {
        String userRequestId = USER_REQUEST_ID;
        when(userRequestDao.findById(userRequestId)).thenReturn(null);

        userRequestManager.getUserRequestDetailsById(userRequestId);
    }

    @Test
    public void getUserRequestDetailsByIdForCandidateTest() {
        UserRequest singleUserRequest = new UserRequest();
        String userRequestId = USER_REQUEST_ID;
        singleUserRequest.setId(USER_REQUEST_ID);
        when(userRequestDao.findById(userRequestId)).thenReturn(singleUserRequest);

        UserRequestDTO foundUserRequest = userRequestManager.getUserRequestDetailsByIdForCandidate(userRequestId);

        Assert.assertNotNull(foundUserRequest);
    }

    @Test(expected = ApplicationException.class)
    public void getUserRequestDetailsByIdForCandidateNullTest() {
        String userRequestId = USER_REQUEST_ID;
        when(userRequestDao.findById(userRequestId)).thenReturn(null);

        userRequestManager.getUserRequestDetailsByIdForCandidate(userRequestId);
    }

    @Test
    public void setUserRequestPkiDnTest() {
        UserRequest userRequestSave = new UserRequest();
        String userRequestId = USER_REQUEST_ID;
        userRequestSave.setId(USER_REQUEST_ID);
        userRequestSave.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";
        userRequestSave.state = UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION;

        getCurrentUser();
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestSave);

        UserRequestDTO foundUserRequest = userRequestManager.setUserRequestPkiDn(userRequestId);

        Assert.assertNotNull(foundUserRequest);
    }

    @Test(expected = ApplicationException.class)
    public void setUserRequestPkiDnNullTest() {
        String userRequestId = USER_REQUEST_ID;
        when(userRequestDao.findById(userRequestId)).thenReturn(null);

        userRequestManager.setUserRequestPkiDn(userRequestId);
    }

    @Test
    public void getUserRequestDashboardStatsTest() {
        UserRequestInfo info;
        UserProfile profile = new UserProfile();
        getCurrentUser();
        List<String> scopedOrgIds = new ArrayList<>();
        scopedOrgIds.add("5d9e01bab30fb653c0168e06");

        when(userDao.findById(USER_ID)).thenReturn(profile);
        when(roleManager.isRoleRefFound(ACCESS_MANAGER_ROLE_ID, profile.roleRefs)).thenReturn(true);

        info = userRequestManager.getUserRequestDashboardStats(scopedOrgIds);

        Assert.assertNotNull(info);
    }

    @Test
    public void saveNewUserRequestTest() {
        String userRequestId = USER_REQUEST_ID;

        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.id = "5d9e01bab30fb653c0168e17";
        UserRequest savedNewUserRequest = new UserRequest();
        savedNewUserRequest.setId(userRequestId);
        savedNewUserRequest.profileName = "profileName";
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        when(userRequestDao.findById(userRequestId)).thenReturn(savedNewUserRequest);
        when(userRequestDao.update(savedNewUserRequest)).thenReturn(savedNewUserRequest);
        UserRequest returnedSavedNewUserRequest = userRequestManager.saveNewUserRequest(userRequestId, savedNewUserRequest);
        Assert.assertNotNull(returnedSavedNewUserRequest);
        Assert.assertEquals(returnedSavedNewUserRequest.profileName, "profileName");

        String userRequestId2 = "5d9e01bab30fb653c0168e07";
        UserRequest savedNullUserRequest = new UserRequest();
        //savedNullUserRequest.setId(null);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId2)).thenReturn(null);
        when(userRequestDao.insert(any(UserRequest.class), anyBoolean())).thenReturn(savedNullUserRequest);
        UserRequest returnedNullId = userRequestManager.saveNewUserRequest(userRequestId2, savedNullUserRequest);
        Assert.assertNotNull(returnedNullId);
        Assert.assertNotNull(returnedNullId.getId());
        Assert.assertEquals(returnedNullId.state, UserRequest.EState.PRESUBMITTAL);
    }

    @Test
    public void saveUserRequestTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest savedUserRequest = new UserRequest();
        savedUserRequest.setId(userRequestId);
        savedUserRequest.profileExpirationDate = new Date();

        when(userRequestDao.update(any(UserRequest.class))).thenReturn(savedUserRequest);
        UserRequest returnedWithId = userRequestManager.saveUserRequest(savedUserRequest);
        Assert.assertNotNull(returnedWithId);
    }

    @Test
    public void getAllSupervisorUserRequestTest() {
        UserRequest supervisorRequest = new UserRequest();
        supervisorRequest.profileName = "Supervisor Request";
        UserRequest.EState state = UserRequest.EState.ALL;
        String stateString = "All";

        getCurrentUser();
        String profileId = "5d9e01bab30fb653c0168e06";
        String nodeId = "5d9e01bab30fb653c0168e06";
        UserProfile supervisor = new UserProfile();
        supervisor.setId(profileId);
        supervisor.currentNodeRef = new OrganizationRef();
        supervisor.currentNodeRef.id = nodeId;

        List<String> scopedOrgIds = new ArrayList<>();
        scopedOrgIds.add("5d9e01bab30fb653c0168e06");

        when(userDao.findById(USER_ID)).thenReturn(supervisor);
        when(roleManager.isRoleRefFound(SUPERVISOR_ROLE_ID, supervisor.roleRefs)).thenReturn(true);
        when(userRequestDao.getAllUserRequestByUser(profileId, nodeId, UserRequest.EParticipantType.SUPERVISOR, state))
                .thenReturn(Arrays.asList(supervisorRequest));

        List<UserRequest> returnedRequests = userRequestManager.getAllUserRequests(stateString, scopedOrgIds);

        Assert.assertNotNull(returnedRequests);
    }

    @Test
    public void getAllAccessManagerUserRequestTest() {
        UserRequest accessManagerRequest = new UserRequest();
        accessManagerRequest.profileName = "Access Manager Request";
        UserRequest.EState state = UserRequest.EState.ALL;
        String stateString = "All";

        getCurrentUser();
        String nodeId = "5d9e01bab30fb653c0168e06";
        UserProfile accessManager = new UserProfile();
        accessManager.currentNodeRef = new OrganizationRef();
        accessManager.currentNodeRef.id = nodeId;
        accessManager.scopeNodeRefs.add(accessManager.currentNodeRef);
        List<String> scopeNodeIds = new ArrayList<>();
        for (OrganizationRef scopeNodeRef : accessManager.scopeNodeRefs) {
            scopeNodeIds.add(scopeNodeRef.getId());
        }

        List<String> scopedOrgIds = new ArrayList<>();
        scopedOrgIds.add("5d9e01bab30fb653c0168e06");

        when(userDao.findById(USER_ID)).thenReturn(accessManager);
        when(roleManager.isRoleRefFound(ACCESS_MANAGER_ROLE_ID, accessManager.roleRefs)).thenReturn(true);
        when(userRequestDao.getAllUserRequestsByNodeScope(scopeNodeIds, state)).thenReturn(Arrays.asList(accessManagerRequest));

        List<UserRequest> returnedRequests = userRequestManager.getAllUserRequests(stateString, scopedOrgIds);

        Assert.assertNotNull(returnedRequests);
    }

    @Test
    public void getAllAccessReviewerUserRequestTest() {
        UserRequest accessReviewRequest = new UserRequest();
        accessReviewRequest.profileName = "Access Reviewer Request";
        UserRequest.EState state = UserRequest.EState.ALL;
        String stateString = "All";

        getCurrentUser();
        String profileId = "5d9e01bab30fb653c0168e06";
        String nodeId = "5d9e01bab30fb653c0168e06";
        UserProfile accessReviewer = new UserProfile();
        accessReviewer.setId(profileId);
        accessReviewer.currentNodeRef = new OrganizationRef();
        accessReviewer.currentNodeRef.id = nodeId;

        List<String> scopedOrgIds = new ArrayList<>();
        scopedOrgIds.add("5d9e01bab30fb653c0168e06");

        when(userDao.findById(USER_ID)).thenReturn(accessReviewer);
        when(roleManager.isRoleRefFound(ACCESS_REVIEWER_ROLE_ID, accessReviewer.roleRefs)).thenReturn(true);

        List<UserRequest> returnedRequests = userRequestManager.getAllUserRequests(stateString, scopedOrgIds);

        Assert.assertNotNull(returnedRequests);
    }

    @Test(expected = ApplicationException.class)
    public void getAllUserRequestNoProfileTest() {
        String state = "All";
        getCurrentUser();

        List<String> scopedOrgIds = new ArrayList<>();
        scopedOrgIds.add("5d9e01bab30fb653c0168e06");

        userRequestManager.getAllUserRequests(state, scopedOrgIds);
    }

    @Test
    public void generateUserRequestIdTest() {
        String generatedId = USER_REQUEST_ID;
        when(userRequestDao.generateUserRequestId()).thenReturn(generatedId);

        String returnedId = userRequestManager.generateUserRequestId();
        Assert.assertNotNull(returnedId);
        Assert.assertEquals(returnedId, generatedId);

    }

    @Test
    public void saveUserRequestIdentificationTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest savedUserRequest = new UserRequest();
        savedUserRequest.setId(userRequestId);
        savedUserRequest.state = UserRequest.EState.SENT_TO_SUPERVISOR_FOR_REWORK;
        savedUserRequest.profileName = "profileName";
        savedUserRequest.profileExpirationDate = new Date();
        savedUserRequest.firstName = "firstName";
        savedUserRequest.lastName = "lastName";
        savedUserRequest.email = "email";
        savedUserRequest.phoneNumbers = new ArrayList<>();
        PhoneNumber number = new PhoneNumber();
        savedUserRequest.phoneNumbers.add(number);
        savedUserRequest.reasonForAccess = "reason for access";
        savedUserRequest.pkiDn = "pkiDn";

        savedUserRequest.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.SUPERVISOR;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        savedUserRequest.participants.add(participant);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(savedUserRequest);
        when(userRequestDao.update(savedUserRequest)).thenReturn(savedUserRequest);
        userRequestManager.saveUserRequestIdentification(userRequestId, savedUserRequest);
    }

    @Test
    public void saveUserRequestIdentificationForCandidateTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest savedUserRequest = new UserRequest();
        savedUserRequest.setId(userRequestId);
        savedUserRequest.state = UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION;
        savedUserRequest.profileName = "profileName";
        savedUserRequest.profileExpirationDate = new Date();
        savedUserRequest.firstName = "firstName";
        savedUserRequest.lastName = "lastName";
        savedUserRequest.email = "email";
        savedUserRequest.phoneNumbers = new ArrayList<>();
        PhoneNumber number = new PhoneNumber();
        savedUserRequest.phoneNumbers.add(number);
        savedUserRequest.reasonForAccess = "reason for access";
        savedUserRequest.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";

        savedUserRequest.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.SUPERVISOR;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        savedUserRequest.participants.add(participant);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(savedUserRequest);
        when(userRequestDao.update(savedUserRequest)).thenReturn(savedUserRequest);
        userRequestManager.saveUserRequestIdentificationForCandidate(userRequestId, savedUserRequest);
    }

    @Test
    public void getParticipantsForUserRequestTest() {
        String userRequestId = USER_REQUEST_ID;
        String userProfileId = USER_ID;
        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);
        userRequest.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.SUPERVISOR;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = userProfileId;
        participant.userProfileRef.fullName = "fullName";
        userRequest.participants.add(participant);

        UserProfile userProfile = new UserProfile();
        userProfile.email = "email";
        userProfile.phoneNumbers = new ArrayList<>();
        PhoneNumber number = new PhoneNumber();
        number.value = "555-1212";
        number.phoneNumberType = EPhoneNumberType.HOME;
        userProfile.phoneNumbers.add(number);

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userDao.findById(userProfileId)).thenReturn(userProfile);

        List<ParticipantDetailsDTO> returnParticipants = userRequestManager.getParticipantsForUserRequest(userRequestId);
        Assert.assertNotNull(returnParticipants);
        Assert.assertEquals(returnParticipants.size(), 1);
        Assert.assertEquals(returnParticipants.get(0).id, USER_ID);
        Assert.assertEquals(returnParticipants.get(0).participantType, UserRequest.EParticipantType.SUPERVISOR);
        Assert.assertEquals(returnParticipants.get(0).fullName, "fullName");
        Assert.assertEquals(returnParticipants.get(0).email, "email");
        Assert.assertEquals(returnParticipants.get(0).workPhoneNumber, "555-1212");
    }

    @Test
    public void cancelUserRequestTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);
        userRequest.state = UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION;

        RoleRef roleRef = new RoleRef();
        roleRef.id = ACCESS_MANAGER_ROLE_ID;
        roleRef.isActive = true;

        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";

        UserProfile currentUser = new UserProfile();
        currentUser.setId(USER_ID);
        currentUser.currentNodeRef = managedByRef;
        currentUser.roleRefs.add(roleRef);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userRequestDao.update(userRequest)).thenReturn(userRequest);

        userRequestManager.cancelUserRequest(userRequestId, "Cancel reason");

        verify(userRequestDao, times(1)).update(any(UserRequest.class));
    }

    @Test
    public void assignPrimaryAccessManagerTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.managedByNodeRef = managedByRef;
        userRequest.setId(userRequestId);
        userRequest.participants = new ArrayList<>();
        UserRequest.Participant participant1 = new UserRequest.Participant();
        participant1.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant1.userProfileRef = new UserProfileRef();
        participant1.userProfileRef.id = "5d920bef126a287f79b5b6c3";
        participant1.userProfileRef.fullName = "fullName";
        userRequest.participants.add(participant1);
        UserRequest.Participant participant2 = new UserRequest.Participant();
        participant2.participantType = UserRequest.EParticipantType.ACCESS_MANAGER;
        participant2.userProfileRef = new UserProfileRef();
        participant2.userProfileRef.id = USER_ID;
        participant2.userProfileRef.fullName = "fullName";
        userRequest.participants.add(participant2);

        RoleRef roleRef = new RoleRef();
        roleRef.id = ACCESS_MANAGER_ROLE_ID;
        roleRef.isActive = true;

        UserProfile accessProfile = new UserProfile();
        accessProfile.setId("5d920bef126a287f79b5b6c3");
        accessProfile.currentNodeRef = managedByRef;
        accessProfile.roleRefs.add(roleRef);

        orgRef1 = new OrganizationRef();
        orgRef1.id = "58d0581bdf121dce611b717b";
        orgRef1.ancestry = ",58d0581bdf121dce611b717b,";
        orgRef1.name = "Starfleet";

        OrganizationTypeRef nodeTypeRef1 = new OrganizationTypeRef();
        nodeTypeRef1.id = "58efd64244c0a5e103d6f38a";
        nodeTypeRef1.level = 0;
        nodeTypeRef1.name = "Root";

        userRequest.managedByNodeRef = orgRef1;

        accessProfile.scopeNodeRefs = new ArrayList<>();
        accessProfile.scopeNodeRefs.add(orgRef1);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userDao.findById(USER_ID)).thenReturn(accessProfile);
        when(userRequestDao.update(userRequest)).thenReturn(userRequest);

        userRequestManager.assignPrimaryAccessManager(userRequestId);

        verify(userRequestDao, times(1)).update(userRequest);
    }

    @Test
    public void assignPrimaryAccessManagerNotParticipantTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.managedByNodeRef = managedByRef;
        userRequest.setId(userRequestId);

        RoleRef roleRef = new RoleRef();
        roleRef.id = ACCESS_MANAGER_ROLE_ID;
        roleRef.isActive = true;

        UserProfile accessProfile = new UserProfile();
        accessProfile.setId("5d920bef126a287f79b5b6c3");
        accessProfile.currentNodeRef = managedByRef;
        accessProfile.roleRefs.add(roleRef);

        orgRef1 = new OrganizationRef();
        orgRef1.id = "58d0581bdf121dce611b717b";
        orgRef1.ancestry = ",58d0581bdf121dce611b717b,";
        orgRef1.name = "Starfleet";

        OrganizationTypeRef nodeTypeRef1 = new OrganizationTypeRef();
        nodeTypeRef1.id = "58efd64244c0a5e103d6f38a";
        nodeTypeRef1.level = 0;
        nodeTypeRef1.name = "Root";

        userRequest.managedByNodeRef = orgRef1;

        accessProfile.scopeNodeRefs = new ArrayList<>();
        accessProfile.scopeNodeRefs.add(orgRef1);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userDao.findById(USER_ID)).thenReturn(accessProfile);
        when(userRequestDao.update(userRequest)).thenReturn(userRequest);

        userRequestManager.assignPrimaryAccessManager(userRequestId);

        verify(userRequestDao, times(1)).update(userRequest);
    }

    @Test
    public void saveUserRequestExpirationDateTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);
        userRequest.state = UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW;
        userRequest.expirationDate = new Date();

        RoleRef roleRef = new RoleRef();
        roleRef.id = ACCESS_MANAGER_ROLE_ID;
        roleRef.isActive = true;

        UserRequest.Participant participant1 = new UserRequest.Participant();
        participant1.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant1.userProfileRef = new UserProfileRef();
        participant1.userProfileRef.id = USER_ID;
        participant1.userProfileRef.fullName = "fullName";
        userRequest.participants.add(participant1);

        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";

        UserProfile currentUser = new UserProfile();
        currentUser.setId(USER_ID);
        currentUser.currentNodeRef = managedByRef;
        currentUser.roleRefs.add(roleRef);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userRequestDao.update(userRequest)).thenReturn(userRequest);

        userRequestManager.saveUserRequestExpirationDate(userRequestId, new Date());

        verify(userRequestDao, times(1)).update(any(UserRequest.class));
    }

    @Test(expected = ApplicationException.class)
    public void assignPrimaryAccessManagerNoScopeTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.managedByNodeRef = managedByRef;
        userRequest.setId(userRequestId);
        userRequest.participants = new ArrayList<>();

        UserRequest.Participant participant1 = new UserRequest.Participant();
        participant1.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant1.userProfileRef = new UserProfileRef();
        participant1.userProfileRef.id = "1";
        participant1.userProfileRef.fullName = "fullName";
        userRequest.participants.add(participant1);

        UserProfile accessProfile = new UserProfile();
        accessProfile.setId("5d920bef126a287f79b5b6c3");
        OrganizationRef anotherOrgRef = new OrganizationRef();
        anotherOrgRef.id = "2";
        accessProfile.currentNodeRef = anotherOrgRef;

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userDao.findById(USER_ID)).thenReturn(accessProfile);

        userRequestManager.assignPrimaryAccessManager(userRequestId);
    }

    @Test
    public void unassignPrimaryAccessManagerTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.managedByNodeRef = managedByRef;
        userRequest.setId(userRequestId);
        userRequest.participants = new ArrayList<>();
        UserRequest.Participant participant1 = new UserRequest.Participant();
        participant1.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant1.userProfileRef = new UserProfileRef();
        participant1.userProfileRef.id = USER_ID;
        participant1.userProfileRef.fullName = "fullName";
        userRequest.participants.add(participant1);
        UserRequest.Participant participant2 = new UserRequest.Participant();
        participant2.participantType = UserRequest.EParticipantType.ACCESS_MANAGER;
        participant2.userProfileRef = new UserProfileRef();
        participant2.userProfileRef.id = "2";
        participant2.userProfileRef.fullName = "fullName";
        userRequest.participants.add(participant2);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userRequestDao.update(userRequest)).thenReturn(userRequest);

        userRequestManager.unassignPrimaryAccessManager(userRequestId);

        verify(userRequestDao, times(1)).update(userRequest);
    }

    @Test(expected = ApplicationException.class)
    public void unassignPrimaryAccessManagerNotPrimaryTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.managedByNodeRef = managedByRef;
        userRequest.setId(userRequestId);
        userRequest.participants = new ArrayList<>();
        UserRequest.Participant participant1 = new UserRequest.Participant();
        participant1.participantType = UserRequest.EParticipantType.ACCESS_MANAGER;
        participant1.userProfileRef = new UserProfileRef();
        participant1.userProfileRef.id = "1";
        participant1.userProfileRef.fullName = "fullName";
        userRequest.participants.add(participant1);
        UserRequest.Participant participant2 = new UserRequest.Participant();
        participant2.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant2.userProfileRef = new UserProfileRef();
        participant2.userProfileRef.id = "2";
        participant2.userProfileRef.fullName = "fullName";
        userRequest.participants.add(participant2);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);

        userRequestManager.unassignPrimaryAccessManager(userRequestId);
    }

    @Test
    public void saveUserRequestAccessTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest userRequestSave  = new UserRequest();
        userRequestSave.state = UserRequest.EState.PRESUBMITTAL;

        orgRef1 = new OrganizationRef();
        orgRef1.id = "58d0581bdf121dce611b717b";
        orgRef1.name = "Starfleet";

        orgRef2 = new OrganizationRef();
        orgRef2.id = "59cebbdc43a078214445663b";
        orgRef2.name = "United Federation";

        OrganizationTypeRef nodeTypeRef1 = new OrganizationTypeRef();
        nodeTypeRef1.id = "58efd64244c0a5e103d6f38a";
        nodeTypeRef1.level = 0;
        nodeTypeRef1.name = "Root";

        userRequestSave.managedByNodeRef = orgRef1;

        userRequestSave.scopeNodeRefs = new ArrayList<>();
        userRequestSave.scopeNodeRefs.add(orgRef1);
        userRequestSave.scopeNodeRefs.add(orgRef2);

        userRequestSave.nodeTypeRef = nodeTypeRef1;

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestSave);
        when(userRequestDao.update(any(UserRequest.class))).thenReturn(userRequestSave);
        UserRequest returnedWithId = userRequestManager.saveUserRequestAccess(false, userRequestId, userRequestSave);
        Assert.assertNotNull(returnedWithId);
    }

    @Test
    public void saveUserRequestRolesTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest userRequestSave  = new UserRequest();
        userRequestSave.roleRefs =  new ArrayList<>();
        roleRef1 = new RoleRef();
        roleRef1.id = "5d8e05aab80fa0470040628f";
        roleRef1.name = "Supervisor";
        userRequestSave.roleRefs.add(roleRef1);
        userRequestSave.state = UserRequest.EState.PRESUBMITTAL;

        getCurrentUser();

        UserProfile userProfile = mock(UserProfile.class);
        userProfile.setId(USER_ID);
        userProfile.isAllAssignableRoles = true;
        when(userDao.findById(USER_ID)).thenReturn(userProfile);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestSave);
        when(userRequestDao.update(any(UserRequest.class))).thenReturn(userRequestSave);
        UserRequest returnedWithId = userRequestManager.saveUserRequestRoles(false, userRequestId, userRequestSave);
        Assert.assertNotNull(returnedWithId);
    }

    @Test
    public void sendToAccessManagerForReviewTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequestUpdate = new UserRequest();
        userRequestUpdate.managedByNodeRef = managedByRef;
        userRequestUpdate.setId(userRequestId);
        userRequestUpdate.state = UserRequest.EState.PRESUBMITTAL;
        userRequestUpdate.profileName = "Test Profile";
        userRequestUpdate.profileExpirationDate = new Date();
        userRequestUpdate.firstName = "First";
        userRequestUpdate.lastName = "Last";
        userRequestUpdate.email = "fake@email";
        userRequestUpdate.phoneNumbers = new ArrayList<>();
        PhoneNumber number = new PhoneNumber();
        userRequestUpdate.phoneNumbers.add(number);
        userRequestUpdate.reasonForAccess = "test";
        orgRef1 = new OrganizationRef();
        orgRef1.id = "58d0581bdf121dce611b717b";
        orgRef1.name = "Starfleet";
        userRequestUpdate.scopeNodeRefs = new ArrayList<>();
        userRequestUpdate.scopeNodeRefs.add(orgRef1);
        OrganizationTypeRef nodeTypeRef1 = new OrganizationTypeRef();
        nodeTypeRef1.id = "58efd64244c0a5e103d6f38a";
        nodeTypeRef1.level = 0;
        nodeTypeRef1.name = "Root";
        userRequestUpdate.nodeTypeRef = nodeTypeRef1;

        userRequestUpdate.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.SUPERVISOR;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        participant.userProfileRef.fullName = "fullName";
        userRequestUpdate.participants.add(participant);

        RoleRef roleRef = new RoleRef();
        roleRef.id = SUPERVISOR_ROLE_ID;
        roleRef.isActive = true;

        UserProfile currentUser = new UserProfile();
        currentUser.setId(USER_ID);
        currentUser.currentNodeRef = managedByRef;
        currentUser.roleRefs.add(roleRef);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestUpdate);
        when(userRequestDao.update(userRequestUpdate)).thenReturn(userRequestUpdate);
        UserRequest returnedUserRequest = userRequestManager.sendToAccessManagerForReview(userRequestId);
        Assert.assertNotNull(returnedUserRequest);
    }

    @Test
    public void sendToSupervisorForReworkTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequestUpdate = new UserRequest();
        userRequestUpdate.managedByNodeRef = managedByRef;
        userRequestUpdate.setId(userRequestId);
        userRequestUpdate.state = UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW;
        userRequestUpdate.profileName = "Test Profile";
        userRequestUpdate.profileExpirationDate = new Date();
        userRequestUpdate.firstName = "First";
        userRequestUpdate.lastName = "Last";
        userRequestUpdate.email = "fake@email";
        userRequestUpdate.phoneNumbers = new ArrayList<>();
        PhoneNumber number = new PhoneNumber();
        userRequestUpdate.phoneNumbers.add(number);
        userRequestUpdate.reasonForAccess = "test";
        orgRef1 = new OrganizationRef();
        orgRef1.id = "58d0581bdf121dce611b717b";
        orgRef1.name = "Starfleet";
        userRequestUpdate.scopeNodeRefs = new ArrayList<>();
        userRequestUpdate.scopeNodeRefs.add(orgRef1);
        OrganizationTypeRef nodeTypeRef1 = new OrganizationTypeRef();
        nodeTypeRef1.id = "58efd64244c0a5e103d6f38a";
        nodeTypeRef1.level = 0;
        nodeTypeRef1.name = "Root";
        userRequestUpdate.nodeTypeRef = nodeTypeRef1;

        userRequestUpdate.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        participant.userProfileRef.fullName = "fullName";
        userRequestUpdate.participants.add(participant);

        RoleRef roleRef = new RoleRef();
        roleRef.id = ACCESS_MANAGER_ROLE_ID;
        roleRef.isActive = true;

        UserProfile currentUser = new UserProfile();
        currentUser.setId(USER_ID);
        currentUser.currentNodeRef = managedByRef;
        currentUser.roleRefs.add(roleRef);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestUpdate);
        when(userRequestDao.update(userRequestUpdate)).thenReturn(userRequestUpdate);
        UserRequest returnedUserRequest = userRequestManager.sendToSupervisorForRework(userRequestId);
        Assert.assertNotNull(returnedUserRequest);
    }

    @Test
    public void withdrawFromAccessManagerForSupervisorReworkTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequestUpdate = new UserRequest();
        userRequestUpdate.managedByNodeRef = managedByRef;
        userRequestUpdate.setId(userRequestId);
        userRequestUpdate.state = UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW;
        userRequestUpdate.profileName = "Test Profile";
        userRequestUpdate.profileExpirationDate = new Date();
        userRequestUpdate.firstName = "First";
        userRequestUpdate.lastName = "Last";
        userRequestUpdate.email = "fake@email";
        userRequestUpdate.phoneNumbers = new ArrayList<>();
        PhoneNumber number = new PhoneNumber();
        userRequestUpdate.phoneNumbers.add(number);
        userRequestUpdate.reasonForAccess = "test";
        orgRef1 = new OrganizationRef();
        orgRef1.id = "58d0581bdf121dce611b717b";
        orgRef1.name = "Starfleet";
        userRequestUpdate.scopeNodeRefs = new ArrayList<>();
        userRequestUpdate.scopeNodeRefs.add(orgRef1);
        OrganizationTypeRef nodeTypeRef1 = new OrganizationTypeRef();
        nodeTypeRef1.id = "58efd64244c0a5e103d6f38a";
        nodeTypeRef1.level = 0;
        nodeTypeRef1.name = "Root";
        userRequestUpdate.nodeTypeRef = nodeTypeRef1;

        userRequestUpdate.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.SUPERVISOR;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        participant.userProfileRef.fullName = "fullName";
        userRequestUpdate.participants.add(participant);

        RoleRef roleRef = new RoleRef();
        roleRef.id = SUPERVISOR_ROLE_ID;
        roleRef.isActive = true;

        UserProfile currentUser = new UserProfile();
        currentUser.setId(USER_ID);
        currentUser.currentNodeRef = managedByRef;
        currentUser.roleRefs.add(roleRef);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestUpdate);
        when(userRequestDao.update(userRequestUpdate)).thenReturn(userRequestUpdate);
        UserRequest returnedUserRequest = userRequestManager.withdrawFromAccessManagerForSupervisorRework(userRequestId);
        Assert.assertNotNull(returnedUserRequest);
    }

    @Test
    public void sendToCandidateForCompletionTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequestUpdate = new UserRequest();
        userRequestUpdate.managedByNodeRef = managedByRef;
        userRequestUpdate.setId(userRequestId);
        userRequestUpdate.state = UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW;
        userRequestUpdate.profileName = "Test Profile";
        userRequestUpdate.profileExpirationDate = new Date();
        userRequestUpdate.firstName = "First";
        userRequestUpdate.lastName = "Last";
        userRequestUpdate.email = "fake@email";
        userRequestUpdate.phoneNumbers = new ArrayList<>();
        PhoneNumber number = new PhoneNumber();
        userRequestUpdate.phoneNumbers.add(number);
        userRequestUpdate.reasonForAccess = "test";
        orgRef1 = new OrganizationRef();
        orgRef1.id = "58d0581bdf121dce611b717b";
        orgRef1.name = "Starfleet";
        userRequestUpdate.scopeNodeRefs = new ArrayList<>();
        userRequestUpdate.scopeNodeRefs.add(orgRef1);
        OrganizationTypeRef nodeTypeRef1 = new OrganizationTypeRef();
        nodeTypeRef1.id = "58efd64244c0a5e103d6f38a";
        nodeTypeRef1.level = 0;
        nodeTypeRef1.name = "Root";
        userRequestUpdate.nodeTypeRef = nodeTypeRef1;

        userRequestUpdate.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        participant.userProfileRef.fullName = "fullName";
        userRequestUpdate.participants.add(participant);

        userRequestUpdate.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        req1.supplyingParty = supplyingParty;
        userRequestUpdate.userRequirementRefs.add(req1.getRef());

        RoleRef roleRef = new RoleRef();
        roleRef.id = ACCESS_MANAGER_ROLE_ID;
        roleRef.isActive = true;

        UserProfile currentUser = new UserProfile();
        currentUser.setId(USER_ID);
        currentUser.currentNodeRef = managedByRef;
        currentUser.roleRefs.add(roleRef);

        getCurrentUser();

        when(userRequirementsDao.findById(USER_REQUIREMENT_ID)).thenReturn(req1);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestUpdate);
        when(userRequestDao.update(userRequestUpdate)).thenReturn(userRequestUpdate);
        UserRequest returnedUserRequest = userRequestManager.sendToCandidateForCompletion(userRequestId);
        Assert.assertNotNull(returnedUserRequest);
    }

    @Test
    public void withdrawFromCandidateTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequestUpdate = new UserRequest();
        userRequestUpdate.managedByNodeRef = managedByRef;
        userRequestUpdate.setId(userRequestId);
        userRequestUpdate.state = UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION;
        userRequestUpdate.profileName = "Test Profile";
        userRequestUpdate.profileExpirationDate = new Date();
        userRequestUpdate.firstName = "First";
        userRequestUpdate.lastName = "Last";
        userRequestUpdate.email = "fake@email";
        userRequestUpdate.phoneNumbers = new ArrayList<>();
        PhoneNumber number = new PhoneNumber();
        userRequestUpdate.phoneNumbers.add(number);
        userRequestUpdate.reasonForAccess = "test";
        orgRef1 = new OrganizationRef();
        orgRef1.id = "58d0581bdf121dce611b717b";
        orgRef1.name = "Starfleet";
        userRequestUpdate.scopeNodeRefs = new ArrayList<>();
        userRequestUpdate.scopeNodeRefs.add(orgRef1);
        OrganizationTypeRef nodeTypeRef1 = new OrganizationTypeRef();
        nodeTypeRef1.id = "58efd64244c0a5e103d6f38a";
        nodeTypeRef1.level = 0;
        nodeTypeRef1.name = "Root";
        userRequestUpdate.nodeTypeRef = nodeTypeRef1;

        userRequestUpdate.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        participant.userProfileRef.fullName = "fullName";
        userRequestUpdate.participants.add(participant);

        userRequestUpdate.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        UserRequirement req2 = new UserRequirement();
        req2.name = "Test2";
        userRequestUpdate.userRequirementRefs.add(req1.getRef());
        userRequestUpdate.userRequirementRefs.add(req2.getRef());

        RoleRef roleRef = new RoleRef();
        roleRef.id = ACCESS_MANAGER_ROLE_ID;
        roleRef.isActive = true;

        UserProfile currentUser = new UserProfile();
        currentUser.setId(USER_ID);
        currentUser.currentNodeRef = managedByRef;
        currentUser.roleRefs.add(roleRef);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestUpdate);
        when(userRequestDao.update(userRequestUpdate)).thenReturn(userRequestUpdate);
        UserRequest returnedUserRequest = userRequestManager.withdrawFromCandidate(userRequestId);
        Assert.assertNotNull(returnedUserRequest);
    }

    @Test
    public void sendToAccessManagerForRequirementVerificationTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequestUpdate = new UserRequest();
        userRequestUpdate.managedByNodeRef = managedByRef;
        userRequestUpdate.setId(userRequestId);
        userRequestUpdate.state = UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION;
        userRequestUpdate.profileName = "Test Profile";
        userRequestUpdate.profileExpirationDate = new Date();
        userRequestUpdate.firstName = "First";
        userRequestUpdate.lastName = "Last";
        userRequestUpdate.email = "fake@email";
        userRequestUpdate.phoneNumbers = new ArrayList<>();
        PhoneNumber number = new PhoneNumber();
        userRequestUpdate.phoneNumbers.add(number);
        userRequestUpdate.reasonForAccess = "test";
        userRequestUpdate.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";
        orgRef1 = new OrganizationRef();
        orgRef1.id = "58d0581bdf121dce611b717b";
        orgRef1.name = "Starfleet";
        userRequestUpdate.scopeNodeRefs = new ArrayList<>();
        userRequestUpdate.scopeNodeRefs.add(orgRef1);
        OrganizationTypeRef nodeTypeRef1 = new OrganizationTypeRef();
        nodeTypeRef1.id = "58efd64244c0a5e103d6f38a";
        nodeTypeRef1.level = 0;
        nodeTypeRef1.name = "Root";
        userRequestUpdate.nodeTypeRef = nodeTypeRef1;

        userRequestUpdate.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        participant.userProfileRef.fullName = "fullName";
        userRequestUpdate.participants.add(participant);

        userRequestUpdate.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        req1.supplyingParty = supplyingParty;
        userRequestUpdate.userRequirementRefs.add(req1.getRef());

        RoleRef roleRef = new RoleRef();
        roleRef.id = ACCESS_MANAGER_ROLE_ID;
        roleRef.isActive = true;

        UserProfile currentUser = new UserProfile();
        currentUser.setId(USER_ID);
        currentUser.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";
        currentUser.currentNodeRef = managedByRef;
        currentUser.roleRefs.add(roleRef);

        getCurrentUser();

        when(userRequirementsDao.findById(USER_REQUIREMENT_ID)).thenReturn(req1);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestUpdate);
        when(userRequestDao.update(userRequestUpdate)).thenReturn(userRequestUpdate);
        UserRequestDTO returnedUserRequest = userRequestManager.sendToAccessManagerForRequirementVerification(userRequestId);
        Assert.assertNotNull(returnedUserRequest);
    }

    @Test
    public void activateBySupervisorTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequestUpdate = new UserRequest();
        userRequestUpdate.managedByNodeRef = managedByRef;
        userRequestUpdate.setId(userRequestId);
        userRequestUpdate.state = UserRequest.EState.ACCESS_MANAGER_APPROVED;
        userRequestUpdate.profileName = "Test Profile";
        userRequestUpdate.profileExpirationDate = new Date();
        userRequestUpdate.firstName = "First";
        userRequestUpdate.lastName = "Last";
        userRequestUpdate.email = "fake@email";
        userRequestUpdate.phoneNumbers = new ArrayList<>();
        PhoneNumber number = new PhoneNumber();
        userRequestUpdate.phoneNumbers.add(number);
        userRequestUpdate.reasonForAccess = "test";
        userRequestUpdate.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";
        orgRef1 = new OrganizationRef();
        orgRef1.id = "58d0581bdf121dce611b717b";
        orgRef1.name = "Starfleet";
        userRequestUpdate.scopeNodeRefs = new ArrayList<>();
        userRequestUpdate.scopeNodeRefs.add(orgRef1);
        OrganizationTypeRef nodeTypeRef1 = new OrganizationTypeRef();
        nodeTypeRef1.id = "58efd64244c0a5e103d6f38a";
        nodeTypeRef1.level = 0;
        nodeTypeRef1.name = "Root";
        userRequestUpdate.nodeTypeRef = nodeTypeRef1;

        userRequestUpdate.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.SUPERVISOR;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        participant.userProfileRef.fullName = "fullName";
        userRequestUpdate.participants.add(participant);

        userRequestUpdate.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.VERIFIED;
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.userProfileRef = new UserProfileRef();
        supplyingParty.userProfileRef.id = USER_ID;
        supplyingParty.userProfileRef.fullName = "fullName";
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        req1.supplyingParty = supplyingParty;
        userRequestUpdate.userRequirementRefs.add(req1.getRef());

        RoleRef roleRef = new RoleRef();
        roleRef.id = SUPERVISOR_ROLE_ID;
        roleRef.isActive = true;

        UserProfile currentUser = new UserProfile();
        currentUser.setId(USER_ID);
        currentUser.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";
        currentUser.currentNodeRef = managedByRef;
        currentUser.roleRefs.add(roleRef);

        getCurrentUser();

        when(userRequirementsDao.findById(USER_REQUIREMENT_ID)).thenReturn(req1);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestUpdate);
        when(userRequestDao.update(userRequestUpdate)).thenReturn(userRequestUpdate);
        UserRequest returnedUserRequest = userRequestManager.activateBySupervisor(userRequestId, managedByRef);
        Assert.assertNotNull(returnedUserRequest);
    }

    @Test
    public void rejectByAccessManagerTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest userRequestUpdate = new UserRequest();
        userRequestUpdate.setId(userRequestId);
        userRequestUpdate.state = UserRequest.EState.REQUIREMENT_VERIFICATION;

        userRequestUpdate.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        participant.userProfileRef.fullName = "fullName";
        userRequestUpdate.participants.add(participant);

        RoleRef roleRef = new RoleRef();
        roleRef.id = ACCESS_MANAGER_ROLE_ID;
        roleRef.isActive = true;

        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";

        UserProfile currentUser = new UserProfile();
        currentUser.setId(USER_ID);
        currentUser.currentNodeRef = managedByRef;
        currentUser.roleRefs.add(roleRef);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestUpdate);
        when(userRequestDao.update(userRequestUpdate)).thenReturn(userRequestUpdate);

        userRequestManager.rejectByAccessManager(userRequestId, "Rejection reason");

        verify(userRequestDao, times(1)).update(any(UserRequest.class));
    }

    @Test
    public void declineUserRequestByCandidate() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest userRequestUpdate = new UserRequest();
        userRequestUpdate.setId(userRequestId);
        userRequestUpdate.state = UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION;
        userRequestUpdate.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestUpdate);
        when(userRequestDao.update(userRequestUpdate)).thenReturn(userRequestUpdate);

        userRequestManager.declineUserRequestByCandidate(userRequestId, "Decline reason");

        verify(userRequestDao, times(1)).update(any(UserRequest.class));
    }

    @Test
    public void approveByAccessManagerTest() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequestUpdate = new UserRequest();
        userRequestUpdate.managedByNodeRef = managedByRef;
        userRequestUpdate.setId(userRequestId);
        userRequestUpdate.state = UserRequest.EState.REQUIREMENT_VERIFICATION;
        userRequestUpdate.profileName = "Test Profile";
        userRequestUpdate.profileExpirationDate = new Date();
        userRequestUpdate.firstName = "First";
        userRequestUpdate.lastName = "Last";
        userRequestUpdate.email = "fake@email";
        userRequestUpdate.phoneNumbers = new ArrayList<>();
        PhoneNumber number = new PhoneNumber();
        userRequestUpdate.phoneNumbers.add(number);
        userRequestUpdate.reasonForAccess = "test";
        userRequestUpdate.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";
        orgRef1 = new OrganizationRef();
        orgRef1.id = "58d0581bdf121dce611b717b";
        orgRef1.name = "Starfleet";
        userRequestUpdate.scopeNodeRefs = new ArrayList<>();
        userRequestUpdate.scopeNodeRefs.add(orgRef1);
        OrganizationTypeRef nodeTypeRef1 = new OrganizationTypeRef();
        nodeTypeRef1.id = "58efd64244c0a5e103d6f38a";
        nodeTypeRef1.level = 0;
        nodeTypeRef1.name = "Root";
        userRequestUpdate.nodeTypeRef = nodeTypeRef1;

        userRequestUpdate.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        participant.userProfileRef.fullName = "fullName";
        userRequestUpdate.participants.add(participant);

        userRequestUpdate.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.VERIFIED;
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        req1.supplyingParty = supplyingParty;
        userRequestUpdate.userRequirementRefs.add(req1.getRef());

        RoleRef roleRef = new RoleRef();
        roleRef.id = ACCESS_MANAGER_ROLE_ID;
        roleRef.isActive = true;

        UserProfile currentUser = new UserProfile();
        currentUser.setId(USER_ID);
        currentUser.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";
        currentUser.currentNodeRef = managedByRef;
        currentUser.roleRefs.add(roleRef);

        getCurrentUser();

        when(userRequirementsDao.findById(USER_REQUIREMENT_ID)).thenReturn(req1);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestUpdate);
        when(userRequestDao.update(userRequestUpdate)).thenReturn(userRequestUpdate);
        UserRequest returnedUserRequest = userRequestManager.approveByAccessManager(userRequestId);
        Assert.assertNotNull(returnedUserRequest);
    }

    @Test
    public void sendBackToRequirementVerification() {
        String userRequestId = USER_REQUEST_ID;
        OrganizationRef managedByRef = new OrganizationRef();
        managedByRef.id = "1";
        UserRequest userRequestUpdate = new UserRequest();
        userRequestUpdate.managedByNodeRef = managedByRef;
        userRequestUpdate.setId(userRequestId);
        userRequestUpdate.state = UserRequest.EState.ACCESS_MANAGER_APPROVED;
        userRequestUpdate.profileName = "Test Profile";
        userRequestUpdate.profileExpirationDate = new Date();
        userRequestUpdate.firstName = "First";
        userRequestUpdate.lastName = "Last";
        userRequestUpdate.email = "fake@email";
        userRequestUpdate.phoneNumbers = new ArrayList<>();
        PhoneNumber number = new PhoneNumber();
        userRequestUpdate.phoneNumbers.add(number);
        userRequestUpdate.reasonForAccess = "test";
        orgRef1 = new OrganizationRef();
        orgRef1.id = "58d0581bdf121dce611b717b";
        orgRef1.name = "Starfleet";
        userRequestUpdate.scopeNodeRefs = new ArrayList<>();
        userRequestUpdate.scopeNodeRefs.add(orgRef1);
        OrganizationTypeRef nodeTypeRef1 = new OrganizationTypeRef();
        nodeTypeRef1.id = "58efd64244c0a5e103d6f38a";
        nodeTypeRef1.level = 0;
        nodeTypeRef1.name = "Root";
        userRequestUpdate.nodeTypeRef = nodeTypeRef1;

        userRequestUpdate.participants = new ArrayList<>();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        participant.userProfileRef.fullName = "fullName";
        userRequestUpdate.participants.add(participant);

        userRequestUpdate.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        UserRequirement req2 = new UserRequirement();
        req2.name = "Test2";
        userRequestUpdate.userRequirementRefs.add(req1.getRef());
        userRequestUpdate.userRequirementRefs.add(req2.getRef());

        RoleRef roleRef = new RoleRef();
        roleRef.id = ACCESS_MANAGER_ROLE_ID;
        roleRef.isActive = true;

        UserProfile currentUser = new UserProfile();
        currentUser.setId(USER_ID);
        currentUser.currentNodeRef = managedByRef;
        currentUser.roleRefs.add(roleRef);

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestUpdate);
        when(userRequestDao.update(userRequestUpdate)).thenReturn(userRequestUpdate);
        UserRequest returnedUserRequest = userRequestManager.sendBackToRequirementVerification(userRequestId);
        Assert.assertNotNull(returnedUserRequest);
    }

    @Test
    public void addUserRequestCommentTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest userRequest  = new UserRequest();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        userRequest.participants.add(participant);

        getCurrentUser();

        String nodeId = "5d9e01bab30fb653c0168e06";
        UserProfile supervisor = new UserProfile();
        supervisor.setId(USER_ID);
        supervisor.currentNodeRef = new OrganizationRef();
        supervisor.currentNodeRef.id = nodeId;

//        when(userDao.findById(USER_ID)).thenReturn(supervisor);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userRequestDao.update(userRequest)).thenReturn(userRequest);

        userRequestManager.addUserRequestComment(userRequestId, "comment");

        verify(userRequestDao).update(userRequest);
    }

    @Test
    public void removeUserRequestCommentTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest userRequest  = new UserRequest();
        UserRequestComment comment = new UserRequestComment();
        comment.userId = USER_ID;
        comment.commentId = "1";
        userRequest.comments.add(comment);

        getCurrentUser();

        String nodeId = "5d9e01bab30fb653c0168e06";
        UserProfile supervisor = new UserProfile();
        supervisor.setId(USER_ID);
        supervisor.currentNodeRef = new OrganizationRef();
        supervisor.currentNodeRef.id = nodeId;

//        when(userDao.findById(USER_ID)).thenReturn(supervisor);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        userRequestManager.removeUserRequestComment(userRequestId, "1");

        verify(userRequestDao).update(userRequest);
    }

    @Test(expected = ApplicationException.class)
    public void removeUserRequestCommentForAnotherUserTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest userRequest  = new UserRequest();
        UserRequestComment comment = new UserRequestComment();
        comment.userId = "321";
        comment.commentId = "1";
        userRequest.comments.add(comment);

        getCurrentUser();

        String nodeId = "5d9e01bab30fb653c0168e06";
        UserProfile supervisor = new UserProfile();
        supervisor.setId(USER_ID);
        supervisor.currentNodeRef = new OrganizationRef();
        supervisor.currentNodeRef.id = nodeId;

//        when(userDao.findById(USER_ID)).thenReturn(supervisor);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);

        userRequestManager.removeUserRequestComment(userRequestId, "1");
    }

    @Test
    public void removeUserRequestCommentNoCommentTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest userRequest  = new UserRequest();
        UserRequestComment comment = new UserRequestComment();
        comment.userId = USER_ID;
        comment.commentId = "123";
        userRequest.comments.add(comment);

        getCurrentUser();

        String nodeId = "5d9e01bab30fb653c0168e06";
        UserProfile supervisor = new UserProfile();
        supervisor.setId(USER_ID);
        supervisor.currentNodeRef = new OrganizationRef();
        supervisor.currentNodeRef.id = nodeId;

//        when(userDao.findById(USER_ID)).thenReturn(supervisor);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);

        userRequestManager.removeUserRequestComment(userRequestId, "1");

        verify(userRequestDao, times(0)).update(userRequest);
    }

    private void getCurrentUser() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "fullName";
        currentUserBtRef.id = USER_ID;
        currentUserBtRef.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
    }

    @Test
    public void saveUserRequestRequirementAttachmentTest() {
        String userRequestId = USER_REQUEST_ID;
        String fileId = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);

        userRequest.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        req1.supplyingParty = supplyingParty;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        req1.requiringParty = requiringParty;
        req1.attachment = new Attachment();
        req1.attachment.description = "Abc";
        req1.attachment.fileRef = new FileRef();
        req1.attachment.fileRef.fileId = fileId;
        req1.completionTemplateAttachment = new Attachment();
        req1.completionTemplateAttachment.description = "Xyz";
        req1.completionTemplateAttachment.fileRef = new FileRef();
        req1.completionTemplateAttachment.fileRef.fileId = "2";
        userRequest.userRequirementRefs.add(req1.getRef());

        getCurrentUser();

        when(userRequirementsDao.findById(USER_REQUIREMENT_ID)).thenReturn(req1);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        userRequestManager.saveUserRequestRequirementAttachment(userRequestId, req1);
    }

    @Test
    public void saveUserRequestRequirementAttachmentForCandidateTest() {
        String userRequestId = USER_REQUEST_ID;
        String fileId = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);

        userRequest.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        req1.supplyingParty = supplyingParty;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        req1.requiringParty = requiringParty;
        req1.attachment = new Attachment();
        req1.attachment.description = "Abc";
        req1.attachment.fileRef = new FileRef();
        req1.attachment.fileRef.fileId = fileId;
        req1.completionTemplateAttachment = new Attachment();
        req1.completionTemplateAttachment.description = "Xyz";
        req1.completionTemplateAttachment.fileRef = new FileRef();
        req1.completionTemplateAttachment.fileRef.fileId = "2";
        userRequest.userRequirementRefs.add(req1.getRef());
        userRequest.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";

        getCurrentUser();

        when(userRequirementsDao.findById(USER_REQUIREMENT_ID)).thenReturn(req1);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        userRequestManager.saveUserRequestRequirementAttachmentForCandidate(userRequestId, req1);
    }

    @Test
    public void removeUserRequestRequirementAttachmentTest() {
        String userRequestId = USER_REQUEST_ID;
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        String fileId = "1";

        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);

        userRequest.userRequirementRefs =  new ArrayList<>();
        UserRequirement userRequirementSave = new UserRequirement();
        userRequirementSave.name = "Test";
        userRequirementSave.setId(userRequestRequirementId);
        userRequirementSave.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        userRequirementSave.requiringParty = requiringParty;
        userRequirementSave.attachment = new Attachment();
        userRequirementSave.attachment.description = "Abc";
        userRequirementSave.attachment.fileRef = new FileRef();
        userRequirementSave.attachment.fileRef.fileId = fileId;
        userRequest.userRequirementRefs.add(userRequirementSave.getRef());

        getCurrentUser();

        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(userRequirementSave);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        userRequestManager.removeUserRequestRequirementAttachment(userRequestId, userRequestRequirementId, fileId);
    }

    @Test
    public void removeUserRequestRequirementAttachmentForCandidateTest() {
        String userRequestId = USER_REQUEST_ID;
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        String fileId = "1";

        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);

        userRequest.userRequirementRefs =  new ArrayList<>();
        UserRequirement userRequirementSave = new UserRequirement();
        userRequirementSave.name = "Test";
        userRequirementSave.setId(userRequestRequirementId);
        userRequirementSave.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        userRequirementSave.requiringParty = requiringParty;
        userRequirementSave.attachment = new Attachment();
        userRequirementSave.attachment.description = "Abc";
        userRequirementSave.attachment.fileRef = new FileRef();
        userRequirementSave.attachment.fileRef.fileId = fileId;
        userRequest.userRequirementRefs.add(userRequirementSave.getRef());
        userRequest.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";

        getCurrentUser();

        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(userRequirementSave);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        userRequestManager.removeUserRequestRequirementAttachmentForCandidate(userRequestId, userRequestRequirementId, fileId);
    }

    @Test
    public void getAvailableParticipantsTest() {
        String participantType = "Access Manager";
        String userRequestId = USER_REQUEST_ID;
        String currentNodeRef = "58d0581bdf121dce611b71c9";
        UserRequest userRequest = new UserRequest();
        List<ParticipantDetailsDTO> details = new ArrayList<>();

        getCurrentUser();
        UserProfile profile = new UserProfile();
        profile.setId(USER_ID);
//        when(userDao.findById(USER_ID)).thenReturn(profile);
        profile.currentNodeRef = new OrganizationRef();
        profile.currentNodeRef.id = currentNodeRef;
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);

        userRequestManager.getAvailableParticipants(userRequestId, participantType);

        ParticipantDetailsDTO participantDetail = new ParticipantDetailsDTO();
        participantDetail.id = "1";
        participantDetail.participantType =  UserRequest.EParticipantType.fromString(participantType);
        participantDetail.fullName = "fullName";
        participantDetail.email = "email";
        participantDetail.profileName = "Access Manager Request";
        participantDetail.workPhoneNumber = "555-1212";
        details.add(participantDetail);

    }

    @Test
    public void saveNewParticipantTest() {
        String participantType = "Primary Access Manager";
        String userRequestId = USER_REQUEST_ID;
        String profileId = USER_ID;
        UserRequest userRequest = new UserRequest();
        UserRequest.Participant newParticipant = new UserRequest.Participant();

        getCurrentUser();
        UserProfile profile = new UserProfile();
        profile.setId(profileId);

        newParticipant.userProfileRef = new UserProfileRef();
        newParticipant.userProfileRef.id = profileId;
        newParticipant.userProfileRef.fullName = "fullName";
        newParticipant.participantType = UserRequest.EParticipantType.fromString(participantType);

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        userRequest.participants.add(newParticipant);
        userRequestManager.saveNewParticipant(userRequestId, participantType, profileId);
    }

    @Test
    public void removeParticipantTest() {
        String userRequestId = USER_REQUEST_ID;
        String profileId = USER_ID;
        UserRequest.Participant currentUserParticipant = new UserRequest.Participant();
        currentUserParticipant.userProfileRef = new UserProfileRef();
        currentUserParticipant.userProfileRef.id = profileId;
        currentUserParticipant.userProfileRef.fullName = "fullName";
        currentUserParticipant.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;

        getCurrentUser();
        UserProfile profile = new UserProfile();
        profile.setId(profileId);

        UserRequest userRequest = new UserRequest();
        userRequest.participants.add(currentUserParticipant);
        UserRequest.Participant participant = new UserRequest.Participant();
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);

        userRequest.participants.remove(participant);
        userRequestManager.removeParticipant(userRequestId, profileId);
    }

    @Test
    public void reassignRequirementsToPrimaryAccessManagerTest() {
        String userRequestId = USER_REQUEST_ID;
        String profileId = USER_ID;
        UserRequest.Participant currentUserParticipant = new UserRequest.Participant();
        currentUserParticipant.userProfileRef = new UserProfileRef();
        currentUserParticipant.userProfileRef.id = profileId;
        currentUserParticipant.userProfileRef.fullName = "fullName";
        currentUserParticipant.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;

        getCurrentUser();
        UserProfile profile = new UserProfile();
        profile.setId(profileId);

        UserRequest userRequest = new UserRequest();
        userRequest.participants.add(currentUserParticipant);
        UserRequest.Participant participant = new UserRequest.Participant();
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);

        userRequest.participants.remove(participant);
        userRequestManager.reassignRequirementsToPrimaryAccessManager(userRequestId, profileId);
    }

    @Test
    public void deleteRequirementsAssignedToParticipantTest() {
        String userRequestId = USER_REQUEST_ID;
        String profileId = USER_ID;
        UserRequest.Participant currentUserParticipant = new UserRequest.Participant();
        currentUserParticipant.userProfileRef = new UserProfileRef();
        currentUserParticipant.userProfileRef.id = profileId;
        currentUserParticipant.userProfileRef.fullName = "fullName";
        currentUserParticipant.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;

        getCurrentUser();
        UserProfile profile = new UserProfile();
        profile.setId(profileId);

        UserRequest userRequest = new UserRequest();
        userRequest.participants.add(currentUserParticipant);
        UserRequest.Participant participant = new UserRequest.Participant();
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);

        userRequest.participants.remove(participant);
        userRequestManager.deleteRequirementsAssignedToParticipant(userRequestId, profileId);
    }

    @Test
    public void addUserRequestRequirementTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest userRequestSave = new UserRequest();

        userRequestSave.participants = new ArrayList<>();
        UserRequest.Participant participant1 = new UserRequest.Participant();
        participant1.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant1.userProfileRef = new UserProfileRef();
        participant1.userProfileRef.id = "5d920bef126a287f79b5b6c3";
        participant1.userProfileRef.fullName = "fullName";
        userRequestSave.participants.add(participant1);
        UserRequest.Participant participant2 = new UserRequest.Participant();
        participant2.participantType = UserRequest.EParticipantType.ACCESS_MANAGER;
        participant2.userProfileRef = new UserProfileRef();
        participant2.userProfileRef.id = USER_ID;
        participant2.userProfileRef.fullName = "fullName";
        userRequestSave.participants.add(participant2);

        userRequestSave.userRequirementRefs =  new ArrayList<>();
        UserRequirement userRequirement = new UserRequirement();
        userRequirement._metadata.createdDate = new Date();
        userRequirement.name = "Test";
        userRequirement.setId(USER_REQUIREMENT_ID);
        userRequirement.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        userRequirement.requirementType = UserRequirement.ERequirementType.FILE_UPLOAD;
        userRequirement.instructions = "Upload File";
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        userRequirement.supplyingParty = supplyingParty;
        userRequestSave.userRequirementRefs.add(userRequirement.getRef());

        getCurrentUser();

        userRequestSave.state = UserRequest.EState.PRESUBMITTAL;

        String nodeId = "5d9e01bab30fb653c0168e06";
        UserProfile supervisor = new UserProfile();
        supervisor.setId(USER_ID);
        supervisor.currentNodeRef = new OrganizationRef();
        supervisor.currentNodeRef.id = nodeId;

        when(userDao.findById(USER_ID)).thenReturn(supervisor);
        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestSave);
        when(userRequirementsDao.insert(userRequirement)).thenReturn(userRequirement);
        userRequestSave.userRequirementRefs.add(userRequirement.getRef());
        when(userRequestDao.update(any(UserRequest.class))).thenReturn(userRequestSave);

        userRequestManager.addUserRequestRequirement(userRequestId, userRequirement);
    }

    @Test
    public void saveUserRequestRequirementTest() {
        String userRequestId = USER_REQUEST_ID;
        UserRequest userRequestSave = new UserRequest();
        userRequestSave.participants = new ArrayList<>();
        UserRequest.Participant participant1 = new UserRequest.Participant();
        participant1.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        participant1.userProfileRef = new UserProfileRef();
        participant1.userProfileRef.id = "5d920bef126a287f79b5b6c3";
        participant1.userProfileRef.fullName = "fullName";
        userRequestSave.participants.add(participant1);
        UserRequest.Participant participant2 = new UserRequest.Participant();
        participant2.participantType = UserRequest.EParticipantType.ACCESS_MANAGER;
        participant2.userProfileRef = new UserProfileRef();
        participant2.userProfileRef.id = USER_ID;
        participant2.userProfileRef.fullName = "fullName";
        userRequestSave.participants.add(participant2);

        userRequestSave.state = UserRequest.EState.PRESUBMITTAL;

        userRequestSave.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        req1.instructions = "Upload File";
        req1.requirementType = UserRequirement.ERequirementType.FILE_UPLOAD;
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        req1.supplyingParty = supplyingParty;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        req1.requiringParty = requiringParty;
        userRequestSave.userRequirementRefs.add(req1.getRef());

        getCurrentUser();

        String nodeId = "5d9e01bab30fb653c0168e06";
        UserProfile supervisor = new UserProfile();
        supervisor.setId(USER_ID);
        supervisor.currentNodeRef = new OrganizationRef();
        supervisor.currentNodeRef.id = nodeId;

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestSave);
        when(userRequirementsDao.update(req1)).thenReturn(req1);

        userRequestManager.saveUserRequestRequirement(userRequestId, req1);
    }

    @Test
    public void deleteUserRequestRequirementTest() {
        String userRequestId = USER_REQUEST_ID;
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        UserRequest userRequestSave = new UserRequest();

        userRequestSave.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        req1.instructions = "Upload File";
        req1.requirementType = UserRequirement.ERequirementType.FILE_UPLOAD;
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        supplyingParty.userProfileRef = new UserProfileRef();
        supplyingParty.userProfileRef.id = "5c9bdc4028d15100302d5994";
        supplyingParty.userProfileRef.fullName = "fullNameCandidate";
        req1.supplyingParty = supplyingParty;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        req1.requiringParty = requiringParty;
        userRequestSave.userRequirementRefs.add(req1.getRef());
        userRequestSave.state = UserRequest.EState.REQUIREMENT_VERIFICATION;

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequestSave);
        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(req1);
        userRequestManager.deleteUserRequestRequirement(userRequestId, userRequestRequirementId);
    }

    @Test
    public void acknowledgeTextRequirementTest() {
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        String fileId = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.setId(USER_REQUEST_ID);

        userRequest.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        supplyingParty.userProfileRef = new UserProfileRef();
        supplyingParty.userProfileRef.id = USER_ID;
        supplyingParty.userProfileRef.fullName = "fullName";
        req1.supplyingParty = supplyingParty;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        req1.requiringParty = requiringParty;
        req1.attachment = new Attachment();
        req1.attachment.description = "Abc";
        req1.attachment.fileRef = new FileRef();
        req1.attachment.fileRef.fileId = fileId;
        req1.completionTemplateAttachment = new Attachment();
        req1.completionTemplateAttachment.description = "Xyz";
        req1.completionTemplateAttachment.fileRef = new FileRef();
        req1.completionTemplateAttachment.fileRef.fileId = "2";
        userRequest.userRequirementRefs.add(req1.getRef());

        getCurrentUser();

        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(req1);
        userRequestManager.acknowledgeTextRequirement(userRequestRequirementId, true);
    }

    @Test
    public void acknowledgeTextRequirementForCandidateTest() {
        String userRequestId = USER_REQUEST_ID;
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        String fileId = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);

        userRequest.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        supplyingParty.userProfileRef = new UserProfileRef();
        supplyingParty.userProfileRef.id = USER_ID;
        supplyingParty.userProfileRef.fullName = "fullName";
        req1.supplyingParty = supplyingParty;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        req1.requiringParty = requiringParty;
        req1.attachment = new Attachment();
        req1.attachment.description = "Abc";
        req1.attachment.fileRef = new FileRef();
        req1.attachment.fileRef.fileId = fileId;
        req1.completionTemplateAttachment = new Attachment();
        req1.completionTemplateAttachment.description = "Xyz";
        req1.completionTemplateAttachment.fileRef = new FileRef();
        req1.completionTemplateAttachment.fileRef.fileId = "2";
        userRequest.userRequirementRefs.add(req1.getRef());
        userRequest.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(req1);
        userRequestManager.acknowledgeTextRequirementForCandidate(userRequestId, userRequestRequirementId, true);
    }

    @Test
    public void completeUserRequestRequirementTest() {
        String userRequestId = USER_REQUEST_ID;
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        String fileId = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);

        userRequest.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_COMPLETION;
        req1.requirementType = UserRequirement.ERequirementType.FILE_UPLOAD;
        req1.instructions = "abc";
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        supplyingParty.userProfileRef = new UserProfileRef();
        supplyingParty.userProfileRef.id = USER_ID;
        supplyingParty.userProfileRef.fullName = "fullName";
        req1.supplyingParty = supplyingParty;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        req1.requiringParty = requiringParty;
        req1.attachment = new Attachment();
        req1.attachment.description = "Abc";
        req1.attachment.fileRef = new FileRef();
        req1.attachment.fileRef.fileId = fileId;
        req1.completionTemplateAttachment = new Attachment();
        req1.completionTemplateAttachment.description = "Xyz";
        req1.completionTemplateAttachment.fileRef = new FileRef();
        req1.completionTemplateAttachment.fileRef.fileId = "2";
        userRequest.userRequirementRefs.add(req1.getRef());
        userRequest.state = UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION;

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(req1);
        userRequestManager.completeUserRequestRequirement(userRequestId, userRequestRequirementId);
    }

    @Test
    public void completeUserRequestRequirementForCandidateTest() {
        String userRequestId = USER_REQUEST_ID;
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        String fileId = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);

        userRequest.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_COMPLETION;
        req1.requirementType = UserRequirement.ERequirementType.FILE_UPLOAD;
        req1.instructions = "abc";
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        supplyingParty.userProfileRef = new UserProfileRef();
        supplyingParty.userProfileRef.id = USER_ID;
        supplyingParty.userProfileRef.fullName = "fullName";
        req1.supplyingParty = supplyingParty;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        req1.requiringParty = requiringParty;
        req1.attachment = new Attachment();
        req1.attachment.description = "Abc";
        req1.attachment.fileRef = new FileRef();
        req1.attachment.fileRef.fileId = fileId;
        req1.completionTemplateAttachment = new Attachment();
        req1.completionTemplateAttachment.description = "Xyz";
        req1.completionTemplateAttachment.fileRef = new FileRef();
        req1.completionTemplateAttachment.fileRef.fileId = "2";
        userRequest.userRequirementRefs.add(req1.getRef());
        userRequest.state = UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION;
        userRequest.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(req1);
        userRequestManager.completeUserRequestRequirementForCandidate(userRequestId, userRequestRequirementId);
    }

    @Test
    public void reworkUserRequestRequirementTest() {
        String userRequestId = USER_REQUEST_ID;
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        String fileId = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);

        userRequest.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        req1.requirementType = UserRequirement.ERequirementType.FILE_UPLOAD;
        req1.instructions = "abc";
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        supplyingParty.userProfileRef = new UserProfileRef();
        supplyingParty.userProfileRef.id = USER_ID;
        supplyingParty.userProfileRef.fullName = "fullName";
        req1.supplyingParty = supplyingParty;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        req1.requiringParty = requiringParty;
        req1.attachment = new Attachment();
        req1.attachment.description = "Abc";
        req1.attachment.fileRef = new FileRef();
        req1.attachment.fileRef.fileId = fileId;
        req1.completionTemplateAttachment = new Attachment();
        req1.completionTemplateAttachment.description = "Xyz";
        req1.completionTemplateAttachment.fileRef = new FileRef();
        req1.completionTemplateAttachment.fileRef.fileId = "2";
        userRequest.userRequirementRefs.add(req1.getRef());
        userRequest.state = UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION;

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(req1);
        userRequestManager.reworkUserRequestRequirement(userRequestId, userRequestRequirementId);
    }

    @Test
    public void reworkUserRequestRequirementForCandidateTest() {
        String userRequestId = USER_REQUEST_ID;
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        String fileId = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);

        userRequest.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        req1.requirementType = UserRequirement.ERequirementType.FILE_UPLOAD;
        req1.instructions = "abc";
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        supplyingParty.userProfileRef = new UserProfileRef();
        supplyingParty.userProfileRef.id = USER_ID;
        supplyingParty.userProfileRef.fullName = "fullName";
        req1.supplyingParty = supplyingParty;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        req1.requiringParty = requiringParty;
        req1.attachment = new Attachment();
        req1.attachment.description = "Abc";
        req1.attachment.fileRef = new FileRef();
        req1.attachment.fileRef.fileId = fileId;
        req1.completionTemplateAttachment = new Attachment();
        req1.completionTemplateAttachment.description = "Xyz";
        req1.completionTemplateAttachment.fileRef = new FileRef();
        req1.completionTemplateAttachment.fileRef.fileId = "2";
        userRequest.userRequirementRefs.add(req1.getRef());
        userRequest.state = UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION;
        userRequest.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(req1);
        userRequestManager.reworkUserRequestRequirementForCandidate(userRequestId, userRequestRequirementId);
    }

    @Test
    public void verifyUserRequestRequirementTest() {
        String userRequestId = USER_REQUEST_ID;
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        String fileId = "1";
        UserRequest userRequest = new UserRequest();
        userRequest.setId(userRequestId);

        userRequest.userRequirementRefs =  new ArrayList<>();
        UserRequirement req1 = new UserRequirement();
        req1.name = "Test";
        req1.setId(USER_REQUIREMENT_ID);
        req1.status = UserRequirement.EStatus.PENDING_VERIFICATION;
        req1.requirementType = UserRequirement.ERequirementType.FILE_UPLOAD;
        req1.instructions = "abc";
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        supplyingParty.userProfileRef = new UserProfileRef();
        supplyingParty.userProfileRef.id = "5c9bdc4028d15100302d5994";
        supplyingParty.userProfileRef.fullName = "fullNameCandidate";
        req1.supplyingParty = supplyingParty;
        UserRequest.Participant requiringParty = new UserRequest.Participant();
        requiringParty.participantType = UserRequest.EParticipantType.PRIMARY_ACCESS_MANAGER;
        requiringParty.userProfileRef = new UserProfileRef();
        requiringParty.userProfileRef.id = USER_ID;
        requiringParty.userProfileRef.fullName = "fullName";
        req1.requiringParty = requiringParty;
        req1.attachment = new Attachment();
        req1.attachment.description = "Abc";
        req1.attachment.fileRef = new FileRef();
        req1.attachment.fileRef.fileId = fileId;
        req1.completionTemplateAttachment = new Attachment();
        req1.completionTemplateAttachment.description = "Xyz";
        req1.completionTemplateAttachment.fileRef = new FileRef();
        req1.completionTemplateAttachment.fileRef.fileId = "2";
        req1.completedDate = new Date();
        userRequest.userRequirementRefs.add(req1.getRef());
        userRequest.state = UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION;

        getCurrentUser();

        when(userRequestDao.findById(userRequestId)).thenReturn(userRequest);
        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(req1);
        userRequestManager.verifyUserRequestRequirement(userRequestId, userRequestRequirementId);
    }

    @Test
    public void addUserRequestRequirementCommentTest() {
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        UserRequirement userRequirementSave = new UserRequirement();
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        UserRequest userRequest = new UserRequest();
        userRequest.participants.add(participant);

        getCurrentUser();

        String nodeId = "5d9e01bab30fb653c0168e06";
        UserProfile supervisor = new UserProfile();
        supervisor.setId(USER_ID);
        supervisor.currentNodeRef = new OrganizationRef();
        supervisor.currentNodeRef.id = nodeId;

        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(userRequirementSave);
        when(userRequirementsDao.update(userRequirementSave)).thenReturn(userRequirementSave);

        userRequestManager.addUserRequestRequirementComment(userRequestRequirementId, "comment");

        verify(userRequirementsDao).update(userRequirementSave);
    }

    @Test
    public void addUserRequestRequirementCommentForCandidateTest() {
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        UserRequirement userRequirementSave = new UserRequirement();
        UserRequest.Participant supplyingParty = new UserRequest.Participant();
        supplyingParty.participantType = UserRequest.EParticipantType.CANDIDATE;
        supplyingParty.userProfileRef = new UserProfileRef();
        supplyingParty.userProfileRef.id = USER_ID;
        supplyingParty.userProfileRef.fullName = "fullName";
        userRequirementSave.supplyingParty = supplyingParty;
        UserRequest.Participant participant = new UserRequest.Participant();
        participant.userProfileRef = new UserProfileRef();
        participant.userProfileRef.id = USER_ID;
        UserRequest userRequest = new UserRequest();
        userRequest.participants.add(participant);
        userRequest.pkiDn = "CN=FIRST.MIDDLE.LAST.12345678,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";

        getCurrentUser();

        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(userRequirementSave);
        when(userRequirementsDao.update(userRequirementSave)).thenReturn(userRequirementSave);

        userRequestManager.addUserRequestRequirementCommentForCandidate(userRequestRequirementId, "comment");

        verify(userRequirementsDao).update(userRequirementSave);
    }

    @Test
    public void removeUserRequestRequirementCommentTest() {
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        UserRequirement userRequirementSave = new UserRequirement();
        UserRequestRequirementComment comment = new UserRequestRequirementComment();
        comment.userId = USER_ID;
        comment.commentId = "1";
        userRequirementSave.comments.add(comment);

        getCurrentUser();

        String nodeId = "5d9e01bab30fb653c0168e06";
        UserProfile supervisor = new UserProfile();
        supervisor.setId(USER_ID);
        supervisor.currentNodeRef = new OrganizationRef();
        supervisor.currentNodeRef.id = nodeId;

        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(userRequirementSave);

        userRequestManager.removeUserRequestRequirementComment(userRequestRequirementId, "1");

        verify(userRequirementsDao).update(userRequirementSave);
    }

    @Test
    public void removeUserRequestRequirementCommentForCandidateTest() {
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        UserRequirement userRequirementSave = new UserRequirement();
        UserRequestRequirementComment comment = new UserRequestRequirementComment();
        comment.userId = null;
        comment.commentId = "1";
        userRequirementSave.comments.add(comment);

        getCurrentUser();
        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(userRequirementSave);

        userRequestManager.removeUserRequestRequirementCommentForCandidate(userRequestRequirementId, "1");

        verify(userRequirementsDao).update(userRequirementSave);
    }

    @Test
    public void removeUserRequestRequirementCommentForAnotherUserTest() {
        String userRequestRequirementId = USER_REQUIREMENT_ID;
        UserRequirement userRequirementSave = new UserRequirement();
        UserRequestRequirementComment comment = new UserRequestRequirementComment();
        comment.userId = USER_ID;
        comment.commentId = "1";
        userRequirementSave.comments.add(comment);

        getCurrentUser();

        String nodeId = "5d9e01bab30fb653c0168e06";
        UserProfile supervisor = new UserProfile();
        supervisor.setId(USER_ID);
        supervisor.currentNodeRef = new OrganizationRef();
        supervisor.currentNodeRef.id = nodeId;

        when(userRequirementsDao.findById(userRequestRequirementId)).thenReturn(userRequirementSave);
        userRequestManager.removeUserRequestRequirementComment(userRequestRequirementId, "1");

    }


}
