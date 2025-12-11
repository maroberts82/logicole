package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OccupancyType extends PersistedEntity implements IReferencedData {
    public String code;

    @Override
    @BsonIgnore
    @JsonIgnore
    public OccupancyTypeRef getRef() {
        OccupancyTypeRef ref = new OccupancyTypeRef();
        ref.id = getId();
        ref.code = code;
        return ref;
    }
}
