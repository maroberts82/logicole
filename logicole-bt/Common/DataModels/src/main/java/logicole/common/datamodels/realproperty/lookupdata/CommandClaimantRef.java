package logicole.common.datamodels.realproperty.lookupdata;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class CommandClaimantRef extends ReferenceObject {
    public String code;
    public String description;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CommandClaimantRef that = (CommandClaimantRef) o;
        return Objects.equals(code, that.code) && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, description);
    }
}
