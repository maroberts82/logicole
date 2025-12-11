package logicole.servers.finance.business.processor;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.FundingParentChild;
import logicole.common.datamodels.finance.output.FinanceOutput;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.request.RequestGroup;
import logicole.common.datamodels.finance.response.Balances;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;
import java.util.List;

@ApplicationScoped
@Named("commitmentAdd")
public class CommitmentAdd extends BaseFinanceProcessor implements IFinanceProcessor {

    @Override
    protected void applyValues(Balances balances, List<FundingCategory> categories, FinanceItem item, String fundSourceId) {

        logger.info("CommitmentAdd - going to apply the data");
        MonetaryValue itemTotal = item.amount.multiply(item.quantity);

        MonetaryValue currentVal = getCurrentValue(balances.commitments);
        balances.commitments = currentVal.add(itemTotal);

        Balances categoryBalances = new Balances();
        categoryBalances.commitments = itemTotal;

        List<FundingCategory> updatedCategories =
                fundingNodeUtils.applyCommodityBalanceChanges(categories, categoryBalances, item.commodityCodeRef);

        categories.clear();
        categories.addAll(updatedCategories);

    }

    @Override
    public void generateOutput(RequestGroup requestGroup, FinanceItem item, FundingParentChild fpc, FinanceOutput financeOutput) {
        outputFactory.buildCommitment(requestGroup, item, fpc, true, false, financeOutput);
    }
}
