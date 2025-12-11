package logicole.common.datamodels.system.frequency;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.general.recurrence.ERecurrenceType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FrequencyRef extends ReferenceObject {
    public String name;
    public int recurEvery;
    public ERecurrenceType recurrenceType;
    public OrganizationRef managedByNodeRef;
    public Integer rollupPriority;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FrequencyRef that = (FrequencyRef) o;
        return recurEvery == that.recurEvery && Objects.equals(name, that.name) && recurrenceType == that.recurrenceType && Objects.equals(managedByNodeRef, that.managedByNodeRef) && Objects.equals(rollupPriority, that.rollupPriority);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, recurEvery, recurrenceType, managedByNodeRef, rollupPriority);
    }
}
