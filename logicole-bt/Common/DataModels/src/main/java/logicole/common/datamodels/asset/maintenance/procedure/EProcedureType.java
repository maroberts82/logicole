package logicole.common.datamodels.asset.maintenance.procedure;

public enum EProcedureType {
    REGULATORY_COMPLIANCE("Regulatory Compliance"),
    PREVENTIVE("Preventive Maintenance"),
    OPERATIONS_CHECK("Operations Check"),
    RELIABILITY_CENTERED_MAINTENANCE("Reliability Centered Maintenance");

    public final String displayText;

    EProcedureType(String displayText) {
        this.displayText = displayText;
    }

}
