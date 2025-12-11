package logicole.common.datamodels.order.cart;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class PriorityCodeRef extends ReferenceObject {
    public String code;
    public String description;
    public String designator;
    public String value;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        PriorityCodeRef that = (PriorityCodeRef) o;
        return Objects.equals(code, that.code) && Objects.equals(description, that.description) && Objects.equals(designator, that.designator) && Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, description, designator, value);
    }
}
