package logicole.common.datamodels.communications.realpropertywrapper;

public enum ERealPropertyType {
    // A max length of 13 is required because of the size of the Oracle table column DMLES.ES_COMMUNICATION_QUEUE.ESCOMM_TXN_TYPE
    FACILITY("Facility", "FACILITY"),
    FACILITY_ALLOCATION("Facility Allocation", "FAC_ALLOC"),
    FACILITY_CONFIGURATION("Facility Configuration","FAC_CONFIG"),
    FACILITY_PERMIT("Facility Permit", "FAC_PERMIT"),
    FACILITY_REVIEW("Facility Review", "FAC_REVIEW"),
    FACILITY_OCCUPANCY("Facility Occupancy", "FAC_OCCUPANCY"),
    FACILITY_FUNCTION("Facility Function", "FAC_FUNCTION"),
    FACILITY_MEASUREMENT_PRIMARY("Facility Primary Measurement", "FAC_MEAS_PRI"),
    FACILITY_MEASUREMENT_SECONDARY("Facility Secondary Measurement", "FAC_MEAS_SEC"),
    FACILITY_NOTE("Facility Note","FAC_NOTE"),
    INSTALLATION("Installation", "INSTALLATION"),
    SITE("Site", "SITE");

    public final String displayText;
    public final String dmlssValue;

    ERealPropertyType(String displayText, String dmlssValue) {
        this.displayText = displayText;
        this.dmlssValue = dmlssValue;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
