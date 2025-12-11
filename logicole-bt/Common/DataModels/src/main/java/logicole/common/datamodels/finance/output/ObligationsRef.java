package logicole.common.datamodels.finance.output;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Date;
import java.util.List;
import java.util.Objects;

public class ObligationsRef extends ReferenceObject {
    public String name;
    public List<ObligationRef> obligationRefs;
    public Date createdDate;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ObligationsRef that = (ObligationsRef) o;
        return Objects.equals(name, that.name) && Objects.equals(obligationRefs, that.obligationRefs) && Objects.equals(createdDate, that.createdDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, obligationRefs, createdDate);
    }
}
