package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CmmsExpenseCenterRef extends ReferenceObject {
    public String expenseCenterId;
    public String expenseCenterDescription;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CmmsExpenseCenterRef that = (CmmsExpenseCenterRef) o;
        return Objects.equals(expenseCenterId, that.expenseCenterId) && Objects.equals(expenseCenterDescription, that.expenseCenterDescription);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), expenseCenterId, expenseCenterDescription);
    }
}
