package logicole.common.datamodels.catalog;

import java.util.Objects;

public class CustomAttribute {
    public String name;
    public String value;

    public CustomAttribute() {
    }

    public CustomAttribute(CustomAttribute source) {
        this.name = source.name;
        this.value = source.value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CustomAttribute that = (CustomAttribute) o;
        return Objects.equals(this.name, that.name) &&
                Objects.equals(this.value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.name, this.value);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(100);
        sb.append("{ ");
        sb.append("name='");
        sb.append(this.name);
        sb.append("', value='");
        sb.append(this.value);

        sb.append("' }");
        return sb.toString();
    }

}
