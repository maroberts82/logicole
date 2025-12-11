package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;


public class OperatingSystem extends PersistedEntity implements IReferencedData {

    public String name;

    @Override
    @BsonIgnore
    @JsonIgnore
    public OperatingSystemRef getRef() {
        OperatingSystemRef ref = new OperatingSystemRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }
}
