package logicole.servers.equipment.business;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import logicole.common.datamodels.equipment.request.*;
import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.equipment.workflow.process.*;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.PhoneNumber;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.constants.StringConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import org.bson.types.ObjectId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.jms.JMSRuntimeException;
import javax.mail.MessagingException;

@RunWith(MockitoJUnitRunner.class)
public class WorkflowProcessingManagerTest extends WorkflowProcessingBaseTest {

    @Test
    public void isAvailableTest() {
        int currentLevel = 1;
        String requestIdSubmitted = "57800ed6768bbb531eecd249";
        String workFlowProcessingIdSubmitted = "57800ed6768bbb531eecd250";
        String workflowProcessingIdPersisted = "57800ed6768bbb531eecd251";
    
        EquipmentRequest submittedRequest = mock(EquipmentRequest.class);
        submittedRequest._id = new ObjectId(requestIdSubmitted);
        submittedRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        submittedRequest.workflowProcessingRef.id = workFlowProcessingIdSubmitted;
        
        EquipmentRequest persistedRequest = mock(EquipmentRequest.class);
        persistedRequest._id = new ObjectId((requestIdSubmitted));
        persistedRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        persistedRequest.workflowProcessingRef.id = workflowProcessingIdPersisted;
        
        WorkflowProcessing wfProcessingSubmitted = mock(WorkflowProcessing.class);
        wfProcessingSubmitted.currentLevelId = currentLevel;
        wfProcessingSubmitted.isCompleted = true;
        wfProcessingSubmitted.currentStatus = EWorkflowLevelStatus.APPROVED.toString();
        
        WorkflowProcessing wfProcessingPersisted = mock(WorkflowProcessing.class);
        wfProcessingPersisted.isCompleted = true;
        wfProcessingPersisted.currentStatus = EWorkflowLevelStatus.APPROVED.toString();
        
        when(submittedRequest.getId()).thenReturn(requestIdSubmitted);
        when(equipRequestManager.getEquipmentRequest(requestIdSubmitted)).thenReturn(persistedRequest);
        doReturn(wfProcessingPersisted).when(wpmSpy).getWorkflowProcessById(persistedRequest.workflowProcessingRef.id);
        doReturn(wfProcessingSubmitted).when(wpmSpy).getWorkflowProcessById(submittedRequest.workflowProcessingRef.id);
        
        String result = wpmSpy.isAvailable(submittedRequest);
        
        verify(equipRequestManager).getEquipmentRequest(requestIdSubmitted);
        verify(wpmSpy).getWorkflowProcessById(workflowProcessingIdPersisted);
        verify(wpmSpy).getWorkflowProcessById(submittedRequest.workflowProcessingRef.id);
        
        assertNotNull(result);
    }
    
    @Test
    public void isAvailableTestSubmittedIdNull() {
        String requestIdSubmitted = "";
        
        EquipmentRequest submittedRequest = mock(EquipmentRequest.class);
        
        when(submittedRequest.getId()).thenReturn(requestIdSubmitted);
        
        String result = wpmSpy.isAvailable(submittedRequest);
        
        verify(submittedRequest).getId();
        
        assertNull(result);
    }
    
    @Test
    public void isAvailableTestSubmittedIdEmpty() {
        String requestIdSubmitted = null;
        
        EquipmentRequest submittedRequest = mock(EquipmentRequest.class);
        
        when(submittedRequest.getId()).thenReturn(requestIdSubmitted);
        
        String result = wpmSpy.isAvailable(submittedRequest);
        
        verify(submittedRequest).getId();
        
        assertNull(result);
    }
    
    @Test
    public void isAvailableTestPersistedNotComplete() {
        int currentLevel = 1;
        String requestIdSubmitted = "57800ed6768bbb531eecd249";
        String workFlowProcessingIdPersisted = "57800ed6768bbb531eecd250";
        String workFlowProcessingIdSubmitted = "57800ed6768bbb531eecd251";
        
        EquipmentRequest submittedRequest = mock(EquipmentRequest.class);
        submittedRequest._id = new ObjectId(requestIdSubmitted);
        submittedRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        submittedRequest.workflowProcessingRef.id = workFlowProcessingIdSubmitted;
        
        EquipmentRequest persistedRequest = mock(EquipmentRequest.class);
        persistedRequest._id = new ObjectId((requestIdSubmitted));
        persistedRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        persistedRequest.workflowProcessingRef.id = workFlowProcessingIdPersisted;
        
        WorkflowProcessing wfProcessingSubmitted = mock(WorkflowProcessing.class);
        wfProcessingSubmitted.currentLevelId = currentLevel;
        wfProcessingSubmitted.isCompleted = false;
        wfProcessingSubmitted.currentStatus = EWorkflowLevelStatus.APPROVED.toString();
        
        WorkflowProcessing wfProcessingPersisted = mock(WorkflowProcessing.class);
        wfProcessingPersisted.currentLevelId = currentLevel;
        wfProcessingPersisted.isCompleted = false;
        wfProcessingPersisted.currentStatus = EWorkflowLevelStatus.APPROVED.toString();
        
        when(submittedRequest.getId()).thenReturn(requestIdSubmitted);
        when(equipRequestManager.getEquipmentRequest(requestIdSubmitted)).thenReturn(persistedRequest);
        doReturn(wfProcessingPersisted).when(wpmSpy).getWorkflowProcessById(persistedRequest.workflowProcessingRef.id);
        doReturn(wfProcessingSubmitted).when(wpmSpy).getWorkflowProcessById(submittedRequest.workflowProcessingRef.id);
        
        String result = wpmSpy.isAvailable(submittedRequest);
        
        verify(equipRequestManager).getEquipmentRequest(requestIdSubmitted);
        verify(wpmSpy).getWorkflowProcessById(workFlowProcessingIdSubmitted);
        verify(wpmSpy).getWorkflowProcessById(workFlowProcessingIdPersisted);
        
        assertNull(result);
    }
    
    @Test
    public void isAvailableTestPersistedNotCompleteDifferentLevels() {
        int currentLevel = 1;
        int otherLevel = 2;
        String requestIdSubmitted = "57800ed6768bbb531eecd249";
        String workFlowProcessingIdPersisted = "57800ed6768bbb531eecd250";
        String workFlowProcessingIdSubmitted = "57800ed6768bbb531eecd251";
        
        EquipmentRequest submittedRequest = mock(EquipmentRequest.class);
        submittedRequest._id = new ObjectId(requestIdSubmitted);
        submittedRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        submittedRequest.workflowProcessingRef.id = workFlowProcessingIdSubmitted;
        
        EquipmentRequest persistedRequest = mock(EquipmentRequest.class);
        persistedRequest._id = new ObjectId((requestIdSubmitted));
        persistedRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        persistedRequest.workflowProcessingRef.id = workFlowProcessingIdPersisted;
        
        WorkflowProcessing wfProcessingSubmitted = mock(WorkflowProcessing.class);
        wfProcessingSubmitted.currentLevelId = currentLevel;
        wfProcessingSubmitted.isCompleted = false;
        wfProcessingSubmitted.currentStatus = EWorkflowLevelStatus.APPROVED.toString();
        
        WorkflowProcessing wfProcessingPersisted = mock(WorkflowProcessing.class);
        wfProcessingPersisted.currentLevelId = otherLevel;
        wfProcessingPersisted.isCompleted = false;
        wfProcessingPersisted.currentStatus = EWorkflowLevelStatus.APPROVED.toString();
        
        when(submittedRequest.getId()).thenReturn(requestIdSubmitted);
        when(equipRequestManager.getEquipmentRequest(requestIdSubmitted)).thenReturn(persistedRequest);
        doReturn(wfProcessingPersisted).when(wpmSpy).getWorkflowProcessById(persistedRequest.workflowProcessingRef.id);
        doReturn(wfProcessingSubmitted).when(wpmSpy).getWorkflowProcessById(submittedRequest.workflowProcessingRef.id);
        
        String result = wpmSpy.isAvailable(submittedRequest);
        
        verify(equipRequestManager).getEquipmentRequest(requestIdSubmitted);
        verify(wpmSpy).getWorkflowProcessById(workFlowProcessingIdSubmitted);
        verify(wpmSpy).getWorkflowProcessById(workFlowProcessingIdPersisted);
        
        assertNotNull(result);
    }
    
