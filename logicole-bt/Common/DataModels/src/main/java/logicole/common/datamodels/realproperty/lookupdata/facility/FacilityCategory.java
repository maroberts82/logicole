package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class FacilityCategory extends PersistedEntity implements IReferencedData {
    public String name;

    @Override
    @BsonIgnore
    @JsonIgnore
    public FacilityCategoryRef getRef() {
        FacilityCategoryRef ref = new FacilityCategoryRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }
}
