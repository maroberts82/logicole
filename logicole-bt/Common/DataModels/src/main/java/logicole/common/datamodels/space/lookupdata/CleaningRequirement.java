package logicole.common.datamodels.space.lookupdata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class CleaningRequirement extends PersistedEntity implements IReferencedData {

    public String code;
    public String description;
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    @Override
    @BsonIgnore
    @JsonIgnore
    public CleaningRequirementRef getRef() {
    	CleaningRequirementRef ref = new CleaningRequirementRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }

}
