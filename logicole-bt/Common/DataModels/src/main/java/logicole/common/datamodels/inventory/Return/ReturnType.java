package logicole.common.datamodels.inventory.Return;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReturnType extends PersistedEntity implements IReferencedData {
    public String name;
    public String description;

    @Override
    @JsonIgnore
    @BsonIgnore
    public ReturnTypeRef getRef() {
        ReturnTypeRef ref = new ReturnTypeRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }

}
