package logicole.common.datamodels.space.cobie.export;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FloorCOBieExportData {
    public String floorName;
    public String floorDescription;
    public Double floorElevation;
    public Double floorHeight;
}