    @Test
    public void isNotNullEmptyAndUndefinedTest() {
        String testString = "NotNullEmptyOrUndefined";
        boolean result = wpmSpy.isNotNullEmptyAndUndefined(testString);
        assertNotNull(result);
        assertTrue(result);
    }
    
    @Test
    public void isNotNullEmptyAndUndefinedTestNull() {
        String testString = StringConstants.NULL;
        boolean result = wpmSpy.isNotNullEmptyAndUndefined(testString);
        assertNotNull(result);
        assertFalse(result);
    }
    
    @Test
    public void isNotNullEmptyAndUndefinedTestEmpty() {
        String testString = "";
        boolean result = wpmSpy.isNotNullEmptyAndUndefined(testString);
        assertNotNull(result);
        assertFalse(result);
    }
    
    @Test
    public void isNotNullEmptyAndUndefinedTestUndefined() {
        String testString = StringConstants.UNDEFINED;
        boolean result = wpmSpy.isNotNullEmptyAndUndefined(testString);
        assertNotNull(result);
        assertFalse(result);
    }
    
    @Test
    public void isAvailableTestPersistedComplete() {
        int currentLevel = 1;
        String requestIdSubmitted = "57800ed6768bbb531eecd249";
        String workFlowProcessingIdPersisted = "57800ed6768bbb531eecd250";
        String workFlowProcessingIdSubmitted = "57800ed6768bbb531eecd251";
        
        EquipmentRequest submittedRequest = mock(EquipmentRequest.class);
        submittedRequest._id = new ObjectId(requestIdSubmitted);
        submittedRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        submittedRequest.workflowProcessingRef.id = workFlowProcessingIdSubmitted;
        
        EquipmentRequest persistedRequest = mock(EquipmentRequest.class);
        persistedRequest._id = new ObjectId((requestIdSubmitted));
        persistedRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        persistedRequest.workflowProcessingRef.id = workFlowProcessingIdPersisted;
        
        WorkflowProcessing wfProcessingSubmitted = mock(WorkflowProcessing.class);
        wfProcessingSubmitted.currentLevelId = currentLevel;
        wfProcessingSubmitted.isCompleted = false;
        wfProcessingSubmitted.currentStatus = EWorkflowLevelStatus.APPROVED.toString();
        
        WorkflowProcessing wfProcessingPersisted = mock(WorkflowProcessing.class);
        wfProcessingPersisted.isCompleted = true;
        wfProcessingPersisted.currentStatus = EWorkflowLevelStatus.APPROVED.toString();
        
        when(submittedRequest.getId()).thenReturn(requestIdSubmitted);
        when(equipRequestManager.getEquipmentRequest(requestIdSubmitted)).thenReturn(persistedRequest);
        doReturn(wfProcessingPersisted).when(wpmSpy).getWorkflowProcessById(persistedRequest.workflowProcessingRef.id);
        doReturn(wfProcessingSubmitted).when(wpmSpy).getWorkflowProcessById(submittedRequest.workflowProcessingRef.id);
        
        String result = wpmSpy.isAvailable(submittedRequest);
        
        verify(equipRequestManager).getEquipmentRequest(requestIdSubmitted);
        verify(wpmSpy).getWorkflowProcessById(workFlowProcessingIdSubmitted);
        verify(wpmSpy).getWorkflowProcessById(workFlowProcessingIdPersisted);
        
        assertNotNull(result);
    }
    
    @Test
    public void notifyNextLevelManagersTest() throws MessagingException, ValidationException, ApplicationException, ValidationException {
        List<EmailMessage> emailMessages = new ArrayList<>();
        NerNotificationWrapper wrapper = mock(NerNotificationWrapper.class);
        wrapper.profileHash = new HashMap<>();
        wrapper.workflowBuilder = workflowBuilder;
        wrapper.workflowBuilder.request = equipRequest;
        wrapper.workflowBuilder.wfProcessing = wfProcessing;
        
        when(nerNotificationMngr.notifyAwaitingManagerReview(wrapper.profileHash,
                                                             wrapper.workflowBuilder.request,
                                                             wrapper.workflowBuilder.wfProcessing)).thenReturn(emailMessages);
        
        List<EmailMessage> results = wpmSpy.notifyNextLevelManagers(wrapper);
        
        verify(nerNotificationMngr).notifyAwaitingManagerReview(wrapper.profileHash,
                                                                wrapper.workflowBuilder.request,
                                                                wrapper.workflowBuilder.wfProcessing);
        assertNotNull(results);
        assertEquals(0, results.size());
    }
    
    @Test
    public void saveRequestTestNullWFBuilder() {
        
        //when(equipRequestDao.save(equipRequest)).thenReturn(equipRequest);
        doReturn("Bullwinkle Moose").when(wpmSpy).getFullName();
        
        wpmSpy.saveRequest(equipRequest, null);
        
        verify(equipRequestDao).insert(equipRequest);
        verify(wpmSpy, times(0)).saveProcessing(workflowBuilder);
    }
    
    @Test
    public void saveRequestTestWithWFBuilder() {
        
        //when(equipRequestDao.save(equipRequest)).thenReturn(equipRequest);
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        doReturn("Bullwinkle Moose").when(wpmSpy).getFullName();
        
        wpmSpy.saveRequest(equipRequest, workflowBuilder);
        
        verify(equipRequestDao).insert(equipRequest);
        verify(wpmSpy).saveProcessing(workflowBuilder);
    }
    
    @Test
    public void notifySubmitterTest() throws ApplicationException {
        String newStatus = "New Status";
        List<EmailMessage> emailMessages = new ArrayList<>();
    
        when(nerNotificationMngr.notifySubmitter(workflowBuilder, newStatus)).thenReturn(emailMessages);
        
        wpmSpy.notifySubmitter(workflowBuilder, newStatus);
        
        verify(nerNotificationMngr).notifySubmitter(workflowBuilder, newStatus);
    }
    
    @Test
    public void getFullNameTest() {
        String fullName = "Rocket Squirrel";
        CurrentUserBtRef currentUserBtRef = mock(CurrentUserBtRef.class);
        currentUserBtRef.fullName = fullName;
        doReturn(currentUserBtRef).when(wpmSpy).getCurrentUser();
        
        String result = wpmSpy.getFullName();
        
        verify(wpmSpy).getCurrentUser();
        
        assertNotNull(result);
        assertEquals(fullName, result);
    }
    
