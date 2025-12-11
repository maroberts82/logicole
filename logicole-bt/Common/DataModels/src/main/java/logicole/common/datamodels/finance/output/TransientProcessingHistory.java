package logicole.common.datamodels.finance.output;

import logicole.common.datamodels.finance.FinanceDecision;
import logicole.common.datamodels.finance.FundingParentChild;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.response.Balances;

public class TransientProcessingHistory {

    public FinanceDecision decision;
    public FundingParentChild fpc;
    public FinanceItem item;
    public Balances parentDiff;

    public TransientProcessingHistory() {}

    public TransientProcessingHistory(FinanceDecision decision, FundingParentChild fpc, FinanceItem item, Balances parentDiff) {
        this.decision = decision;
        this.fpc = fpc;
        this.item = item;
        this.parentDiff = parentDiff;
    }
}
