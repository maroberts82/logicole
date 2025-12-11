package logicole.common.datamodels.realproperty.lookupdata.installation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EpaRegion extends PersistedEntity implements IReferencedData {

    public String code;
    public String description;

    @Override
    @BsonIgnore
    @JsonIgnore
    public EpaRegionRef getRef() {
        EpaRegionRef ref = new EpaRegionRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}
