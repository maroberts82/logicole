package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.*;
import logicole.servers.finance.business.FundingNodeManager;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("wbsFundingChildTargetValidator")
public class WBSFundingChildTargetValidator implements IFundingNodeValidation {

    @Inject
    private FundingNodeManager fundingNodeManager;

    @Override
    public List<String> validate(FundingNode childNode, String parentId) {
        return new ArrayList<>();
    }

    @Override
    public List<String> validate(FundingNodeChild childNode, String parentId) {
        List<String> messages = new ArrayList<>();
        ProcessingBalance parentNode = fundingNodeManager.getFundingNodeById(parentId);

        if (parentNode == null) {
            messages.add("Unable to validate target amount - parent not found");
            return messages;
        }

        MonetaryValue difference = childNode.target;

        if (childNode.id != null) {
            ProcessingBalance childNodeOriginal = fundingNodeManager.getFundingNodeById(childNode.id);
            if (childNodeOriginal != null) {
                difference = difference.subtract(childNodeOriginal.fundingNodeChild.target);
            }
        }

        if (childNode.target.compareTo(new MonetaryValue(0)) > 0 &&
                childNode.target.compareTo(childNode.balances.total) < 0 ) {
            messages.add("Total usage is greater than the target amount");
        }

        if (parentNode.usableAvailableBalance.compareTo(difference) < 0 ) {
            messages.add("Parent available balance is less than the target amount");
        }

        return messages;
    }

}
