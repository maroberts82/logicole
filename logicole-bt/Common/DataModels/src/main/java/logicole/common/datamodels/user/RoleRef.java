package logicole.common.datamodels.user;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class RoleRef extends ReferenceObject {
    public String name;
    public Boolean isActive;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        RoleRef roleRef = (RoleRef) o;
        return Objects.equals(name, roleRef.name) && Objects.equals(isActive, roleRef.isActive);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, isActive);
    }
}
