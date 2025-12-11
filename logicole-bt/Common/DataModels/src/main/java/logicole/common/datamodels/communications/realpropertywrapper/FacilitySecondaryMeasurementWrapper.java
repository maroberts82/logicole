package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilitySecondaryMeasurementWrapper extends FacilityMeasurementWrapper {
    public FacilitySecondaryMeasurementWrapper(FacilityMeasurement facilityMeasurement, ERealPropertyAction action){
        super(facilityMeasurement, ERealPropertyType.FACILITY_MEASUREMENT_SECONDARY, action);
    }


}
