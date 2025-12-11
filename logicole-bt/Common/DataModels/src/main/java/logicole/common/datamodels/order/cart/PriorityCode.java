package logicole.common.datamodels.order.cart;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PriorityCode extends PersistedEntity implements IReferencedData {
    public String code;
    public String description;
    public String designator;
    public String value;

    @Override
    @JsonIgnore
    @BsonIgnore
    public PriorityCodeRef getRef() {
        PriorityCodeRef ref = new PriorityCodeRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        ref.designator = designator;
        ref.value = value;
        return ref;
    }
}
