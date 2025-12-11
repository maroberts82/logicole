package logicole.common.datamodels.workorder;

import logicole.common.datamodels.space.Floor;

import java.util.List;

public class FloorRooms {
    public String workOrderId;
    public String facilityId;
    public Floor floor;
    public List<String> roomNumbers;
}
