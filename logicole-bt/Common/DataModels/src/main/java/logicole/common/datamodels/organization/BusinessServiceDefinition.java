package logicole.common.datamodels.organization;
import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

public class BusinessServiceDefinition extends PersistedEntity implements IReferencedData {
    public String name;
    public List<EngagementModelDefinition> engagementModelDefinitions = new ArrayList<>();

    public BusinessServiceDefinition() {}

    @Override
    @JsonIgnore
    @BsonIgnore
    public BusinessServiceDefinitionRef getRef() {
        BusinessServiceDefinitionRef ref = new BusinessServiceDefinitionRef();
        ref.id = getId();
        ref.name = name;
        ref.engagementModelDefinitions = engagementModelDefinitions;
        return ref;
    }
}
