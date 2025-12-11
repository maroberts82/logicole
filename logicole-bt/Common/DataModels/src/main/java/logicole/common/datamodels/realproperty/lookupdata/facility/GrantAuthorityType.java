package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class GrantAuthorityType extends PersistedEntity implements IReferencedData {

    public String code;
    public String name;
    public String description;

    @Override
    @BsonIgnore
    @JsonIgnore
    public GrantAuthorityTypeRef getRef() {
        GrantAuthorityTypeRef ref = new GrantAuthorityTypeRef();
        ref.id = getId();
        ref.code = code;
        ref.name = name;
        ref.description = description;
        return ref;
    }
}
