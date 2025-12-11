package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkOrderRef extends ReferenceObject {

    @LcJsonFormatDate
    public Date estimatedStartDate;
    public boolean isDeferred;
    public String deferredBy;
    public boolean isSectionInspection;
    public String requesterName;
    public String requesterContactNumber;
    public boolean isRolledUp;
    public String workOrderNumber;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        WorkOrderRef that = (WorkOrderRef) o;
        return isDeferred == that.isDeferred && isSectionInspection == that.isSectionInspection && isRolledUp == that.isRolledUp && Objects.equals(estimatedStartDate, that.estimatedStartDate) && Objects.equals(deferredBy, that.deferredBy) && Objects.equals(requesterName, that.requesterName) && Objects.equals(requesterContactNumber, that.requesterContactNumber) && Objects.equals(workOrderNumber, that.workOrderNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), estimatedStartDate, isDeferred, deferredBy, isSectionInspection, requesterName, requesterContactNumber, isRolledUp, workOrderNumber);
    }
}
