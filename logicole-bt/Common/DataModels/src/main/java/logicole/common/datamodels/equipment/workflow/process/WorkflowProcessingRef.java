package logicole.common.datamodels.equipment.workflow.process;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinitionRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowProcessingRef extends ReferenceObject {
    public String dmlssStatus;
    public String dmlssStatusMsg;
    @LcJsonFormatDate
    public Date sentForProcurementDate;

    public Integer currentLevelLevelId;
    public String currentLevelName;
    public OrganizationTypeRef currentLevelNodeTypeRef;
    public String currentLevelStatus;
    public Boolean isCompleted;

    public OrganizationRef currentNodeRef;
    public WorkflowDefinitionRef workflowDefinitionRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        WorkflowProcessingRef that = (WorkflowProcessingRef) o;
        return Objects.equals(dmlssStatus, that.dmlssStatus) && Objects.equals(dmlssStatusMsg, that.dmlssStatusMsg) && Objects.equals(sentForProcurementDate, that.sentForProcurementDate) && Objects.equals(currentLevelLevelId, that.currentLevelLevelId) && Objects.equals(currentLevelName, that.currentLevelName) && Objects.equals(currentLevelNodeTypeRef, that.currentLevelNodeTypeRef) && Objects.equals(currentLevelStatus, that.currentLevelStatus) && Objects.equals(isCompleted, that.isCompleted) && Objects.equals(currentNodeRef, that.currentNodeRef) && Objects.equals(workflowDefinitionRef, that.workflowDefinitionRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), dmlssStatus, dmlssStatusMsg, sentForProcurementDate, currentLevelLevelId, currentLevelName, currentLevelNodeTypeRef, currentLevelStatus, isCompleted, currentNodeRef, workflowDefinitionRef);
    }
}
