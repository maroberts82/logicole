package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DestructionMethod extends PersistedEntity implements IReferencedData {
    public String name;
    public boolean isActive;

    @Override
    @BsonIgnore
    @JsonIgnore
    public DestructionMethodRef getRef() {
        DestructionMethodRef ref = new DestructionMethodRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }

}
