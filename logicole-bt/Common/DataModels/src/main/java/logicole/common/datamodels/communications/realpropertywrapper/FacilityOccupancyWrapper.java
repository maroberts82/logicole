package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.facility.FacilityOccupancy;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityOccupancyWrapper extends BaseFacilityWrapper {
    public final FacilityOccupancy facilityOccupancy;

    public FacilityOccupancyWrapper(FacilityOccupancy facilityOccupancy, ERealPropertyAction action){
        super(facilityOccupancy.getId(), facilityOccupancy.facilityRef.siteDodaac, ERealPropertyType.FACILITY_OCCUPANCY, action);

        this.facilityOccupancy = facilityOccupancy;
    }
}