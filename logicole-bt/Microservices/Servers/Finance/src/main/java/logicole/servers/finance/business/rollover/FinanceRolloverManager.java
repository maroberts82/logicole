package logicole.servers.finance.business.rollover;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.servers.business.BaseManager;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import logicole.servers.finance.dao.FundingSourceDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class FinanceRolloverManager extends BaseManager {

    @Inject
    private FundingSourceDao fundingSourceDao;
    @Inject
    private RolloverProcessor rolloverProcessor;
    @Inject
    private FinanceCommonUtil financeCommonUtil;

    public void rolloverOrg(String orgId) {
        // this will generally be run after 10/1
        String previousFiscalYear = financeCommonUtil.getPreviousFiscalYear();
        List<FundingSource> rolloverFundingSources = fundingSourceDao.findByOrgRollover(
                orgId, previousFiscalYear);

        for (FundingSource fundingSource : rolloverFundingSources) {
            rolloverProcessor.rollover(fundingSource);
        }
    }


}
