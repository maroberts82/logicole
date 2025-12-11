package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StandardStructureCodeRef extends ReferenceObject {
    public String guid;
    public String type;
    public String code;
    public String nomenclature;
    public String parent;
    public Boolean isActive;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        StandardStructureCodeRef that = (StandardStructureCodeRef) o;
        return Objects.equals(guid, that.guid) && Objects.equals(type, that.type) && Objects.equals(code, that.code) && Objects.equals(nomenclature, that.nomenclature) && Objects.equals(parent, that.parent) && Objects.equals(isActive, that.isActive);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), guid, type, code, nomenclature, parent, isActive);
    }
}
