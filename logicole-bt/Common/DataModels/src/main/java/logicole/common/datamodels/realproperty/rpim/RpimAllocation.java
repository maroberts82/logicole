package logicole.common.datamodels.realproperty.rpim;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RpimAllocation extends PersistedEntity {
    public String realPropertySiteUniqueIdentifier;
    public String realPropertyUniqueIdentifier;
    public String facilityNumber;
    public String assetAllocationCurrentUseCATCode;
    public String assetAllocationCurrentUseFACCode;
    public String assetAllocationCurrentUseFACName;
    public String assetAllocationOperationalFundSourceCode;
    public String assetAllocationOperationalFundingOrganizationCode;
    public String assetAllocationOperationalFundingOrganizationName;
    public String assetAllocationSharedUseIndicator;
    public String assetAllocationSizeQuantity;
    public String assetAllocationSizeUnitOfMeasureCode;
    public String assetAllocationSizeUnitOfMeasureName;
    public String assetAllocationSustainmentFundCode;
    public String assetAllocationSustainmentOrganizationCode;
    public String assetAllocationSustainmentOrganizationName;
    public String assetAllocationUserOrganizationCode;
    public String assetAllocationUserOrganizationName;
    public String reimbursableAgreementSupportCode;
    public String reimbursableAgreementSupportDescription;
}
