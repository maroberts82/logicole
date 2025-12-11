package logicole.common.datamodels.ref;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class ReferenceObject {
    @BsonProperty
    public String id;

    public String getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ReferenceObject that = (ReferenceObject) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}
