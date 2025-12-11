package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.DmlssRealPropertyFunding;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CmmsExpenseCenter extends PersistedEntity implements IReferencedData {
    public String expenseCenterId;
    public String expenseCenterDescription;
    public String fiscalYear;
    public OrganizationRef managedByNodeRef;
    public boolean isDefault;
    
    public FundingNodeRef projectFundingNodeRef;
    public FundingNodeRef expenseFundingNodeRef;

    public DmlssRealPropertyFunding dmlssRealPropertyFunding;

    @JsonIgnore
    @BsonIgnore
    @Override
    public CmmsExpenseCenterRef getRef() {
        CmmsExpenseCenterRef cmmsExpenseCenterRef = new CmmsExpenseCenterRef();
        cmmsExpenseCenterRef.id = getId();
        cmmsExpenseCenterRef.expenseCenterId = expenseCenterId;
        cmmsExpenseCenterRef.expenseCenterDescription = expenseCenterDescription;
        return cmmsExpenseCenterRef;
    }
}
