package logicole.servers.workorder.business;

import logicole.common.datamodels.asset.management.CustodianRef;
import logicole.common.datamodels.asset.management.MedicalEquipmentLocation;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.maintenance.technician.TechnicianRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.datamodels.workorder.ClassificationType;
import logicole.common.datamodels.workorder.EWorkLocation;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.EWorkflowStepName;
import logicole.common.datamodels.workorder.MedicalEquipmentWrapper;
import logicole.common.datamodels.workorder.PriorityGroupRef;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderSavePersonnelWrapper;
import logicole.common.datamodels.workorder.WorkOrderTypeRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.workorder.business.validation.MedicalEquipmentWorkOrderValidator;
import logicole.servers.workorder.dao.ClassificationTypeDao;
import logicole.servers.workorder.dao.ConfigurationDao;
import logicole.servers.workorder.dao.MedicalEquipmentWorkOrderDao;
import logicole.servers.workorder.dao.PriorityGroupDao;
import logicole.servers.workorder.dao.WorkOrderTypeDao;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static com.google.common.collect.ImmutableList.of;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MedicalEquipmentWorkOrderManagerTest {

    @Spy
    @InjectMocks
    private MedicalEquipmentWorkOrderManager medicalEquipmentWorkOrderManager;
    @Mock
    private MedicalEquipmentWorkOrderDao workOrderDao;
    @Mock
    private StringUtil stringUtil;
    @Mock
    public JSONUtil jsonUtil;
    @Mock
    public CurrentUserBtRef currentUser;
    @Mock
    public DataReferenceUpdate dataReferenceUpdate;
    @Mock
    public ILogger logger;
    @Mock
    protected ConfigurationDao workOrderConfigurationDao;
    @Mock
    protected SearchHelper searchHelper;
    @Mock
    protected PriorityGroupDao priorityGroupDao;
    @Mock
    protected ClassificationTypeDao classificationTypeDao;
    @Mock
    protected WorkOrderTypeDao workOrderTypeDao;
    @Mock
    private MedicalEquipmentWorkOrderValidator medicalEquipmentWorkOrderValidator;


    @Before
    public void setUp() {
        currentUser.currentOrgId = "currentOrgId";
        currentUser.id = "currentUserId";
        currentUser.fullName = "Full Name";
    }

    @Test
    public void shouldUpdateCustodianRefsWhenDataReferenceIsUpdated() {
        CustodianRef custodianRef = new CustodianRef();
        when(dataReferenceUpdate.getRefObjectName()).thenReturn("CustodianRef");
        when(dataReferenceUpdate.getEntityDeleted()).thenReturn(false);
        when(jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), CustodianRef.class)).thenReturn(custodianRef);
        when(workOrderDao.updateCustodianRef(custodianRef)).thenReturn(1);
        medicalEquipmentWorkOrderManager.processDataReferenceUpdate(dataReferenceUpdate);
        verify(workOrderDao).updateCustodianRef(custodianRef);
    }

    @Test(expected = ApplicationException.class)
    public void shouldThrowExceptionWhenCustodianRefIsToBeDeleted() {
        when(dataReferenceUpdate.getRefObjectName()).thenReturn("CustodianRef");
        when(dataReferenceUpdate.getEntityDeleted()).thenReturn(true);
        medicalEquipmentWorkOrderManager.processDataReferenceUpdate(dataReferenceUpdate);
    }

    @Test
    public void shouldPopulateFieldsWhenCreatingUnscheduledWorkOrder() {
        WorkOrder expected = new WorkOrder();
        ClassificationType unscheduledClassificationType = new ClassificationType();
        unscheduledClassificationType.name = "Unscheduled";
        String workOrderNumber = "testWorkOrderNumber";

        expected.priorityGroupRef = new PriorityGroupRef();
        expected.workLocation = EWorkLocation.ON_SITE;
        expected.requestDate = new Date();
        expected.requesterName = "testRequesterName";
        expected.serviceRequested = "testServiceRequested";
        expected.medicalEquipmentWrapper = new MedicalEquipmentWrapper();
        expected.medicalEquipmentWrapper.customerRef = new OrganizationRef();
        expected.workOrderTypeRef = new WorkOrderTypeRef();
        expected.requesterContactNumber = "testRequesterContactNumber";
        expected.medicalEquipmentWrapper.location = new MedicalEquipmentLocation();
        expected.managedByOrganizationRef = new OrganizationRef();

        when(stringUtil.getUniqueIdentifier()).thenReturn(workOrderNumber);
        when(medicalEquipmentWorkOrderManager.getActiveClassificationTypes()).thenReturn(Arrays.asList(unscheduledClassificationType));
        when(workOrderDao.insert(expected)).thenAnswer((params) -> {
            WorkOrder actual = params.getArgument(0);

            assertEquals(workOrderNumber, actual.workOrderNumber);
            assertEquals(EMaintenanceDomain.MEDICAL_EQUIPMENT, actual.workOrderDomain);
            assertEquals(unscheduledClassificationType.getRef(), actual.classificationTypeRef);
            assertSame(expected.priorityGroupRef, actual.priorityGroupRef);
            assertEquals(expected.workLocation, actual.workLocation);
            assertEquals(expected.requestDate, actual.requestDate);
            assertEquals(expected.requesterName, actual.requesterName);
            assertEquals(expected.serviceRequested, actual.serviceRequested);
            assertEquals(expected.managedByOrganizationRef, actual.managedByOrganizationRef);
            assertEquals(expected.medicalEquipmentWrapper.customerRef, actual.medicalEquipmentWrapper.customerRef);
            assertEquals(expected.workOrderTypeRef, actual.workOrderTypeRef);
            assertEquals(expected.requesterContactNumber, actual.requesterContactNumber);
            assertEquals(expected.medicalEquipmentWrapper.location, actual.medicalEquipmentWrapper.location);

            return actual;
        });

        WorkOrder actual = medicalEquipmentWorkOrderManager.createWorkOrder(expected);
        assertSame(expected, actual);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowErrorIfInvalidWorkOrderWhenCreatingUnscheduledWorkOrder() {
        WorkOrder workOrder = new WorkOrder();
        ClassificationType unscheduledClassificationType = new ClassificationType();
        unscheduledClassificationType.name = "Unscheduled";
        String workOrderNumber = "testWorkOrderNumber";
        when(stringUtil.getUniqueIdentifier()).thenReturn(workOrderNumber);
        when(medicalEquipmentWorkOrderManager.getActiveClassificationTypes()).thenReturn(Arrays.asList(unscheduledClassificationType));
        doThrow(new ValidationException("error")).when(medicalEquipmentWorkOrderValidator).validate(workOrder);
        medicalEquipmentWorkOrderManager.createWorkOrder(workOrder);
    }

    @Test
    public void shouldReturnOpenWorkOrdersForCustomer() {
        String customerId = "testCustomerId";
        String ecn = "testEcn";
        List<WorkOrder> expected = new ArrayList<>();
        when(workOrderDao.getOpenWorkOrders(customerId, ecn)).thenReturn(expected);
        List<WorkOrder> actual = medicalEquipmentWorkOrderManager.getOpenWorkOrders(customerId, ecn);
        assertSame(expected, actual);
    }

    @Test
    public void shouldSavePersonnelIdentifyNeededWorkflowUpdate() {
        ObjectId workOrderId = new ObjectId();

        WorkOrder persistedWO = new WorkOrder();
        persistedWO._id = workOrderId;
        persistedWO.requesterName = "Lord Voldemort";
        persistedWO.medicalEquipmentWrapper = new MedicalEquipmentWrapper();
        persistedWO.medicalEquipmentWrapper.technicianRef = new TechnicianRef();
        persistedWO.medicalEquipmentWrapper.technicianRef.id = new ObjectId().toString();
        persistedWO.medicalEquipmentWrapper.technicianRef.fullName = "Pettigrew, Peter";
        persistedWO.workflowState = new WorkflowState();
        persistedWO.workflowState.currentPosition = EWorkflowStepName.SUBMITTED.position;

        WorkflowStep historyStep = new WorkflowStep();
        historyStep.workflowActionName = EWorkflowActionName.UNASSIGN.displayText;
        persistedWO.workflowState.workflowStepHistories = of(historyStep);

        WorkOrder updatedWO = new WorkOrder();
        updatedWO._id = workOrderId;
        updatedWO.requesterName = "Lord Voldemort II";
        updatedWO.medicalEquipmentWrapper = new MedicalEquipmentWrapper();
        updatedWO.medicalEquipmentWrapper.technicianRef = new TechnicianRef();
        updatedWO.medicalEquipmentWrapper.technicianRef.id = new ObjectId().toString();
        updatedWO.medicalEquipmentWrapper.technicianRef.fullName = "Pettigrew, Peter II";
        updatedWO.workflowState = new WorkflowState();
        updatedWO.workflowState.currentPosition = EWorkflowStepName.SUBMITTED.position;

        when(workOrderDao.findById(workOrderId.toString())).thenReturn(persistedWO);
        when(workOrderDao.update(any())).thenReturn(updatedWO);

        WorkOrderSavePersonnelWrapper wrapper = medicalEquipmentWorkOrderManager.savePersonnel(updatedWO);

        assertEquals(updatedWO, wrapper.workOrder);
        assertEquals(WorkOrderSavePersonnelWrapper.EWorkflowActionNeeded.ASSIGN, wrapper.workflowActionNeeded);
    }

}