package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Provider extends PersistedEntity implements IReferencedData {
    public String name;
    public String type;
    public List<String> parameters = new ArrayList<>();
    public boolean addContainerIdAsParameter;
    // other provider stuff

    @Override
    @BsonIgnore
    @JsonIgnore
    public ProviderRef getRef() {
        ProviderRef ref = new ProviderRef();
        ref.name = name;
        ref.id = getId();
        ref.type = type;
        ref.addContainerIdAsParameter = addContainerIdAsParameter;
        return ref;
    }
}
