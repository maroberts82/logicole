package logicole.common.datamodels.maintenance.activity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaintenanceActivity extends PersistedEntity implements IReferencedData {

    public String serviceName;
    public String serviceId;
    public OrganizationRef managedByNodeRef;
    public LaborRate laborRate;
    public boolean isDefault;
    public boolean isActive;

    @Override
    @BsonIgnore
    @JsonIgnore
    public MaintenanceActivityRef getRef() {
        MaintenanceActivityRef ref = new MaintenanceActivityRef();
        ref.id = getId();
        ref.serviceName = serviceName;
        ref.serviceId = serviceId;
        return ref;
    }

}
