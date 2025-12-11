package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class Restriction extends PersistedEntity implements IReferencedData {

    public String code;
    public String type;
    public String description;


    @Override
    @BsonIgnore
    @JsonIgnore
    public RestrictionRef getRef() {
        RestrictionRef ref = new RestrictionRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}
