package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realproperty.lookupdata.facility.MainAccountCodeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.OrganizationCodeRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class FacilityAcquisition {
    public String facilityId;
    public MonetaryValue acquisitionBasicCost;
    public MonetaryValue acquisitionCost;
    public OrganizationCodeRef acquisitionFundingOrgRef;
    public MainAccountCodeRef acquisitionFundRef;
    public MonetaryValue acquisitionRecordedCost;
    @LcJsonFormatDate
    public Date acquisitionDate;
}
