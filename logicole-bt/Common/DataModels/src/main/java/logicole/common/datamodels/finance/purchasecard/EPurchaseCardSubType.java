package logicole.common.datamodels.finance.purchasecard;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EPurchaseCardSubType {
    OBLIGATIONAL("Obligational"),
    BULK("Bulk");
    public final String displayText;

    EPurchaseCardSubType(String displayText) {
        this.displayText = displayText;
    }

   @JsonValue
   public String getJsonValue() {
      return this.displayText;
   }
}
