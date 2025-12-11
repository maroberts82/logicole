package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.lookupdata.ZoneTypeRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class Zone extends PersistedEntity implements IReferencedData {
    public FacilityRef facilityRef;
    public String name;
    public String description;
    public ZoneTypeRef zoneTypeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public ZoneRef getRef() {
        ZoneRef ref = new ZoneRef();
        ref.id = getId();
        ref.name = name;
        ref.description = description;
        ref.zoneTypeRef = zoneTypeRef;
        return ref;
    }
}
