package logicole.common.datamodels.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class TestEquipmentSpecialTool extends PersistedEntity implements IReferencedData {
    public String description;
    public OrganizationRef managedByNodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public TestEquipmentSpecialToolRef getRef() {
        TestEquipmentSpecialToolRef ref = new TestEquipmentSpecialToolRef();
        ref.id = getId();
        ref.description = this.description;
        ref.managedByNodeRef = this.managedByNodeRef;
        return ref;
    }
}
