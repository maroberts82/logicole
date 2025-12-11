package logicole.common.datamodels.space.cobie.export;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RoomCOBieExportData {
    public String spaceIdentifier;
    public String spaceLocalName;
}
