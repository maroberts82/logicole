package logicole.common.datamodels.system;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Tag extends PersistedEntity implements IReferencedData {

    public String name;
    public OrganizationRef tagManagedByNodeRef;
    public EBusinessArea businessArea;

    @Override
    @BsonIgnore
    @JsonIgnore
    public TagRef getRef() {
        TagRef ref = new TagRef();
        ref.id = this.getId();
        ref.name = this.name;
        return ref;
    }
}
