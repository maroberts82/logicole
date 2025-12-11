package logicole.common.datamodels.asset.businesscontact;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BusinessContactRef extends ReferenceObject {

    public String name;
    public List<EBusinessContactType> types = new ArrayList<>();
    public Boolean isActive;

    public BusinessContactRef() {}
    public BusinessContactRef(String id, String name, List<EBusinessContactType> types, Boolean isActive) {
        this.id = id;
        this.name = name;
        this.types = types;
        this.isActive = isActive;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        BusinessContactRef that = (BusinessContactRef) o;
        return Objects.equals(name, that.name) && Objects.equals(types, that.types) && Objects.equals(isActive, that.isActive);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, types, isActive);
    }
}
