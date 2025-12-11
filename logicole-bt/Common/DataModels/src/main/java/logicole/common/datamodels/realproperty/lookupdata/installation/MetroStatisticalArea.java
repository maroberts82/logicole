package logicole.common.datamodels.realproperty.lookupdata.installation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MetroStatisticalArea extends PersistedEntity implements IReferencedData {

    public String code;
    public String description;
    public String statisticalArea;
    public String principalCityName;
    public String fipsStateCode;
    public String fipsPlaceCode;

    @Override
    @BsonIgnore
    @JsonIgnore
    public MetroStatisticalAreaRef getRef() {
        MetroStatisticalAreaRef ref = new MetroStatisticalAreaRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}
