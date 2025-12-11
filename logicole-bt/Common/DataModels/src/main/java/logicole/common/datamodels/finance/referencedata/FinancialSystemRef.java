package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.logging.ILogger;
import logicole.common.general.logging.LoggerImpl;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Objects;

public class FinancialSystemRef extends ReferenceObject {
    public String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FinancialSystemRef that = (FinancialSystemRef) o;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name);
    }
}
