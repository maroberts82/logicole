package logicole.servers.equipment.business;

import static logicole.servers.equipment.business.EquipmentRequestFilterManager.REQUESTOR_ROLE_REF;
import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import logicole.common.datamodels.equipment.request.*;
import logicole.common.datamodels.equipment.workflow.process.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.general.util.DateUtil;
import org.bson.types.ObjectId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.text.ParseException;
import java.util.*;

@RunWith(MockitoJUnitRunner.class)
public class EquipmentRequestFilterManagerTest extends EquipmentRequestManagerBaseTest {

    @Test
    public void addRequestTableDataTestRequestInfoRequest() {
        String customerName = "Lobotomy Department";
        String firstName = "Bullwinkle";
        String lastName = "Moose";
        int quantityRequested = 1;
        String requestTitle = "Request Title";
        String requestNumber = "123456789ABCDE";
        String submittedByOrg = "Submitted By";
        Float totalRequisitionCost = new Float(12345.67);
        
        RequestTable requestTable = new RequestTable();
        WorkflowLevelProcessing wfLevelProcessing = new WorkflowLevelProcessing();
    
        equipmentRequest.totalRequisitionCost = totalRequisitionCost;
        
        RequestInformation reqInfo = equipmentRequest.requestInformation;
        reqInfo.requestTitle = requestTitle;
        reqInfo.requestNumber = requestNumber;
        reqInfo.quantityRequested = quantityRequested;
        reqInfo.submitter.firstName = firstName;
        reqInfo.submitter.lastName = lastName;
        reqInfo.submitter.nodeRef = new OrganizationRef();
        reqInfo.submitter.nodeRef.name = submittedByOrg;
        reqInfo.customer = new Customer();
        reqInfo.customer.customerName = customerName;
        reqInfo.equipment = new RequestedEquipment();

        when(mgrSpy.getRequestSubmitterName(equipmentRequest)).thenCallRealMethod();
        
        mgrSpy.addRequestTableData(requestTable, equipmentRequest, null);
        
        verify(mgrSpy).getRequestSubmitterName(equipmentRequest);
        verify(equipmentRequest).getId();
        verify(mgrSpy, times(0)).getCurrentLevel(any(WorkflowProcessing.class));
        verify(mgrSpy, times(0)).getRequestReviewStatus(any(WorkflowLevelProcessing.class));
        verify(mgrSpy, times(0)).getCurrentLevel(any(WorkflowProcessing.class));
        assertEquals(requestTitle, requestTable.title);
        assertEquals(customerName, requestTable.customer);
        assertEquals(requestNumber, requestTable.reqNumber);
        assertEquals((long)quantityRequested, (long) (requestTable.quantity));
        assertEquals(firstName + " " + lastName, requestTable.submittedBy);
        assertEquals(submittedByOrg, requestTable.submittedByOrg);
        assertNull(requestTable.reviewerOrg);
        assertNull(requestTable.reviewerOrgType);
        assertNull(requestTable.reviewStatus);
        assertNull(requestTable.submissionDate);
        assertNull(requestTable.updatedDate);
        assertNull(requestTable.dmlssStatus);
    }
    
    @Test
    public void addRequestTableDataTestRequestInfoCustNameNull() {
        String customerName = "Lobotomy Department";
        String firstName = "Bullwinkle";
        String lastName = "Moose";
        int quantityRequested = 1;
        String requestTitle = "Request Title";
        String requestNumber = "123456789ABCDE";
        String submittedByOrg = "Submitted By";
        Float totalRequisitionCost = new Float(12345.67);
        
        RequestTable requestTable = new RequestTable();
        WorkflowLevelProcessing wfLevelProcessing = new WorkflowLevelProcessing();
        
        equipmentRequest.totalRequisitionCost = totalRequisitionCost;
        
        RequestInformation reqInfo = equipmentRequest.requestInformation;
        reqInfo.requestTitle = requestTitle;
        reqInfo.requestNumber = requestNumber;
        reqInfo.quantityRequested = quantityRequested;
        reqInfo.submitter.firstName = firstName;
        reqInfo.submitter.lastName = lastName;
        reqInfo.submitter.nodeRef = new OrganizationRef();
        reqInfo.submitter.nodeRef.name = submittedByOrg;
        reqInfo.customer = new Customer();
        reqInfo.equipment = new RequestedEquipment();

        when(mgrSpy.getRequestSubmitterName(equipmentRequest)).thenCallRealMethod();
        
        mgrSpy.addRequestTableData(requestTable, equipmentRequest, null);
        
        verify(mgrSpy).getRequestSubmitterName(equipmentRequest);
        verify(equipmentRequest).getId();
        verify(mgrSpy, times(0)).getCurrentLevel(any(WorkflowProcessing.class));
        verify(mgrSpy, times(0)).getRequestReviewStatus(any(WorkflowLevelProcessing.class));
        verify(mgrSpy, times(0)).getCurrentLevel(any(WorkflowProcessing.class));
        assertEquals(requestTitle, requestTable.title);
        assertNull(requestTable.customer);
        assertEquals(requestNumber, requestTable.reqNumber);
        assertEquals((long)quantityRequested, (long) (requestTable.quantity));
        assertEquals(firstName + " " + lastName, requestTable.submittedBy);
        assertEquals(submittedByOrg, requestTable.submittedByOrg);
        assertNull(requestTable.reviewerOrg);
        assertNull(requestTable.reviewerOrgType);
        assertNull(requestTable.reviewStatus);
        assertNull(requestTable.submissionDate);
        assertNull(requestTable.updatedDate);
        assertNull(requestTable.dmlssStatus);
    }
    
    @Test
    public void addRequestTableDataTestRequestInfoCustNull() {
        String customerName = "Lobotomy Department";
        String firstName = "Bullwinkle";
        String lastName = "Moose";
        int quantityRequested = 1;
        String requestTitle = "Request Title";
        String requestNumber = "123456789ABCDE";
        String submittedByOrg = "Submitted By";
        Float totalRequisitionCost = new Float(12345.67);
        
        RequestTable requestTable = new RequestTable();
        WorkflowLevelProcessing wfLevelProcessing = new WorkflowLevelProcessing();
        
        equipmentRequest.totalRequisitionCost = totalRequisitionCost;
        
        RequestInformation reqInfo = equipmentRequest.requestInformation;
        reqInfo.requestTitle = requestTitle;
        reqInfo.requestNumber = requestNumber;
        reqInfo.quantityRequested = quantityRequested;
        reqInfo.submitter.firstName = firstName;
        reqInfo.submitter.lastName = lastName;
        reqInfo.submitter.nodeRef = new OrganizationRef();
        reqInfo.submitter.nodeRef.name = submittedByOrg;
        reqInfo.equipment = new RequestedEquipment();
        
        when(mgrSpy.getRequestSubmitterName(equipmentRequest)).thenCallRealMethod();
        
        mgrSpy.addRequestTableData(requestTable, equipmentRequest, null);
        
        verify(mgrSpy).getRequestSubmitterName(equipmentRequest);
        verify(equipmentRequest).getId();
        verify(mgrSpy, times(0)).getCurrentLevel(any(WorkflowProcessing.class));
        verify(mgrSpy, times(0)).getRequestReviewStatus(any(WorkflowLevelProcessing.class));
        verify(mgrSpy, times(0)).getCurrentLevel(any(WorkflowProcessing.class));
        assertEquals(requestTitle, requestTable.title);
        assertNull(requestTable.customer);
        assertEquals(requestNumber, requestTable.reqNumber);
        assertEquals((long)quantityRequested, (long) (requestTable.quantity));
        assertEquals(firstName + " " + lastName, requestTable.submittedBy);
        assertEquals(submittedByOrg, requestTable.submittedByOrg);
        assertNull(requestTable.reviewerOrg);
        assertNull(requestTable.reviewerOrgType);
        assertNull(requestTable.reviewStatus);
        assertNull(requestTable.submissionDate);
        assertNull(requestTable.updatedDate);
        assertNull(requestTable.dmlssStatus);
    }
    
    @Test
    public void addRequestTableDataTestWFProc() throws ParseException {
        int currentLevelId = 1;
        String currentLevelStatus = "Pending";
        String dmlssStatus = "DMLSS Status";
        String submittedDate = "10/01/2017  19:46:21";
        String reviewerOrgName = "Org Name";
        String reviewerOrgTypeName = "Org Type";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        String customerName = "Lobotomy Department";
        String firstName = "Bullwinkle";
        String lastName = "Moose";
        int quantityRequested = 1;
        String requestTitle = "Request Title";
        String requestNumber = "123456789ABCDE";
        String submittedByOrg = "Submitted By";
        Float totalRequisitionCost = new Float(12345.67);
        
        RequestTable requestTable = new RequestTable();
        WorkflowLevelProcessing wfLevelProcessing1 = mock(WorkflowLevelProcessing.class);
        wfLevelProcessing1.levelId = currentLevelId;
        wfLevelProcessing1.nodeRef = mock(OrganizationRef.class);
        wfLevelProcessing1.nodeRef.name = reviewerOrgName;
        wfLevelProcessing1.nodeTypeRef = mock(OrganizationTypeRef.class);
        wfLevelProcessing1.nodeTypeRef.name = reviewerOrgTypeName;
    
        equipmentRequest.totalRequisitionCost = totalRequisitionCost;
        
        WorkflowProcessing wfProcessing = mock(WorkflowProcessing.class);
        wfProcessing.currentLevelId = currentLevelId;
        wfProcessing.updatedDate = updatedDate;
        wfProcessing.submissionDate = submissionDate;
        wfProcessing.dmlssStatus = dmlssStatus;
        
        doReturn(wfLevelProcessing1).when(mgrSpy).getCurrentLevel(wfProcessing);
        doReturn(currentLevelStatus).when(mgrSpy).getRequestReviewStatus(wfLevelProcessing1);
        
        mgrSpy.addRequestTableData(requestTable, null, wfProcessing);
        
        verify(mgrSpy, times(0)).getRequestSubmitterName(equipmentRequest);
        verify(equipmentRequest, times(0)).getId();
        verify(mgrSpy).getCurrentLevel(wfProcessing);
        verify(mgrSpy).getRequestReviewStatus(any(WorkflowLevelProcessing.class));
        assertNull(requestTable.title);
        assertNull(requestTable.customer);
        assertNull(requestTable.reqNumber);
        assertNull(requestTable.quantity);
        assertNull(requestTable.submittedBy);
        assertNull(requestTable.submittedByOrg);
        assertEquals(reviewerOrgTypeName + " - " + reviewerOrgName, requestTable.reviewerOrg);
        assertEquals(reviewerOrgTypeName, requestTable.reviewerOrgType);
        assertEquals(currentLevelStatus, requestTable.reviewStatus);
        assertEquals(submissionDate, requestTable.submissionDate);
        assertEquals(updatedDate, requestTable.updatedDate);
        assertEquals(dmlssStatus, requestTable.dmlssStatus);
    }
    
