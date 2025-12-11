package logicole.common.datamodels.featureflag;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class FeatureFlagRef extends ReferenceObject {
    public String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FeatureFlagRef that = (FeatureFlagRef) o;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name);
    }
}
