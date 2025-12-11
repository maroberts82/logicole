package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NfpaConstructionType extends PersistedEntity implements IReferencedData {
    public String name;

    @Override
    @BsonIgnore
    @JsonIgnore
    public NfpaConstructionTypeRef getRef() {
        NfpaConstructionTypeRef ref = new NfpaConstructionTypeRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }
}