    @Test
    public void addRequestTableDataTestWFProcEmptyReviewerOrg() throws ParseException {
        int currentLevelId = 1;
        String currentLevelStatus = "Pending";
        String dmlssStatus = "DMLSS Status";
        String submittedDate = "10/01/2017  19:46:21";
        String reviewerOrgName = "";
        String reviewerOrgTypeName = "Org Type";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        String customerName = "Lobotomy Department";
        String firstName = "Bullwinkle";
        String lastName = "Moose";
        int quantityRequested = 1;
        String requestTitle = "Request Title";
        String requestNumber = "123456789ABCDE";
        String submittedByOrg = "Submitted By";
        Float totalRequisitionCost = new Float(12345.67);
        
        RequestTable requestTable = new RequestTable();
        WorkflowLevelProcessing wfLevelProcessing1 = mock(WorkflowLevelProcessing.class);
        wfLevelProcessing1.levelId = currentLevelId;
        wfLevelProcessing1.nodeRef = mock(OrganizationRef.class);
        wfLevelProcessing1.nodeRef.name = reviewerOrgName;
        wfLevelProcessing1.nodeTypeRef = mock(OrganizationTypeRef.class);
        wfLevelProcessing1.nodeTypeRef.name = reviewerOrgTypeName;
        
        equipmentRequest.totalRequisitionCost = totalRequisitionCost;
        
        WorkflowProcessing wfProcessing = mock(WorkflowProcessing.class);
        wfProcessing.currentLevelId = currentLevelId;
        wfProcessing.updatedDate = updatedDate;
        wfProcessing.submissionDate = submissionDate;
        wfProcessing.dmlssStatus = dmlssStatus;
        
        doReturn(wfLevelProcessing1).when(mgrSpy).getCurrentLevel(wfProcessing);
        doReturn(currentLevelStatus).when(mgrSpy).getRequestReviewStatus(wfLevelProcessing1);
        
        mgrSpy.addRequestTableData(requestTable, null, wfProcessing);
        
        verify(mgrSpy, times(0)).getRequestSubmitterName(equipmentRequest);
        verify(equipmentRequest, times(0)).getId();
        verify(mgrSpy).getCurrentLevel(wfProcessing);
        verify(mgrSpy).getRequestReviewStatus(any(WorkflowLevelProcessing.class));
        assertNull(requestTable.title);
        assertNull(requestTable.customer);
        assertNull(requestTable.reqNumber);
        assertNull(requestTable.quantity);
        assertNull(requestTable.submittedBy);
        assertNull(requestTable.submittedByOrg);
        assertEquals("", requestTable.reviewerOrg);
        assertEquals(reviewerOrgTypeName, requestTable.reviewerOrgType);
        assertEquals(currentLevelStatus, requestTable.reviewStatus);
        assertEquals(submissionDate, requestTable.submissionDate);
        assertEquals(updatedDate, requestTable.updatedDate);
        assertEquals(dmlssStatus, requestTable.dmlssStatus);
    }
    
    @Test
    public void addRequestTableDataTestWFProcNullReviewerOrg() throws ParseException {
        int currentLevelId = 1;
        String currentLevelStatus = "Pending";
        String dmlssStatus = "DMLSS Status";
        String submittedDate = "10/01/2017  19:46:21";
        String reviewerOrgTypeName = "Org Type";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        String customerName = "Lobotomy Department";
        String firstName = "Bullwinkle";
        String lastName = "Moose";
        int quantityRequested = 1;
        String requestTitle = "Request Title";
        String requestNumber = "123456789ABCDE";
        String submittedByOrg = "Submitted By";
        Float totalRequisitionCost = new Float(12345.67);
        
        RequestTable requestTable = new RequestTable();
        WorkflowLevelProcessing wfLevelProcessing1 = mock(WorkflowLevelProcessing.class);
        wfLevelProcessing1.levelId = currentLevelId;
        wfLevelProcessing1.nodeRef = mock(OrganizationRef.class);
        wfLevelProcessing1.nodeTypeRef = mock(OrganizationTypeRef.class);
        wfLevelProcessing1.nodeTypeRef.name = reviewerOrgTypeName;
        
        equipmentRequest.totalRequisitionCost = totalRequisitionCost;
        
        WorkflowProcessing wfProcessing = mock(WorkflowProcessing.class);
        wfProcessing.currentLevelId = currentLevelId;
        wfProcessing.updatedDate = updatedDate;
        wfProcessing.submissionDate = submissionDate;
        wfProcessing.dmlssStatus = dmlssStatus;
        
        doReturn(wfLevelProcessing1).when(mgrSpy).getCurrentLevel(wfProcessing);
        doReturn(currentLevelStatus).when(mgrSpy).getRequestReviewStatus(wfLevelProcessing1);
        
        mgrSpy.addRequestTableData(requestTable, null, wfProcessing);
        
        verify(mgrSpy, times(0)).getRequestSubmitterName(equipmentRequest);
        verify(equipmentRequest, times(0)).getId();
        verify(mgrSpy).getCurrentLevel(wfProcessing);
        verify(mgrSpy).getRequestReviewStatus(any(WorkflowLevelProcessing.class));
        assertNull(requestTable.title);
        assertNull(requestTable.customer);
        assertNull(requestTable.reqNumber);
        assertNull(requestTable.quantity);
        assertNull(requestTable.submittedBy);
        assertNull(requestTable.submittedByOrg);
        assertNull(requestTable.reviewerOrg);
        assertEquals(reviewerOrgTypeName, requestTable.reviewerOrgType);
        assertEquals(currentLevelStatus, requestTable.reviewStatus);
        assertEquals(submissionDate, requestTable.submissionDate);
        assertEquals(updatedDate, requestTable.updatedDate);
        assertEquals(dmlssStatus, requestTable.dmlssStatus);
    }
    
    @Test
    public void addRequestTableDataTestWFProcEmptyDmlssStatus() throws ParseException {
        int currentLevelId = 1;
        String currentLevelStatus = "Pending";
        String dmlssStatus = "";
        String submittedDate = "10/01/2017  19:46:21";
        String reviewerOrgName = "Org Name";
        String reviewerOrgTypeName = "Org Type";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        String customerName = "Lobotomy Department";
        String firstName = "Bullwinkle";
        String lastName = "Moose";
        int quantityRequested = 1;
        String requestTitle = "Request Title";
        String requestNumber = "123456789ABCDE";
        String submittedByOrg = "Submitted By";
        Float totalRequisitionCost = new Float(12345.67);
        
        RequestTable requestTable = new RequestTable();
        WorkflowLevelProcessing wfLevelProcessing1 = mock(WorkflowLevelProcessing.class);
        wfLevelProcessing1.levelId = currentLevelId;
        wfLevelProcessing1.nodeRef = mock(OrganizationRef.class);
        wfLevelProcessing1.nodeRef.name = reviewerOrgName;
        wfLevelProcessing1.nodeTypeRef = mock(OrganizationTypeRef.class);
        wfLevelProcessing1.nodeTypeRef.name = reviewerOrgTypeName;
        
        equipmentRequest.totalRequisitionCost = totalRequisitionCost;
        
        WorkflowProcessing wfProcessing = mock(WorkflowProcessing.class);
        wfProcessing.currentLevelId = currentLevelId;
        wfProcessing.updatedDate = updatedDate;
        wfProcessing.submissionDate = submissionDate;
        wfProcessing.dmlssStatus = dmlssStatus;
        
        doReturn(wfLevelProcessing1).when(mgrSpy).getCurrentLevel(wfProcessing);
        doReturn(currentLevelStatus).when(mgrSpy).getRequestReviewStatus(wfLevelProcessing1);
        
        mgrSpy.addRequestTableData(requestTable, null, wfProcessing);
        
        verify(mgrSpy, times(0)).getRequestSubmitterName(equipmentRequest);
        verify(equipmentRequest, times(0)).getId();
        verify(mgrSpy).getCurrentLevel(wfProcessing);
        verify(mgrSpy).getRequestReviewStatus(any(WorkflowLevelProcessing.class));
        assertNull(requestTable.title);
        assertNull(requestTable.customer);
        assertNull(requestTable.reqNumber);
        assertNull(requestTable.quantity);
        assertNull(requestTable.submittedBy);
        assertNull(requestTable.submittedByOrg);
        assertEquals(reviewerOrgTypeName + " - " + reviewerOrgName, requestTable.reviewerOrg);
        assertEquals(reviewerOrgTypeName, requestTable.reviewerOrgType);
        assertEquals(currentLevelStatus, requestTable.reviewStatus);
        assertEquals(submissionDate, requestTable.submissionDate);
        assertEquals(updatedDate, requestTable.updatedDate);
        assertNull(requestTable.dmlssStatus);
    }
    
    @Test
    public void addRequestTableDataTestWFProcNullDmlssStatus() throws ParseException {
        int currentLevelId = 1;
        String currentLevelStatus = "Pending";
        String submittedDate = "10/01/2017  19:46:21";
        String reviewerOrgName = "Org Name";
        String reviewerOrgTypeName = "Org Type";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        String customerName = "Lobotomy Department";
        String firstName = "Bullwinkle";
        String lastName = "Moose";
        int quantityRequested = 1;
        String requestTitle = "Request Title";
        String requestNumber = "123456789ABCDE";
        String submittedByOrg = "Submitted By";
        Float totalRequisitionCost = new Float(12345.67);
        
        RequestTable requestTable = new RequestTable();
        WorkflowLevelProcessing wfLevelProcessing1 = mock(WorkflowLevelProcessing.class);
        wfLevelProcessing1.levelId = currentLevelId;
        wfLevelProcessing1.nodeRef = mock(OrganizationRef.class);
        wfLevelProcessing1.nodeRef.name = reviewerOrgName;
        wfLevelProcessing1.nodeTypeRef = mock(OrganizationTypeRef.class);
        wfLevelProcessing1.nodeTypeRef.name = reviewerOrgTypeName;
        
        equipmentRequest.totalRequisitionCost = totalRequisitionCost;
        
        WorkflowProcessing wfProcessing = mock(WorkflowProcessing.class);
        wfProcessing.currentLevelId = currentLevelId;
        wfProcessing.updatedDate = updatedDate;
        wfProcessing.submissionDate = submissionDate;
        
        doReturn(wfLevelProcessing1).when(mgrSpy).getCurrentLevel(wfProcessing);
        doReturn(currentLevelStatus).when(mgrSpy).getRequestReviewStatus(wfLevelProcessing1);
        
        mgrSpy.addRequestTableData(requestTable, null, wfProcessing);
        
        verify(mgrSpy, times(0)).getRequestSubmitterName(equipmentRequest);
        verify(equipmentRequest, times(0)).getId();
        verify(mgrSpy).getCurrentLevel(wfProcessing);
        verify(mgrSpy).getRequestReviewStatus(any(WorkflowLevelProcessing.class));
        assertNull(requestTable.title);
        assertNull(requestTable.customer);
        assertNull(requestTable.reqNumber);
        assertNull(requestTable.quantity);
        assertNull(requestTable.submittedBy);
        assertNull(requestTable.submittedByOrg);
        assertEquals(reviewerOrgTypeName + " - " + reviewerOrgName, requestTable.reviewerOrg);
        assertEquals(reviewerOrgTypeName, requestTable.reviewerOrgType);
        assertEquals(currentLevelStatus, requestTable.reviewStatus);
        assertEquals(submissionDate, requestTable.submissionDate);
        assertEquals(updatedDate, requestTable.updatedDate);
        assertNull(requestTable.dmlssStatus);
    }
    