    @Test
    public void saveProcessingTest() {
        String wfProcessingId = "57800ed6768bbb531eecd249";
        workflowBuilder.wfProcessing = wfProcessing;
        workflowBuilder.request = equipRequest;
        workflowBuilder.request.workflowProcessingRef = mock(WorkflowProcessingRef.class);
    
        when(workflowProcessingDao.update(workflowBuilder.wfProcessing)).thenReturn(workflowBuilder.wfProcessing);
        when(equipRequestDao.save(equipRequest)).thenReturn(equipRequest);
        doReturn("Bullwinkle Moose").when(wpmSpy).getFullName();

        wpmSpy.saveProcessing(workflowBuilder);
        
        verify(workflowProcessingDao).update(workflowBuilder.wfProcessing);
        verify(equipRequestDao).save(equipRequest);
        verify(wpmSpy, times(2)).getFullName();
    }
    
    @Test
    public void findForcedUpByNodeIdTest() {
        String nodeId = "nodeId";
        boolean isCompleted = true;
        List<WorkflowProcessing> wfpFound = new ArrayList<>();
        
        when(workflowProcessingDao.findForcedUpByNodeId(nodeId, isCompleted)).thenReturn(wfpFound);
        
        List<WorkflowProcessing> results = wpmSpy.findForcedUpByNodeId(nodeId, isCompleted);
        
        verify(workflowProcessingDao).findForcedUpByNodeId(nodeId, isCompleted);
        assertNotNull(results);
        assertEquals(0, results.size());
    }
    
    @Test
    public void getWfpByCurrentNodeIdAndCompletionTest() {
        String nodeId = "nodeId";
        boolean isCompleted = true;
        List<WorkflowProcessing> wfpFound = new ArrayList<>();
    
        when(workflowProcessingDao.findByCurrentNodeIdAndCompletion(nodeId, isCompleted)).thenReturn(wfpFound);
    
        List<WorkflowProcessing> results = wpmSpy.getWfpByCurrentNodeIdAndCompletion(nodeId, isCompleted);
    
        verify(workflowProcessingDao).findByCurrentNodeIdAndCompletion(nodeId, isCompleted);
        assertNotNull(results);
        assertEquals(0, results.size());
    }
    
    @Test
    public void getWfpByCurrentNodeIdAndCompletionListTest() {
        List<String> nodeIds = new ArrayList<>();
        boolean isCompleted = true;
        List<WorkflowProcessing> wfpFound = new ArrayList<>();
        
        when(workflowProcessingDao.findByCurrentNodeIdAndCompletion(nodeIds, isCompleted)).thenReturn(wfpFound);
        
        List<WorkflowProcessing> results = wpmSpy.getWfpByCurrentNodeIdAndCompletion(nodeIds, isCompleted);
        
        verify(workflowProcessingDao).findByCurrentNodeIdAndCompletion(nodeIds, isCompleted);
        assertNotNull(results);
        assertEquals(0, results.size());
    }
    
    @Test
    public void addReviewCommentTest() {
        String reviewDisplayName = "Review Display Name";
        String comment = "This is a comment.";
        workflowBuilder.wfProcessing = wfProcessing;
        Review reviewOut = mock(Review.class);
        
        when(workflowBuilderHelper.addReviewComment(reviewDisplayName, comment, workflowBuilder.wfProcessing)).thenReturn(reviewOut);
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        
        Review result = wpmSpy.addReviewComment(reviewDisplayName, comment, workflowBuilder);
        
        verify(workflowBuilderHelper).addReviewComment(reviewDisplayName, comment, workflowBuilder.wfProcessing);
        verify(wpmSpy).saveProcessing(workflowBuilder);
        assertNotNull(result);
    }
    
    @Test
    public void addReviewCommentNullTest() {
        String reviewDisplayName = "Review Display Name";
        String comment = StringConstants.NULL;
        workflowBuilder.wfProcessing = wfProcessing;
        Review reviewOut = mock(Review.class);
        
        Review result = wpmSpy.addReviewComment(reviewDisplayName, comment, workflowBuilder);
        
        verify(workflowBuilderHelper, times(0)).addReviewComment(reviewDisplayName, comment, workflowBuilder.wfProcessing);
        verify(wpmSpy, times(0)).saveProcessing(workflowBuilder);
        assertNull(result);
    }
    
    @Test
    public void addReviewCommentEmptyTest() {
        String reviewDisplayName = "Review Display Name";
        String comment = "";
        workflowBuilder.wfProcessing = wfProcessing;
        Review reviewOut = mock(Review.class);
        
        Review result = wpmSpy.addReviewComment(reviewDisplayName, comment, workflowBuilder);
        
        verify(workflowBuilderHelper, times(0)).addReviewComment(reviewDisplayName, comment, workflowBuilder.wfProcessing);
        verify(wpmSpy, times(0)).saveProcessing(workflowBuilder);
        assertNull(result);
    }
    
    @Test
    public void addReviewCommentUndefinedTest() {
        String reviewDisplayName = "Review Display Name";
        String comment = StringConstants.UNDEFINED;
        workflowBuilder.wfProcessing = wfProcessing;
        Review reviewOut = mock(Review.class);
        
        Review result = wpmSpy.addReviewComment(reviewDisplayName, comment, workflowBuilder);
        
        verify(workflowBuilderHelper, times(0)).addReviewComment(reviewDisplayName, comment, workflowBuilder.wfProcessing);
        verify(wpmSpy, times(0)).saveProcessing(workflowBuilder);
        assertNull(result);
    }
    
    @Test
    public void getByRequestIdsTest() {
        String wfpId = "57800ed6768bbb531eecd249";
        List<String> requestIds = new ArrayList<>();
        requestIds.add(wfpId);
        List<WorkflowProcessing> wfProcessingList = new ArrayList<>();
        wfProcessingList.add(wfProcessing);
        
        when(workflowProcessingDao.findByRequestIds(requestIds)).thenReturn(wfProcessingList);
        
        List<WorkflowProcessing> results = wpmSpy.getByRequestIds(requestIds);
        
        verify(workflowProcessingDao).findByRequestIds(requestIds);
        assertNotNull(results);
        assertEquals(1, results.size());
    }
    
    @Test
    public void getWorkflowProcessByIdTest() {
        String wfpId = "57800ed6768bbb531eecd249";
        
        when(workflowProcessingDao.findById(wfpId)).thenReturn(wfProcessing);
        
        WorkflowProcessing result = wpmSpy.getWorkflowProcessById(wfpId);
        
        verify(workflowProcessingDao).findById(wfpId);
        assertNotNull(result);
    }
    
    @Test
    public void approveRequestTest() throws ValidationException {
        String wfpId = "57800ed6768bbb531eecd249";
    
        workflowBuilder.wfProcessing = wfProcessing;
        workflowBuilder.request = equipRequest;
        workflowBuilder.request.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        workflowBuilder.request.workflowProcessingRef.id = wfpId;
        
        List<EmailMessage> emailMessages = new ArrayList<>();
        String resolution = "Sending to DMLSS";

        doNothing().when(workflowBuilderHelper).completeWorkflow(wfProcessing, resolution);
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        doNothing().when(wpmSpy).updateDmlssStatus(wfProcessing, EDmlssStatus.SENT_TO_DMLSS.toString());
        doReturn(equipRequest).when(equipRequestManager).sendEquipmentRequestToDmlss(workflowBuilder.request);
        when(nerNotificationMngr.notifySubmitter(any(WorkflowBuilder.class), anyString())).thenReturn(emailMessages);
    
        EquipmentRequestWrapper result = wpmSpy.approveRequest(workflowBuilder);
        
        verify(workflowBuilderHelper).completeWorkflow(wfProcessing, resolution);
        verify(wpmSpy).saveProcessing(workflowBuilder);
        verify(wpmSpy).updateDmlssStatus(wfProcessing, EDmlssStatus.SENT_TO_DMLSS.toString());
        verify(equipRequestManager).sendEquipmentRequestToDmlss(workflowBuilder.request);
        verify(nerNotificationMngr, times(2)).notifySubmitter(any(WorkflowBuilder.class), anyString());
        assertNotNull(result);
    }
    
