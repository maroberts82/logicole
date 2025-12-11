package logicole.common.datamodels.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MiscellaneousSupply extends PersistedEntity implements IReferencedData {
    public String description;
    public OrganizationRef managedByNodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public MiscellaneousSupplyRef getRef() {
        MiscellaneousSupplyRef ref = new MiscellaneousSupplyRef();
        ref.id = getId();
        ref.description = this.description;
        ref.managedByNodeRef = this.managedByNodeRef;
        return ref;
    }
}
