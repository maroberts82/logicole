package logicole.common.datamodels.realproperty.address;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressType extends PersistedEntity implements IReferencedData {

    public String code;
    public String description;

    @Override
    @BsonIgnore
    @JsonIgnore
    public AddressTypeRef getRef() {
        AddressTypeRef ref = new AddressTypeRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}
