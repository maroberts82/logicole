package logicole.common.datamodels.space;

import java.util.Map;

public class BulkFieldUpdateValue {
	public static final String ACTION_ADD = "ADD";
	public static final String ACTION_REMOVE = "REMOVE";
	public static final String ACTION_UPDATE = "UPDATE";

	public Map<String, Object> updateValues;
	public String updateAction = ACTION_UPDATE; 
}
