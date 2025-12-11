package logicole.common.datamodels.space;

public enum ERoomDiscrepancyType {
    UNRESOLVED_ROOMS_IN_FLOOR_PLAN("Unresolved rooms in floor plan"),
    SIZE_DIFFERENT("Size different"),
    NOT_FOUND_IN_FLOOR_PLAN("Not found in floor plan"),
    NOT_FOUND_IN_DATABASE("Not found in database"),
    NO_DISCREPANCY("No discrepancy");
    
    public final String displayText;

    ERoomDiscrepancyType(String displayText){
        this.displayText = displayText;
    }
}
