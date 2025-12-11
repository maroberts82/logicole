package logicole.common.datamodels.general.customfield;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class CustomFieldRef extends ReferenceObject {
    public String label;
    public ECustomFieldType fieldType;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CustomFieldRef that = (CustomFieldRef) o;
        return Objects.equals(label, that.label) && fieldType == that.fieldType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), label, fieldType);
    }
}
