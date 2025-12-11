package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LaborRateFactorRef extends ReferenceObject {
    public String name;
    public Double factor;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        LaborRateFactorRef that = (LaborRateFactorRef) o;
        return Objects.equals(name, that.name) && Objects.equals(factor, that.factor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, factor);
    }
}
