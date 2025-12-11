package logicole.common.datamodels.equipment.request;

import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessingRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class EquipmentRequestRef extends ReferenceObject {
    public String requestTitle;
    public String requestNumber;
    public String submitterId;
    public OrganizationRef submittingNodeRef;
    public WorkflowProcessingRef workflowProcessingRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        EquipmentRequestRef that = (EquipmentRequestRef) o;
        return Objects.equals(requestTitle, that.requestTitle) && Objects.equals(requestNumber, that.requestNumber) && Objects.equals(submitterId, that.submitterId) && Objects.equals(submittingNodeRef, that.submittingNodeRef) && Objects.equals(workflowProcessingRef, that.workflowProcessingRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), requestTitle, requestNumber, submitterId, submittingNodeRef, workflowProcessingRef);
    }
}
