package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BusinessRef extends ReferenceObject {

    public String businessName;
    public String prefix;

    public BusinessRef() {
    }

    public BusinessRef(String id,
                       String businessName,
                       String prefix) {
        this.id = id;
        this.businessName = businessName;
        this.prefix = prefix;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        BusinessRef that = (BusinessRef) o;
        return Objects.equals(businessName, that.businessName) && Objects.equals(prefix, that.prefix);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), businessName, prefix);
    }
}

