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
@Named("surchargeAdd")
public class SurchargeAdd extends BaseFinanceProcessor implements IFinanceProcessor {

    @Override
    protected void applyValues(Balances balances, List<FundingCategory> categories, FinanceItem item, String fundSourceId) {

        logger.info("SurchargeAdd - going to apply the data");
        MonetaryValue itemTotal = item.amount.multiply(item.quantity);

        MonetaryValue currentVal = getCurrentValue(balances.surcharges);
        balances.surcharges = currentVal.subtract(itemTotal);

        Balances categoryBalances = new Balances();
        categoryBalances.surcharges = itemTotal;

        List<FundingCategory> updatedCategories =
                fundingNodeUtils.applyCommodityBalanceChanges(categories, categoryBalances, item.commodityCodeRef);

        categories.clear();
        categories.addAll(updatedCategories);
    }

    @Override
    public void generateOutput(RequestGroup requestGroup, FinanceItem item,FundingParentChild fundingNodes, FinanceOutput financeOutput) {
        outputFactory.buildSurcharge(requestGroup, item, true, false, financeOutput);
    }
}
