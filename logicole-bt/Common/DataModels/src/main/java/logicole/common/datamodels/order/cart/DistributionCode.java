package logicole.common.datamodels.order.cart;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DistributionCode extends PersistedEntity implements IReferencedData {
    public String code;
    public String description;

    @Override
    @JsonIgnore
    @BsonIgnore
    public DistributionCodeRef getRef() {
        DistributionCodeRef ref = new DistributionCodeRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;

        return ref;
    }

}
