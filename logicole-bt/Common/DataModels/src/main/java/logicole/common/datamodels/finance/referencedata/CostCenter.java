package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CostCenter extends PersistedEntity implements IReferencedData {
    public String code;
    public String category;
    public String description;
    public String description_long;
    public FinancialSystemRef financialSystemRef;
    public OrganizationRef managedByNodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public CostCenterRef getRef() {
        CostCenterRef ref = new CostCenterRef();
        ref.id = getId();
        ref.code = code;
        ref.category = category;
        ref.description = description;
        ref.description_long = description_long;
        return ref;
    }
}