    @Test
    public void getCurrentLevelTest() throws ParseException{
        int currentLevelId = 2;
        String submittedDate = "10/01/2017  19:46:21";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        String reviewerOrgName = "Org Name";
        String reviewerOrgTypeName = "Org Type";
        Date updatedDate = new Date();

        WorkflowLevelProcessing wfLevelProcessing1 = mock(WorkflowLevelProcessing.class);
        wfLevelProcessing1.levelId = 1;
        wfLevelProcessing1.nodeRef = mock(OrganizationRef.class);
        wfLevelProcessing1.nodeRef.name = reviewerOrgName;
        wfLevelProcessing1.nodeTypeRef = mock(OrganizationTypeRef.class);
        wfLevelProcessing1.nodeTypeRef.name = reviewerOrgTypeName;
    
        WorkflowLevelProcessing wfLevelProcessing2 = mock(WorkflowLevelProcessing.class);
        wfLevelProcessing2.levelId = currentLevelId;
        wfLevelProcessing2.nodeRef = mock(OrganizationRef.class);
        wfLevelProcessing2.nodeRef.name = reviewerOrgName;
        wfLevelProcessing2.nodeTypeRef = mock(OrganizationTypeRef.class);
        wfLevelProcessing2.nodeTypeRef.name = reviewerOrgTypeName;
    
        WorkflowProcessing wfProcessing = mock(WorkflowProcessing.class);
        wfProcessing.currentLevelId = currentLevelId;
        wfProcessing.updatedDate = updatedDate;
        wfProcessing.submissionDate = submissionDate;
        wfProcessing.levels  = new ArrayList<>();
        wfProcessing.levels.add(wfLevelProcessing1);
        wfProcessing.levels.add(wfLevelProcessing2);
    
        WorkflowLevelProcessing result = mgrSpy.getCurrentLevel(wfProcessing);
        
        assertNotNull(result);
        assertEquals((long)currentLevelId, (long)(result.levelId));
    }
    
    @Test
    public void getCurrentLevelTestInvalidLevel() throws ParseException{
        int currentLevelId = 3;
        String submittedDate = "10/01/2017  19:46:21";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        String reviewerOrgName = "Org Name";
        String reviewerOrgTypeName = "Org Type";
        Date updatedDate = new Date();
        
        WorkflowLevelProcessing wfLevelProcessing1 = mock(WorkflowLevelProcessing.class);
        wfLevelProcessing1.levelId = 1;
        wfLevelProcessing1.nodeRef = mock(OrganizationRef.class);
        wfLevelProcessing1.nodeRef.name = reviewerOrgName;
        wfLevelProcessing1.nodeTypeRef = mock(OrganizationTypeRef.class);
        wfLevelProcessing1.nodeTypeRef.name = reviewerOrgTypeName;
        
        WorkflowLevelProcessing wfLevelProcessing2 = mock(WorkflowLevelProcessing.class);
        wfLevelProcessing2.levelId = 2;
        wfLevelProcessing2.nodeRef = mock(OrganizationRef.class);
        wfLevelProcessing2.nodeRef.name = reviewerOrgName;
        wfLevelProcessing2.nodeTypeRef = mock(OrganizationTypeRef.class);
        wfLevelProcessing2.nodeTypeRef.name = reviewerOrgTypeName;
        
        WorkflowProcessing wfProcessing = mock(WorkflowProcessing.class);
        wfProcessing.currentLevelId = currentLevelId;
        wfProcessing.updatedDate = updatedDate;
        wfProcessing.submissionDate = submissionDate;
        wfProcessing.levels  = new ArrayList<>();
        wfProcessing.levels.add(wfLevelProcessing1);
        wfProcessing.levels.add(wfLevelProcessing2);
        
        WorkflowLevelProcessing result = mgrSpy.getCurrentLevel(wfProcessing);
        
        assertNull(result);
    }
    
    @Test
    public void getCurrentLevelTestNoLevels() throws ParseException{
        int currentLevelId = 3;
        String submittedDate = "10/01/2017  19:46:21";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        
        WorkflowProcessing wfProcessing = mock(WorkflowProcessing.class);
        wfProcessing.currentLevelId = currentLevelId;
        wfProcessing.updatedDate = updatedDate;
        wfProcessing.submissionDate = submissionDate;
        wfProcessing.levels  = new ArrayList<>();
        
        WorkflowLevelProcessing result = mgrSpy.getCurrentLevel(wfProcessing);
        
        assertNull(result);
    }
    
    @Test
    public void buildRequestTableFromRequestDataTestComplete() throws ParseException {
        int currentLevelId = 1;
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, "", submittedByOrg);

