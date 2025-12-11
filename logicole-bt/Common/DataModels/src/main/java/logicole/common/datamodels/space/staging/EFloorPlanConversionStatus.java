package logicole.common.datamodels.space.staging;

public enum EFloorPlanConversionStatus {
    UNSPECIFIED ("Unspecified"),
    QUEUED ("Queued"),
    CONVERTING ("Converting"),
    CONVERTED ("Converted"),
    CONVERSION_ERROR ("Conversion Error");

    public String displayText;

    EFloorPlanConversionStatus(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
