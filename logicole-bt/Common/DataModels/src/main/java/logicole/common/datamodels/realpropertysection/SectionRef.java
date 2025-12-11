package logicole.common.datamodels.realpropertysection;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SectionRef extends ReferenceObject {
    public String sectionName;
    public String subtype;
    public String installYear;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SectionRef that = (SectionRef) o;
        return Objects.equals(sectionName, that.sectionName) && Objects.equals(subtype, that.subtype) && Objects.equals(installYear, that.installYear);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), sectionName, subtype, installYear);
    }
}

