package logicole.common.datamodels.inventory.Audit;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AuditStatus extends PersistedEntity implements IReferencedData {
    public String name;

    @Override
    @JsonIgnore
    @BsonIgnore
    public AuditStatusRef getRef() {
        AuditStatusRef ref = new AuditStatusRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }

}

