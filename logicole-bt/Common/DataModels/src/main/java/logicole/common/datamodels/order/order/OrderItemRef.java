package logicole.common.datamodels.order.order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderItemRef extends ReferenceObject {
    public Catalog catalog;
    public MonetaryValue price;
    public Integer requestedQuantity;
    public Integer increasedQuantity;
    public Integer cancelledQuantity;
    public Integer remainingQuantity;
    public Integer receivedQuantity;
    public Boolean isFreeBuyItem;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        OrderItemRef that = (OrderItemRef) o;
        return Objects.equals(catalog, that.catalog) && Objects.equals(price, that.price) && Objects.equals(requestedQuantity, that.requestedQuantity) && Objects.equals(increasedQuantity, that.increasedQuantity) && Objects.equals(cancelledQuantity, that.cancelledQuantity) && Objects.equals(remainingQuantity, that.remainingQuantity) && Objects.equals(receivedQuantity, that.receivedQuantity) && Objects.equals(isFreeBuyItem, that.isFreeBuyItem);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), catalog, price, requestedQuantity, increasedQuantity, cancelledQuantity, remainingQuantity, receivedQuantity, isFreeBuyItem);
    }
}
