package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PriorityGroup extends PersistedEntity implements IReferencedData {

    public String name;
    public boolean isActive;
    public int priority;
    public OrganizationRef managedByNodeRef = new OrganizationRef();
    public EMaintenanceDomain workOrderDomain;

    @Override
    @BsonIgnore
    @JsonIgnore
    public PriorityGroupRef getRef() {
        PriorityGroupRef ref = new PriorityGroupRef();
        ref.id = getId();
        ref.name = name;
        ref.priority = priority;
        return ref;
    }

}
