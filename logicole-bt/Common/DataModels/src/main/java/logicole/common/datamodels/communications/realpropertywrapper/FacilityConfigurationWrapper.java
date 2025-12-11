package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.facility.FacilityConfiguration;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityConfigurationWrapper extends BaseFacilityWrapper {
    public final FacilityConfiguration facilityConfiguration;

    public FacilityConfigurationWrapper(FacilityConfiguration facilityConfiguration, ERealPropertyAction action){
        super(facilityConfiguration.getId(), facilityConfiguration.facilityRef.siteDodaac, ERealPropertyType.FACILITY_CONFIGURATION, action);

        this.facilityConfiguration = facilityConfiguration;
    }
}