package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Objects;

public class SubAllocationHolderRef extends ReferenceObject {
    public String code;
    public String limitCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SubAllocationHolderRef that = (SubAllocationHolderRef) o;
        return Objects.equals(code, that.code) && Objects.equals(limitCode, that.limitCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, limitCode);
    }
}
