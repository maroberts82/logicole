package logicole.common.datamodels.space;

import java.util.List;

public class RoomTypeAndCodeBulkUpdate {
	public static final String DATA_NAME_CURRENT = "Current Room Type and Code";
	public static final String DATA_NAME_DESIGN = "Design Room Type and Code";
	
    public String dataName;
	public List<String> roomIds ;
	public String roomCode;
	public String roomTypeId;
}
