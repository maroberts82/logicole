package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.realproperty.lookupdata.CommandClaimantRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FunctionalCapabilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.RecordTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaSustainabilityRef;

public class FacilityAdditional {
    public String facilityId;
    public RpaSustainabilityRef rpaSustainabilityRef;
    public String propertyRecord;
    public RecordTypeRef recordTypeRef;
    public CommandClaimantRef rpaCommandClaimantRef;
    public FunctionalCapabilityRef rpaCurrentUseFunctionRef;
    public Double rpaUtilizationRate;
    public Boolean isIncludedInMajorRangeTest;
    public String rpaNeigborhoodName;
    public String rpaDescription;
}
