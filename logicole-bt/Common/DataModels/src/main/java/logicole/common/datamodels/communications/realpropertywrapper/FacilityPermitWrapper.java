package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.facility.FacilityPermit;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityPermitWrapper extends BaseFacilityWrapper {
    public final FacilityPermit facilityPermit;

    public FacilityPermitWrapper(FacilityPermit facilityPermit, ERealPropertyAction action){
        super(facilityPermit.getId(), facilityPermit.facilityRef.siteDodaac, ERealPropertyType.FACILITY_PERMIT, action);

        this.facilityPermit = facilityPermit;
    }
}
