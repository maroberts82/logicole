package logicole.common.datamodels.asset.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;
import org.bson.codecs.pojo.annotations.BsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RegulatoryComplianceAction extends PersistedEntity implements IReferencedData {
    @BsonProperty
    public String name;
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    @Override
    @BsonIgnore
    @JsonIgnore
    public RegulatoryComplianceActionRef getRef() {
        RegulatoryComplianceActionRef ref = new RegulatoryComplianceActionRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }
}
