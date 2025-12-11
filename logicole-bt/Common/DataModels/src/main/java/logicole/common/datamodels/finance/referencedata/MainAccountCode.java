package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MainAccountCode extends PersistedEntity implements IReferencedData {
    public String  code;
    public String  description;
    public String  departmentRegularCode;
    public Boolean isFederal;
    public OrganizationRef managedByNodeRef;
    public MainAccountTypeRef mainAccountTypeRef;
    public List<EFundingSourceSubType> fundingSourceSubTypes;

    @Override
    @BsonIgnore
    @JsonIgnore
    public MainAccountRef getRef() {
        MainAccountRef ref = new MainAccountRef();
        ref.id = getId();
        ref.code = code;
        ref.departmentRegularCode = departmentRegularCode;
        return ref;
    }
}
