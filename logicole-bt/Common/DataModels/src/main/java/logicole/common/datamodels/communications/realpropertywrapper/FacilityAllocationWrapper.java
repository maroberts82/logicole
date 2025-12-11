package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.facility.FacilityAllocation;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityAllocationWrapper extends BaseFacilityWrapper {
    public final FacilityAllocation facilityAllocation;

    public FacilityAllocationWrapper(FacilityAllocation facilityAllocation, ERealPropertyAction action){
        super(facilityAllocation.getId(), facilityAllocation.facilityRef.siteDodaac, ERealPropertyType.FACILITY_ALLOCATION, action);

        this.facilityAllocation = facilityAllocation;
    }

}
