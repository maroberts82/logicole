package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LocationType extends PersistedEntity implements IReferencedData {
    public String name;
    public int refHash;

    @Override
    @JsonIgnore
    @BsonIgnore
    public LocationTypeRef getRef() {
        LocationTypeRef ref = new LocationTypeRef();
        ref.name = name;
        ref.id = getId();
        return ref;
    }
}