    @Test
    public void approveRequestTestJMSRuntimeException() throws ValidationException {
        String wfpId = "57800ed6768bbb531eecd249";
        
        JMSRuntimeException exception = mock(JMSRuntimeException.class);
        
        workflowBuilder.wfProcessing = wfProcessing;
        workflowBuilder.request = equipRequest;
        workflowBuilder.request._id = new ObjectId(wfpId);
        workflowBuilder.request.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        workflowBuilder.request.workflowProcessingRef.id = wfpId;
        String resolution = "Sending to DMLSS";
        
        List<EmailMessage> emailMessages = new ArrayList<>();
        
        doNothing().when(workflowBuilderHelper).completeWorkflow(wfProcessing, resolution);
        doThrow(exception).when(equipRequestManager).sendEquipmentRequestToDmlss(workflowBuilder.request);
        when(nerNotificationMngr.notifySubmitter(any(WorkflowBuilder.class), anyString())).thenReturn(emailMessages);
        when(workflowBuilder.request.getId()).thenReturn(wfpId);
        doNothing().when(wpmSpy).updateDmlssStatus(eq(wfProcessing), anyString());
        when(exception.getMessage()).thenReturn("");

        EquipmentRequestWrapper result = wpmSpy.approveRequest(workflowBuilder);
        
        verify(workflowBuilderHelper).completeWorkflow(wfProcessing, resolution);
        verify(wpmSpy).updateDmlssStatus(eq(wfProcessing), anyString());
        verify(equipRequestManager).sendEquipmentRequestToDmlss(workflowBuilder.request);
        verify(nerNotificationMngr, times(2)).notifySubmitter(any(WorkflowBuilder.class), anyString());
        assertNotNull(result);
    }
    
    @Test
    public void reactivateRequestTest()  {
        int currentLevelId = 0;
        workflowBuilder.wfProcessing = wfProcessing;
        workflowBuilder.wfProcessing.currentLevelId = currentLevelId;

        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        doNothing().when(workflowBuilderHelper).updateCurrentLevel(currentLevelId, EWorkflowLevelStatus.ACTIVE, "Request resumed", workflowBuilder);

        wpmSpy.reactivateRequest(workflowBuilder);

        verify(workflowBuilderHelper).updateCurrentLevel(currentLevelId, EWorkflowLevelStatus.ACTIVE, "Request resumed", workflowBuilder);
        verify(wpmSpy).saveProcessing(workflowBuilder);
    }
    
    @Test
    public void saveWorkflowProcessTest() throws ApplicationException {
        OrganizationRef organizationRef = new OrganizationRef();
        organizationRef.name = "Test";
        wfProcessing.currentNodeRef = organizationRef;
        
        workflowBuilder.request = equipRequest;
        workflowBuilder.wfProcessing = wfProcessing;
        
        doReturn(null).when(wpmSpy).isAvailable(equipRequest);
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        
        wpmSpy.saveWorkflowProcess(workflowBuilder);
        
        verify(wpmSpy).isAvailable(equipRequest);
        verify(wpmSpy).saveProcessing(workflowBuilder);
        
    }
    
    @Test(expected = ApplicationException.class)
    public void saveWorkflowProcessTestApplicationException() throws ApplicationException {
        String errorMsg = "Error Msg";
        
        OrganizationRef organizationRef = new OrganizationRef();
        organizationRef.name = "Test";
        wfProcessing.currentNodeRef = organizationRef;
        
        workflowBuilder.request = equipRequest;
        workflowBuilder.wfProcessing = wfProcessing;
        
        doReturn(errorMsg).when(wpmSpy).isAvailable(equipRequest);
        
        wpmSpy.saveWorkflowProcess(workflowBuilder);
        
        verify(wpmSpy).isAvailable(equipRequest);
        verify(wpmSpy,never()).saveProcessing(workflowBuilder);
        verify(workflowBuilderHelper, never()).addHistory(workflowBuilder.wfProcessing.currentNodeRef.name, "workflow", "Data updated", workflowBuilder.wfProcessing);
    }
    
    @Test
    public void submitReviewStatusTest() throws ApplicationException, MessagingException, ValidationException {
        String selectedUserId = ObjectId.get().toHexString();
        String comment = "c";

        Review review = mock(Review.class);

        userProfile.email = "test";

        EquipmentRequest equipmentRequest = new EquipmentRequest();
        workflowBuilder.request = equipmentRequest;

        int currentLevelId = 0;
        workflowBuilder.user = userProfile;
        workflowBuilder.wfProcessing = new WorkflowProcessing();
        workflowBuilder.wfProcessing.currentLevelId = currentLevelId;
        workflowBuilder.user.nodeTypeRef = new OrganizationTypeRef();
        workflowBuilder.user.nodeTypeRef.level = currentLevelId;
        workflowBuilder.reviewUser = userProfile;
        String reviewerName = "FullName";
        
        doNothing().when(workflowBuilderHelper).addReviewStatus(reviewStatus, reviewDisplayName, workflowBuilder);
        when(workflowBuilderHelper.getUpdatedReview(reviewDisplayName, workflowBuilder)).thenReturn(review);
        doNothing().when(wpmSpy).saveProcessing(any(WorkflowBuilder.class));

        wpmSpy.submitReviewStatus(reviewStatus, reviewDisplayName, selectedUserId, comment, workflowBuilder);

        verify(workflowBuilderHelper).getUpdatedReview(reviewDisplayName, workflowBuilder);
        verify(workflowBuilderHelper).addReviewStatus(reviewStatus, reviewDisplayName, workflowBuilder);
        verify(equipRequestManager, never()).saveRequest(equipRequest);
        verify(workflowBuilderHelper).addReviewStatus(reviewStatus, reviewDisplayName, workflowBuilder);
    }

    @Test
    public void addProfilesToReviewersHashTest() {
        String email1 = "bullwinkle.j.moose.ctr@mail.mil";
        String email2 = "rocket.j.squirrel.ctr@mail.mil";
        
        HashMap<String, UserProfile> reviewersHash = new HashMap<>();
        List<UserProfile> userProfileList = new ArrayList<>();
        
        UserProfile userProfile1 = mock(UserProfile.class);
        userProfile1.email = email1;
        userProfileList.add(userProfile1);
    
        UserProfile userProfile2 = mock(UserProfile.class);
        userProfile2.email = email2;
        userProfileList.add(userProfile2);
        
        wpmSpy.addProfilesToReviewersHash(reviewersHash, userProfileList);
        
        assertEquals(userProfileList.size(), reviewersHash.size());
    }
    
