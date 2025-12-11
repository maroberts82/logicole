package logicole.common.datamodels.receipt;

import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class DueinRef extends ReferenceObject {

    public String documentNumber;
    public String orderItemLineId;
    public BuyerRef buyerRef;
    public String callNumber;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        DueinRef dueinRef = (DueinRef) o;
        return Objects.equals(documentNumber, dueinRef.documentNumber) && Objects.equals(orderItemLineId, dueinRef.orderItemLineId) && Objects.equals(buyerRef, dueinRef.buyerRef) && Objects.equals(callNumber, dueinRef.callNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), documentNumber, orderItemLineId, buyerRef, callNumber);
    }
}
