package logicole.common.datamodels.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GenericPart extends PersistedEntity implements IReferencedData {
    public String number;
    public String description;
    public String manufacturer;
    public OrganizationRef managedByNodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public GenericPartRef getRef() {
        GenericPartRef ref = new GenericPartRef();
        ref.id = getId();
        ref.number = this.number;
        ref.description = this.description;
        ref.manufacturer = this.manufacturer;
        return ref;
    }
}
