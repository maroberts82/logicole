package logicole.common.datamodels.realproperty;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class InstallationRef extends ReferenceObject {
    public String name;
    public String code;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        InstallationRef that = (InstallationRef) o;
        return Objects.equals(name, that.name) && Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, code);
    }
}
