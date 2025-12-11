package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ServiceProvider extends PersistedEntity implements IReferencedData {
    public String name;
    public ServiceRoles consumer = new ServiceRoles();
    // public Provider provider = new Provider();
    public String updatedBy;
    public Boolean isEnabled;

    @Override
    @BsonIgnore
    @JsonIgnore
    public ServiceProviderRef getRef() {
        ServiceProviderRef ref = new ServiceProviderRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }
}