package logicole.common.datamodels.order.buyer;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class BuyerRef extends ReferenceObject {
    public String name;
    public OrganizationRef currentNodeRef;
    public OrganizationRef managedByNodeRef;

    public BuyerRef() {}

    public BuyerRef(String id, String name, OrganizationRef currentNodeRef, OrganizationRef managedByNodeRef) {
        this.id = id;
        this.name = name;
        this.currentNodeRef = currentNodeRef;
        this.managedByNodeRef = managedByNodeRef;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        BuyerRef buyerRef = (BuyerRef) o;
        return Objects.equals(name, buyerRef.name) && Objects.equals(currentNodeRef, buyerRef.currentNodeRef) && Objects.equals(managedByNodeRef, buyerRef.managedByNodeRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, currentNodeRef, managedByNodeRef);
    }
}
