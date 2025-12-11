package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LaborRateFactor extends PersistedEntity implements IReferencedData {
    public String name;
    public Double factor;

    @Override
    @BsonIgnore
    @JsonIgnore
    public LaborRateFactorRef getRef() {
        LaborRateFactorRef ref = new LaborRateFactorRef();
        ref.id = getId();
        ref.name = name;
        ref.factor = factor;
        return ref;
    }

}
