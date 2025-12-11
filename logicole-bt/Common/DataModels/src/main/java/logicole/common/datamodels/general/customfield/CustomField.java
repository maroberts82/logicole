package logicole.common.datamodels.general.customfield;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomField extends PersistedEntity implements IReferencedData {

    public String label;
    public ECustomFieldType fieldType;
    public OrganizationRef managedByNodeRef = new OrganizationRef();
    public String customizableTypeId;

    @Override
    @JsonIgnore
    @BsonIgnore
    public CustomFieldRef getRef() {
        CustomFieldRef ref = new CustomFieldRef();
        ref.id = getId();
        ref.label = this.label;
        ref.fieldType = this.fieldType;
        return ref;
    }
}
