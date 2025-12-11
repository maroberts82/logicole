package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;

@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class FacilityMeasurementWrapper extends BaseFacilityWrapper {
    public final FacilityMeasurement facilityMeasurement;

    public FacilityMeasurementWrapper(FacilityMeasurement facilityMeasurement, ERealPropertyType realPropertyType, ERealPropertyAction action){
        super(facilityMeasurement.getId(), facilityMeasurement.facilityRef.siteDodaac, realPropertyType, action);

        this.facilityMeasurement = facilityMeasurement;
    }


}
