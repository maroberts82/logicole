package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.facility.Facility;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityWrapper extends BaseFacilityWrapper {
    public final Facility facility;

    public FacilityWrapper(Facility facility, ERealPropertyAction action){
        super(facility.getId(), facility.siteDodaac, ERealPropertyType.FACILITY, action);

        this.facility = facility;
    }
}