        EquipmentRequest request2 = buildRequest(requestId2,  submitterFirstName, submitterLastName, "", submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        requestIdsFound.add(requestId1);
        requestIdsFound.add(requestId2);
    
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
    
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.CANCELLED.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
    
        doReturn(requestIdsFound).when(mgrSpy).getIdsFromRequestList(erList);
        when(request1.getId()).thenCallRealMethod();
        when(request2.getId()).thenCallRealMethod();
        when(wfpMgr.getByRequestIds(requestIdsFound)).thenReturn(wfProcessingFound);
        doReturn(requestIdsFound).when(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        when(equipmentRequestDao.findByIds(requestIdsFound)).thenReturn(erList);
    
        List<RequestTable> requestTable = mgrSpy.buildRequestTableFromRequestData(erList, true, false);
        
        verify(mgrSpy).getIdsFromRequestList(erList);
        verify(wfpMgr).getByRequestIds(requestIdsFound);
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy, times(2)).getRequestReviewStatus(any(WorkflowLevelProcessing.class));
        verify(equipmentRequestDao).findByIds(requestIdsFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        
        assertEquals(2, requestTable.size());
    }
    
    @Test
    public void buildRequestTableFromRequestDataTestNotComplete() throws ParseException {
        int currentLevelId = 1;
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, "", submittedByOrg);
        
        EquipmentRequest request2 = buildRequest(requestId1, submitterFirstName, submitterLastName, "", submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        requestIdsFound.add(requestId1);
        requestIdsFound.add(requestId2);
        
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.CANCELLED.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        doReturn(requestIdsFound).when(mgrSpy).getIdsFromRequestList(erList);
        when(wfpMgr.getByRequestIds(requestIdsFound)).thenReturn(wfProcessingFound);
        when(request1.getId()).thenCallRealMethod();
        when(request2.getId()).thenCallRealMethod();
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        
        List<RequestTable> requestTable = mgrSpy.buildRequestTableFromRequestData(erList, false, false);
        
        verify(mgrSpy).getIdsFromRequestList(erList);
        verify(wfpMgr).getByRequestIds(requestIdsFound);
        verify(mgrSpy, times(0)).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy, times(2)).getRequestReviewStatus(any(WorkflowLevelProcessing.class));
        verify(equipmentRequestDao, times(0)).findByIds(requestIdsFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        
        assertEquals(1, requestTable.size());
    }
    
    @Test
    public void buildRequestTableFromWfpDataTest() throws ParseException {
        int currentLevelId = 1;
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
    
        ArrayList<String> requestIds = new ArrayList<>();
        requestIds.add(requestId1);
        requestIds.add(requestId2);

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, "", submittedByOrg);
    
        EquipmentRequest request2 = buildRequest(requestId1, submitterFirstName, submitterLastName, "", submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
    
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
    
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.CANCELLED.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review2);
        wfProcessing2.levels.add(level2);
    
        ArrayList<WorkflowProcessing> wfProcessingList = new ArrayList<>();
        wfProcessingList.add(wfProcessing1);
        wfProcessingList.add(wfProcessing2);
    
        doReturn(requestIds).when(mgrSpy).getIdsFromWProcessingList(wfProcessingList);
        when(equipmentRequestDao.findByIds(requestIds)).thenReturn(erList);
        when(request1.getId()).thenCallRealMethod();
        when(request2.getId()).thenCallRealMethod();
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        
        List<RequestTable> rtList = mgrSpy.buildRequestTableFromWfpData(wfProcessingList);
        
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingList);
        verify(equipmentRequestDao).findByIds(requestIds);
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        
        assertEquals((long) 2, (long)rtList.size());
    }
    
    @Test
    public void getIdsFromRequestListTest() {
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";

        EquipmentRequest request1 = buildRequest(requestId1, "", "", "", "");

        EquipmentRequest request2 = buildRequest(requestId1, "", "", "", "");
        
        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
    
        List<String> erIdList = mgrSpy.getIdsFromRequestList(erList);
        
        assertEquals(2, erIdList.size());
    }
    
    @Test
    public void getIdsFromWProcessingListTestNotEmpty() {
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
    
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
    
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
    
        ArrayList<WorkflowProcessing> wfProcessingList = new ArrayList<>();
        wfProcessingList.add(wfProcessing1);
        wfProcessingList.add(wfProcessing2);
    
        List<String> erIdList = mgrSpy.getIdsFromWProcessingList(wfProcessingList);
        
        assertEquals(2, erIdList.size());
        assertEquals(requestId1, erIdList.get(0));
        assertEquals(requestId2, erIdList.get(1));
    }
    
    @Test
    public void getIdsFromWProcessingListTestEmpty() {
        ArrayList<WorkflowProcessing> wfProcessingList = new ArrayList<>();
        
        List<String> erIdList = mgrSpy.getIdsFromWProcessingList(wfProcessingList);
        
        assertEquals(0, erIdList.size());
    }
    
    @Test
    public void getRequestsSubmittedByMeTestOneNotComplete() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        boolean isCompleted = false;
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        EquipmentRequest request2 = buildRequest(requestId2, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        requestIdsFound.add(requestId1);
        requestIdsFound.add(requestId2);
    
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
    
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.CANCELLED.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review2);
        wfProcessing2.levels.add(level2);
    
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
    
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
    
        when(equipmentRequestDao.findBySubmitterNodeAndProfile(anyString(), anyString())).thenReturn(erList);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        doCallRealMethod().when(mgrSpy).buildRequestTableFromRequestData(erList,isCompleted, false);
        when(request1.getId()).thenCallRealMethod();
        when(request2.getId()).thenCallRealMethod();
        when(wfpMgr.getByRequestIds(requestIdsFound)).thenReturn(wfProcessingFound);
        
        List<RequestTable> result = mgrSpy.getRequestsSubmittedByMe(isCompleted);
    
        verify(equipmentRequestDao).findBySubmitterNodeAndProfile(anyString(), anyString());
        verify(mgrSpy, times(2)).getCurrentUser();
        verify(mgrSpy).getIdsFromRequestList(erList);
        verify(mgrSpy).buildRequestTableFromRequestData(erList, isCompleted, false);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(request1, times(3)).getId();
        verify(request2, times(3)).getId();
        verify(wfpMgr).getByRequestIds(requestIdsFound);
    
        assertEquals(1, result.size());
    }
    
    @Test
    public void getRequestsSubmittedByMeTestOneComplete() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        boolean isCompleted = true;
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        EquipmentRequest request2 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        requestIdsFound.add(requestId1);
        requestIdsFound.add(requestId2);
        
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.CANCELLED.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        when(equipmentRequestDao.findBySubmitterNodeAndProfile(anyString(), anyString())).thenReturn(erList);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        doCallRealMethod().when(mgrSpy).getIdsFromRequestList(erList);
        doCallRealMethod().when(mgrSpy).buildRequestTableFromRequestData(erList, isCompleted, false);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        when(request1.getId()).thenReturn(requestId1);
        when(request2.getId()).thenReturn(requestId2);
        when(wfpMgr.getByRequestIds(requestIdsFound)).thenReturn(wfProcessingFound);
        
        List<RequestTable> result = mgrSpy.getRequestsSubmittedByMe(isCompleted);
        
        verify(equipmentRequestDao).findBySubmitterNodeAndProfile(anyString(), anyString());
        verify(mgrSpy, times(2)).getCurrentUser();
        verify(mgrSpy).getIdsFromRequestList(erList);
        verify(mgrSpy).buildRequestTableFromRequestData(erList, isCompleted, false);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(request1).getId();
        verify(request2).getId();
        verify(wfpMgr).getByRequestIds(requestIdsFound);
        
        assertEquals(1, result.size());
    }
    
    @Test
    public void getRequestsSubmittedByMyOrgTestComplete() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        boolean isCompleted = true;
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        EquipmentRequest request2 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
    
        ArrayList<String> requestIdsFound = new ArrayList<>();
        requestIdsFound.add(requestId1);
        requestIdsFound.add(requestId2);
    
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
    
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.CANCELLED.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
    
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
    
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
    
        when(equipmentRequestDao.findBySubmitterNode(currentOrgId)).thenReturn(erList);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        doCallRealMethod().when(mgrSpy).getIdsFromRequestList(erList);
        doCallRealMethod().when(mgrSpy).buildRequestTableFromRequestData(erList, isCompleted, false);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        when(request1.getId()).thenReturn(requestId1);
        when(request2.getId()).thenReturn(requestId2);
        when(wfpMgr.getByRequestIds(requestIdsFound)).thenReturn(wfProcessingFound);
    
        List<RequestTable> results = mgrSpy.getRequestsSubmittedByMyOrg(isCompleted);
        
        assertEquals(1, results.size());
        verify(equipmentRequestDao).findBySubmitterNode(anyString());
        verify(mgrSpy).getCurrentUser();
        verify(mgrSpy).getIdsFromRequestList(erList);
        verify(mgrSpy).buildRequestTableFromRequestData(erList, isCompleted, false);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(request1).getId();
        verify(request2).getId();
        verify(wfpMgr).getByRequestIds(requestIdsFound);
    }
    
    @Test
    public void getRequestsSubmittedByMyOrgTestNotComplete() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        boolean isCompleted = false;
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        EquipmentRequest request2 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        requestIdsFound.add(requestId1);
        requestIdsFound.add(requestId2);
        
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.CANCELLED.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        when(equipmentRequestDao.findBySubmitterNode(currentOrgId)).thenReturn(erList);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        doCallRealMethod().when(mgrSpy).getIdsFromRequestList(erList);
        doCallRealMethod().when(mgrSpy).buildRequestTableFromRequestData(erList, isCompleted, false);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        when(request1.getId()).thenReturn(requestId1);
        when(request2.getId()).thenReturn(requestId2);
        when(wfpMgr.getByRequestIds(requestIdsFound)).thenReturn(wfProcessingFound);
        
        List<RequestTable> results = mgrSpy.getRequestsSubmittedByMyOrg(isCompleted);
        
        assertEquals(1, results.size());
        verify(equipmentRequestDao).findBySubmitterNode(anyString());
        verify(mgrSpy).getCurrentUser();
        verify(mgrSpy).getIdsFromRequestList(erList);
        verify(mgrSpy).buildRequestTableFromRequestData(erList, isCompleted, false);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(request1, times(3)).getId();
        verify(request2, times(3)).getId();
        verify(wfpMgr).getByRequestIds(requestIdsFound);
    }
    
    @Test
    public void getRequestsSubmittedByMyOrgTestNotCompleteNoResults() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        boolean isCompleted = false;
        
        ArrayList<EquipmentRequest> erList = new ArrayList<>();

        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        when(equipmentRequestDao.findBySubmitterNode(currentOrgId)).thenReturn(erList);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        
        List<RequestTable> results = mgrSpy.getRequestsSubmittedByMyOrg(isCompleted);
        
        assertEquals(0, results.size());
        verify(equipmentRequestDao).findBySubmitterNode(anyString());
    }
    
    @Test
    public void getRequestsSubmittedByMyOrgTestCompleteNoResults() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        boolean isCompleted = true;
        
        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        when(equipmentRequestDao.findBySubmitterNode(currentOrgId)).thenReturn(erList);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        
        List<RequestTable> results = mgrSpy.getRequestsSubmittedByMyOrg(isCompleted);
        
        assertEquals(0, results.size());
        verify(equipmentRequestDao).findBySubmitterNode(anyString());
    }
    
    @Test
    public void getRequestsReviewedBelowTestComplete() throws ParseException {
        String belowOrgId1 = "57800ed6768bbb531eecf248";
        String belowOrgId2 = "57800ed6768bbb531eecf246";
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        boolean isCompleted = true;
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        
        ArrayList<String> orgIdList = new ArrayList<>();
        orgIdList.add(belowOrgId1);
        orgIdList.add(belowOrgId2);

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        EquipmentRequest request2 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
    
        ArrayList<String> requestIdsFound = new ArrayList<>();
        requestIdsFound.add(requestId1);
        requestIdsFound.add(requestId2);
    
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
    
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
    
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
    
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
    
        when(equipmentRequestDao.findByIds(requestIdsFound)).thenReturn(erList);
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(orgIdList, isCompleted)).thenReturn(wfProcessingFound);
        doReturn(requestIdsFound).when(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        when(request1.getId()).thenReturn(requestId1);
        when(request2.getId()).thenReturn(requestId2);
    
        List<RequestTable> results = mgrSpy.getRequestsReviewedBelow(orgIdList, isCompleted);
    
        verify(equipmentRequestDao).findByIds(requestIdsFound);
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(request1, times(3)).getId();
        verify(request2, times(3)).getId();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(orgIdList, isCompleted);
        assertEquals(2, results.size());
    }
    
    @Test
    public void getRequestsReviewedBelowTestNotComplete() throws ParseException {
        String belowOrgId1 = "57800ed6768bbb531eecf248";
        String belowOrgId2 = "57800ed6768bbb531eecf246";
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        boolean isCompleted = false;
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        
        ArrayList<String> orgIdList = new ArrayList<>();
        orgIdList.add(belowOrgId1);
        orgIdList.add(belowOrgId2);

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        EquipmentRequest request2 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        requestIdsFound.add(requestId1);
        requestIdsFound.add(requestId2);
        
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.CANCELLED.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.CANCELLED.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        when(equipmentRequestDao.findByIds(requestIdsFound)).thenReturn(erList);
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(orgIdList, isCompleted)).thenReturn(wfProcessingFound);
        doReturn(requestIdsFound).when(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        when(request1.getId()).thenReturn(requestId1);
        when(request2.getId()).thenReturn(requestId2);
        
        List<RequestTable> results = mgrSpy.getRequestsReviewedBelow(orgIdList, isCompleted);
        
        verify(equipmentRequestDao).findByIds(requestIdsFound);
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(request1, times(3)).getId();
        verify(request2, times(3)).getId();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(orgIdList, isCompleted);
        assertEquals(2, results.size());
    }
    
    @Test
    public void getRequestsReviewedBelowTestCompleteNoResults() throws ParseException {
        String belowOrgId1 = "57800ed6768bbb531eecf248";
        String belowOrgId2 = "57800ed6768bbb531eecf246";
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        boolean isCompleted = true;
        String submittedDate = "10/01/2017  19:46:21";
        
        ArrayList<String> orgIdList = new ArrayList<>();
        orgIdList.add(belowOrgId1);
        orgIdList.add(belowOrgId2);
        
        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        when(equipmentRequestDao.findByIds(requestIdsFound)).thenReturn(erList);
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(orgIdList, isCompleted)).thenReturn(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        
        List<RequestTable> results = mgrSpy.getRequestsReviewedBelow(orgIdList, isCompleted);
        
        verify(equipmentRequestDao).findByIds(requestIdsFound);
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(orgIdList, isCompleted);
        assertEquals(0, results.size());
    }
    
    @Test
    public void getRequestsReviewedBelowTestNotCompleteNoResults() throws ParseException {
        String belowOrgId1 = "57800ed6768bbb531eecf248";
        String belowOrgId2 = "57800ed6768bbb531eecf246";
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        boolean isCompleted = false;
        String submittedDate = "10/01/2017  19:46:21";
        
        ArrayList<String> orgIdList = new ArrayList<>();
        orgIdList.add(belowOrgId1);
        orgIdList.add(belowOrgId2);
        
        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        when(equipmentRequestDao.findByIds(requestIdsFound)).thenReturn(erList);
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(orgIdList, isCompleted)).thenReturn(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        
        List<RequestTable> results = mgrSpy.getRequestsReviewedBelow(orgIdList, isCompleted);
        
        verify(equipmentRequestDao).findByIds(requestIdsFound);
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(orgIdList, isCompleted);
        assertEquals(0, results.size());
    }
    
    @Test
    public void getRequestsReviewedHereTestCompleted() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        boolean isCompleted = true;
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        EquipmentRequest request2 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
    
        ArrayList<String> requestIdsFound = new ArrayList<>();
        requestIdsFound.add(requestId1);
        requestIdsFound.add(requestId2);
    
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
    
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
    
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
    
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
    
        when(equipmentRequestDao.findByIds(requestIdsFound)).thenReturn(erList);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(currentOrgId, isCompleted)).thenReturn(wfProcessingFound);
        doReturn(requestIdsFound).when(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        when(request1.getId()).thenReturn(requestId1);
        when(request2.getId()).thenReturn(requestId2);
    
        List<RequestTable> results = mgrSpy.getRequestsReviewedHere(isCompleted);
    
        verify(equipmentRequestDao).findByIds(requestIdsFound);
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(request1, times(3)).getId();
        verify(request2, times(3)).getId();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(currentOrgId, isCompleted);
        assertEquals(2, results.size());
    }

    @Test
    public void getRequestsReviewedHereTestNotCompleted() throws ParseException {
        String id = "123";
        currentUserBtRef.currentOrgId = id;
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        List<WorkflowProcessing> workflowProcessingFound = new ArrayList<>();
        boolean isCompleted = false;
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(id, isCompleted)).thenReturn(workflowProcessingFound);

        mgrSpy.getRequestsReviewedHere(isCompleted);

        verify(mgrSpy).getCurrentUser();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(id, isCompleted);
        verify(mgrSpy).buildRequestTableFromWfpData(workflowProcessingFound);

    }
    
    @Test
    public void getRequestsReviewedHereTestCompleteNoResults() {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        boolean isCompleted = true;
        String submittedDate = "10/01/2017  19:46:21";
        
        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        when(equipmentRequestDao.findByIds(requestIdsFound)).thenReturn(erList);
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(currentOrgId, isCompleted)).thenReturn(wfProcessingFound);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        doCallRealMethod().when(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        
        List<RequestTable> results = mgrSpy.getRequestsReviewedHere(isCompleted);
        
        verify(equipmentRequestDao).findByIds(requestIdsFound);
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(currentOrgId, isCompleted);
        assertEquals(0, results.size());
    }
    
    @Test
    public void getRequestsReviewedHereTestNotCompleteNoResults() {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        boolean isCompleted = false;
        String submittedDate = "10/01/2017  19:46:21";
        
        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        when(equipmentRequestDao.findByIds(requestIdsFound)).thenReturn(erList);
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(currentOrgId, isCompleted)).thenReturn(wfProcessingFound);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        doCallRealMethod().when(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        
        List<RequestTable> results = mgrSpy.getRequestsReviewedHere(isCompleted);
        
        verify(equipmentRequestDao).findByIds(requestIdsFound);
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(currentOrgId, isCompleted);
        assertEquals(0, results.size());
    }
    
    @Test
    public void getRequestsReviewedAboveTestCompleted() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        boolean isCompleted = true;
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        EquipmentRequest request2 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
    
        ArrayList<String> requestIdsFound = new ArrayList<>();
        requestIdsFound.add(requestId1);
        requestIdsFound.add(requestId2);
    
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
    
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.id = currentOrgId;
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
    
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
    
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
    
        when(equipmentRequestDao.findByIds(requestIdsFound)).thenReturn(erList);
        when(wfpMgr.findForcedUpByNodeId(currentOrgId, isCompleted)).thenReturn(wfProcessingFound);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        doReturn(requestIdsFound).when(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).buildRequestTableFromWfpData(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        when(request1.getId()).thenReturn(requestId1);
        when(request2.getId()).thenReturn(requestId2);
    
        List<RequestTable> results = mgrSpy.getRequestsReviewedAbove(isCompleted);
    
        verify(equipmentRequestDao).findByIds(requestIdsFound);
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(request1, times(3)).getId();
        verify(request2, times(3)).getId();
        verify(wfpMgr).findForcedUpByNodeId(currentOrgId, isCompleted);
        assertEquals(2, results.size());
    }
    
    @Test
    public void getRequestsReviewedAboveTestNotCompleted() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        boolean isCompleted = false;
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        EquipmentRequest request2 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        requestIdsFound.add(requestId1);
        requestIdsFound.add(requestId2);
        
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.id = currentOrgId;
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        when(equipmentRequestDao.findByIds(requestIdsFound)).thenReturn(erList);
        when(wfpMgr.findForcedUpByNodeId(currentOrgId, isCompleted)).thenReturn(wfProcessingFound);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        doReturn(requestIdsFound).when(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).buildRequestTableFromWfpData(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        when(request1.getId()).thenReturn(requestId1);
        when(request2.getId()).thenReturn(requestId2);
        
        List<RequestTable> results = mgrSpy.getRequestsReviewedAbove(isCompleted);
        
        verify(equipmentRequestDao).findByIds(requestIdsFound);
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(request1, times(3)).getId();
        verify(request2, times(3)).getId();
        verify(wfpMgr).findForcedUpByNodeId(currentOrgId, isCompleted);
        assertEquals(2, results.size());
    }
    
    @Test
    public void getRequestsReviewedAboveTestCompletedNoResult() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        boolean isCompleted = true;
        String submittedDate = "10/01/2017  19:46:21";
        
        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        when(equipmentRequestDao.findByIds(requestIdsFound)).thenReturn(erList);
        when(wfpMgr.findForcedUpByNodeId(currentOrgId, isCompleted)).thenReturn(wfProcessingFound);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        doReturn(requestIdsFound).when(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).buildRequestTableFromWfpData(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        
        List<RequestTable> results = mgrSpy.getRequestsReviewedAbove(isCompleted);
        
        verify(equipmentRequestDao).findByIds(requestIdsFound);
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(wfpMgr).findForcedUpByNodeId(currentOrgId, isCompleted);
        assertEquals(0, results.size());
    }
    
    @Test
    public void getRequestsReviewedAboveTestNotCompletedNoResult() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        boolean isCompleted = false;
        String submittedDate = "10/01/2017  19:46:21";
        
        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        
        ArrayList<String> requestIdsFound = new ArrayList<>();
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        when(equipmentRequestDao.findByIds(requestIdsFound)).thenReturn(erList);
        when(wfpMgr.findForcedUpByNodeId(currentOrgId, isCompleted)).thenReturn(wfProcessingFound);
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        doReturn(requestIdsFound).when(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).buildRequestTableFromWfpData(wfProcessingFound);
        doCallRealMethod().when(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        doCallRealMethod().when(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        
        List<RequestTable> results = mgrSpy.getRequestsReviewedAbove(isCompleted);
        
        verify(equipmentRequestDao).findByIds(requestIdsFound);
        verify(mgrSpy).getIdsFromWProcessingList(wfProcessingFound);
        verify(mgrSpy).mapRequestData(any(Map.class), any(List.class));
        verify(mgrSpy).mapWFProcessingData(any(Map.class), any(List.class));
        verify(wfpMgr).findForcedUpByNodeId(currentOrgId, isCompleted);
        assertEquals(0, results.size());
    }
    
    @Test
    public void getRequestReviewStatusTestUnassigned1() {
        String currentOrgId = "57800ed6768bbb531eece248";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgTypeName1 = "Reviewer Org Type";

        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.REWORK.toString();
        level1.reviews.add(review2);
    
        String status = mgrSpy.getRequestReviewStatus(level1);
        
        assertEquals("Unassigned", status);
    }
    
    @Test
    public void getRequestReviewStatusTestUnassigned2() {
        String currentOrgId = "57800ed6768bbb531eece248";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.RECALLED.toString();
        level1.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.REWORK.toString();
        level1.reviews.add(review2);
        
        String status = mgrSpy.getRequestReviewStatus(level1);
        
        assertEquals("Unassigned", status);
    }
    
    @Test
    public void getRequestReviewStatusTestHold() {
        String currentOrgId = "57800ed6768bbb531eece248";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.HOLD.toString();
        level1.reviews.add(review2);
        
        String status = mgrSpy.getRequestReviewStatus(level1);
        
        assertEquals("Hold", status);
    }
    
    @Test
    public void getRequestReviewStatusTestPending1() {
        String currentOrgId = "57800ed6768bbb531eece248";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.SUBMITTED.toString();
        level1.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.PENDING.toString();
        level1.reviews.add(review2);
        
        String status = mgrSpy.getRequestReviewStatus(level1);
        
        assertEquals("Pending", status);
    }
    
    @Test
    public void getRequestReviewStatusTestPending2() {
        String currentOrgId = "57800ed6768bbb531eece248";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.SKIPPED.toString();
        level1.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.REWORK.toString();
        level1.reviews.add(review2);
        
        String status = mgrSpy.getRequestReviewStatus(level1);
        
        assertEquals("Pending", status);
    }
    
    @Test
    public void getRequestReviewStatusTestCompleted() {
        String currentOrgId = "57800ed6768bbb531eece248";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.SKIPPED.toString();
        level1.reviews.add(review1);
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.SUBMITTED.toString();
        level1.reviews.add(review2);
        
        String status = mgrSpy.getRequestReviewStatus(level1);
        
        assertEquals("Completed", status);
    }
    
    @Test
    public void getRequestSubmitterNameTest() {
        String currentOrgId = "57800ed6768bbb531eece248";
        String requestId1 = "57800ed6768bbb531eecd248";
        String submittedByOrg = "Submitted By";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);
    
        String submitterName = mgrSpy.getRequestSubmitterName(request1);
        
        assertEquals(submitterFirstName + " " + submitterLastName, submitterName);
    }
    
    @Test
    public void mapRequestDataTest() {
        String currentOrgId = "57800ed6768bbb531eece248";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String submittedByOrg = "Submitted By";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        EquipmentRequest request2 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        erList.add(request1);
        erList.add(request2);
    
        Map<String, RequestTable> requestTableMap = new HashMap<>();
    
        when(request1.getId()).thenReturn(requestId1);
        when(request2.getId()).thenReturn(requestId2);
    
        mgrSpy.mapRequestData(requestTableMap, erList);
        
        assertEquals(erList.size(), requestTableMap.size());
    }
    
    @Test
    public void mapRequestDataTestNoInput() {
        ArrayList<EquipmentRequest> erList = new ArrayList<>();
        Map<String, RequestTable> requestTableMap = new HashMap<>();

        mgrSpy.mapRequestData(requestTableMap, erList);
        
        assertEquals(erList.size(), requestTableMap.size());
    }
    
    @Test
    public void mapWFProcessingDataTest() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        boolean isCompleted = false;
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
    
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
    
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.id = currentOrgId;
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
    
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
    
        Map<String, RequestTable> requestTableMap = new HashMap<>();
    
        mgrSpy.mapWFProcessingData(requestTableMap, wfProcessingFound);
        
        assertEquals(2, requestTableMap.size());
    }
    
    @Test
    public void mapWFProcessingDataTestNoInput() throws ParseException {
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        Map<String, RequestTable> requestTableMap = new HashMap<>();
        
        mgrSpy.mapWFProcessingData(requestTableMap, wfProcessingFound);
        
        assertEquals(0, requestTableMap.size());
    }
    
    @Test
    public void getRequestsRequiringMyActionTestRework() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String roleRefIdOther = "57800ed6768bbb531eebe244";
        String roleRefIdNotForUser = "57800ed6768bbb531eebe245";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
    
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
    
        ArrayList<RoleRef> roleRefs = new ArrayList<>();
        RoleRef roleRefRequestor = new RoleRef();
        roleRefRequestor.name = "Requester Role";
        roleRefRequestor.isActive = true;
        roleRefRequestor.id = REQUESTOR_ROLE_REF;
        RoleRef roleRefOther = new RoleRef();
        roleRefOther.name = "Other";
        roleRefOther.isActive = true;
        roleRefOther.id = roleRefIdOther;
        roleRefs.add(roleRefRequestor);
        roleRefs.add(roleRefOther);
    
        RoleRef roleRefNotForUser = new RoleRef();  // Not added to roleRefs!!
        roleRefNotForUser.name = "Some Other Role";
        roleRefNotForUser.isActive = true;
        roleRefNotForUser.id = roleRefIdNotForUser;

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);
    
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.currentOwnerRole = roleRefIdNotForUser;
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
    
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.REWORK.toString();
        wfProcessing2.currentOwnerRole = roleRefIdNotForUser;
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.id = currentOrgId;
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
    
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
    
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false)).thenReturn(wfProcessingFound);
        when(equipmentRequestDao.findById(wfProcessing2.requestId)).thenReturn(request1);
    
        List<RequestTable> results = mgrSpy.getRequestsRequiringMyAction(roleRefs);
        
        verify(mgrSpy).getCurrentUser();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false);
        verify(equipmentRequestDao).findById(wfProcessing2.requestId);
        assertNotNull(results);
        assertEquals(1, results.size());
    }
    
    @Test
    public void getRequestsRequiringMyActionTestActive() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String roleRefIdOther = "57800ed6768bbb531eebe244";
        String roleRefIdNotForUser = "57800ed6768bbb531eebe245";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        ArrayList<RoleRef> roleRefs = new ArrayList<>();
        RoleRef roleRefRequestor = new RoleRef();
        roleRefRequestor.name = "Requester Role";
        roleRefRequestor.isActive = true;
        roleRefRequestor.id = REQUESTOR_ROLE_REF;
        RoleRef roleRefOther = new RoleRef();
        roleRefOther.name = "Other";
        roleRefOther.isActive = true;
        roleRefOther.id = roleRefIdOther;
        roleRefs.add(roleRefRequestor);
        roleRefs.add(roleRefOther);
        
        RoleRef roleRefNotForUser = new RoleRef();  // Not added to roleRefs!!
        roleRefNotForUser.name = "Some Other Role";
        roleRefNotForUser.isActive = true;
        roleRefNotForUser.id = roleRefIdNotForUser;

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);
        
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.currentOwnerRole = roleRefIdOther;
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.ACTIVE.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.FORCEDUP.toString();
        wfProcessing2.currentOwnerRole = roleRefIdOther;
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.status = EWorkflowLevelStatus.SKIPPED.toString();
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.id = currentOrgId;
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false)).thenReturn(wfProcessingFound);
        when(equipmentRequestDao.findById(wfProcessing1.requestId)).thenReturn(request1);
        
        List<RequestTable> results = mgrSpy.getRequestsRequiringMyAction(roleRefs);
        
        verify(mgrSpy).getCurrentUser();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false);
        verify(equipmentRequestDao).findById(wfProcessing1.requestId);
        assertNotNull(results);
        assertEquals(1, results.size());
    }
    
    @Test
    public void getRequestsRequiringMyActionTestHold() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String roleRefIdOther = "57800ed6768bbb531eebe244";
        String roleRefIdNotForUser = "57800ed6768bbb531eebe245";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        ArrayList<RoleRef> roleRefs = new ArrayList<>();
        RoleRef roleRefRequestor = new RoleRef();
        roleRefRequestor.name = "Requester Role";
        roleRefRequestor.isActive = true;
        roleRefRequestor.id = REQUESTOR_ROLE_REF;
        RoleRef roleRefOther = new RoleRef();
        roleRefOther.name = "Other";
        roleRefOther.isActive = true;
        roleRefOther.id = roleRefIdOther;
        roleRefs.add(roleRefRequestor);
        roleRefs.add(roleRefOther);
        
        RoleRef roleRefNotForUser = new RoleRef();  // Not added to roleRefs!!
        roleRefNotForUser.name = "Some Other Role";
        roleRefNotForUser.isActive = true;
        roleRefNotForUser.id = roleRefIdNotForUser;

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);
        
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.currentOwnerRole = roleRefIdOther;
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.HOLD.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.NEW.toString();
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.FORCEDUP.toString();
        wfProcessing2.currentOwnerRole = roleRefIdOther;
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.status = EWorkflowLevelStatus.SKIPPED.toString();
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.id = currentOrgId;
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false)).thenReturn(wfProcessingFound);
        when(equipmentRequestDao.findById(wfProcessing1.requestId)).thenReturn(request1);
        
        List<RequestTable> results = mgrSpy.getRequestsRequiringMyAction(roleRefs);
        
        verify(mgrSpy).getCurrentUser();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false);
        verify(equipmentRequestDao).findById(wfProcessing1.requestId);
        assertNotNull(results);
        assertEquals(1, results.size());
    }
    
    @Test
    public void getRequestsRequiringMyActionTestReviewStatutsPending() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String roleRefIdOther = "57800ed6768bbb531eebe244";
        String roleRefIdNotForUser = "57800ed6768bbb531eebe245";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        ArrayList<RoleRef> roleRefs = new ArrayList<>();
        RoleRef roleRefRequestor = new RoleRef();
        roleRefRequestor.name = "Requester Role";
        roleRefRequestor.isActive = true;
        roleRefRequestor.id = REQUESTOR_ROLE_REF;
        RoleRef roleRefOther = new RoleRef();
        roleRefOther.name = "Other";
        roleRefOther.isActive = true;
        roleRefOther.id = roleRefIdOther;
        roleRefs.add(roleRefRequestor);
        roleRefs.add(roleRefOther);
        
        RoleRef roleRefNotForUser = new RoleRef();  // Not added to roleRefs!!
        roleRefNotForUser.name = "Some Other Role";
        roleRefNotForUser.isActive = true;
        roleRefNotForUser.id = roleRefIdNotForUser;

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);
        
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.currentOwnerRole = roleRefIdOther;
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.PENDING.toString();
        review1.selectedUserId = currerntProfileId;     //  Is this the right thing for this?
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.FORCEDUP.toString();
        wfProcessing2.currentOwnerRole = roleRefIdOther;
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.status = EWorkflowLevelStatus.SKIPPED.toString();
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.id = currentOrgId;
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false)).thenReturn(wfProcessingFound);
        when(equipmentRequestDao.findById(wfProcessing1.requestId)).thenReturn(request1);
        
        List<RequestTable> results = mgrSpy.getRequestsRequiringMyAction(roleRefs);
        
        verify(mgrSpy, times(2)).getCurrentUser();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false);
        verify(equipmentRequestDao).findById(wfProcessing1.requestId);
        assertNotNull(results);
        assertEquals(1, results.size());
    }

    private EquipmentRequest buildRequest(String id, String submitterFirstName, String submitterLastName, String currentOrgId, String submittedByOrg) {
        EquipmentRequest request = mock(EquipmentRequest.class);
        request._id = new ObjectId(id);
        request.requestInformation = new RequestInformation();
        request.requestInformation.equipment = new RequestedEquipment();
        request.requestInformation.submitter = new Submitter();
        request.requestInformation.submitter.firstName = submitterFirstName;
        request.requestInformation.submitter.lastName = submitterLastName;
        request.requestInformation.submitter.nodeRef = new OrganizationRef();
        request.requestInformation.submitter.nodeRef.id = currentOrgId;
        request.requestInformation.submitter.nodeRef.name = submittedByOrg;
        return request;
    }

    @Test
    public void getRequestsRequiringMyActionTestReviewStatutsRework() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String roleRefIdOther = "57800ed6768bbb531eebe244";
        String roleRefIdNotForUser = "57800ed6768bbb531eebe245";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        ArrayList<RoleRef> roleRefs = new ArrayList<>();
        RoleRef roleRefRequestor = new RoleRef();
        roleRefRequestor.name = "Requester Role";
        roleRefRequestor.isActive = true;
        roleRefRequestor.id = REQUESTOR_ROLE_REF;
        RoleRef roleRefOther = new RoleRef();
        roleRefOther.name = "Other";
        roleRefOther.isActive = true;
        roleRefOther.id = roleRefIdOther;
        roleRefs.add(roleRefRequestor);
        roleRefs.add(roleRefOther);
        
        RoleRef roleRefNotForUser = new RoleRef();  // Not added to roleRefs!!
        roleRefNotForUser.name = "Some Other Role";
        roleRefNotForUser.isActive = true;
        roleRefNotForUser.id = roleRefIdNotForUser;

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);

        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.currentOwnerRole = roleRefIdOther;
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.REWORK.toString();
        review1.selectedUserId = currerntProfileId;     //  Is this the right thing for this?
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.FORCEDUP.toString();
        wfProcessing2.currentOwnerRole = roleRefIdOther;
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.status = EWorkflowLevelStatus.SKIPPED.toString();
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.id = currentOrgId;
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false)).thenReturn(wfProcessingFound);
        when(equipmentRequestDao.findById(wfProcessing1.requestId)).thenReturn(request1);
        
        List<RequestTable> results = mgrSpy.getRequestsRequiringMyAction(roleRefs);
        
        verify(mgrSpy, times(2)).getCurrentUser();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false);
        verify(equipmentRequestDao).findById(wfProcessing1.requestId);
        assertNotNull(results);
        assertEquals(1, results.size());
    }
    
    @Test
    public void getRequestsRequiringMyActionTestReviewStatutsHold() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String notCurrentProfileId = "57800ed6768bbb531eebd247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String roleRefIdOther = "57800ed6768bbb531eebe244";
        String roleRefIdNotForUser = "57800ed6768bbb531eebe245";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        ArrayList<RoleRef> roleRefs = new ArrayList<>();
        RoleRef roleRefRequestor = new RoleRef();
        roleRefRequestor.name = "Requester Role";
        roleRefRequestor.isActive = true;
        roleRefRequestor.id = REQUESTOR_ROLE_REF;
        RoleRef roleRefOther = new RoleRef();
        roleRefOther.name = "Other";
        roleRefOther.isActive = true;
        roleRefOther.id = roleRefIdOther;
        roleRefs.add(roleRefRequestor);
        roleRefs.add(roleRefOther);
        
        RoleRef roleRefNotForUser = new RoleRef();  // Not added to roleRefs!!
        roleRefNotForUser.name = "Some Other Role";
        roleRefNotForUser.isActive = true;
        roleRefNotForUser.id = roleRefIdNotForUser;

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);
        
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.currentOwnerRole = roleRefIdOther;
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.HOLD.toString();
        review1.roleId = roleRefIdOther;
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.FORCEDUP.toString();
        wfProcessing2.currentOwnerRole = roleRefIdOther;
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.status = EWorkflowLevelStatus.SKIPPED.toString();
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.id = currentOrgId;
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false)).thenReturn(wfProcessingFound);
        when(equipmentRequestDao.findById(wfProcessing1.requestId)).thenReturn(request1);
        
        List<RequestTable> results = mgrSpy.getRequestsRequiringMyAction(roleRefs);
        
        verify(mgrSpy).getCurrentUser();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false);
        verify(equipmentRequestDao).findById(wfProcessing1.requestId);
        assertNotNull(results);
        assertEquals(1, results.size());
    }
    
    @Test
    public void getRequestsRequiringMyActionTestOtherUserReviewStatutsPending() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String notCurrentProfileId = "57800ed6768bbb531eebd247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String roleRefIdOther = "57800ed6768bbb531eebe244";
        String roleRefIdNotForUser = "57800ed6768bbb531eebe245";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        ArrayList<RoleRef> roleRefs = new ArrayList<>();
        RoleRef roleRefRequestor = new RoleRef();
        roleRefRequestor.name = "Requester Role";
        roleRefRequestor.isActive = true;
        roleRefRequestor.id = REQUESTOR_ROLE_REF;
        RoleRef roleRefOther = new RoleRef();
        roleRefOther.name = "Other";
        roleRefOther.isActive = true;
        roleRefOther.id = roleRefIdOther;
        roleRefs.add(roleRefRequestor);
        roleRefs.add(roleRefOther);
        
        RoleRef roleRefNotForUser = new RoleRef();  // Not added to roleRefs!!
        roleRefNotForUser.name = "Some Other Role";
        roleRefNotForUser.isActive = true;
        roleRefNotForUser.id = roleRefIdNotForUser;

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);
        
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.currentOwnerRole = roleRefIdOther;
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.PENDING.toString();
        review1.roleId = roleRefIdOther;
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.FORCEDUP.toString();
        wfProcessing2.currentOwnerRole = roleRefIdOther;
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.status = EWorkflowLevelStatus.SKIPPED.toString();
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.id = currentOrgId;
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false)).thenReturn(wfProcessingFound);
        when(equipmentRequestDao.findById(wfProcessing1.requestId)).thenReturn(request1);
        
        List<RequestTable> results = mgrSpy.getRequestsRequiringMyAction(roleRefs);
        
        verify(mgrSpy).getCurrentUser();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false);
        verify(equipmentRequestDao).findById(wfProcessing1.requestId);
        assertNotNull(results);
        assertEquals(1, results.size());
    }
    
    @Test
    public void getRequestsRequiringMyActionTestOtherUserReviewStatutsRework() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String notCurrentProfileId = "57800ed6768bbb531eebd247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String roleRefIdOther = "57800ed6768bbb531eebe244";
        String roleRefIdNotForUser = "57800ed6768bbb531eebe245";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        ArrayList<RoleRef> roleRefs = new ArrayList<>();
        RoleRef roleRefRequestor = new RoleRef();
        roleRefRequestor.name = "Requester Role";
        roleRefRequestor.isActive = true;
        roleRefRequestor.id = REQUESTOR_ROLE_REF;
        RoleRef roleRefOther = new RoleRef();
        roleRefOther.name = "Other";
        roleRefOther.isActive = true;
        roleRefOther.id = roleRefIdOther;
        roleRefs.add(roleRefRequestor);
        roleRefs.add(roleRefOther);
        
        RoleRef roleRefNotForUser = new RoleRef();  // Not added to roleRefs!!
        roleRefNotForUser.name = "Some Other Role";
        roleRefNotForUser.isActive = true;
        roleRefNotForUser.id = roleRefIdNotForUser;

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);
        
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.currentOwnerRole = roleRefIdOther;
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.REWORK.toString();
        review1.roleId = roleRefIdOther;
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.FORCEDUP.toString();
        wfProcessing2.currentOwnerRole = roleRefIdOther;
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.status = EWorkflowLevelStatus.SKIPPED.toString();
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.id = currentOrgId;
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false)).thenReturn(wfProcessingFound);
        when(equipmentRequestDao.findById(wfProcessing1.requestId)).thenReturn(request1);
        
        List<RequestTable> results = mgrSpy.getRequestsRequiringMyAction(roleRefs);
        
        verify(mgrSpy).getCurrentUser();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false);
        verify(equipmentRequestDao).findById(wfProcessing1.requestId);
        assertNotNull(results);
        assertEquals(1, results.size());
    }
    
    @Test
    public void getRequestsRequiringMyActionTestOtherUserReviewStatutsHold() throws ParseException {
        String currentOrgId = "57800ed6768bbb531eece248";
        String currerntProfileId = "57800ed6768bbb531eece247";
        String notCurrentProfileId = "57800ed6768bbb531eebd247";
        String requestId1 = "57800ed6768bbb531eecd248";
        String requestId2 = "57800ed6768bbb531eecd249";
        String roleRefIdOther = "57800ed6768bbb531eebe244";
        String roleRefIdNotForUser = "57800ed6768bbb531eebe245";
        int currentLevelId = 1;
        String reviewerOrgName1 = "Reviewer Org Name";
        String reviewerOrgName2 = "Reviewer Org Name 2";
        String reviewerOrgTypeName1 = "Reviewer Org Type";
        String reviewerOrgTypeName2 = "Reviewer Org Type 2";
        String submittedByOrg = "Submitted By";
        String submittedDate = "10/01/2017  19:46:21";
        String submitterFirstName = "Bullwinkle";
        String submitterLastName = "Moose";
        Date submissionDate = DateUtil.convertStrToDate(submittedDate);
        Date updatedDate = new Date();
        
        currentUserBtRef.currentOrgId = currentOrgId;
        currentUserBtRef.id = currerntProfileId;
        
        ArrayList<RoleRef> roleRefs = new ArrayList<>();
        RoleRef roleRefRequestor = new RoleRef();
        roleRefRequestor.name = "Requester Role";
        roleRefRequestor.isActive = true;
        roleRefRequestor.id = REQUESTOR_ROLE_REF;
        RoleRef roleRefOther = new RoleRef();
        roleRefOther.name = "Other";
        roleRefOther.isActive = true;
        roleRefOther.id = roleRefIdOther;
        roleRefs.add(roleRefRequestor);
        roleRefs.add(roleRefOther);
        
        RoleRef roleRefNotForUser = new RoleRef();  // Not added to roleRefs!!
        roleRefNotForUser.name = "Some Other Role";
        roleRefNotForUser.isActive = true;
        roleRefNotForUser.id = roleRefIdNotForUser;

        EquipmentRequest request1 = buildRequest(requestId1, submitterFirstName, submitterLastName, currentOrgId, submittedByOrg);
        
        WorkflowProcessing wfProcessing1 = mock(WorkflowProcessing.class);
        wfProcessing1.requestId = requestId1;
        wfProcessing1.currentLevelId = currentLevelId;
        wfProcessing1.updatedDate = updatedDate;
        wfProcessing1.submissionDate = submissionDate;
        wfProcessing1.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        wfProcessing1.currentOwnerRole = roleRefIdOther;
        wfProcessing1.levels = new ArrayList<>();
        WorkflowLevelProcessing level1 = mock(WorkflowLevelProcessing.class);
        level1.levelId = currentLevelId;
        level1.status = EWorkflowLevelStatus.FORCEDUP.toString();
        level1.nodeRef = mock(OrganizationRef.class);
        level1.nodeRef.id = currentOrgId;
        level1.nodeRef.name = reviewerOrgName1;
        level1.nodeTypeRef = mock(OrganizationTypeRef.class);
        level1.nodeTypeRef.name = reviewerOrgTypeName1;
        level1.reviews = new ArrayList<>();
        Review review1 = mock(Review.class);
        review1.reviewStatus = EReviewStatus.HOLD.toString();
        review1.roleId = roleRefIdOther;
        level1.reviews.add(review1);
        wfProcessing1.levels.add(level1);
        
        WorkflowProcessing wfProcessing2 = mock(WorkflowProcessing.class);
        wfProcessing2.requestId = requestId2;
        wfProcessing2.currentLevelId = currentLevelId;
        wfProcessing2.updatedDate = updatedDate;
        wfProcessing2.submissionDate = submissionDate;
        wfProcessing2.currentStatus = EWorkflowLevelStatus.FORCEDUP.toString();
        wfProcessing2.currentOwnerRole = roleRefIdOther;
        wfProcessing2.levels = new ArrayList<>();
        WorkflowLevelProcessing level2 = mock(WorkflowLevelProcessing.class);
        level2.levelId = currentLevelId;
        level2.status = EWorkflowLevelStatus.SKIPPED.toString();
        level2.nodeRef = mock(OrganizationRef.class);
        level2.nodeRef.id = currentOrgId;
        level2.nodeRef.name = reviewerOrgName2;
        level2.nodeTypeRef = mock(OrganizationTypeRef.class);
        level2.nodeTypeRef.name = reviewerOrgTypeName2;
        level2.reviews = new ArrayList<>();
        Review review2 = mock(Review.class);
        review2.reviewStatus = EReviewStatus.NEW.toString();
        level2.reviews.add(review2);
        wfProcessing2.levels.add(level2);
        
        ArrayList<WorkflowProcessing> wfProcessingFound = new ArrayList<>();
        wfProcessingFound.add(wfProcessing1);
        wfProcessingFound.add(wfProcessing2);
        
        doReturn(currentUserBtRef).when(mgrSpy).getCurrentUser();
        when(wfpMgr.getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false)).thenReturn(wfProcessingFound);
        when(equipmentRequestDao.findById(wfProcessing1.requestId)).thenReturn(request1);
        
        List<RequestTable> results = mgrSpy.getRequestsRequiringMyAction(roleRefs);
        
        verify(mgrSpy).getCurrentUser();
        verify(wfpMgr).getWfpByCurrentNodeIdAndCompletion(currentUserBtRef.currentOrgId, false);
        verify(equipmentRequestDao).findById(wfProcessing1.requestId);
        assertNotNull(results);
        assertEquals(1, results.size());
    }
    
    @Test
    public void getEquipmentRequestsTest_MY_REQUESTSTest() {
        String filterId = RequestParameter.MY_REQUESTS;
        Boolean isCompleted = false;
        List<RoleRef> userRole = new ArrayList<>();
        List<String> orgIds = new ArrayList<>();
        String agencyId = "58d0581bdf121dce611b71c9";

        doReturn(null).when(mgrSpy).getRequestsSubmittedByMe(isCompleted);
    
        List<RequestTable> results = mgrSpy.getEquipmentRequests(filterId, isCompleted, userRole, orgIds, agencyId);

        verify(mgrSpy).getRequestsSubmittedByMe(isCompleted);
        assertNull(results);
    }
    
    @Test
    public void getEquipmentRequestsTest_MY_ACTION_REQUIRED() {
        String filterId = RequestParameter.MY_ACTION_REQUIRED;
        boolean isCompleted = false;
        List<RoleRef> userRoles = new ArrayList<>();
        List<RequestTable> requestsFound = new ArrayList<>();
        List<String> orgIds = new ArrayList<>();
        String agencyId = "58d0581bdf121dce611b71c9";
        
        doReturn(requestsFound).when(mgrSpy).getRequestsRequiringMyAction(userRoles);
        
        List<RequestTable> results = mgrSpy.getEquipmentRequests(filterId, isCompleted, userRoles, orgIds, agencyId);
        
        verify(mgrSpy).getRequestsRequiringMyAction(userRoles);
        assertNotNull(results);
        assertEquals(0, results.size());
    }

    @Test
    public void getEquiopmentRequestsTest_MY_ORGS_REQUESTS() {
        String filterId = RequestParameter.MY_ORGS_REQUESTS;
        boolean isCompleted = false;
        List<RoleRef> userRoles = new ArrayList<>();
        List<RequestTable> requestsFound = new ArrayList<>();
        List<String> orgIds = new ArrayList<>();
        String agencyId = "58d0581bdf121dce611b71c9";
    
        doReturn(requestsFound).when(mgrSpy).getRequestsSubmittedByMyOrg(isCompleted);
    
        List<RequestTable> results = mgrSpy.getEquipmentRequests(filterId, isCompleted, userRoles, orgIds, agencyId);
    
        verify(mgrSpy).getRequestsSubmittedByMyOrg(isCompleted);
        assertNotNull(results);
        assertEquals(0, results.size());
    }
    
    @Test
    public void getEquiopmentRequestsTest_REVIEW_MY_ORG() {
        String filterId = RequestParameter.REVIEW_MY_ORG;
        boolean isCompleted = false;
        List<RoleRef> userRoles = new ArrayList<>();
        List<RequestTable> requestsFound = new ArrayList<>();
        List<String> orgIds = new ArrayList<>();
        String agencyId = "58d0581bdf121dce611b71c9";
    
        doReturn(requestsFound).when(mgrSpy).getRequestsReviewedHere(isCompleted);
        
        List<RequestTable> results = mgrSpy.getEquipmentRequests(filterId, isCompleted, userRoles, orgIds, agencyId);
        
        verify(mgrSpy).getRequestsReviewedHere(isCompleted);
        assertNotNull(results);
        assertEquals(0, results.size());
    }
    
    @Test
    public void getEquiopmentRequestsTest_REVIEW_ABOVE_ORGS() {
        String filterId = RequestParameter.REVIEW_ABOVE_ORGS;
        boolean isCompleted = false;
        List<RoleRef> userRoles = new ArrayList<>();
        List<RequestTable> requestsFound = new ArrayList<>();
        List<String> orgIds = new ArrayList<>();
        String agencyId = "58d0581bdf121dce611b71c9";
    
        doReturn(requestsFound).when(mgrSpy).getRequestsReviewedAbove(isCompleted);
        
        List<RequestTable> results = mgrSpy.getEquipmentRequests(filterId, isCompleted, userRoles, orgIds, agencyId);
        
        verify(mgrSpy).getRequestsReviewedAbove(isCompleted);
        assertNotNull(results);
        assertEquals(0, results.size());
    }
    
    @Test
    public void getEquiopmentRequestsTestBoth_REVIEW_ALL() {
        String filterId = RequestParameter.REVIEW_ALL;
        boolean isCompleted = false;
        String requestIdAbove = "57800ed6768bbb531eecd248";
        String requestIdHere = "57800ed6768bbb531eecd249";
        List<String> orgIds = new ArrayList<>();
        String agencyId = "58d0581bdf121dce611b71c9";
    
        RequestTable requestTableAbove = mock(RequestTable.class);
        requestTableAbove.id = requestIdAbove;
    
        RequestTable requestTableHere = mock(RequestTable.class);
        requestTableHere.id = requestIdHere;
        
        List<RoleRef> userRoles = new ArrayList<>();
        List<RequestTable> requestsReviewedAbove = new ArrayList<>();
        requestsReviewedAbove.add(requestTableAbove);
        List<RequestTable> requestsReviewedHere = new ArrayList<>();
        requestsReviewedHere.add(requestTableHere);
        
        doReturn(requestsReviewedAbove).when(mgrSpy).getRequestsReviewedAbove(isCompleted);
        doReturn(requestsReviewedHere).when(mgrSpy).getRequestsReviewedHere(isCompleted);
        
        List<RequestTable> results = mgrSpy.getEquipmentRequests(filterId, isCompleted, userRoles, orgIds, agencyId);
        
        verify(mgrSpy).getRequestsReviewedAbove(isCompleted);
        verify(mgrSpy).getRequestsReviewedHere(isCompleted);
        assertNotNull(results);
        assertEquals(2, results.size());
    }
    
    @Test
    public void getEquiopmentRequestsTestAbove_REVIEW_ALL() {
        String filterId = RequestParameter.REVIEW_ALL;
        boolean isCompleted = false;
        String requestIdAbove = "57800ed6768bbb531eecd248";
        List<String> orgIds = new ArrayList<>();
        String agencyId = "58d0581bdf121dce611b71c9";
    
        RequestTable requestTableAbove = mock(RequestTable.class);
        requestTableAbove.id = requestIdAbove;
        
        List<RoleRef> userRoles = new ArrayList<>();
        List<RequestTable> requestsReviewedAbove = new ArrayList<>();
        requestsReviewedAbove.add(requestTableAbove);
        List<RequestTable> requestsReviewedHere = new ArrayList<>();
        
        doReturn(requestsReviewedAbove).when(mgrSpy).getRequestsReviewedAbove(isCompleted);
        doReturn(requestsReviewedHere).when(mgrSpy).getRequestsReviewedHere(isCompleted);
        
        List<RequestTable> results = mgrSpy.getEquipmentRequests(filterId, isCompleted, userRoles, orgIds, agencyId);
        
        verify(mgrSpy).getRequestsReviewedAbove(isCompleted);
        verify(mgrSpy).getRequestsReviewedHere(isCompleted);
        assertNotNull(results);
        assertEquals(1, results.size());
    }
    
    @Test
    public void getEquiopmentRequestsTestHere_REVIEW_ALL() {
        String filterId = RequestParameter.REVIEW_ALL;
        boolean isCompleted = false;
        String requestIdHere = "57800ed6768bbb531eecd249";
        List<String> orgIds = new ArrayList<>();
        String agencyId = "58d0581bdf121dce611b71c9";
    
        RequestTable requestTableHere = mock(RequestTable.class);
        requestTableHere.id = requestIdHere;
        
        List<RoleRef> userRoles = new ArrayList<>();
        List<RequestTable> requestsReviewedAbove = new ArrayList<>();
        List<RequestTable> requestsReviewedHere = new ArrayList<>();
        requestsReviewedHere.add(requestTableHere);
        
        doReturn(requestsReviewedAbove).when(mgrSpy).getRequestsReviewedAbove(isCompleted);
        doReturn(requestsReviewedHere).when(mgrSpy).getRequestsReviewedHere(isCompleted);
        
        List<RequestTable> results = mgrSpy.getEquipmentRequests(filterId, isCompleted, userRoles, orgIds, agencyId);
        
        verify(mgrSpy).getRequestsReviewedAbove(isCompleted);
        verify(mgrSpy).getRequestsReviewedHere(isCompleted);
        assertNotNull(results);
        assertEquals(1, results.size());
    }
    
    @Test
    public void getEquiopmentRequestsTestNone_REVIEW_ALL() {
        String filterId = RequestParameter.REVIEW_ALL;
        boolean isCompleted = false;
        
        List<RoleRef> userRoles = new ArrayList<>();
        List<RequestTable> requestsReviewedAbove = new ArrayList<>();
        List<RequestTable> requestsReviewedHere = new ArrayList<>();
        List<String> orgIds = new ArrayList<>();
        String agencyId = "58d0581bdf121dce611b71c9";
    
        doReturn(requestsReviewedAbove).when(mgrSpy).getRequestsReviewedAbove(isCompleted);
        doReturn(requestsReviewedHere).when(mgrSpy).getRequestsReviewedHere(isCompleted);
        
        List<RequestTable> results = mgrSpy.getEquipmentRequests(filterId, isCompleted, userRoles, orgIds, agencyId);
        
        verify(mgrSpy).getRequestsReviewedAbove(isCompleted);
        verify(mgrSpy).getRequestsReviewedHere(isCompleted);
        assertNotNull(results);
        assertEquals(0, results.size());
    }
    
}
