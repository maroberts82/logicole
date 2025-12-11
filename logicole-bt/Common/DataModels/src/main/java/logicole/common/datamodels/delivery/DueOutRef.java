package logicole.common.datamodels.delivery;

import logicole.common.datamodels.order.cart.PriorityCodeRef;
import logicole.common.datamodels.receipt.DueinRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class DueOutRef extends ReferenceObject {
    public String enterpriseProductIdentifier;
    public String documentNumber;
    public PriorityCodeRef priorityCodeRef;
    public Integer dueOutQuantity;
    public DueinRef customerDueinRef;

    public DueOutRef() {}

    public DueOutRef(String enterpriseProductIdentifier, String documentNumber, PriorityCodeRef priorityCodeRef, Integer dueOutQuantity, DueinRef customerDueinRef) {
        this.id = id;
        this.enterpriseProductIdentifier = enterpriseProductIdentifier;
        this.documentNumber = documentNumber;
        this.priorityCodeRef = priorityCodeRef;
        this.customerDueinRef = customerDueinRef;
        this.dueOutQuantity = dueOutQuantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        DueOutRef dueOutRef = (DueOutRef) o;
        return Objects.equals(enterpriseProductIdentifier, dueOutRef.enterpriseProductIdentifier) && Objects.equals(documentNumber, dueOutRef.documentNumber) && Objects.equals(priorityCodeRef, dueOutRef.priorityCodeRef) && Objects.equals(dueOutQuantity, dueOutRef.dueOutQuantity) && Objects.equals(customerDueinRef, dueOutRef.customerDueinRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), enterpriseProductIdentifier, documentNumber, priorityCodeRef, dueOutQuantity, customerDueinRef);
    }
}