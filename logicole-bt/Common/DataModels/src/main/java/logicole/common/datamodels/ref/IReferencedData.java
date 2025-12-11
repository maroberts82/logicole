package logicole.common.datamodels.ref;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public interface IReferencedData<T extends ReferenceObject> {
    @JsonIgnore
    @BsonIgnore
    T getRef();

    default int calculateRefHash(){
        return getRef().hashCode();
    }
}
