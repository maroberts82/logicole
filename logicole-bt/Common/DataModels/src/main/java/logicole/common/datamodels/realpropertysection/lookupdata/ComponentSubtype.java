package logicole.common.datamodels.realpropertysection.lookupdata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.lookupdata.EMeasurementUnit;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class ComponentSubtype extends PersistedEntity implements IReferencedData {

    public String description;
    public EMeasurementUnit measurementUnit;
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    @Override
    @BsonIgnore
    @JsonIgnore
    public ComponentSubtypeRef getRef() {
        ComponentSubtypeRef ref = new ComponentSubtypeRef();
        ref.id = getId();
        ref.description = description;
        ref.measurementUnit = measurementUnit;
        return ref;
    }
}