    @Test
    public void getProfilesFromReviewersTest() {
        String email1 = "bullwinkle.j.moose.ctr@mail.mil";
        String email2 = "rocket.j.squirrel.ctr@mail.mil";
        String firstName1 = "Bullwinkle";
        String firstName2 = "Rocky";
        String lastName1 = "Moose";
        String lastName2 = "Squirrel";
        
        List<ReviewUser> reviewUserList = new ArrayList<>();
        
        ReviewUser reviewUser1 = mock(ReviewUser.class);
        reviewUser1.email = email1;
        reviewUser1.firstName = firstName1;
        reviewUser1.lastName = lastName1;
        reviewUserList.add(reviewUser1);
        
        ReviewUser reviewUser2 = mock(ReviewUser.class);
        reviewUser2.email = email2;
        reviewUser2.firstName = firstName2;
        reviewUser2.lastName = lastName2;
        reviewUserList.add(reviewUser2);
        
        List<UserProfile> results = wpmSpy.getProfilesFromReviewers(reviewUserList);
        
        assertEquals(reviewUserList.size(), results.size());
    }
    
    @Test
    public void submitForProcessingTest() throws ApplicationException {
    
        String requestId = "57800ed6768bbb531eecd249";
        String workflowProcessingId = "57800ed6768bbb531eecd349";
        
        equipRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        equipRequest.workflowProcessingRef.id = (new ObjectId()).toHexString();
        workflowBuilder.request = equipRequest;
        workflowBuilder.request._id = new ObjectId(requestId);
        
        doNothing().when(equipRequestManager).generateRequestSequenceNumber(equipRequest);
        doNothing().when(wpmSpy).setRequestSubmitter(workflowBuilder);
        doNothing().when(requestValidator).validate(workflowBuilder.request);
        doNothing().when(wpmSpy).saveRequest(workflowBuilder.request, null);
        WorkflowProcessing workflowProcessing = new WorkflowProcessing();
        when(workflowBuilderHelper.buildWorkflowProcessing(workflowBuilder)).thenReturn(workflowProcessing);
        when(workflowProcessingDao.insert(any(WorkflowProcessing.class), eq(false))).thenReturn(wfProcessing);
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);

        wpmSpy.submitForProcessing(workflowBuilder);
        
