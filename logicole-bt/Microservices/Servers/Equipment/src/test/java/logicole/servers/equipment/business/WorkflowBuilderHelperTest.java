package logicole.servers.equipment.business;

import static logicole.servers.equipment.business.WorkflowBuilderHelper.INITIAL_REQUEST;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import logicole.common.datamodels.equipment.request.Comment;
import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.equipment.workflow.definition.LevelDefinitionReview;
import logicole.common.datamodels.equipment.workflow.definition.Rules;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowLevelDefinition;
import logicole.common.datamodels.equipment.workflow.process.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class WorkflowBuilderHelperTest {
    
    @Mock
    private EquipmentRequest equipmentRequest;
    
    @Mock
    private WorkflowBuilder workflowBuilder;
    
    @Mock
    private WorkflowDefinition workflowDefinition;
    
    @Mock
    private WorkflowLevelDefinition workflowLevelDefinition;
    
    @Mock
    private WorkflowLevelProcessing workflowLevelProcessing;
    
    @Mock
    private WorkflowProcessing workflowProcessing;
    @Mock
    private ILogger logger;
    
    @InjectMocks
    @Spy
    private WorkflowBuilderHelper wbhspy;
    
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
    
    @Test
    public void getReviewStatusTest() {
        String reviewDisplayName1 = "Display Name1";
        String reviewDisplayName2 = "Display Name2";
        String reviewStatus1 = "Review Status1";
        String reviewStatus2 = "Review Status2";
        
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = reviewDisplayName1;
        review1.reviewStatus = reviewStatus1;
        workflowLevelProcessing.reviews.add(review1);
        
        Review review2 = mock(Review.class);
        review2.reviewDisplayName = reviewDisplayName2;
        review2.reviewStatus = reviewStatus2;
        workflowLevelProcessing.reviews.add(review2);
        
        workflowBuilder.wfProcessing = workflowProcessing;
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowBuilder.wfProcessing);
        
        String result = wbhspy.getReviewStatus(reviewDisplayName2, workflowBuilder);
        
        assertNotNull(result);
        assertEquals(reviewStatus2, result);
        verify(wbhspy).getReviewStatus(reviewDisplayName2, workflowBuilder);
    }
    
    @Test
    public void buildWorkflowProcessingTest() {
        int firstLevel = 0;
        String ldrDisplayName = "ldrDisplayName";
        String ldrElementName = "Element Name";
        String ldrRole1 = "ldrRole1";
        String levelName1 = "First Level";
        String ownerRoleId1 = "Owner Role 1";
        String nodeTypeName = "Org Type";
        String orgId = "57800ed6768bbb531eecd249";
        String requestId = "57800ed6768bbb531eecd250";
        
        workflowBuilder.wfDefinition = workflowDefinition;
        workflowBuilder.user = mock(UserProfile.class);
        workflowBuilder.user.nodeTypeRef = mock(OrganizationTypeRef.class);
        workflowBuilder.user.nodeTypeRef.id = orgId;
        workflowBuilder.user.nodeTypeRef.name = nodeTypeName;
        workflowBuilder.request = equipmentRequest;
        workflowBuilder.wfDefinition.levelDefinitions = new ArrayList<>();
        
        WorkflowLevelDefinition wflDefinition1 = mock(WorkflowLevelDefinition.class);
        wflDefinition1.levelId = firstLevel;
        wflDefinition1.name = levelName1;
        wflDefinition1.ownerRoleId = ownerRoleId1;
        wflDefinition1.levelDefinitionReviews = new ArrayList<>();
        LevelDefinitionReview ldReview1 = mock(LevelDefinitionReview.class);
        ldReview1.roleId = ldrRole1;
        ldReview1.elementName = ldrElementName;
        ldReview1.reviewDisplayName = ldrDisplayName;
        wflDefinition1.levelDefinitionReviews.add(ldReview1);
        workflowBuilder.wfDefinition.levelDefinitions.add(wflDefinition1);
        
//        doNothing().when(wbhspy).setWfLevelNodeTypeRef(workflowLevelProcessing, workflowBuilder.user.nodeTypeRef.id, workflowBuilder.user.nodeTypeRef.name);
        when(workflowBuilder.request.getId()).thenReturn(requestId);
        doReturn(mock(WorkflowHistory.class)).when(wbhspy).createHistory("Request", "Request submitted for processing", INITIAL_REQUEST);
        
        WorkflowProcessing result = wbhspy.buildWorkflowProcessing(workflowBuilder);
        
        assertNotNull(result);
        verify(wbhspy).createHistory("Request", "Request submitted for processing", INITIAL_REQUEST);
    }
    
    @Test
    public void completeWorkflowTest() {
        int currentLevelId = 0;
        
        workflowProcessing.currentLevelId = currentLevelId;
        workflowLevelProcessing.levelId = currentLevelId;
        workflowProcessing.levels = new ArrayList<>();
        workflowProcessing.levels.add(workflowLevelProcessing);
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowProcessing);
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, "Manage", "Approved, processing completed", workflowProcessing);
        String refId = "";

        wbhspy.completeWorkflow(workflowProcessing, refId);
        
        assertEquals(EWorkflowLevelStatus.APPROVED.toString(), workflowProcessing.levels.get(0).status);
    }
    
    @Test
    public void updateCurrentLevelTest() {
        String historicalMsg = "Historical message.";
        int newLevelId = 0;
        String wfldOwnerRoleId = "57800ed6768bbb531eecd249";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.wfProcessing.isCompleted = false;
        workflowLevelDefinition.ownerRoleId = wfldOwnerRoleId;
        workflowLevelProcessing.nodeRef = mock(OrganizationRef.class);
        
        doReturn(workflowLevelDefinition).when(wbhspy).getWorkflowLevelDefinition(newLevelId, workflowBuilder);
        doReturn(workflowLevelProcessing).when(wbhspy).getWorkflowLevelProcessing(anyInt(), any(WorkflowBuilder.class), any(WorkflowLevelProcessing.class));
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, "Manage", historicalMsg, workflowProcessing);
        
        wbhspy.updateCurrentLevel(newLevelId, EWorkflowLevelStatus.REWORK, historicalMsg, workflowBuilder);
        
        assertEquals(false, workflowBuilder.wfProcessing.isCompleted);
    }
    
    @Test
    public void updateCurrentLevelTestApproved() {
        String historicalMsg = "Historical message.";
        int newLevelId = 0;
        String wfldOwnerRoleId = "57800ed6768bbb531eecd249";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.wfProcessing.isCompleted = false;
        workflowLevelDefinition.ownerRoleId = wfldOwnerRoleId;
        workflowLevelProcessing.nodeRef = mock(OrganizationRef.class);
        
        doReturn(workflowLevelDefinition).when(wbhspy).getWorkflowLevelDefinition(newLevelId, workflowBuilder);
        doReturn(workflowLevelProcessing).when(wbhspy).getWorkflowLevelProcessing(anyInt(), any(WorkflowBuilder.class), any(WorkflowLevelProcessing.class));
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, "Manage", historicalMsg, workflowProcessing);
        
        wbhspy.updateCurrentLevel(newLevelId, EWorkflowLevelStatus.APPROVED, historicalMsg, workflowBuilder);
        
        assertEquals(true, workflowBuilder.wfProcessing.isCompleted);
    }
    
    @Test
    public void updateCurrentLevelTestRejected() {
        String historicalMsg = "Historical message.";
        int newLevelId = 0;
        String wfldOwnerRoleId = "57800ed6768bbb531eecd249";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.wfProcessing.isCompleted = false;
        workflowLevelDefinition.ownerRoleId = wfldOwnerRoleId;
        workflowLevelProcessing.nodeRef = mock(OrganizationRef.class);
        
        doReturn(workflowLevelDefinition).when(wbhspy).getWorkflowLevelDefinition(newLevelId, workflowBuilder);
        doReturn(workflowLevelProcessing).when(wbhspy).getWorkflowLevelProcessing(anyInt(), any(WorkflowBuilder.class), any(WorkflowLevelProcessing.class));
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, "Manage", historicalMsg, workflowProcessing);
        
        wbhspy.updateCurrentLevel(newLevelId, EWorkflowLevelStatus.REJECTED, historicalMsg, workflowBuilder);
        
        assertEquals(true, workflowBuilder.wfProcessing.isCompleted);
    }
    
    @Test
    public void updateCurrentLevelTestCancelled() {
        String historicalMsg = "Historical message.";
        int newLevelId = 0;
        String wfldOwnerRoleId = "57800ed6768bbb531eecd249";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.wfProcessing.isCompleted = false;
        workflowLevelDefinition.ownerRoleId = wfldOwnerRoleId;
        workflowLevelProcessing.nodeRef = mock(OrganizationRef.class);
        
        doReturn(workflowLevelDefinition).when(wbhspy).getWorkflowLevelDefinition(newLevelId, workflowBuilder);
        doReturn(workflowLevelProcessing).when(wbhspy).getWorkflowLevelProcessing(anyInt(), any(WorkflowBuilder.class), any(WorkflowLevelProcessing.class));
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, "Manage", historicalMsg, workflowProcessing);
        
        wbhspy.updateCurrentLevel(newLevelId, EWorkflowLevelStatus.CANCELLED, historicalMsg, workflowBuilder);
        
        assertEquals(true, workflowBuilder.wfProcessing.isCompleted);
    }
    
    @Test
    public void getWorkflowLevelProcessingTest() {
        int oldLevelId = 0;
        int newLevelId = 1;
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.wfProcessing.levels = new ArrayList<>();
        WorkflowLevelProcessing wflProcessing1 = mock(WorkflowLevelProcessing.class);
        wflProcessing1.levelId = oldLevelId;
        workflowBuilder.wfProcessing.levels.add(wflProcessing1);
        WorkflowLevelProcessing wflProcessing2 = mock(WorkflowLevelProcessing.class);
        wflProcessing2.levelId = newLevelId;
        workflowBuilder.wfProcessing.levels.add(wflProcessing2);
        
        WorkflowLevelProcessing result = wbhspy.getWorkflowLevelProcessing(newLevelId, workflowBuilder, workflowLevelProcessing);
        
        assertEquals((long) newLevelId, (long) result.levelId);
    }
    
    @Test
    public void getWorkflowLevelDefinitionTest() {
        int oldLevelId = 0;
        int newLevelId = 1;
        
        workflowBuilder.wfDefinition = workflowDefinition;
        workflowBuilder.wfDefinition.levelDefinitions = new ArrayList<>();
        WorkflowLevelDefinition wflDefinition1 = mock(WorkflowLevelDefinition.class);
        wflDefinition1.levelId = oldLevelId;
        workflowBuilder.wfDefinition.levelDefinitions.add(wflDefinition1);
        WorkflowLevelDefinition wflDefinition2 = mock(WorkflowLevelDefinition.class);
        wflDefinition2.levelId = newLevelId;
        workflowBuilder.wfDefinition.levelDefinitions.add(wflDefinition2);
        
        WorkflowLevelDefinition result = wbhspy.getWorkflowLevelDefinition(newLevelId, workflowBuilder);
        
        assertEquals((long) newLevelId, (long) result.levelId);
    }
    
    @Test
    public void addHistoryTest() {
        String action = "Action";
        String appSection = "App Section";
        String levelName = "Level Name";
        
        workflowProcessing.history = new ArrayList<>();
        WorkflowHistory historyItem = mock(WorkflowHistory.class);
        historyItem.section = appSection;
        historyItem.action = action;
        historyItem.level = levelName;
        
        doReturn(historyItem).when(wbhspy).createHistory(appSection, action, levelName);
        
        wbhspy.addHistory(levelName, appSection, action, workflowProcessing);
        
        assertEquals(1, workflowProcessing.history.size());
        assertEquals(action, workflowProcessing.history.get(0).action);
    }
    
    @Test
    public void createHistoryTest() {
        String action = "Action";
        String appSection = "App Section";
        String levelName = "Level Name";
        String userFullName = "Bullwinkle Moose";
        
        doReturn(userFullName).when(wbhspy).getUserFullName();
        
        WorkflowHistory result = wbhspy.createHistory(appSection, action, levelName);
        
        assertNotNull(result);
        assertEquals(action, result.action);
        assertEquals(userFullName, result.user);
    }
    
    @Test
    public void getUserFullNameTest() {
        String userFullName = "Bullwinkle Moose";
    
        CurrentUserBtRef currentUser = mock(CurrentUserBtRef.class);
        currentUser.fullName = userFullName;
        
        doReturn(currentUser).when(wbhspy).getCurrentUser();
        
        String result = wbhspy.getUserFullName();
        
        assertNotNull(result);
        assertEquals(userFullName, result);
    }
    
    @Test
    public void getUserFirstNameTest() {
        String userFullName = "Moose, Bullwinkle";
        
        String result = wbhspy.getUserFirstName(userFullName);
        
        assertNotNull(result);
        assertNotEquals(" ", result);
        assertEquals(" Bullwinkle", result);
    }
    
    @Test
    public void getUserLastNameTest() {
        String userFullName = "Moose, Bullwinkle";
    
        String result = wbhspy.getUserLastName(userFullName);
    
        assertNotNull(result);
        assertNotEquals(" ", result);
        assertEquals("Moose", result);
    }
    
    @Test
    public void createCommentTest() {
        String comment = "This is a comment.";
        String firstName = " Rocket";
        String lastName = "Squirrel";
        String fullName = "Squirrel, Rocket";
        String userId = "57800ed6768bbb531eecd249";
        
        CurrentUserBtRef currentUser = mock(CurrentUserBtRef.class);
        currentUser.id = userId;
    
        doReturn(fullName).when(wbhspy).getUserFullName();
        doReturn(currentUser).when(wbhspy).getCurrentUser();
    
        Comment result = wbhspy.createComment(comment);
        
        assertNotNull(result);
        assertEquals(userId, result.userId);
        assertEquals(comment, result.comment);
        assertEquals(firstName, result.firstName);
        assertEquals(lastName, result.lastName);
    }
    
    @Test
    public void getUpdatedReviewTest() {
        String displayName1 = "Display Name 1";
        String displayName2 = "Display Name 2";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName1;
        workflowLevelProcessing.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewDisplayName = displayName2;
        workflowLevelProcessing.reviews.add(review2);
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowBuilder.wfProcessing);
        
        Review result = wbhspy.getUpdatedReview(displayName2, workflowBuilder);
        
        assertNotNull(result);
        assertEquals(displayName2, result.reviewDisplayName);
    }
    
    @Test
    public void getUpdatedReviewTestNotFound() {
        String displayName2 = "Display Name 2";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowLevelProcessing.reviews = new ArrayList<>();
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowBuilder.wfProcessing);
        
        Review result = wbhspy.getUpdatedReview(displayName2, workflowBuilder);
        
        assertNull(result);
    }
    
    @Test
    public void updateAllReviewsTest() {
        String status = "Status";
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        Review review2 = mock(Review.class);
        workflowLevelProcessing.reviews.add(review1);
        workflowLevelProcessing.reviews.add(review2);
        
        wbhspy.updateAllReviews(workflowLevelProcessing, status);
        
        assertEquals(status, workflowLevelProcessing.reviews.get(0).reviewStatus);
        assertEquals(status, workflowLevelProcessing.reviews.get(1).reviewStatus);
    }
    
    @Test
    public void updateSpecificReviewTestMatchFirst() {
        String displayName1 = "Display Name 1";
        String displayName2 = "Display Name 2";
        String status = "Status";
    
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName1;
        review1.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewDisplayName = displayName2;
        review2.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review2);
        
        wbhspy.updateSpecificReview(workflowLevelProcessing, displayName1, status);
        
        assertEquals(status, workflowLevelProcessing.reviews.get(0).reviewStatus);
        assertNull(workflowLevelProcessing.reviews.get(1).reviewStatus);
    }
    
    @Test
    public void updateSpecificReviewTestMatchSecond() {
        String displayName1 = "Display Name 1";
        String displayName2 = "Display Name 2";
        String status = "Status";
        
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName1;
        review1.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewDisplayName = displayName2;
        review2.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review2);
        
        wbhspy.updateSpecificReview(workflowLevelProcessing, displayName2, status);
        
        assertEquals(status, workflowLevelProcessing.reviews.get(1).reviewStatus);
        assertNull(workflowLevelProcessing.reviews.get(0).reviewStatus);
    }
    
    @Test
    public void updateSpecificReviewTestStatusRework() {
        String displayName1 = "Display Name 1";
        String displayName2 = "Display Name 2";
        String status = "Rework";
        
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName1;
        review1.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewDisplayName = displayName2;
        review2.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review2);
        
        wbhspy.updateSpecificReview(workflowLevelProcessing, displayName1, status);
        
        assertEquals(status, workflowLevelProcessing.reviews.get(0).reviewStatus);
        assertNull(workflowLevelProcessing.reviews.get(0).reviewResult);
        assertNull(workflowLevelProcessing.reviews.get(1).reviewStatus);
    }
    
    @Test
    public void updateSpecificReviewTestStatusSkipped() {
        String displayName1 = "Display Name 1";
        String displayName2 = "Display Name 2";
        String selectedUserId = "57800ed6768bbb531eecd249";
        String status = "Skipped";
        
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName1;
        review1.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewDisplayName = displayName2;
        review2.reviewStatus = null;
        review2.selectedUserId = selectedUserId;
        workflowLevelProcessing.reviews.add(review2);
        
        wbhspy.updateSpecificReview(workflowLevelProcessing, displayName2, status);
        
        assertEquals(status, workflowLevelProcessing.reviews.get(1).reviewStatus);
        assertNull(workflowLevelProcessing.reviews.get(1).selectedUserId);
        assertNull(workflowLevelProcessing.reviews.get(0).reviewStatus);
    }
    
    @Test
    public void updateReviewStatusTestDisplayNameEmpty() {
        String displayName1 = "Display Name 1";
        String displayName2 = "Display Name 2";
        String status = "Status";
    
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName1;
        review1.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewDisplayName = displayName2;
        review2.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review2);
    
        doNothing().when(wbhspy).updateAllReviews(workflowLevelProcessing, status);
        wbhspy.updateReviewStatus(workflowLevelProcessing, "", status);
    
        verify(wbhspy).updateAllReviews(workflowLevelProcessing, status);
        verify(wbhspy, never()).updateSpecificReview(workflowLevelProcessing, displayName2, status);
    }
    
    @Test
    public void updateReviewStatusTestDisplayNameNull() {
        String displayName1 = "Display Name 1";
        String displayName2 = "Display Name 2";
        String status = "Status";
        
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName1;
        review1.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewDisplayName = displayName2;
        review2.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review2);
        
        doNothing().when(wbhspy).updateAllReviews(workflowLevelProcessing, status);
        wbhspy.updateReviewStatus(workflowLevelProcessing, null, status);
        
        verify(wbhspy).updateAllReviews(workflowLevelProcessing, status);
        verify(wbhspy, never()).updateSpecificReview(workflowLevelProcessing, displayName2, status);
    }
    
    @Test
    public void updateReviewStatusTestDisplayName() {
        String displayName1 = "Display Name 1";
        String displayName2 = "Display Name 2";
        String status = "Status";
        
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName1;
        review1.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewDisplayName = displayName2;
        review2.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review2);
        
        doNothing().when(wbhspy).updateSpecificReview(workflowLevelProcessing, displayName2, status);
        
        wbhspy.updateReviewStatus(workflowLevelProcessing, displayName2, status);
        
        verify(wbhspy).updateSpecificReview(workflowLevelProcessing, displayName2, status);
        verify(wbhspy, never()).updateAllReviews(workflowLevelProcessing, status);
    }
    
    @Test
    public void addReviewCommentTest() {
        String comment = "Review comment.";
        String displayName1 = "Display Name 1";
        String levelName = "Level Name";
        String reviewerName = "Moose, Bullwinkle";
        String status = "Status";
        String action = "Review comment added";
    
        Comment reviewComment = mock(Comment.class);
    
        workflowLevelProcessing.levelName = levelName;
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName1;
        review1.reviewStatus = null;
        review1.comments = new ArrayList<>();
        workflowLevelProcessing.reviews.add(review1);
        workflowProcessing.levels = new ArrayList<>();
        workflowProcessing.levels.add(workflowLevelProcessing);
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowProcessing);
        doReturn(reviewComment).when(wbhspy).createComment(comment);
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, displayName1 + " Review", action, workflowProcessing);
    
        Review result = wbhspy.addReviewComment(displayName1, comment, workflowProcessing);
    
        assertEquals(1, review1.comments.size());
        verify(wbhspy).addHistory(workflowLevelProcessing.levelName, displayName1 + " Review", action, workflowProcessing);
    }
    
    @Test
    public void getLevelTest() {
        int currentLevelId = 1;
        int otherLevelId = 0;
        
        WorkflowLevelProcessing level0 = mock(WorkflowLevelProcessing.class);
        level0.levelId = otherLevelId;
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        workflowProcessing.currentLevelId = currentLevelId;
        workflowProcessing.levels = new ArrayList<>();
        workflowProcessing.levels.add(level0);
        workflowProcessing.levels.add(level1);
        
        WorkflowLevelProcessing result = wbhspy.getLevel(workflowProcessing);
        
        assertNotNull(result);
        assertEquals((long) currentLevelId, (long) result.levelId);
    }
    
    @Test
    public void addReviewStatusTest() {
        String levelName = "Level Name";
        String reviewDisplayName = "Display Name 1";
        String status = "Status";
        String previousReviewStatus = "Status 2";
    
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowLevelProcessing.levelName = levelName;
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowBuilder.wfProcessing);
        doNothing().when(wbhspy).updateReviewStatus(workflowLevelProcessing, reviewDisplayName, status);
        doReturn(previousReviewStatus).when(wbhspy).getReviewStatus(reviewDisplayName, workflowBuilder);
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, reviewDisplayName + " Review", reviewDisplayName + " review status submitted: " + status, workflowProcessing);
        
        wbhspy.addReviewStatus(status, reviewDisplayName, workflowBuilder);

        verify(wbhspy).getLevel(workflowBuilder.wfProcessing);
        verify(wbhspy).updateReviewStatus(workflowLevelProcessing, reviewDisplayName, status);
        verify(wbhspy).getReviewStatus(reviewDisplayName, workflowBuilder);
        verify(wbhspy).addHistory(workflowLevelProcessing.levelName, reviewDisplayName + " Review", reviewDisplayName + " review status submitted: " + status, workflowProcessing);
    }
    
    @Test
    public void setReviewSelectedUserIdTest() {
        String displayName1 = "Display Name 1";
        String levelName = "Level Name";
        String reviewerName = "Moose, Bullwinkle";
        String selectedUserId = "Squirrel, Rocky";
        String section = displayName1 + " Review";
        String action = String.format("%s %s: %s", displayName1, "review user set", reviewerName == null ? selectedUserId : reviewerName);
    
        Comment reviewComment = mock(Comment.class);
    
        workflowLevelProcessing.levelName = levelName;
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName1;
        review1.selectedUserId = null;
        review1.reviewStatus = null;
        workflowLevelProcessing.reviews.add(review1);
        workflowProcessing.levels = new ArrayList<>();
        workflowProcessing.levels.add(workflowLevelProcessing);
        workflowBuilder.wfProcessing = workflowProcessing;
    
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowProcessing);
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, section, action, workflowProcessing);
    
        wbhspy.setReviewSelectedUserId(selectedUserId, displayName1, workflowBuilder,reviewerName);
        
        assertEquals(selectedUserId, review1.selectedUserId);
        verify(wbhspy).getLevel(workflowProcessing);
        verify(wbhspy).addHistory(workflowLevelProcessing.levelName, section, action, workflowProcessing);
    }
    
    @Test
    public void setWfLevelNodeTypeRefTest() {
        String id = "57800ed6768bbb531eecd249";
        String name = "OrgTypeRefName";
        
        workflowLevelProcessing.nodeTypeRef = null;
        
        wbhspy.setWfLevelNodeTypeRef(workflowLevelProcessing, id, name);
        
        assertNotNull(workflowLevelProcessing.nodeTypeRef);
        assertEquals(id, workflowLevelProcessing.nodeTypeRef.id);
        assertEquals(name, workflowLevelProcessing.nodeTypeRef.name);
    }
    
    @Test
    public void addProcessCommentTest() {
        String comment = "Review comment.";
        String displayName1 = "Display Name 1";
        String levelName = "Level Name";
        String section = "Manage";
        String action = "General comment added";
    
        WorkflowComment workflowComment = mock(WorkflowComment.class);
    
        workflowLevelProcessing.levelName = levelName;
        workflowLevelProcessing.comments = new ArrayList<>();
        workflowProcessing.levels = new ArrayList<>();
        workflowProcessing.levels.add(workflowLevelProcessing);
        workflowProcessing.comments = new ArrayList<>();
        workflowBuilder.wfProcessing = workflowProcessing;
    
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowProcessing);
        doReturn(workflowComment).when(wbhspy).buildComment(comment, workflowLevelProcessing, workflowBuilder);
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, section, action, workflowProcessing);
    
        wbhspy.addProcessComment(comment, workflowBuilder);
        
        assertEquals(1, workflowProcessing.comments.size());
    }
    
    @Test
    public void removeProcessCommentTest() throws ApplicationException {
        String comment = "Review comment.";
        String displayName1 = "Display Name 1";
        String levelName = "Level Name";
        String section = "Manage";
        String action = "General comment removed";
        String userId = "User Id";
        long workflowCommentId = 1;
        String workflowCommentIdAsString = "1";
    
        WorkflowComment workflowComment = mock(WorkflowComment.class);
        workflowComment.id = workflowCommentId;
        workflowComment.userId = userId;
        workflowComment.comment = comment;
    
        workflowLevelProcessing.levelName = levelName;
        workflowProcessing.levels = new ArrayList<>();
        workflowProcessing.levels.add(workflowLevelProcessing);
        workflowProcessing.comments = new ArrayList<>();
        workflowProcessing.comments.add(workflowComment);
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.user = mock(UserProfile.class);
    
        doReturn(userId).when(workflowBuilder.user).getId();
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowProcessing);
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, section, action, workflowProcessing);
    
        wbhspy.removeProcessComment(workflowCommentIdAsString, workflowBuilder);
    
        assertEquals(0, workflowProcessing.comments.size());

    }
    
    @Test
    public void removeProcessCommentTestCommentsNull() throws ApplicationException {
        String comment = "Review comment.";
        String displayName1 = "Display Name 1";
        String levelName = "Level Name";
        String section = "Manage";
        String action = "General comment removed";
        String userId = "User Id";
        long workflowCommentId = 1;
        String workflowCommentIdAsString = "1";
        
        WorkflowComment workflowComment = mock(WorkflowComment.class);
        workflowComment.id = workflowCommentId;
        workflowComment.userId = userId;
        workflowComment.comment = comment;
        
        workflowLevelProcessing.levelName = levelName;
        workflowProcessing.levels = new ArrayList<>();
        workflowProcessing.levels.add(workflowLevelProcessing);
        workflowProcessing.comments = null;
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.user = mock(UserProfile.class);
        
        wbhspy.removeProcessComment(workflowCommentIdAsString, workflowBuilder);
    }
    
    @Test
    public void removeProcessCommentTestCommentsEmpty() throws ApplicationException {
        String comment = "Review comment.";
        String displayName1 = "Display Name 1";
        String levelName = "Level Name";
        String section = "Manage";
        String action = "General comment removed";
        String userId = "User Id";
        long workflowCommentId = 1;
        String workflowCommentIdAsString = "1";
        
        WorkflowComment workflowComment = mock(WorkflowComment.class);
        workflowComment.id = workflowCommentId;
        workflowComment.userId = userId;
        workflowComment.comment = comment;
        
        workflowLevelProcessing.levelName = levelName;
        workflowLevelProcessing.comments = new ArrayList<>();
        workflowProcessing.levels = new ArrayList<>();
        workflowProcessing.levels.add(workflowLevelProcessing);
        workflowProcessing.comments = null;
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.user = mock(UserProfile.class);
        
        wbhspy.removeProcessComment(workflowCommentIdAsString, workflowBuilder);
    }
    
    @Test(expected = ApplicationException.class)
    public void removeProcessCommentTestException() throws ApplicationException {
        String comment = "Review comment.";
        String displayName1 = "Display Name 1";
        String levelName = "Level Name";
        String section = "Manage";
        String action = "General comment removed";
        String commentUserId = "Comment User Id";
        String userId = "User Id";
        long workflowCommentId = 1;
        String workflowCommentIdAsString = "1";
        
        WorkflowComment workflowComment = mock(WorkflowComment.class);
        workflowComment.id = workflowCommentId;
        workflowComment.userId = commentUserId;
        workflowComment.comment = comment;
        
        workflowLevelProcessing.levelName = levelName;
        workflowProcessing.levels = new ArrayList<>();
        workflowProcessing.levels.add(workflowLevelProcessing);
        workflowProcessing.comments = new ArrayList<>();
        workflowProcessing.comments.add(workflowComment);
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.user = mock(UserProfile.class);
        
        doReturn(userId).when(workflowBuilder.user).getId();
        
        wbhspy.removeProcessComment(workflowCommentIdAsString, workflowBuilder);
        
        assertEquals(0, workflowProcessing.comments.size());
    }
    
    @Test
    public void buildCommentTest() {
        String comment = "Comment String";
        String firstName = "Bullwinkle";
        String lastName = "Moose";
        String levelName = "Level 0";
        String userId = "57800ed6768bbb531eecd249";
        
        workflowBuilder.user = mock(UserProfile.class);
        workflowBuilder.user.firstName = firstName;
        workflowBuilder.user.lastName = lastName;
        workflowLevelProcessing.levelName = levelName;
        
        when(workflowBuilder.user.getId()).thenReturn(userId);
        
        WorkflowComment result = wbhspy.buildComment(comment, workflowLevelProcessing, workflowBuilder);
        
        assertNotNull(result);
        assertEquals(firstName, result.firstName);
        assertEquals(lastName, result.lastName);
        assertEquals(userId, result.userId);
        assertEquals(levelName, result.levelName);
        assertEquals(comment, result.comment);
        assertNotNull(result.created);
    }
    
    @Test
    public void cancelTest() {
        String userFullName = "Moose, Bullwinkle";
        String section = "Manage";
        String action = "Request cancelled";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowBuilder.wfProcessing);
        doReturn(userFullName).when(wbhspy).getUserFullName();
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, section, action, workflowProcessing);
    
        wbhspy.cancel(workflowBuilder);
        
        assertEquals(EWorkflowLevelStatus.CANCELLED.toString(), workflowLevelProcessing.status);
        assertEquals(userFullName, workflowLevelProcessing.updatedBy);
        assertTrue(workflowBuilder.wfProcessing.isCompleted);
        assertEquals(EWorkflowLevelStatus.CANCELLED.toString(), workflowBuilder.wfProcessing.currentStatus);
    }
    
    @Test
    public void removeReviewCommentTest() throws ApplicationException {
        String action = "Review comment removed";
        long commentId = 1;
        String commentIdString = "1";
        String displayName = "Display Name";
        String section = "Manage";
        String userId = "User Id";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName;
        review1.reviewStatus = null;
        Comment reviewComment = mock(Comment.class);
        reviewComment.userId = userId;
        reviewComment.id = commentId;
        review1.comments = new ArrayList<>();
        review1.comments.add(reviewComment);
        workflowLevelProcessing.reviews.add(review1);
        workflowBuilder.wfProcessing.levels = new ArrayList<>();
        workflowBuilder.wfProcessing.levels.add(workflowLevelProcessing);
        workflowBuilder.user = mock(UserProfile.class);
    
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowBuilder.wfProcessing);
        doReturn(userId).when(workflowBuilder.user).getId();
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, section, action, workflowProcessing);
    
        wbhspy.removeReviewComment(displayName, commentIdString, workflowBuilder);
        
        assertEquals(0, workflowBuilder.wfProcessing.levels.get(0).reviews.get(0).comments.size());
    }
    
    @Test(expected = ApplicationException.class)
    public void removeReviewCommentTestException() throws ApplicationException {
        String action = "Review comment removed";
        long commentId = 1;
        String commentIdString = "1";
        String commentUserId = "Comment User Id";
        String displayName = "Display Name";
        String section = "Manage";
        String userId = "User Id";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName;
        review1.reviewStatus = null;
        Comment reviewComment = mock(Comment.class);
        reviewComment.userId = commentUserId;
        reviewComment.id = commentId;
        review1.comments = new ArrayList<>();
        review1.comments.add(reviewComment);
        workflowLevelProcessing.reviews.add(review1);
        workflowBuilder.wfProcessing.levels = new ArrayList<>();
        workflowBuilder.wfProcessing.levels.add(workflowLevelProcessing);
        workflowBuilder.user = mock(UserProfile.class);
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowBuilder.wfProcessing);
        doReturn(userId).when(workflowBuilder.user).getId();
        
        wbhspy.removeReviewComment(displayName, commentIdString, workflowBuilder);
        
        assertEquals(0, workflowBuilder.wfProcessing.levels.get(0).reviews.get(0).comments.size());
    }
    
    @Test
    public void removeReviewCommentTestNullComments() throws ApplicationException {
        String action = "Review comment removed";
        long commentId = 1;
        String commentIdString = "1";
        String displayName = "Display Name";
        String section = "Manage";
        String userId = "User Id";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName;
        review1.reviewStatus = null;
        review1.comments = null;
        workflowLevelProcessing.reviews.add(review1);
        workflowBuilder.wfProcessing.levels = new ArrayList<>();
        workflowBuilder.wfProcessing.levels.add(workflowLevelProcessing);
        workflowBuilder.user = mock(UserProfile.class);
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowBuilder.wfProcessing);
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, section, action, workflowProcessing);
        
        wbhspy.removeReviewComment(displayName, commentIdString, workflowBuilder);
        
    }
    
    @Test
    public void removeReviewCommentTestEmptyComments() throws ApplicationException {
        String action = "Review comment removed";
        String commentIdString = "1";
        String displayName = "Display Name";
        String section = "Manage";
        String userId = "User Id";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewDisplayName = displayName;
        review1.reviewStatus = null;
        review1.comments = new ArrayList<>();
        workflowLevelProcessing.reviews.add(review1);
        workflowBuilder.wfProcessing.levels = new ArrayList<>();
        workflowBuilder.wfProcessing.levels.add(workflowLevelProcessing);
        workflowBuilder.user = mock(UserProfile.class);
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowBuilder.wfProcessing);
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, section, action, workflowProcessing);
        
        wbhspy.removeReviewComment(displayName, commentIdString, workflowBuilder);
        
    }
    
    @Test
    public void removeReviewCommentTestNullReviews() throws ApplicationException {
        String action = "Review comment removed";
        String commentIdString = "1";
        String displayName = "Display Name";
        String section = "Manage";
        String userId = "User Id";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowLevelProcessing.reviews = null;
        workflowBuilder.wfProcessing.levels = new ArrayList<>();
        workflowBuilder.wfProcessing.levels.add(workflowLevelProcessing);
        workflowBuilder.user = mock(UserProfile.class);
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowBuilder.wfProcessing);
        
        wbhspy.removeReviewComment(displayName, commentIdString, workflowBuilder);

    }
    
    @Test
    public void removeReviewCommentTestEmptyReviews() throws ApplicationException {
        String action = "Review comment removed";
        String commentIdString = "1";
        String displayName = "Display Name";
        String section = "Manage";
        String userId = "User Id";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowLevelProcessing.reviews = new ArrayList<>();
        workflowBuilder.wfProcessing.levels = new ArrayList<>();
        workflowBuilder.wfProcessing.levels.add(workflowLevelProcessing);
        workflowBuilder.user = mock(UserProfile.class);
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowBuilder.wfProcessing);
        
        wbhspy.removeReviewComment(displayName, commentIdString, workflowBuilder);

    }
    
    @Test
    public void resubmitTest() {
        String action = "Request resubmitted";
        String levelName = "Level 0";
        String orgId = "57800ed6768bbb531eecd249";
        String orgName = "Ft. Detrick";
        String section = "Request";
        
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.user = mock(UserProfile.class);
        workflowBuilder.user.currentNodeRef = mock(OrganizationRef.class);
        workflowBuilder.user.currentNodeRef.id = orgId;
        workflowBuilder.user.currentNodeRef.name = orgName;
        workflowLevelProcessing.levelName = levelName;
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowProcessing);
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, section, action, workflowProcessing);
    
        WorkflowProcessing result = wbhspy.resubmit(workflowBuilder);
        
        assertNotNull(result);
        assertEquals(orgId, result.currentNodeRef.id);
        assertEquals(orgName, result.currentNodeRef.name);
        assertEquals(EWorkflowLevelStatus.ACTIVE.toString(), result.currentStatus);
    }
    
    @Test
    public void addReviewResultTest() {
        String levelName = "Level Name";
        Integer resultCode = 1;
        String resultText = "Result Text";
        String reviewDisplayName = "Review Display Name";
        String section = reviewDisplayName + " Review";
        String action = reviewDisplayName + " review submitted: " + resultText;
        
        workflowLevelProcessing.levelName = levelName;
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.wfProcessing.levels = new ArrayList<>();
        workflowBuilder.wfProcessing.levels.add(workflowLevelProcessing);
        
        doNothing().when(wbhspy).updateReviewResult(any(WorkflowBuilder.class), anyString(), any(Integer.class), anyString());
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowProcessing);
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, section, action, workflowProcessing);
    
        wbhspy.addReviewResult(resultCode, resultText, reviewDisplayName, workflowBuilder);
        
        verify(wbhspy).updateReviewResult(any(WorkflowBuilder.class), anyString(), any(Integer.class), anyString());
        verify(wbhspy).getLevel(workflowProcessing);
        verify(wbhspy).addHistory(workflowLevelProcessing.levelName, section, action, workflowProcessing);
    }
    
    @Test
    public void updateReviewResultTestGood() {
        Integer currentLevelId = 0;
        String levelName = "Level Name";
        int newLevelId = 1;
        Integer resultCode = 1;
        String resultText = "Result";
        String reviewDisplayName = "Review Display Name";
    
        workflowLevelProcessing.levelName = levelName;
        workflowLevelProcessing.levelId = currentLevelId;
        workflowLevelProcessing.autoApproveAfterReviews = true;
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review = mock(Review.class);
        review.reviewDisplayName = reviewDisplayName;
        review.reviewResult = mock(ReviewResult.class);
        workflowLevelProcessing.reviews.add(review);
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.wfProcessing.levels = new ArrayList<>();
        workflowBuilder.wfProcessing.levels.add(workflowLevelProcessing);
        workflowLevelDefinition.rules = mock(Rules.class);
        workflowLevelDefinition.rules.allowAutoApproveAfterReview = true;
    
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowProcessing);
        doReturn(workflowLevelDefinition).when(wbhspy).getWorkflowLevelDefinition(currentLevelId, workflowBuilder);
        doNothing().when(wbhspy).autoApprove(workflowLevelProcessing, workflowBuilder);
        
        wbhspy.updateReviewResult(workflowBuilder, reviewDisplayName, resultCode, resultText);
        
        assertEquals(resultCode, review.reviewResult.code);
        assertEquals(resultText, review.reviewResult.text);
        assertEquals(EReviewStatus.SUBMITTED.toString(), review.reviewStatus);
        verify(wbhspy).autoApprove(workflowLevelProcessing, workflowBuilder);
    }
    
    @Test
    public void updateReviewResultTestAAARFalse() {
        Integer currentLevelId = 0;
        String levelName = "Level Name";
        int newLevelId = 1;
        Integer resultCode = 1;
        String resultText = "Result";
        String reviewDisplayName = "Review Display Name";
        
        workflowLevelProcessing.levelName = levelName;
        workflowLevelProcessing.levelId = currentLevelId;
        workflowLevelProcessing.autoApproveAfterReviews = false;
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review = mock(Review.class);
        review.reviewDisplayName = reviewDisplayName;
        review.reviewResult = mock(ReviewResult.class);
        workflowLevelProcessing.reviews.add(review);
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.wfProcessing.levels = new ArrayList<>();
        workflowBuilder.wfProcessing.levels.add(workflowLevelProcessing);
        workflowLevelDefinition.rules = mock(Rules.class);
        workflowLevelDefinition.rules.allowAutoApproveAfterReview = true;
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowProcessing);
        doReturn(workflowLevelDefinition).when(wbhspy).getWorkflowLevelDefinition(currentLevelId, workflowBuilder);
        
        wbhspy.updateReviewResult(workflowBuilder, reviewDisplayName, resultCode, resultText);
        
        assertEquals(resultCode, review.reviewResult.code);
        assertEquals(resultText, review.reviewResult.text);
        assertEquals(EReviewStatus.SUBMITTED.toString(), review.reviewStatus);
        verify(wbhspy, never()).autoApprove(workflowLevelProcessing, workflowBuilder);
    }
    
    @Test
    public void updateReviewResultTestAAAARFalse() {
        Integer currentLevelId = 0;
        String levelName = "Level Name";
        int newLevelId = 1;
        Integer resultCode = 1;
        String resultText = "Result";
        String reviewDisplayName = "Review Display Name";
        
        workflowLevelProcessing.levelName = levelName;
        workflowLevelProcessing.levelId = currentLevelId;
        workflowLevelProcessing.autoApproveAfterReviews = true;
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review = mock(Review.class);
        review.reviewDisplayName = reviewDisplayName;
        review.reviewResult = mock(ReviewResult.class);
        workflowLevelProcessing.reviews.add(review);
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.wfProcessing.levels = new ArrayList<>();
        workflowBuilder.wfProcessing.levels.add(workflowLevelProcessing);
        workflowLevelDefinition.rules = mock(Rules.class);
        workflowLevelDefinition.rules.allowAutoApproveAfterReview = false;
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowProcessing);
        doReturn(workflowLevelDefinition).when(wbhspy).getWorkflowLevelDefinition(currentLevelId, workflowBuilder);
        
        wbhspy.updateReviewResult(workflowBuilder, reviewDisplayName, resultCode, resultText);
        
        assertEquals(resultCode, review.reviewResult.code);
        assertEquals(resultText, review.reviewResult.text);
        assertEquals(EReviewStatus.SUBMITTED.toString(), review.reviewStatus);
        verify(wbhspy, never()).autoApprove(workflowLevelProcessing, workflowBuilder);
    }
    
    @Test
    public void updateReviewResultTestNoReviewResult() {
        Integer currentLevelId = 0;
        String levelName = "Level Name";
        int newLevelId = 1;
        Integer resultCode = 1;
        String resultText = "Result";
        String reviewDisplayName = "Review Display Name";
        
        workflowLevelProcessing.levelName = levelName;
        workflowLevelProcessing.levelId = currentLevelId;
        workflowLevelProcessing.autoApproveAfterReviews = true;
        workflowLevelProcessing.reviews = new ArrayList<>();
        Review review = mock(Review.class);
        review.reviewDisplayName = reviewDisplayName;
        review.reviewResult = null;
        workflowLevelProcessing.reviews.add(review);
        workflowBuilder.wfProcessing = workflowProcessing;
        workflowBuilder.wfProcessing.levels = new ArrayList<>();
        workflowBuilder.wfProcessing.levels.add(workflowLevelProcessing);
        workflowLevelDefinition.rules = mock(Rules.class);
        workflowLevelDefinition.rules.allowAutoApproveAfterReview = false;
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowProcessing);
        doReturn(workflowLevelDefinition).when(wbhspy).getWorkflowLevelDefinition(currentLevelId, workflowBuilder);
        
        wbhspy.updateReviewResult(workflowBuilder, reviewDisplayName, resultCode, resultText);
        
        assertNotNull(review.reviewResult);
        assertEquals(resultCode, review.reviewResult.code);
        assertEquals(resultText, review.reviewResult.text);
        assertEquals(EReviewStatus.SUBMITTED.toString(), review.reviewStatus);
        verify(wbhspy, never()).autoApprove(workflowLevelProcessing, workflowBuilder);
    }
    
    @Test
    public void autoApproveTest() {
        List<Review> reviews = new ArrayList<>();
        workflowLevelProcessing.reviews = reviews;
        
        doReturn(true).when(wbhspy).allReviewsApproved(workflowLevelProcessing.reviews);
        doNothing().when(wbhspy).completeWorkflow(workflowBuilder);
        
        wbhspy.autoApprove(workflowLevelProcessing, workflowBuilder);
        
        verify(wbhspy).completeWorkflow(workflowBuilder);
    }
    
    @Test
    public void allReviewsApprovedTest() {
        Integer resultCode = 0;
        
        List<Review> reviews = new ArrayList<>();
        Review review = mock(Review.class);
        review.reviewResult = mock(ReviewResult.class);
        review.reviewResult.code = resultCode;
        review.reviewStatus = EReviewStatus.SUBMITTED.toString();
        reviews.add(review);
        
//        when(review.hashCode()).thenReturn(1);
        
        boolean result = wbhspy.allReviewsApproved(reviews);
        
        assertEquals(true, result);
    }
    
    @Test
    public void allReviewsApprovedTestSkipped() {
        Integer resultCode = 0;
        
        List<Review> reviews = new ArrayList<>();
        Review review = mock(Review.class);
        review.reviewResult = mock(ReviewResult.class);
        review.reviewResult.code = resultCode;
        review.reviewStatus = EReviewStatus.SKIPPED.toString();
        reviews.add(review);

        boolean result = wbhspy.allReviewsApproved(reviews);
        
        assertEquals(true, result);
    }
    
    @Test
    public void allReviewsApprovedTestResultCode1() {
        Integer resultCode = 1;
        
        List<Review> reviews = new ArrayList<>();
        Review review = mock(Review.class);
        review.reviewResult = mock(ReviewResult.class);
        review.reviewResult.code = resultCode;
        review.reviewStatus = EReviewStatus.SUBMITTED.toString();
        reviews.add(review);
        boolean result = wbhspy.allReviewsApproved(reviews);
        
        assertEquals(false, result);
    }
    
    @Test
    public void allReviewsApprovedTestStatusRework() {
        Integer resultCode = 1;
        
        List<Review> reviews = new ArrayList<>();
        Review review = mock(Review.class);
        review.reviewResult = mock(ReviewResult.class);
        review.reviewResult.code = resultCode;
        review.reviewStatus = EReviewStatus.REWORK.toString();
        reviews.add(review);
        
        boolean result = wbhspy.allReviewsApproved(reviews);
        
        assertEquals(false, result);
    }
    
    @Test
    public void completeWorkflowTestWfBuilder() {
        workflowBuilder.wfProcessing = workflowProcessing;
        
        doReturn(workflowLevelProcessing).when(wbhspy).getLevel(workflowBuilder.wfProcessing);
        doNothing().when(wbhspy).addHistory(workflowLevelProcessing.levelName, "Manage", "Approved, processing completed", workflowBuilder.wfProcessing);
        
        wbhspy.completeWorkflow(workflowBuilder);
        
        assertEquals(true, workflowBuilder.wfProcessing.isCompleted);
        assertEquals(EWorkflowLevelStatus.APPROVED.toString(), workflowBuilder.wfProcessing.currentStatus);
        assertEquals(EWorkflowLevelStatus.APPROVED.toString(), workflowLevelProcessing.status);
        assertEquals(EDmlssStatus.SENT_TO_DMLSS.toString(), workflowBuilder.wfProcessing.dmlssStatus);
        assertNotNull(workflowBuilder.wfProcessing.sentForProcurementDate);
    }
    
}
