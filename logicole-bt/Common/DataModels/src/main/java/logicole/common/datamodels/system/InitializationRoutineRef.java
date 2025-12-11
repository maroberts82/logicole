package logicole.common.datamodels.system;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class InitializationRoutineRef  extends ReferenceObject {
    public String identifier;
    public String name;
    public String description;
    public InitializationRoutineResult.EStatus currentStatus;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        InitializationRoutineRef that = (InitializationRoutineRef) o;
        return Objects.equals(identifier, that.identifier) && Objects.equals(name, that.name) && Objects.equals(description, that.description) && currentStatus == that.currentStatus;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), identifier, name, description, currentStatus);
    }
}
