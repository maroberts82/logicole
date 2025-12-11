package logicole.common.datamodels.sale.fulfillment;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class FulfillmentRef extends ReferenceObject {
    public String orderId;
    public String documentNumber;
    public String orderLineItemId;

    public FulfillmentRef() {}

    public FulfillmentRef(String id, String orderId, String documentNumber,String orderLineItemId) {
        this.id = id;
        this.orderId = orderId;
        this.documentNumber = documentNumber;
        this.orderLineItemId = orderLineItemId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FulfillmentRef that = (FulfillmentRef) o;
        return Objects.equals(orderId, that.orderId) && Objects.equals(documentNumber, that.documentNumber) && Objects.equals(orderLineItemId, that.orderLineItemId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), orderId, documentNumber, orderLineItemId);
    }
}
