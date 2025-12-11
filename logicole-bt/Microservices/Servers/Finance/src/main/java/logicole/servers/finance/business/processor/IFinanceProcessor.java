package logicole.servers.finance.business.processor;

import logicole.common.datamodels.finance.BalancesDifferences;
import logicole.common.datamodels.finance.FundingParentChild;
import logicole.common.datamodels.finance.output.FinanceOutput;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.request.RequestGroup;

public interface IFinanceProcessor {

    void process(BalancesDifferences diff,
                 FinanceItem item,
                 FundingParentChild fundParentChild);

    void generateOutput(RequestGroup requestGroup, FinanceItem item, FundingParentChild fpc, FinanceOutput financeOutput);

}
