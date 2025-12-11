package logicole.common.datamodels.general.tree;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class VersionRef extends ReferenceObject {
    public Integer versionNumber = 1;
    public String purpose = "Original Value";

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        VersionRef that = (VersionRef) o;
        return Objects.equals(versionNumber, that.versionNumber) && Objects.equals(purpose, that.purpose);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), versionNumber, purpose);
    }

    @Override
    public String toString() {
        return String.format("Version %s (%s)", versionNumber.toString(), getId());
    }
}
