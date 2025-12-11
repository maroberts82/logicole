package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.general.exception.ValidationException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@Named("assemblageFundingNodeValidator")
@ApplicationScoped
public class AssemblageFundingNodeValidator implements IFundingNodeValidator {

    @Override
    public void validate(FundingNode fundingNode) {

        MonetaryValue parentTarget = fundingNode.target;
        MonetaryValue childTargetSum = new MonetaryValue();

        for (FundingNodeChild child: fundingNode.children) {
            childTargetSum = childTargetSum.add(child.target);
        }

        if (parentTarget.compareTo(childTargetSum) != 0) {
            throw new ValidationException("Child targets must add up to the parent target");
        }
    }
}
