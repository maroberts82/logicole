package logicole.common.datamodels.space;

import java.util.ArrayList;
import java.util.List;

public class RoomOccupancyBulkUpdates {
	public List<String> roomIds = new ArrayList<>();
	public List<RoomOccupancyUpdate> roomOccupancyUpdates = new ArrayList<>();
}
