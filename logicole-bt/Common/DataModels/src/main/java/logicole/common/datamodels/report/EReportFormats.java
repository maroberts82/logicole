package logicole.common.datamodels.report;

public enum EReportFormats {
    PDF("pdf"),
    HTML("html");

    public final String displayText;

    EReportFormats(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
