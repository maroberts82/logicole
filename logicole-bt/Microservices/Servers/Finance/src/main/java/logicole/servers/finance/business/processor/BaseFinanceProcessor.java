package logicole.servers.finance.business.processor;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.BalancesDifferences;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.FundingParentChild;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.response.Balances;
import logicole.common.general.logging.ILogger;
import logicole.servers.finance.business.output.FinanceOutputFactory;
import logicole.servers.finance.business.utils.FundingNodeUtils;

import javax.inject.Inject;
import java.util.List;


public abstract class BaseFinanceProcessor implements IFinanceProcessor {
    @Inject
    ILogger logger;
    @Inject
    FinanceOutputFactory outputFactory;
    @Inject
    FundingNodeUtils fundingNodeUtils;

    public static final boolean PROCESS_ONCE = false;

    @Override
    public void process(BalancesDifferences diff, FinanceItem item, FundingParentChild fpc) {

        // retrieve the funding source from specific expense center
        String fundSourceId = fpc.child.fundingSourceRef.id;

        applyValues(diff.childDiff, diff.childCategories, item, fundSourceId);
        if (!getProcessOnce()) {
            applyValues(diff.parentDiff, diff.parentCategories, item, fundSourceId);
        }
    }

    // is overridden in places.
    public boolean getProcessOnce() {
        return PROCESS_ONCE;
    }

    protected abstract void applyValues(Balances balances, List<FundingCategory> categories, FinanceItem item, String fundSourceId);

    public MonetaryValue getCurrentValue(MonetaryValue value) {
        MonetaryValue currentVal = new MonetaryValue();
        if (value != null) {
            currentVal = value;
        }
        return currentVal;
    }
}
