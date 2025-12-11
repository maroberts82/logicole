package logicole.common.datamodels.space.cobie.export;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ZoneCOBieExportData {
    public String zoneName;
    public String zoneDescription;
    public String zoneTypeName;
    public List<RoomCOBieExportData> roomData;

    public ZoneCOBieExportData() {
        roomData = new ArrayList<>();
    }
}
