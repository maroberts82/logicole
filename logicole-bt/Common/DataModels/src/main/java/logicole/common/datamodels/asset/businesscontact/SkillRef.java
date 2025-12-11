package logicole.common.datamodels.asset.businesscontact;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SkillRef extends ReferenceObject {
    public String name;
    public String authoritativeCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SkillRef skillRef = (SkillRef) o;
        return Objects.equals(name, skillRef.name) && Objects.equals(authoritativeCode, skillRef.authoritativeCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, authoritativeCode);
    }
}
