package logicole.common.datamodels.space.lookupdata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class HazardType extends PersistedEntity implements IReferencedData {

    public String name;
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    @Override
    @BsonIgnore
    @JsonIgnore
    public HazardTypeRef getRef() {
        HazardTypeRef ref = new HazardTypeRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }
}