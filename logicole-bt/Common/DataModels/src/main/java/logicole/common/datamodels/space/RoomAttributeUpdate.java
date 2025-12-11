package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RoomAttributeUpdate {
	public static final String ACTION_ADD = "ADD";
	public static final String ACTION_REMOVE = "REMOVE";
	
	public String id;
	public String name;
	public String type;
	public String value;
	public String updateAction = ACTION_ADD; 

}
