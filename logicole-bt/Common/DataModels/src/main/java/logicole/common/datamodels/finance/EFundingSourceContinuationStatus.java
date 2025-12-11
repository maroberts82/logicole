package logicole.common.datamodels.finance;

public enum EFundingSourceContinuationStatus {
    ACTIVE("ACTIVE"),
    INACTIVE("INACTIVE");

    public final String displayText;

    EFundingSourceContinuationStatus(String displayText) {
        this.displayText = displayText;
    }

}
