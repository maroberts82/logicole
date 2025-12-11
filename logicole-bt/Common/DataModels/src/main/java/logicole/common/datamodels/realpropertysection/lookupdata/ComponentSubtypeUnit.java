package logicole.common.datamodels.realpropertysection.lookupdata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ComponentSubtypeUnit extends PersistedEntity  implements IReferencedData {
    public String code;
    public String description;
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    @Override
    @BsonIgnore
    @JsonIgnore
    public ComponentSubtypeUnitRef getRef() {
        ComponentSubtypeUnitRef ref = new ComponentSubtypeUnitRef();
        ref.id = getId();
        ref.description = description;
        ref.code = code;
        return ref;
    }
}
