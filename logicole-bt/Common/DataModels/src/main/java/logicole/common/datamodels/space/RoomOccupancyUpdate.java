package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RoomOccupancyUpdate {
	public static final String ACTION_ADD = "ADD";
	public static final String ACTION_REMOVE = "REMOVE";
	

	public String updateAction = ACTION_ADD; 
	public String id;

	public Boolean isPrimary=false;
	public Double sharedSpace;          // Shared %
}
