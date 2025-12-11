package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.FundingNodeManager;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("targetAmountNegativeBalanceValidator")
public class TargetAmountNegativeBalanceValidator implements IFundingSourceValidation {

    @Inject
    private FundingNodeManager fundingNodeManager;

    @Override
    public List<String> validate(FundingSource fundingSource) {
        List<String> messages = new ArrayList<>();
        MonetaryValue zero = new MonetaryValue();
        if (fundingSource.target == null || fundingSource.target.compareTo(zero) == 0) {
            messages.add("Target not provided");
        } else {
            if (fundingSource.getId() != null) {
                List<FundingNode> nodes = fundingNodeManager.getFundingNodesWithFundingSourceId(fundingSource.getId());

                MonetaryValue total = new MonetaryValue();
                for (FundingNode node : nodes) {
                    total = total.add(node.balances.total);
                }

                if (fundingSource.target.compareTo(total) < 0) {
                    messages.add("Target is less than the total monies spent");
                }
            }
        }
        return messages;
    }
}
