package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realproperty.lookupdata.facility.MainAccountCodeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.OrganizationCodeRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class FacilityFunding {
    public String facilityId;
    public Integer estimatedUsefulQty;
    public MainAccountCodeRef replacementFundRef;
    public OrganizationCodeRef replacementFundingOrgRef;
    public MainAccountCodeRef modernizationFundRef;
    public OrganizationCodeRef modernFundingOrgRef;
    public OrganizationCodeRef financialReportingOrgRef;
    public MonetaryValue currentDepreciation;
    public MonetaryValue totalDepreciation;
    public MonetaryValue plantReplacementValue;
    public MonetaryValue annualOperatingCost;
    @LcJsonFormatDate
    public Date rpaPlacedInServiceDate;
    public Boolean hasCipPhase;
}
