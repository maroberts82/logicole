package logicole.common.datamodels.finance;

import java.util.List;

public class FinanceDecisionCriteria {
    public String accountingSystem;
    public String eventType;
    public List<String> sourceType;
    public boolean isReimbursable;
    public boolean isReversal;
}
