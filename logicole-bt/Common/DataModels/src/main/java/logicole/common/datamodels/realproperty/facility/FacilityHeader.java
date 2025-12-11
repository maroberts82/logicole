package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaInterestTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaOperationalStatusRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class FacilityHeader {
    public String facilityId;
    public SiteRef siteRef;
    public String name;
    public String facilityNumber;
    public Boolean isPrimaryFacility;
    @LcJsonFormatDate
    public Date yearBuilt;
    public String facilityRpuid;
    public RpaInterestTypeRef rpaInterestTypeRef;
    public RpaOperationalStatusRef rpaOperationalStatusRef;
    public Boolean isFacilityActive;
    public OrganizationRef managedByNodeRef;
}
