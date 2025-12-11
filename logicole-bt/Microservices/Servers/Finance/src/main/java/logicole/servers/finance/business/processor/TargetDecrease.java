package logicole.servers.finance.business.processor;

import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.FundingParentChild;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceWrapper;
import logicole.common.datamodels.finance.output.FinanceOutput;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.request.RequestGroup;
import logicole.common.datamodels.finance.response.Balances;
import logicole.servers.finance.business.FundingSourceManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;

@ApplicationScoped
@Named("targetDecrease")
public class TargetDecrease extends BaseFinanceProcessor implements IFinanceProcessor {

    @Inject
    private FundingSourceManager fundingSourceManager;

    public static final boolean processOnce = true;


    @Override
    protected void applyValues(Balances balances, List<FundingCategory> categories, FinanceItem item, String fundSourceId) {

        logger.info("Decrease Target - going to apply the data");

        FundingSourceWrapper fundingSourceWrapper = fundingSourceManager.getFundingSourceById(fundSourceId);
        FundingSource fundingSource = fundingSourceWrapper.fundingSource;
        fundingSource.target = fundingSource.target.subtract(item.amount);
        fundingSourceManager.updateFundingSource(fundingSourceWrapper);

    }

    @Override
    public boolean getProcessOnce() {
        return processOnce;
    }

    @Override
    public void generateOutput(RequestGroup requestGroup, FinanceItem item,FundingParentChild fundingNodes, FinanceOutput financeOutput) {
        //outputFactory.buildCredit(requestGroup, item, true, false, financeOutput);
    }
}
