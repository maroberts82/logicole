package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ConditionCode extends PersistedEntity implements IReferencedData {
    public String code;
    public String name;

    @Override
    @BsonIgnore
    @JsonIgnore
    public ConditionCodeRef getRef() {
        ConditionCodeRef ref = new ConditionCodeRef();
        ref.id = getId();
        ref.code = code;
        ref.name = name;
        return ref;
    }
}
