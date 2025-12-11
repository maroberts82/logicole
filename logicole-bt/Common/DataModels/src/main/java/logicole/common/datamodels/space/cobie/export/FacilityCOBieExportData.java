package logicole.common.datamodels.space.cobie.export;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityCOBieExportData {
    public String facilityNumber;
    public String facilityName;
    public String facilityTypeName;
    public String siteName;
    public String areaUnitOfMeasure;
    public Double areaMeasurement;
}
