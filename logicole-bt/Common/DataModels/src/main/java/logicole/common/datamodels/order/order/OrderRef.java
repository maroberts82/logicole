package logicole.common.datamodels.order.order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Objects;

public class OrderRef extends ReferenceObject {
    public String name;
    public String orderIdentifier;
    public MonetaryValue orderTotal;
    public String orderStatus;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        OrderRef orderRef = (OrderRef) o;
        return Objects.equals(name, orderRef.name) && Objects.equals(orderIdentifier, orderRef.orderIdentifier) && Objects.equals(orderTotal, orderRef.orderTotal) && Objects.equals(orderStatus, orderRef.orderStatus);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, orderIdentifier, orderTotal, orderStatus);
    }
}
