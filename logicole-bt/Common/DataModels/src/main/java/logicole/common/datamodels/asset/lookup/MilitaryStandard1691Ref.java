package logicole.common.datamodels.asset.lookup;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class MilitaryStandard1691Ref extends ReferenceObject {
    public String jsn;

    public MilitaryStandard1691Ref(){}

    public MilitaryStandard1691Ref(String id, String jsn) {
        this.id = id;
        this.jsn = jsn;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MilitaryStandard1691Ref that = (MilitaryStandard1691Ref) o;
        return Objects.equals(jsn, that.jsn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), jsn);
    }
}
