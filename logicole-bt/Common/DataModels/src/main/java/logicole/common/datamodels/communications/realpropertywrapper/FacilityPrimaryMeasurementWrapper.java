package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityPrimaryMeasurementWrapper extends FacilityMeasurementWrapper {
    public FacilityPrimaryMeasurementWrapper(FacilityMeasurement facilityMeasurement, ERealPropertyAction action){
        super(facilityMeasurement, ERealPropertyType.FACILITY_MEASUREMENT_PRIMARY, action);
    }


}
