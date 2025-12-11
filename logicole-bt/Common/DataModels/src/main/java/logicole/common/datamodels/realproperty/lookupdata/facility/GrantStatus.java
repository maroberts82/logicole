package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class GrantStatus extends PersistedEntity implements IReferencedData {
    public String code;
    public String description;

    @Override
    @BsonIgnore
    @JsonIgnore
    public GrantStatusRef getRef() {
        GrantStatusRef ref = new GrantStatusRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}
