package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ImpactType extends PersistedEntity implements IReferencedData {
    public String name;

    @Override
    @BsonIgnore
    @JsonIgnore
    public ImpactTypeRef getRef() {
        ImpactTypeRef ref = new ImpactTypeRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }

}
