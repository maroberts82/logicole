package logicole.common.datamodels.order.cart;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class MediaStatusCodeRef extends ReferenceObject  {
    public String code;
    public String description;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MediaStatusCodeRef that = (MediaStatusCodeRef) o;
        return Objects.equals(code, that.code) && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, description);
    }
}
