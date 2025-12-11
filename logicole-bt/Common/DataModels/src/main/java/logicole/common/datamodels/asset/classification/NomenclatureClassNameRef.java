package logicole.common.datamodels.asset.classification;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class NomenclatureClassNameRef extends ReferenceObject {
    public String code;
    public String text;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        NomenclatureClassNameRef that = (NomenclatureClassNameRef) o;
        return Objects.equals(code, that.code) && Objects.equals(text, that.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, text);
    }
}
