package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.facility.FacilityFunction;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityFunctionWrapper extends BaseFacilityWrapper {
    public final FacilityFunction facilityFunction;

    public FacilityFunctionWrapper(FacilityFunction facilityFunction, ERealPropertyAction action){
        super(facilityFunction.getId(), facilityFunction.facilityRef.siteDodaac, ERealPropertyType.FACILITY_FUNCTION, action);

        this.facilityFunction = facilityFunction;
    }
}
