package logicole.common.datamodels.catalog;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class SpecialHandling extends PersistedEntity implements IReferencedData {
    public String code;
    public String description;
    public Integer dangerousGoodClassNum;
    public Float dangerousGoodSubClassNum;

    @Override
    @BsonIgnore
    @JsonIgnore
    public SpecialHandlingRef getRef() {
        SpecialHandlingRef ref = new SpecialHandlingRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}
