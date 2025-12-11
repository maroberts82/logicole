package logicole.common.datamodels.space.lookupdata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;
import logicole.common.datamodels.organization.OrganizationRef;

public class AttributeType extends PersistedEntity implements IReferencedData {

    public String name;
    public String type;
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    @Override
    @BsonIgnore
    @JsonIgnore
    public AttributeTypeRef getRef() {
        AttributeTypeRef ref = new AttributeTypeRef();
        ref.id = getId();
        ref.name = name;
        ref.type = type;
        return ref;
    }
}