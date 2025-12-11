package logicole.common.datamodels.report;

public enum EReportModules {
    FORMS("forms"),
    WORK_ORDER("workorder");

    public final String displayText;

    EReportModules(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
