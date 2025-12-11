package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssemblyCategory extends PersistedEntity implements IReferencedData {
    
    public String code;
    public String description;
    public OrganizationRef managedByNodeRef = new OrganizationRef();
    
    @Override
    @JsonIgnore
    @BsonIgnore
    public AssemblyCategoryRef getRef() {
        AssemblyCategoryRef ref = new AssemblyCategoryRef(getId(), code, description);
        return ref;
    }
    
}
