package logicole.common.datamodels.space.cobie.export;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.space.RoomAttribute;
import logicole.common.datamodels.space.RoomDataDrop;
import logicole.common.datamodels.space.RoomHazard;
import logicole.common.datamodels.space.RoomPhone;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SpaceCOBieExportData {
    public String spaceName;
    public String spaceLocalName;
    public String floorName;
    public Double spaceSize;
    public String spaceSizeUnit;
    public Double spacePerimeter;
    public String spacePerimeterUnit;
    public String currentSpaceTypeName;
    public String designCode;
    public String designCodeDescription;
    public String departmentName;
    public String serviceName;
    public String meprsCode;
    public String roomCode;
    public List<RoomPhone> phones;
    public List<RoomDataDrop> dataDrops;
    public List<RoomAttribute> attributes;
    public List<RoomHazard> hazards;
}
