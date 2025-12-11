package logicole.gateway.services.realpropertyproject.workflow;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.ApplicationScoped;

import logicole.apis.realpropertyproject.IProjectWorkflowMicroserviceApi;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.realpropertyproject.workflow.ELevelLocation;
import logicole.common.datamodels.realpropertyproject.workflow.EProjectWorkflowActionName;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.workflow.BaseWorkflowService;

@ApplicationScoped
public class ProjectWorkflowService extends BaseWorkflowService<RealPropertyProject, IProjectWorkflowMicroserviceApi> {
	public static final String WORKFLOW_NAME = "projectWorkflowDefinition";

	public List<WorkflowAction> determineActions(WorkflowState workflowState, UserProfile userProfile) {
		List<WorkflowAction> actions = new ArrayList<>();

		if (null == workflowState ) {
			return actions;
		}

		ELevelLocation userOrgLevelVsReq = determineUserLevelLocation(workflowState, userProfile);

		if ( isRootOrDevUser(userProfile) || userOrgLevelVsReq != null && ELevelLocation.AT.name().equals(userOrgLevelVsReq.name())) {
			if (EProjectWorkflowActionName.HOLD.displayText.equals(workflowState.currentStep.previousActionName)) {
				actions.addAll(filterForWorkflowStepActions(workflowState.currentStep, false));
			} else {
				actions.addAll(filterForWorkflowStepActions(workflowState.currentStep, true));
			}
		}
		return actions;
	}

	private boolean isRootOrDevUser(UserProfile userProfile) {
		return OrganizationConstants.isRootOrDevTypeUser(userProfile.nodeTypeRef.id);
	}
	
	private ELevelLocation determineUserLevelLocation(WorkflowState workflowState, UserProfile userProfile) {
		ELevelLocation userLevelLocation = null;

		if ( workflowState == null || workflowState.organizationRef == null ) {
			return null;
		}

		String userNodeId = userProfile.currentNodeRef.id;
		String workflowStateNodeId = workflowState.organizationRef.id;
		String workflowAncestry = workflowState.organizationRef.ancestry;

		if (!StringUtil.isEmptyOrNull(workflowStateNodeId)) {

			if (userNodeId.equals(workflowStateNodeId)) {
				userLevelLocation = ELevelLocation.AT;
			} else if (workflowAncestry.contains(userNodeId)) {
				userLevelLocation = ELevelLocation.ABOVE;
			} else {
				userLevelLocation = ELevelLocation.BELOW;
			}
		}

		return userLevelLocation;
	}

	public WorkflowAction getSpecificWorkflowStepAction(WorkflowStep currentStep, String desiredAction) {
		List<WorkflowAction> workflowActions = currentStep.workflowStepDefinition.workflowActions;
		return workflowActions.stream().filter(action -> desiredAction.equals(action.name)).findAny().orElse(null);
	}

	private List<WorkflowAction> filterForWorkflowStepActions(WorkflowStep currentStep, boolean isVisible) {
		List<WorkflowAction> actionsFound = new ArrayList<>();
		List<WorkflowAction> workflowActions = currentStep.workflowStepDefinition.workflowActions;
		for (WorkflowAction workflowAction : workflowActions) {
			if ( workflowAction.isVisible == isVisible ) {
				actionsFound.add(workflowAction);
			}
		}

		return actionsFound;
	}

}
