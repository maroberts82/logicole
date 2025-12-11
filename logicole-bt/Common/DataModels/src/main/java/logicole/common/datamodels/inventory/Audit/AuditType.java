package logicole.common.datamodels.inventory.Audit;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AuditType extends PersistedEntity implements IReferencedData {
    public String name;

    @Override
    @JsonIgnore
    @BsonIgnore
    public AuditTypeRef getRef() {
        AuditTypeRef ref = new AuditTypeRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }

}

