package logicole.gateway.services.workorder.workflow;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workflow.WorkflowDefinition;
import logicole.common.datamodels.workflow.WorkflowDefinitionRef;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.datamodels.workflow.WorkflowStepDefinition;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.logging.ILogger;
import logicole.gateway.services.workorder.WorkOrderService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;

@RunWith(MockitoJUnitRunner.class)
public class WorkflowServiceTest {

    @Mock
    private ILogger logger;
    @Mock
    private WorkflowService workflowService;

    @InjectMocks
    private @Spy
    WorkOrderService workOrderService;


    private WorkflowDefinition buildDefinition() {
        WorkflowDefinition def = new WorkflowDefinition();

        //Setup first workflow definition step
        WorkflowStepDefinition step0 = new WorkflowStepDefinition();
        step0.name = "Scheduled";
        step0.position = 0;

        //Add actions
        WorkflowAction act0 = new WorkflowAction();
        act0.nextStepPosition = 1;
        act0.name = "Open";
        act0.actionValidatorCdiName = "WorkOrderStartValidator";
        act0.actionProcessorCdiName = "WorkOrderStartProcessor";
        act0.apiEndpointName = "open";

        step0.workflowActions.add(act0);

        //Setup second workflow definition step
        WorkflowStepDefinition step1 = new WorkflowStepDefinition();
        step1.name = "Open";
        step1.position = 1;

        //Add actions
        WorkflowAction act1 = new WorkflowAction();
        act1.nextStepPosition = 2;
        act1.name = "Review";
        act1.actionValidatorCdiName = "WorkOrderStartValidator";
        act1.actionProcessorCdiName = "WorkOrderStartProcessor";
        act1.apiEndpointName = null;

        step1.workflowActions.add(act1);

        //Setup third workflow definition step
        WorkflowStepDefinition step2 = new WorkflowStepDefinition();
        step2.name = "Review";
        step2.position = 2;

        //Add actions
        WorkflowAction act2a = new WorkflowAction();
        act2a.nextStepPosition = 3;
        act2a.name = "Cancel";
        act2a.actionValidatorCdiName = "WorkOrderStartValidator";
        act2a.actionProcessorCdiName = "WorkOrderStartProcessor";
        act2a.apiEndpointName = null;

        WorkflowAction act2b = new WorkflowAction();
        act2b.nextStepPosition = 3;
        act2b.name = "Complete";
        act2b.actionValidatorCdiName = "WorkOrderStartValidator";
        act2b.actionProcessorCdiName = "WorkOrderStartProcessor";
        act2b.apiEndpointName = null;

        step2.workflowActions.add(act2a);
        step2.workflowActions.add(act2b);

        //Setup fourth workflow definition step
        WorkflowStepDefinition step3 = new WorkflowStepDefinition();
        step3.name = "Final Acceptance";
        step3.position = 3;

        //Add actions
        WorkflowAction act3 = new WorkflowAction();
        act3.nextStepPosition = 4;
        act3.name = "Accept";
        act3.actionValidatorCdiName = "WorkOrderStartValidator";
        act3.actionProcessorCdiName = "WorkOrderStartProcessor";
        act3.apiEndpointName = null;

        step3.workflowActions.add(act3);

        //Setup last workflow definition step
        WorkflowStepDefinition step4 = new WorkflowStepDefinition();
        step4.name = "Closed";
        step4.position = 4;
        step4.isEndOfWorkflow = true;

        def.steps.add(step0);
        def.steps.add(step1);
        def.steps.add(step2);
        def.steps.add(step3);
        def.steps.add(step4);

        return def;
    }

    @Test
    public void buildWorkflowStepSummaryNewScheduledWorkOrder() {
        WorkOrder workOrder = new WorkOrder();
        WorkflowState state = new WorkflowState();
        WorkflowDefinitionRef workflowDefinitionRef = new WorkflowDefinitionRef();

        workflowDefinitionRef.name = "StandardWorkOrder";

        state.currentPosition = 0;
        state.organizationRef = new OrganizationRef();
        state.workflowDefinitionRef = workflowDefinitionRef;


        WorkflowDefinition workflowDefinition = buildDefinition();
        state.currentStep.name = "Scheduled";
        state.currentStep.stepEntryDate = new Date();
        state.currentStep.workflowStepDefinition = workflowDefinition.steps.get(0);

        workOrder.workflowState = state;

        System.out.println("*********** Start of building workflow step summary object *************");
        Assert.assertNotNull(workOrderService.buildWorkflowStepSummary(workOrder));
        System.out.println("*********** End of build workflow step summary object *************");
    }

    @Test
    public void buildWorkflowStepSummaryExistingScheduledWorkOrder() {
        WorkOrder workOrder = new WorkOrder();
        WorkflowState state = new WorkflowState();
        WorkflowDefinitionRef workflowDefinitionRef = new WorkflowDefinitionRef();
        WorkflowStep workflowStep = new WorkflowStep();
        WorkflowStepDefinition workflowStepDefinitionHistory = new WorkflowStepDefinition();

        workflowDefinitionRef.name = "StandardWorkOrder";

        workflowStepDefinitionHistory.position = 0;
        workflowStepDefinitionHistory.name = "Scheduled";
        workflowStep.workflowStepDefinition = workflowStepDefinitionHistory;
        //Starting at position 1
        state.currentPosition = 1;
        state.organizationRef = new OrganizationRef();
        state.workflowDefinitionRef = workflowDefinitionRef;
        state.workflowStepHistories.add(workflowStep);
        WorkflowDefinition workflowDefinition = buildDefinition();

        state.currentStep.name = "Open";
        state.currentStep.stepEntryDate = new Date();
        state.currentStep.workflowStepDefinition = workflowDefinition.steps.get(0);

        workOrder.workflowState = state;

        System.out.println("*********** Start of building workflow step summary object with existing Step *************");
        Assert.assertNotNull(workOrderService.buildWorkflowStepSummary(workOrder));
        System.out.println("*********** End of  building workflow step summary object with existing Step *************");
    }

    @Test
    public void buildWorkflowStepSummaryUnScheduledWorkOrder() {
        WorkOrder workOrder = new WorkOrder();
        WorkflowState state = new WorkflowState();
        WorkflowDefinitionRef workflowDefinitionRef = new WorkflowDefinitionRef();
        WorkflowStep workflowStep = new WorkflowStep();
        WorkflowStepDefinition workflowStepDefinitionHistory = new WorkflowStepDefinition();

        workflowDefinitionRef.name = "StandardWorkOrder";

        workflowStepDefinitionHistory.position = 1;
        workflowStepDefinitionHistory.name = "Open";
        workflowStep.workflowStepDefinition = workflowStepDefinitionHistory;
        //Starting at position 2
        state.currentPosition = 2;
        state.organizationRef = new OrganizationRef();
        state.workflowDefinitionRef = workflowDefinitionRef;
        state.workflowStepHistories.add(workflowStep);
        WorkflowDefinition workflowDefinition = buildDefinition();

        state.currentStep.name = "Review";
        state.currentStep.stepEntryDate = new Date();
        state.currentStep.workflowStepDefinition = workflowDefinition.steps.get(0);

        workOrder.workflowState = state;

        System.out.println("*********** Start of building workflow step summary object with existing Step *************");
        Assert.assertNotNull(workOrderService.buildWorkflowStepSummary(workOrder));
        System.out.println("*********** End of  building workflow step summary object with existing Step *************");
    }
}

