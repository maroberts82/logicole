package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AccountingClassification extends PersistedEntity implements IReferencedData {
    public String code;
    public String description;
    public String costCenter;
    public String fiscalYear;
    public int duration;
    public FundCodeRef fundCodeRef;
    public FinancialSystemRef financialSystemRef;
    public OrganizationRef managedByNodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public AccountingClassificationRef getRef() {
        AccountingClassificationRef ref = new AccountingClassificationRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}
