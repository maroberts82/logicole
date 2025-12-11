package logicole.common.datamodels.realpropertyproject.workflow;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.general.util.ListUtil;

import java.util.ArrayList;
import java.util.List;

public class RequirementWorkflowProcess {
    public OrganizationRef currentOrganizationRef;

    // TODO: Add comments here

    // TODO: Add review history here

    // TODO: Level Review Results can be added here
    public List<RequirementLevelProcess> levelProcessList = new ArrayList<>();
   

	public static RequirementLevelProcess findProcessingLevel(RequirementWorkflowProcess workflowProcess, String currentStepName) {
		RequirementLevelProcess returnLevel = null;
		if (!StringUtil.isEmptyOrNull(currentStepName) && !ERequirementWorkflowStepName.CLOSED.displayText.equals(currentStepName)) {
			returnLevel = workflowProcess.levelProcessList.stream()
					.filter(level -> currentStepName.equals(level.stepName))
					.findAny()
					.orElse(null);
		}
		return returnLevel;
	}
	
	public static RequirementLevelProcess findProcessLevelByReviewId(RequirementWorkflowProcess workflowProcess, String reviewId) {
		if (workflowProcess != null && !ListUtil.isEmpty(workflowProcess.levelProcessList)) {
			for (RequirementLevelProcess level : workflowProcess.levelProcessList) {
				if (!ListUtil.isEmpty(level.reviews)) {
					if (level.reviews.stream().filter(review -> reviewId.equals(review.reviewId)).findAny()
							.orElse(null) != null) {
						return level;
					}
				}
			}
		}

		return null;
	}
}
