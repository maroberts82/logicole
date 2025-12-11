package logicole.servers.slep.utils;

public class ErrMsgStr
{
	private ErrMsgStr () {}
	
    public static final  String STR_ERR_INVALID_INPUT = "Some of the input value(s) are invalid.";
    public static final  String STR_ERR_INVALID_ACTION = "Invalid Action.";
    public static final  String STR_ERR_NO_PRIVILEGE_4_ACTION = "No permission for this operation.";

    //exception
    public static final  String STR_ERR_DATAACCESS_EXCEPTION = "Some exception occurs inside the persistence layer or JDBC driver.";
    public static final  String STR_ERR_INVALID_ID = "The ID is invalid.";
    public static final  String STR_ERR_ENTITY_NOT_EXIST = "The requested record doesn't exist.";
    public static final  String STR_ERR_ENTITY_ALREADY_EXIST = "The record already exists.";

    //lot number service errors
    public static final  String STR_ERR_LOTNUMBER_NOT_EXISTS = "Lot number doesn't exist.";
    public static final  String STR_ERR_LOTNUMBER_ALREADY_EXISTS = "Lot number already exists.";
    public static final  String STR_ERR_LOTNUMBER_APPROVAL_STATUS = "Wrong approval status of the lot number.";
    public static final  String STR_ERR_LOTNUMBER_CATALOG_NOT_EXIST = "NSN does not exist.";
    public static final  String STR_ERR_LOTNUMBER_EMPTY_ORIG_EXP = "OriginalExpDate cannot be empty.";
    public static final  String STR_ERR_LOTNUMBER_EMPTY_NDC = "NDC cannot be empty.";

    //inventory service errors
    public static final  String STR_ERR_INVENTORY_DODAAC_NOT_EXISTS = "Specified DoDAAC does not exist.";
    public static final  String STR_ERR_INVENTORY_LOTNUMBER_DUPLICATE = "Lot Number may not be repeated.";
    public static final  String STR_ERR_INVENTORY_LOTNUMBER_NOT_ADDABLE = "Input contains a lot number that may not be added to inventory.";
    public static final  String STR_ERR_INVENTORY_DODAAC_REQUIRED = "DoDAAC ID is required";
    
    //project service errors
    public static final  String ERR_PROJECT_LOTNUMBER_NOT_ADDABLE = "Input contains a lot number that may not be added to a project.";
    public static final  String ERR_PROJECT_NOT_EDITABLE = "Edits may not be made to the project.";
    public static final  String ERR_PROJECT_LOTS_NOT_VERIFIED = "All Lot Numbers must be verified before the project can be marked as complete.";
    public static final  String ERR_PROJECT_NOT_VERIFIABLE  = "Project results may not be verified.";
    public static final  String ERR_PROJECT_NOT_COMPLETABLE = "Project may not be marked as completed.";
    public static final  String ERR_PROJECT_NOT_FDA_STATUS = "Status is not valid.";

    // user service errors
    public static final  String STR_ERR_USER_NOT_EXISTS = "User doesn't exist.";
    public static final  String STR_ERR_USER_INVALID_SERVICE = "Invalid service is assigned";
    public static final  String STR_ERR_USER_INVALID_DODAAC = "Invalid DoDAAC(s) are assigned";
    public static final  String STR_ERR_USER_GET_PROFILE = "Failed to get the user profile.";


    // common service errors
    public static final  String STR_ERR_MANUFACTURER_ALREADY_EXISTS= "Manufacturer name already exists.";
    public static final  String STR_ERR_MANUFACTURER_NOT_AVAIL = "The input \"Manufacturer\" is not in the available manufacturer list";
}
