package logicole.common.datamodels.space;

import java.util.List;

public class BulkDataFieldUpdate {
	public static final String DATA_NAME_AUDIT = "Audit Data";
	public static final String DATA_NAME_CATEGORY_CODE = "Category Code";
	public static final String DATA_NAME_CLEANING_REQUIREMENT = "Cleaning Requirement";
	public static final String DATA_NAME_CURRENT_ROOM_TYPE_CODE = "Current Room Type and Code";
	public static final String DATA_NAME_DESIGN_ROOM_TYPE_CODE = "Design Room Type and Code";
	public static final String DATA_NAME_DMIS = "Defense Medical Information System (DMIS)"; 
	public static final String DATA_NAME_FLOOR = "Floor";
	public static final String DATA_NAME_ROOMNAME = "Name";
	public static final String DATA_NAME_SIGNAGENAME = "Signage Name";
	public static final String DATA_NAME_TAG = "Tag";
	public static final String DATA_NAME_VACANT = "Vacant";
    public static final String DATA_NAME_PRIMARY_OCCUPANCY = "Primary Occupant";

    public static final String DATA_NAME_HAZARD = "Hazards";
    public static final String DATA_NAME_ATTRIBUTE = "Attributes";
    public static final String DATA_NAME_SHARED_OCCUPANCY = "Shared Occupancy";
    public static final String DATA_NAME_ZONE = "Zones";

	public String dataName;
	public List<BulkFieldUpdateValue> dataValues;
}
