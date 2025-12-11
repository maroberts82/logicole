package logicole.common.datamodels.asset.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RegulatoryComplianceActionRef extends ReferenceObject {
    @BsonProperty
    public String name;
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        RegulatoryComplianceActionRef that = (RegulatoryComplianceActionRef) o;
        return Objects.equals(name, that.name) && Objects.equals(managedByNodeRef, that.managedByNodeRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, managedByNodeRef);
    }
}
