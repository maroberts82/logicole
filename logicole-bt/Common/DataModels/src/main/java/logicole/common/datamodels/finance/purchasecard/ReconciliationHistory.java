package logicole.common.datamodels.finance.purchasecard;

import com.fasterxml.jackson.annotation.JsonValue;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.user.UserProfileRef;
import java.util.Date;

public class ReconciliationHistory extends PersistedEntity {
    public EReconciliationAction reconciliationAction;
    public Date bankStatementDate;
    public MonetaryValue bankStatementAmount;
    public Date occurredDate;
    public UserProfileRef byUser;
    public Date voidedDate;
    public UserProfileRef voidedByUser;
    public PurchaseCardRegisterRef purchaseCardRegisterRef;
    public ReconciliationPeriodRef reconciliationPeriodRef;

    public enum EReconciliationAction {
        PAYMENT("Payment"),
        DISPUTE("Dispute");

        public final String displayText;

        EReconciliationAction(String displayText) {
            this.displayText = displayText;
        }

        @JsonValue
        public String getDisplayText() {
            return displayText;
        }
    }

}
