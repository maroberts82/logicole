package logicole.common.datamodels.equipment.workflow.process;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;

public class WorkflowLevelProcessingSummary {
    public OrganizationRef nodeRef;
    public Integer levelId;
    public String levelName;
    public OrganizationTypeRef nodeTypeRef;
    public EWorkflowLevelStatus status;
}
