package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieZoneImportSummary extends COBieImportBase {
    public String zoneName;
    public String zoneCategory;
    public String zoneDescription;

    public List<String> roomNumbers;
    public FacilityRef facilityRef;
}