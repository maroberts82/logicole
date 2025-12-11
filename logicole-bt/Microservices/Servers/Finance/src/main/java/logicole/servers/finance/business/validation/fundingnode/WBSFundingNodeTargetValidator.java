package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("wbsFundingNodeTargetValidator")
public class WBSFundingNodeTargetValidator implements IFundingNodeValidation {

    @Override
    public List<String> validate(FundingNode fundingNode, String parentId) {
        List<String> messages = new ArrayList<>();

        MonetaryValue target = fundingNode.target;
        MonetaryValue total = fundingNode.balances.total;

        if (target.compareTo(total) < 0 ) {
            messages.add("Total usage is greater than the target");
        }

        return messages;
    }

    @Override
    public List<String> validate(FundingNodeChild fundingNodeChild, String parentId) {
        return new ArrayList<>();
    }

}
