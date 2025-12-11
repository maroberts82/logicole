package logicole.common.datamodels.system;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthoritativeSourceRef extends ReferenceObject {
    public String code;
    public String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        AuthoritativeSourceRef that = (AuthoritativeSourceRef) o;
        return Objects.equals(code, that.code) && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, name);
    }
}