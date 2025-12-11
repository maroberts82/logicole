package logicole.common.datamodels.finance.fundingsource;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EFundingSourceType {
    APPROPRIATION("Appropriation"),
    VENDOR_CREDIT("VendorCredit");

    public final String displayText;

    EFundingSourceType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
