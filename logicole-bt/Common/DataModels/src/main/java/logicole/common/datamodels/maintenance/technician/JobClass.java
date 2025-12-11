package logicole.common.datamodels.maintenance.technician;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class JobClass extends PersistedEntity implements IReferencedData {

    public String code;
    public String description;
    public OrganizationRef managedByNodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public JobClassRef getRef() {
        JobClassRef ref = new JobClassRef();
        ref.id = getId();
        ref.code = this.code;
        ref.description = this.description;
        return ref;
    }

}
