package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundingNodeConfig extends PersistedEntity {
    public String id;
    public FinancialSystemRef financialSystemRef;
    public String type;
    public EFundingSourceSubType subType;
    public String displayLabel;
    public Boolean allowCreate;
    public Boolean allowRetire;
    public Boolean allowExpire;
    public Boolean allowUpdateOverride;
    public Boolean isEditable;
    public Boolean isTargetRequired;
    public Boolean isTargetEditable;
    public Boolean markForRollover;
    public Boolean hasSLOA;
    public Boolean hasChildLimit;
    public int childLimit;
    public RolloverConfig rolloverConfig; //TODO: remove hear and from data
    public String fundingNodeValidationOverride;
    public List<FundingNodeConfigChild> children;
    public boolean isDuplicateError;
    public boolean includeExpenseCenterUpdate;
    public List<FieldConfig> fieldConfig;
    public List<FundingSourceField> filters;
    public boolean allowManualFundedProgram;
    public Boolean useStationIdForAgencyAccounting;
    public boolean rolloverDefaultValue;
    public boolean isRolloverEditable;
}
