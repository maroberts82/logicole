package logicole.common.datamodels.workflow;

import logicole.common.datamodels.organization.OrganizationRef;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class WorkflowState {
    public int currentPosition;
	public OrganizationRef organizationRef;
	public WorkflowDefinitionRef workflowDefinitionRef;
	public WorkflowStep currentStep = new WorkflowStep();
	public List<WorkflowStep> workflowStepHistories = new ArrayList<>();
	public Long modifiedMillis;
	public List<String> stateProperties = new ArrayList<>();
}
