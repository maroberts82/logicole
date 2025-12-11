package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class ControlledInventoryItemCode extends PersistedEntity implements IReferencedData {

    public String code;
    public String description;


    @Override
    @BsonIgnore
    @JsonIgnore
    public ControlledInventoryItemCodeRef getRef() {
        ControlledInventoryItemCodeRef ref = new ControlledInventoryItemCodeRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}


