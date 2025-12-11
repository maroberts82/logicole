package logicole.common.datamodels.finance.referencedata;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class MainAccountRef extends ReferenceObject {
    public String code;
    public String departmentRegularCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MainAccountRef that = (MainAccountRef) o;
        return Objects.equals(code, that.code) && Objects.equals(departmentRegularCode, that.departmentRegularCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, departmentRegularCode);
    }
}
