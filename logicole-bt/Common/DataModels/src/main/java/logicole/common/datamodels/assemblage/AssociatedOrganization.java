package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssociatedOrganization extends PersistedEntity implements IReferencedData {
    public OrganizationRef managedByNodeRef;
    public String code;
    public String name;

    @Override
    @JsonIgnore
    @BsonIgnore
    public AssociatedOrganizationRef getRef() {
        AssociatedOrganizationRef ref = new AssociatedOrganizationRef();
        ref.id = getId();
        ref.code = code;
        ref.name = name;
        return ref;
    }
}
