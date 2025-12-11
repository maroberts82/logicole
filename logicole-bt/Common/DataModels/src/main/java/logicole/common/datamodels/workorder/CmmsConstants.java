package logicole.common.datamodels.workorder;

import java.util.List;

public class CmmsConstants {

    private CmmsConstants() {
        // Prevent instantiation
        throw new IllegalStateException("Utility Class");
    }

    // Constants related to status
    public static final String MAX_INSERT = "MAX_INSERT";
    public static final String MAX_UPDATE = "MAX_UPDATE";
    public static final String MAX_APPR = "MAX_APPR";
    public static final String MAX_WSCH = "MAX_WSCH";
    public static final String MAX_ASSIGNED = "MAX_ASSIGNED";
    public static final String MAX_CAN = "MAX_CAN";
    public static final String MAX_COMP = "MAX_COMP";
    public static final String MAX_CLOSE = "MAX_CLOSE";

    public static final List<String> VALID_ACTIONS =
            List.of(MAX_INSERT, MAX_UPDATE, MAX_APPR, MAX_WSCH, MAX_ASSIGNED, MAX_CAN, MAX_COMP, MAX_CLOSE);
    
    public static final List<String> VALID_UPDATE_ACTIONS =
            List.of(MAX_UPDATE, MAX_APPR, MAX_WSCH, MAX_ASSIGNED);

    public static final List<String> INVALID_ACTIONS_BEFORE_UPDATE =
            List.of(MAX_CAN, MAX_COMP, MAX_CLOSE);
    
    public static final List<String> VALID_ACTIONS_BEFORE_MAX_COMP =
            List.of(MAX_INSERT, MAX_UPDATE, MAX_APPR, MAX_WSCH, MAX_ASSIGNED);

    public static final List<String> VALID_ACTIONS_BEFORE_MAX_CAN =
            List.of(MAX_INSERT, MAX_UPDATE, MAX_APPR, MAX_WSCH, MAX_ASSIGNED);

    public static final List<String> VALID_ACTIONS_BEFORE_MAX_CLOSE =
            List.of(MAX_UPDATE, MAX_APPR, MAX_WSCH, MAX_ASSIGNED, MAX_CAN, MAX_COMP);

    // Constants related to CmmsErrors (NOTE---persisted in CmmsErrorType collection, errorType field)
    public static final String INFO_INVALID_SPACE = "Info: Invalid Space/Room";
    public static final String INFO_INVALID_RPE = "Info: Invalid RPE";
    public static final String INFO_INVALID_RPE_WORK_PERFORMED = "Info: Invalid RPE (Work Performed)";
    public static final String INFO_DEFAULT_SHOP = "Info: Default Shop Used";
    public static final String INFO_DEFAULT_SHOP_WORK_PERFORMED = "Info: Default Shop Used (Work Performed)";
    public static final String INFO_DEFAULT_PRIORITY_GROUP = "Info: Default Priority Group Used";
    public static final String INFO_DEFAULT_EXPENSE_CENTER = "Info: Default CMMS Expense Center Used";
    public static final String INFO_RPE_UPDATED = "Info: RPE Updated";
    public static final String INFO_SPACE_UPDATED = "Info: Space/Room Updated";
    public static final String ERROR_WO_ALREADY_EXISTS = "Error: Work Order Already Exists";
    public static final String ERROR_WO_ALREADY_CLOSED = "Error: Work Order Already Closed";
    public static final String ERROR_UPDATE_OUT_OF_SEQUENCE_OTHER = "Error: Update Out Of Sequence";
    public static final String ERROR_UPDATE_OUT_OF_SEQ_COMP = "Error: Update Out Of Sequence (Complete)";
    public static final String ERROR_UPDATE_OUT_OF_SEQ_CLOSE = "Error: Update Out Of Sequence (Close)";
    public static final String ERROR_UPDATE_OUT_OF_SEQ_CANCEL = "Error: Update Out Of Sequence (Cancel)";
    public static final String ERROR_OTHER = "Error: Other";
    public static final String ERROR_WO_NOT_FOUND = "Error: No Match Found For Work Order";
    public static final String ERROR_MULTIPLE_WO_FOUND = "Error: Multiple Work Orders Found";
    public static final String ERROR_MISSING_RPUID = "Error: Missing RPUID";
    public static final String ERROR_INVALID_SHOP = "Error: Invalid Shop";
    public static final String ERROR_INVALID_SHOP_OVERUSE_OF_DEFAULT = "Error: Invalid Shop (Overuse Of Default)";
    public static final String ERROR_INVALID_INSTALLATION = "Error: Invalid Installation";
    public static final String ERROR_INVALID_FACILITY = "Error: Invalid Facility";
    public static final String ERROR_INVALID_EXPENSE_CENTER = "Error: Invalid CMMS Expense Center";
    public static final String ERROR_INVALID_BUSINESS_CONTACT = "Error: Invalid Business Contact";
    public static final String ERROR_INSERT_OUT_OF_SEQ = "Error: Insert Out Of Sequence";
    public static final String ERROR_INACTIVE_INSTALLATION = "Error: Inactive Installation";
    public static final String ERROR_INACTIVE_FACILITY = "Error: Inactive Facility";
    public static final String ERROR_COST_UPDATE_ISSUES = "Error: Failed To Update Estimate/Actual Cost";
    public static final String ERROR_FACILITY_MISSING_SITE_ORG = "Error: Facility Missing Site Or Org";
    
    public static final String ERROR_INVALID_STATUS = "Error: Invalid Status";

    // Other Constants
    public static final String MAXIMO_UNKNOWN = "MAXIMO - UNKNOWN";
    public static final String DEFAULT_SKILL_CODE = "TBD";
    public static final String FACILITY_ORG_FUNCTION_RP_MAINTAINER = "Real Prop Maintainer";
}
