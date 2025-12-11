package logicole.common.datamodels.report;

public enum EReportNames {
    DD_FORM_1391("ddForm1391"),
    WORK_LOAD_SUMMARY("workLoadSummary");

    public final String displayText;

    EReportNames(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
