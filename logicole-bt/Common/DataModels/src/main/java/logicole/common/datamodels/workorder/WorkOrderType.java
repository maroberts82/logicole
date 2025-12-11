package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class WorkOrderType extends PersistedEntity implements IReferencedData {
    public String name;
    public boolean isActive;
    public OrganizationRef managedByNodeRef = new OrganizationRef();
    public EMaintenanceDomain workOrderDomain;

    @Override
    @JsonIgnore
    @BsonIgnore
    public WorkOrderTypeRef getRef() {
        WorkOrderTypeRef workOrderTypeRef = new WorkOrderTypeRef();
        workOrderTypeRef.id = getId();
        workOrderTypeRef.name = this.name;
        return workOrderTypeRef;
    }
}
