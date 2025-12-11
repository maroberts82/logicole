package logicole.common.datamodels.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TestEquipmentSpecialToolRef extends ReferenceObject {
    public String description;
    public OrganizationRef managedByNodeRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        TestEquipmentSpecialToolRef that = (TestEquipmentSpecialToolRef) o;
        return Objects.equals(description, that.description) && Objects.equals(managedByNodeRef, that.managedByNodeRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), description, managedByNodeRef);
    }
}
