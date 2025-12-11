package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FunctionalCapability extends PersistedEntity implements IReferencedData {

    public String code;
    public String definition;

    @Override
    @BsonIgnore
    @JsonIgnore
    public FunctionalCapabilityRef getRef() {
        FunctionalCapabilityRef ref = new FunctionalCapabilityRef();
        ref.id = getId();
        ref.code = code;
        ref.definition = definition;
        return ref;
    }
}