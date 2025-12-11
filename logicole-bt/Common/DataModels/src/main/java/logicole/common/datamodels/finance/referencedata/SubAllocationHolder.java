package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SubAllocationHolder extends PersistedEntity implements IReferencedData {
    public String code;
    public String description;
    public String limitCode;
    public OrganizationRef managedByNodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public SubAllocationHolderRef getRef() {
        SubAllocationHolderRef ref = new SubAllocationHolderRef();
        ref.id = getId();
        ref.code = code;
        ref.limitCode = limitCode;
        return ref;
    }
}
