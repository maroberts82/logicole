package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class ClassificationType extends PersistedEntity implements IReferencedData {
    public String name;
    public boolean isActive; // Adding this so newly inserted items have and can set this property
    public OrganizationRef managedByNodeRef = new OrganizationRef();
    public EMaintenanceDomain workOrderDomain;

    @Override
    @JsonIgnore
    @BsonIgnore
    public ClassificationTypeRef getRef() {
        ClassificationTypeRef ctr = new ClassificationTypeRef();
        ctr.id = getId();
        ctr.name = this.name;
        return ctr;
    }
}
