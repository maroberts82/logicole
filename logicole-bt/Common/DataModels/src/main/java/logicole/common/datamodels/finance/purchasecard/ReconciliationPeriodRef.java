package logicole.common.datamodels.finance.purchasecard;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;
import java.util.Objects;

public class ReconciliationPeriodRef extends ReferenceObject {
    public Date endDate;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ReconciliationPeriodRef that = (ReconciliationPeriodRef) o;
        return Objects.equals(endDate, that.endDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), endDate);
    }
}
