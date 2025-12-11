package logicole.common.datamodels.realproperty.address;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressStreetType extends PersistedEntity implements IReferencedData {

    public String code;
    public String title;

    @Override
    @BsonIgnore
    @JsonIgnore
    public AddressStreetTypeRef getRef() {
        AddressStreetTypeRef ref = new AddressStreetTypeRef();
        ref.id = getId();
        ref.code = code;
        ref.title = title;
        return ref;
    }
}
