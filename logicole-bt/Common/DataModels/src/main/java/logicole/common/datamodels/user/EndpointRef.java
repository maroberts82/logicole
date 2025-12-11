package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EndpointRef extends ReferenceObject implements NamedItem {
    public String name;
    public String businessMethod;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        EndpointRef that = (EndpointRef) o;
        return Objects.equals(name, that.name) && Objects.equals(businessMethod, that.businessMethod);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, businessMethod);
    }

    @Override
    public String getName() {
        return name;
    }
}
