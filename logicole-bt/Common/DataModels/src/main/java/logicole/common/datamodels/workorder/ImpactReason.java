package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ImpactReason extends PersistedEntity implements IReferencedData {
    public String name;

    @Override
    @BsonIgnore
    @JsonIgnore
    public ImpactReasonRef getRef() {
        ImpactReasonRef ref = new ImpactReasonRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }

}
