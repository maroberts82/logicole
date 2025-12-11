package logicole.common.datamodels.realpropertysection.lookupdata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;


@JsonIgnoreProperties(ignoreUnknown = true)
public class PaintType extends PersistedEntity implements IReferencedData {
    public String type;
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    @Override
    @BsonIgnore
    @JsonIgnore
    public PaintTypeRef getRef() {
        PaintTypeRef ref = new PaintTypeRef();
        ref.id = getId();
        ref.type = type;
        return ref;
    }

}
