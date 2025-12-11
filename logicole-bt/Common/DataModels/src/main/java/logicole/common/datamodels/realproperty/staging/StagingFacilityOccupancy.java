package logicole.common.datamodels.realproperty.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StagingFacilityOccupancy extends PersistedEntity {
    public String siteDodaac;
    public String installationName;
    public String rpsuid;
    public String siteName;
    public String dmlssFacilitySerial;
    public String facilityNumber;
    public String facilityName;
    public String facilityRpuid;
    public String occupancyTypeRefType;
    public String nfpaConstructionTypeRefName;
    public String dmlssOccupancySerial;
}
