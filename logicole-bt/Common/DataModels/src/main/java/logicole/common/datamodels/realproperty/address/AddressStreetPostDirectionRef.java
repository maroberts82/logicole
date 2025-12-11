package logicole.common.datamodels.realproperty.address;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class AddressStreetPostDirectionRef extends ReferenceObject {
    public String code;
    public String title;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        AddressStreetPostDirectionRef that = (AddressStreetPostDirectionRef) o;
        return Objects.equals(code, that.code) && Objects.equals(title, that.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, title);
    }
}
