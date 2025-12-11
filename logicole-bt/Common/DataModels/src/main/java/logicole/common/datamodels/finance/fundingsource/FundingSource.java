package logicole.common.datamodels.finance.fundingsource;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.FundingSourceField;
import logicole.common.datamodels.finance.IDynamicStatus;
import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.util.ListUtil;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundingSource extends PersistedEntity implements IReferencedData, IDynamicStatus {

    public String name;
    public String description;
    public OrganizationRef owningOrg = new OrganizationRef();
    public OrganizationRef managedByNodeRef = new OrganizationRef();
    @BsonIgnore
    public EFundingStatus status;
    public EFundingSourceType type;
    public EFundingSourceSubType subType;
    public Integer duration;
    public Date beginDate;
    public Date endDate;
    public String startFiscalYear;
    public String endFiscalYear;
    public String rolloverToId;
    public String rolloverFromId;
    public String memorandumReason;
    //public MonetaryValue target;
    public MonetaryValue target = new MonetaryValue(0);
    public FinancialSystemRef financialSystemRef = new FinancialSystemRef();
    public SLOA sloa = new SLOA();
    public List<FundingSourceField> financialSystemFields = new ArrayList<>();
    // add list fields from map with configuration (label, fieldName, isRequired, validation)
    public boolean isEditable; // transient
    public MonetaryValue cumulativeFundAmount = new MonetaryValue(0);
    //public MonetaryValue cumulativeFundAmount = new MonetaryValue(); // transient or separate call
    public Date retiredDate;
    public Date expiredDate;
    public Date closedDate;
    public String availableBalanceCalculation;
    public String fundIdentification;
    @JsonIgnore
    public int uniqueHash;
    public String association;
    public String migrationKey;
    public boolean isRollover;

    @JsonIgnore
    @BsonIgnore
    public String getFinancialSystemFieldValue(EFundingSourceFieldName name) {
        String fieldValue = "";
        Optional<FundingSourceField> fundingSourceField = financialSystemFields.stream()
                .filter(field -> field.name.equals(name.getJsonValue())).findFirst();
        if (fundingSourceField.isPresent()) {
            fieldValue = fundingSourceField.get().value;
        }
        return fieldValue;
    }

    @Override
    @JsonIgnore
    @BsonIgnore
    public FundingSourceRef getRef() {
        FundingSourceRef ref = new FundingSourceRef();
        ref.type = type;
        ref.subType = subType;
        ref.id = getId();
        ref.name = name;
        ref.sloa = sloa;
        ref.beginDate = beginDate;
        ref.endDate = endDate;
        ref.owningOrg = owningOrg;
        ref.financialSystemRef = financialSystemRef;
        ref.availableBalanceCalculation = availableBalanceCalculation;
        ref.association = association;
        ref.status = status;
        return ref;
    }

    public String getFinancialSystemField(String fieldName) {
        String retval = "";
        for (FundingSourceField fsf : this.financialSystemFields) {
            if (fsf.name.equals(fieldName)) {
                retval = fsf.value;
            }
        }
        return retval;
    }

    public void setFinancialSystemField(String fieldName, String value) {
        if (ListUtil.isEmpty(financialSystemFields)) {
            FundingSourceField fsf = new FundingSourceField();
            fsf.value = value;
            fsf.name = fieldName;
            financialSystemFields.add(fsf);
        } else {
            for (FundingSourceField fsf : this.financialSystemFields) {
                if (fsf.name.equals(fieldName)) {
                    FundingSourceField newfsf = fsf;
                    newfsf.value = value;
                    this.financialSystemFields.set(this.financialSystemFields.indexOf(fsf), newfsf);
                }
            }
        }
    }

    @Override
    public Date getClosedDate() {
        return closedDate;
    }

    @Override
    public Date getExpiredDate() {
        return expiredDate;
    }

    @Override
    public Date getRetiredDate() {
        return retiredDate;
    }

    @Override
    public void setStatus(EFundingStatus status) {
        this.status = status;
    }

}