        verify(equipRequestManager).generateRequestSequenceNumber(equipRequest);
        verify(wpmSpy).setRequestSubmitter(workflowBuilder);
        verify(requestValidator).validate(workflowBuilder.request);
        verify(wpmSpy).saveRequest(workflowBuilder.request, null);
        verify(workflowBuilderHelper).buildWorkflowProcessing(workflowBuilder);
        verify(workflowProcessingDao).insert(any(WorkflowProcessing.class), eq(false));
        verify(wpmSpy).saveProcessing(workflowBuilder);

    }

    @Test(expected = ApplicationException.class)
    public void submitForProcessingTestApplicationException() throws ApplicationException {
        
        String requestId = "57800ed6768bbb531eecd249";
        String workflowProcessingId = "57800ed6768bbb531eecd349";
        
        equipRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        equipRequest.workflowProcessingRef.id = workflowProcessingId;   //  This will cause ApplicationException
        workflowBuilder.request = equipRequest;
        workflowBuilder.request._id = new ObjectId(requestId);
        
        doNothing().when(equipRequestManager).generateRequestSequenceNumber(equipRequest);
        doNothing().when(wpmSpy).setRequestSubmitter(workflowBuilder);
        doThrow(new logicole.common.general.exception.ValidationException("")).when(requestValidator).validate(workflowBuilder.request);
//        doNothing().when(wpmSpy).saveRequest(workflowBuilder.request, null);
//
//        WorkflowProcessing workflowProcessing = new WorkflowProcessing();
//        when(workflowBuilderHelper.buildWorkflowProcessing(workflowBuilder)).thenReturn(workflowProcessing);
//        when(workflowProcessingDao.insert(workflowProcessing)).thenReturn(workflowProcessing);
//        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);

        wpmSpy.submitForProcessing(workflowBuilder);
        
        //verify(workflowBuilder.request, times(2)).getId();
//        verify(equipRequestManager).generateRequestSequenceNumber(workflowBuilder.request);
//        verify(wpmSpy).setRequestSubmitter(workflowBuilder);
//        verify(requestValidator).validate(workflowBuilder.request);
//        verify(wpmSpy).saveRequest(workflowBuilder.request, null);
//        verify(workflowBuilderHelper).buildWorkflowProcessing(workflowBuilder);
//        verify(workflowProcessingDao).insert(workflowProcessing);
//        verify(wpmSpy).saveProcessing(workflowBuilder);
    }
    
    @Test
    public void setRequestSubmitterTestNullUsserId() {
        String email = "rocket.j.squirrel.ctr@mail.mil";
        String firstName = "Rocket";
        String lastName = "Squirrel";
        String phoneNumber = "(218) 555-1212";
        String userId = "57800ed6768bbb531eecd249";
        String orgId = "57800ed6768bbb531eecd349";
    
        PhoneNumber phoneNumber1 = new PhoneNumber();
        phoneNumber1.value = phoneNumber;

        OrganizationRef currentNodeRef = new OrganizationRef();
        currentNodeRef.id = orgId;
    
        workflowBuilder.request = equipRequest;
        workflowBuilder.request.requestInformation = new RequestInformation();
        workflowBuilder.request.requestInformation.submitter = new Submitter();
        workflowBuilder.request.requestInformation.submitter.userId = null;
        workflowBuilder.user = userProfile;
        workflowBuilder.user._id = new ObjectId(userId);
        workflowBuilder.user.firstName = firstName;
        workflowBuilder.user.lastName = lastName;
        workflowBuilder.user.phoneNumbers = new ArrayList<>();
        workflowBuilder.user.phoneNumbers.add(phoneNumber1);
        workflowBuilder.user.email = email;
        workflowBuilder.user.currentNodeRef = currentNodeRef;
        
        when(workflowBuilder.user.getId()).thenReturn(userId);
        
        wpmSpy.setRequestSubmitter(workflowBuilder);
        
        assertEquals(userId, workflowBuilder.request.requestInformation.submitter.userId);
        assertEquals(firstName, workflowBuilder.request.requestInformation.submitter.firstName);
        assertEquals(lastName, workflowBuilder.request.requestInformation.submitter.lastName);
        assertEquals(phoneNumber, workflowBuilder.request.requestInformation.submitter.phoneNumber);
        assertEquals(email, workflowBuilder.request.requestInformation.submitter.email);
        assertEquals(orgId, workflowBuilder.request.requestInformation.submitter.nodeRef.getId());
    }
    
    @Test
    public void setRequestSubmitterTestEmptyUsserId() {
        String email = "rocket.j.squirrel.ctr@mail.mil";
        String firstName = "Rocket";
        String lastName = "Squirrel";
        String phoneNumber = "(218) 555-1212";
        String userId = "57800ed6768bbb531eecd249";
        String orgId = "57800ed6768bbb531eecd349";
        
        PhoneNumber phoneNumber1 = new PhoneNumber();
        phoneNumber1.value = phoneNumber;
        
        OrganizationRef currentNodeRef = new OrganizationRef();
        currentNodeRef.id = orgId;
        
        workflowBuilder.request = equipRequest;
        workflowBuilder.request.requestInformation = new RequestInformation();
        workflowBuilder.request.requestInformation.submitter = new Submitter();
        workflowBuilder.request.requestInformation.submitter.userId = "";
        workflowBuilder.user = userProfile;
        workflowBuilder.user._id = new ObjectId(userId);
        workflowBuilder.user.firstName = firstName;
        workflowBuilder.user.lastName = lastName;
        workflowBuilder.user.phoneNumbers = new ArrayList<>();
        workflowBuilder.user.phoneNumbers.add(phoneNumber1);
        workflowBuilder.user.email = email;
        workflowBuilder.user.currentNodeRef = currentNodeRef;
        
        when(workflowBuilder.user.getId()).thenReturn(userId);
        
        wpmSpy.setRequestSubmitter(workflowBuilder);
        
        assertEquals(userId, workflowBuilder.request.requestInformation.submitter.userId);
        assertEquals(firstName, workflowBuilder.request.requestInformation.submitter.firstName);
        assertEquals(lastName, workflowBuilder.request.requestInformation.submitter.lastName);
        assertEquals(phoneNumber, workflowBuilder.request.requestInformation.submitter.phoneNumber);
        assertEquals(email, workflowBuilder.request.requestInformation.submitter.email);
        assertEquals(orgId, workflowBuilder.request.requestInformation.submitter.nodeRef.getId());
    }
    
    @Test
    public void setRequestSubmitterTestNotNullOrEmptyUsserId() {
        String email = "rocket.j.squirrel.ctr@mail.mil";
        String firstName = "Rocket";
        String lastName = "Squirrel";
        String phoneNumber = "(218) 555-1212";
        String userId = "57800ed6768bbb531eecd249";
        String orgId = "57800ed6768bbb531eecd349";
        
        PhoneNumber phoneNumber1 = new PhoneNumber();
        phoneNumber1.value = phoneNumber;
        
        OrganizationRef currentNodeRef = mock(OrganizationRef.class);
        currentNodeRef.id = orgId;
        
        workflowBuilder.request = equipRequest;
        workflowBuilder.request.requestInformation = mock(RequestInformation.class);
        workflowBuilder.request.requestInformation.submitter = mock(Submitter.class);
        workflowBuilder.request.requestInformation.submitter.userId = userId;
        workflowBuilder.user = userProfile;
        workflowBuilder.user._id = new ObjectId(userId);
        workflowBuilder.user.firstName = firstName;
        workflowBuilder.user.lastName = lastName;
        workflowBuilder.user.phoneNumbers = new ArrayList<>();
        workflowBuilder.user.phoneNumbers.add(phoneNumber1);
        workflowBuilder.user.email = email;
        workflowBuilder.user.currentNodeRef = currentNodeRef;
        
        wpmSpy.setRequestSubmitter(workflowBuilder);
        
        assertEquals(userId, workflowBuilder.request.requestInformation.submitter.userId);
        assertNull(workflowBuilder.request.requestInformation.submitter.firstName);
        assertNull(workflowBuilder.request.requestInformation.submitter.lastName);
        assertNull(workflowBuilder.request.requestInformation.submitter.phoneNumber);
        assertNull(workflowBuilder.request.requestInformation.submitter.email);
    }
    
    @Test
    public void updateDmlssStatusTest() {
        String fullName = "Bullwinkle Moose";
        String newStatus = "New Status";
        
        doReturn(fullName).when(wpmSpy).getFullName();
        
        wpmSpy.updateDmlssStatus(wfProcessing, newStatus);
        
        assertEquals(newStatus, wfProcessing.dmlssStatus);
        assertNotNull(wfProcessing.updatedDate);
        assertEquals(fullName, wfProcessing.updatedBy);
    }
    
    @Test
    public void notifyAwaitingManagerReviewTest() throws ValidationException, ApplicationException, MessagingException {
        String requestId = "57800ed6768bbb531eecd249";
        
        Map<String, UserProfile> mgrProfileHash = new HashMap<>();
        List<EmailMessage> results = new ArrayList<>();

        equipRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        
        when(equipRequestDao.findById(requestId)).thenReturn(equipRequest);
        when(workflowProcessingDao.findById(equipRequest.workflowProcessingRef.id)).thenReturn(wfProcessing);
        doReturn(results).when(nerNotificationMngr).notifyAwaitingManagerReview(mgrProfileHash, equipRequest, wfProcessing);
        
        wpmSpy.notifyAwaitingManagerReview(mgrProfileHash, requestId);
        
        verify(equipRequestDao).findById(requestId);
        verify(workflowProcessingDao).findById(equipRequest.workflowProcessingRef.id);
        verify(nerNotificationMngr).notifyAwaitingManagerReview(mgrProfileHash, equipRequest, wfProcessing);
    }
    
    @Test
    public void rejectRequestTest() throws ApplicationException {
        int currentLevelId = 1;
        String processComment = "Process Comment";
        List<EmailMessage> emails = new ArrayList<>();
        
        workflowBuilder.request = equipRequest;
        workflowBuilder.wfProcessing = wfProcessing;
        wfProcessing._id = new ObjectId();
        workflowBuilder.wfProcessing.currentLevelId = currentLevelId;
        WorkflowProcessing workflowProcessing = mock(WorkflowProcessing.class);

        doNothing().when(workflowBuilderHelper).updateCurrentLevel(currentLevelId, EWorkflowLevelStatus.REJECTED, "Request rejected", workflowBuilder);
        //doReturn(workflowProcessing).when(workflowBuilderHelper).buildWorkflowProcessing(workflowBuilder);
        doNothing().when(workflowBuilderHelper).addProcessComment(processComment, workflowBuilder);
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        when(nerNotificationMngr.notifySubmitter(workflowBuilder, "rejected")).thenReturn(emails);
        
        EquipmentRequest result = wpmSpy.rejectRequest(processComment, workflowBuilder);
        
        assertNotNull(result);
        verify(workflowBuilderHelper).updateCurrentLevel(currentLevelId, EWorkflowLevelStatus.REJECTED, "Request rejected", workflowBuilder);
        verify(workflowBuilderHelper).addProcessComment(processComment, workflowBuilder);
        verify(wpmSpy).saveProcessing(workflowBuilder);
        verify(nerNotificationMngr).notifySubmitter(workflowBuilder, "rejected");
    }
    
    @Test
    public void holdRequestTest() {
        int currentLevelId = 1;
        
        workflowBuilder.request = equipRequest;
        workflowBuilder.wfProcessing = wfProcessing;
        workflowBuilder.wfProcessing.currentLevelId = currentLevelId;
    
        doNothing().when(workflowBuilderHelper).updateCurrentLevel(currentLevelId, EWorkflowLevelStatus.HOLD, "Request put on hold", workflowBuilder);
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);

        EquipmentRequest result = wpmSpy.holdRequest(workflowBuilder);
        
        assertNotNull(result);
        verify(workflowBuilderHelper).updateCurrentLevel(currentLevelId, EWorkflowLevelStatus.HOLD, "Request put on hold", workflowBuilder);
        verify(wpmSpy).saveProcessing(workflowBuilder);
    }
    
    @Test
    public void addProcessCommentOkTest()  {
        String comment = "comment";
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        doNothing().when(workflowBuilderHelper).addProcessComment(comment, workflowBuilder);

        wpmSpy.addProcessComment(comment, workflowBuilder);

        verify(workflowBuilderHelper).addProcessComment(comment, workflowBuilder);
        verify(wpmSpy).saveProcessing(workflowBuilder);
    }
    
    @Test
    public void addProcessCommentNullTest()  {
        String comment = StringConstants.NULL;
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        
        wpmSpy.addProcessComment(comment, workflowBuilder);
        
        verify(workflowBuilderHelper, never()).addProcessComment(comment, workflowBuilder);
        verify(wpmSpy).saveProcessing(workflowBuilder);
    }
    
    @Test
    public void addProcessCommentEmptyTest()  {
        String comment = "";
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        
        wpmSpy.addProcessComment(comment, workflowBuilder);
        
        verify(workflowBuilderHelper, never()).addProcessComment(comment, workflowBuilder);
        verify(wpmSpy).saveProcessing(workflowBuilder);
    }
    
    @Test
    public void removeProcessCommentOkTest() throws ApplicationException {
        String commentId = "commentId";
        doNothing().when(workflowBuilderHelper).removeProcessComment(commentId, workflowBuilder);
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);

        wpmSpy.removeProcessComment(commentId, workflowBuilder);

        verify(workflowBuilderHelper).removeProcessComment(commentId, workflowBuilder);
        verify(wpmSpy).saveProcessing(workflowBuilder);
    }
    
    @Test
    public void updateRequestTest() {
        workflowBuilder.request = equipRequest;
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        
        EquipmentRequest result = wpmSpy.updateRequest(workflowBuilder);
        
        assertNotNull(result);
        verify(wpmSpy).saveProcessing(workflowBuilder);
    }
    
    @Test
    public void cancelRequestTest() throws ApplicationException {
        equipRequest.setId(requestId);
        workflowBuilder.request = equipRequest;
        
        doNothing().when(workflowBuilderHelper).addProcessComment(comment, workflowBuilder);
        doNothing().when(workflowBuilderHelper).cancel(workflowBuilder);
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        
        EquipmentRequest result = wpmSpy.cancelRequest(comment, workflowBuilder);
        
        assertNotNull(result);
        verify(workflowBuilderHelper).cancel(workflowBuilder);
        verify(wpmSpy).saveProcessing(workflowBuilder);
    }
    
    @Test
    public void notifyOfStatusChangeTest() throws MessagingException, ApplicationException, ValidationException {
        String newStatus = "New Status";
        String requestId = "57800ed6768bbb531eecd249";
        String wfProcessingId = "57800ed6768bbb531eecc249";
        
        List<EmailMessage> messages = new ArrayList<>();
        Map<String, UserProfile> userHash = new HashMap<>();
        
        equipRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        equipRequest.workflowProcessingRef.id = wfProcessingId;
    
        when(equipRequestDao.findById(requestId)).thenReturn(equipRequest);
        when(workflowProcessingDao.findById(equipRequest.workflowProcessingRef.id)).thenReturn(wfProcessing);
        when(nerNotificationMngr.notifyOfStatusChange(userHash, equipRequest, wfProcessing, newStatus)).thenReturn(messages);
        
        wpmSpy.notifyOfStatusChange(userHash, requestId, newStatus);
        
        verify(equipRequestDao).findById(requestId);
        verify(workflowProcessingDao).findById(equipRequest.workflowProcessingRef.id);
        verify(nerNotificationMngr).notifyOfStatusChange(userHash, equipRequest, wfProcessing, newStatus);
    }
    
    @Test(expected = MessagingException.class)
    public void notifyOfStatusChangeTestMessagingException() throws MessagingException, ApplicationException, ValidationException {
        String newStatus = "New Status";
        String requestId = "57800ed6768bbb531eecd249";
        String wfProcessingId = "57800ed6768bbb531eecc249";
        
        List<EmailMessage> messages = new ArrayList<>();
        Map<String, UserProfile> userHash = new HashMap<>();
        
        equipRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        equipRequest.workflowProcessingRef.id = wfProcessingId;
        
        when(equipRequestDao.findById(requestId)).thenReturn(equipRequest);
        when(workflowProcessingDao.findById(equipRequest.workflowProcessingRef.id)).thenReturn(wfProcessing);
        when(nerNotificationMngr.notifyOfStatusChange(userHash, equipRequest, wfProcessing, newStatus)).thenThrow(MessagingException.class);
        
        wpmSpy.notifyOfStatusChange(userHash, requestId, newStatus);
        
        verify(equipRequestDao).findById(requestId);
        verify(workflowProcessingDao).findById(wfProcessingId);
        verify(nerNotificationMngr).notifyOfStatusChange(userHash, equipRequest, wfProcessing, newStatus);
    }
    
    @Test(expected = ApplicationException.class)
    public void notifyOfStatusChangeTestApplicationException() throws MessagingException, ApplicationException, ValidationException {
        String newStatus = "New Status";
        String requestId = "57800ed6768bbb531eecd249";
        String wfProcessingId = "57800ed6768bbb531eecc249";
        
        List<EmailMessage> messages = new ArrayList<>();
        Map<String, UserProfile> userHash = new HashMap<>();
        
        equipRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        equipRequest.workflowProcessingRef.id = wfProcessingId;
        
        when(equipRequestDao.findById(requestId)).thenReturn(equipRequest);
        when(workflowProcessingDao.findById(equipRequest.workflowProcessingRef.id)).thenReturn(wfProcessing);
        when(nerNotificationMngr.notifyOfStatusChange(userHash, equipRequest, wfProcessing, newStatus)).thenThrow(ApplicationException.class);
        
        wpmSpy.notifyOfStatusChange(userHash, requestId, newStatus);
        
        verify(equipRequestDao).findById(requestId);
        verify(workflowProcessingDao).findById(wfProcessingId);
        verify(nerNotificationMngr).notifyOfStatusChange(userHash, equipRequest, wfProcessing, newStatus);
    }
    
    @Test(expected = ValidationException.class)
    public void notifyOfStatusChangeTestValidationException() throws MessagingException, ApplicationException, ValidationException {
        String newStatus = "New Status";
        String requestId = "57800ed6768bbb531eecd249";
        String wfProcessingId = "57800ed6768bbb531eecc249";
        
        List<EmailMessage> messages = new ArrayList<>();
        Map<String, UserProfile> userHash = new HashMap<>();
        
        equipRequest.workflowProcessingRef = mock(WorkflowProcessingRef.class);
        equipRequest.workflowProcessingRef.id = wfProcessingId;
        
        when(equipRequestDao.findById(requestId)).thenReturn(equipRequest);
        when(workflowProcessingDao.findById(equipRequest.workflowProcessingRef.id)).thenReturn(wfProcessing);
        when(nerNotificationMngr.notifyOfStatusChange(userHash, equipRequest, wfProcessing, newStatus)).thenThrow(ValidationException.class);
        
        wpmSpy.notifyOfStatusChange(userHash, requestId, newStatus);
        
        verify(equipRequestDao).findById(requestId);
        verify(workflowProcessingDao).findById(wfProcessingId);
        verify(nerNotificationMngr).notifyOfStatusChange(userHash, equipRequest, wfProcessing, newStatus);
    }
    
    @Test
    public void removeReviewCommentTest() throws ApplicationException {
        String commentIdStr = "1234";
        String reviewDisplayName = "Test";
        Long commentIdL = 1234L;
        
        List<Comment> comments = new ArrayList<>();
        comments.add(commentDO);
        
        List<Review> reviews = new ArrayList<>();
        reviewDO.comments = comments;
        reviews.add(reviewDO);
        
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        when(workflowBuilderHelper.removeReviewComment(reviewDisplayName, commentIdStr, workflowBuilder)).thenReturn(reviewDO);
        
        Review result = wpmSpy.removeReviewComment(reviewDisplayName, commentIdStr, workflowBuilder);
        
        assertNotNull(result);
        verify(wpmSpy).saveProcessing(workflowBuilder);
    }
    
    @Test
    public void resubmitRequestTest() {
        wfProcessing.notificationStatus = StringConstants.OK;
        
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        when(workflowBuilderHelper.resubmit(workflowBuilder)).thenReturn(wfProcessing);
        
        WorkflowProcessing result = wpmSpy.resubmitRequest(workflowBuilder);
        
        assertNotNull(result);
        verify(wpmSpy).saveProcessing(workflowBuilder);
        verify(workflowBuilderHelper).resubmit(workflowBuilder);
    }
    
    @Test
    public void submitReviewResultTestOk() throws ApplicationException {
        Integer resultCode = 0;
        String resultText = "rt";
        String comment = "c";
        
        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);
        doReturn(null).when(wpmSpy).isAvailable(workflowBuilder.request);
        
        wpmSpy.submitReviewResult(resultCode, resultText, reviewDisplayName, comment, workflowBuilder);
        
        verify(wpmSpy).saveProcessing(workflowBuilder);
        verify(wpmSpy).isAvailable(workflowBuilder.request);
    }
    
    @Test
    public void reworkRequestTest() {
        equipRequest.setId(requestId);

        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);

        wpmSpy.updateRequest(workflowBuilder);
        verify(wpmSpy).saveProcessing(workflowBuilder);
    }

    @Test
    public void retractRequestTest()  {
        EquipmentRequest req = new EquipmentRequest();
        req.setId(ObjectId.get().toHexString());
        req.notificationStatus = StringConstants.OK;

        doNothing().when(wpmSpy).saveProcessing(workflowBuilder);

        wpmSpy.updateRequest(workflowBuilder);

        verify(wpmSpy).saveProcessing(workflowBuilder);
    }

    @Test
    public void processEquipmentRequestResponseAcceptedTest() {
        EquipmentRequestResponse equipmentRequestResponse = getSampleEquipmentRequestResponse();
        equipmentRequestResponse.responseStatus = "ACCEPTED";

        EquipmentRequest er = new EquipmentRequest();
        WorkflowProcessing wfp = new WorkflowProcessing();
        WorkflowProcessing persistedWfProcessing = new WorkflowProcessing();

        when(workflowProcessingDao.findByRequestId(equipmentRequestResponse.nerId)).thenReturn(wfp);
        when(equipRequestDao.findById(persistedWfProcessing.requestId)).thenReturn(er);
        wpmSpy.processEquipmentRequestResponse(equipmentRequestResponse);

        verify(wpmSpy).processEquipmentRequestResponseFromDmlss(any(), any());
        verify(wpmSpy).setDmlssValuesForStatus(any(), any(), anyString(), anyBoolean());
        verify(wpmSpy, times(1)).getReceivedDate(equipmentRequestResponse);
    }

    @Test
    public void processEquipmentRequestResponseRejectedTest() {
        EquipmentRequestResponse equipmentRequestResponse = getSampleEquipmentRequestResponse();
        equipmentRequestResponse.responseStatus = "REJECTED";

        EquipmentRequest er = new EquipmentRequest();
        WorkflowProcessing wfp = new WorkflowProcessing();
        WorkflowProcessing persistedWfProcessing = new WorkflowProcessing();

        when(workflowProcessingDao.findByRequestId(equipmentRequestResponse.nerId)).thenReturn(wfp);
        when(equipRequestDao.findById(persistedWfProcessing.requestId)).thenReturn(er);
        wpmSpy.processEquipmentRequestResponse(equipmentRequestResponse);

        verify(wpmSpy).processEquipmentRequestResponseFromDmlss(any(), any());
        verify(wpmSpy).setDmlssValuesForStatus(any(), any(), anyString(), anyBoolean());
        verify(wpmSpy, times(0)).getReceivedDate(equipmentRequestResponse);
    }

    @Test
    public void processEquipmentRequestResponseFailureTest() {
        EquipmentRequestResponse equipmentRequestResponse = getSampleEquipmentRequestResponse();
        equipmentRequestResponse.responseStatus = "FAILURE";

        EquipmentRequest er = new EquipmentRequest();
        WorkflowProcessing wfp = new WorkflowProcessing();
        WorkflowProcessing persistedWfProcessing = new WorkflowProcessing();

        when(workflowProcessingDao.findByRequestId(equipmentRequestResponse.nerId)).thenReturn(wfp);
        when(equipRequestDao.findById(persistedWfProcessing.requestId)).thenReturn(er);
        wpmSpy.processEquipmentRequestResponse(equipmentRequestResponse);

        verify(wpmSpy).processEquipmentRequestResponseFromDmlss(any(), any());
        verify(wpmSpy).setDmlssValuesForStatus(any(), any(), anyString(), anyBoolean());
        verify(wpmSpy, times(0)).getReceivedDate(equipmentRequestResponse);
    }

    @Test
    public void processEquipmentRequestResponseUnknownTest() {
        EquipmentRequestResponse equipmentRequestResponse = getSampleEquipmentRequestResponse();
        equipmentRequestResponse.responseStatus = "?????????";

        EquipmentRequest er = new EquipmentRequest();
        WorkflowProcessing wfp = new WorkflowProcessing();
        WorkflowProcessing persistedWfProcessing = new WorkflowProcessing();

        when(workflowProcessingDao.findByRequestId(equipmentRequestResponse.nerId)).thenReturn(wfp);
        when(equipRequestDao.findById(persistedWfProcessing.requestId)).thenReturn(er);
        wpmSpy.processEquipmentRequestResponse(equipmentRequestResponse);

        verify(wpmSpy).processEquipmentRequestResponseFromDmlss(any(), any());
        verify(wpmSpy).setDmlssValuesForStatus(any(), any(), anyString(), anyBoolean());
        verify(wpmSpy, times(0)).getReceivedDate(equipmentRequestResponse);
    }

    @Test
    public void processEquipmentRequestResponseRejectedAllReadyCreatedTest() {
        EquipmentRequestResponse equipmentRequestResponse = getSampleEquipmentRequestResponse();
        equipmentRequestResponse.responseStatus = "REJECTED";
        equipmentRequestResponse.message = "this thing was already created!";

        EquipmentRequest er = new EquipmentRequest();
        WorkflowProcessing wfp = new WorkflowProcessing();
        WorkflowProcessing persistedWfProcessing = new WorkflowProcessing();

        when(workflowProcessingDao.findByRequestId(equipmentRequestResponse.nerId)).thenReturn(wfp);
        when(equipRequestDao.findById(persistedWfProcessing.requestId)).thenReturn(er);
        wpmSpy.processEquipmentRequestResponse(equipmentRequestResponse);

        verify(wpmSpy).processEquipmentRequestResponseFromDmlss(any(), any());
        verify(wpmSpy).setDmlssValuesForStatus(any(), any(), anyString(), anyBoolean());
        verify(wpmSpy, times(1)).getReceivedDate(equipmentRequestResponse);
    }

    private EquipmentRequestResponse getSampleEquipmentRequestResponse() {
        EquipmentRequestResponse equipmentRequestResponse = new EquipmentRequestResponse();
        equipmentRequestResponse.dodaac = "W33DME";
        equipmentRequestResponse.jmsType = "BusinessEvent";
        equipmentRequestResponse.message = "Message from dmlss";
        equipmentRequestResponse.nerId = "5d5ededa15d73e117fea5a87";
        equipmentRequestResponse.receivedDate = "2019-10-02";

        return equipmentRequestResponse;
    }
}
