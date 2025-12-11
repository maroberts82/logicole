package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CostCenterRef extends ReferenceObject {
    public String code;
    public String category;
    public String description;
    public String description_long;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CostCenterRef that = (CostCenterRef) o;
        return Objects.equals(code, that.code) && Objects.equals(category, that.category) && Objects.equals(description, that.description) && Objects.equals(description_long, that.description_long);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, category, description, description_long);
    }
}
