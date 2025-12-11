package logicole.common.datamodels.equipment.workflow.definition;

import logicole.common.datamodels.organization.OrganizationTypeRef;

import java.util.ArrayList;
import java.util.List;

public class WorkflowLevelDefinition {
    public Integer levelId;
    public String name;
    public OrganizationTypeRef nodeTypeRef;
    public String ownerRoleId;
    public Rules rules;
    public List<LevelDefinitionReview> levelDefinitionReviews = new ArrayList<>();
    public LevelCriteria levelCriteria = new LevelCriteria();
    public String postApprovalAction;

    public WorkflowLevelDefinition() {
    }

    public WorkflowLevelDefinition(Integer levelId,
                                   String name,
                                   String ownerRoleId) {
        this.name = name;
        this.levelId = levelId;
        this.ownerRoleId = ownerRoleId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        WorkflowLevelDefinition that = (WorkflowLevelDefinition) o;

        if (levelId != null
                && !levelId.equals(that.levelId))
            return false;

        return true;
    }

    @Override
    public int hashCode() {
        int result = levelId != null ? levelId.hashCode() : 0;
        result = 31 * result + (name != null ? name.hashCode() : 0);
        result = 31 * result + (nodeTypeRef != null ? nodeTypeRef.hashCode() : 0);
        result = 31 * result + (ownerRoleId != null ? ownerRoleId.hashCode() : 0);
        return result;
    }
}