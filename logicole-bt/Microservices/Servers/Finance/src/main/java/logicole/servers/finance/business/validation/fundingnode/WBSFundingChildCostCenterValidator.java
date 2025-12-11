package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.finance.AuthorizedOrg;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceWrapper;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.finance.business.FundingSourceManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
@Named("wbsFundingChildCostCenterValidator")
public class WBSFundingChildCostCenterValidator implements IFundingNodeValidation {

    @Inject
    private FundingSourceManager fundingSourceManager;

    @Override
    public List<String> validate(FundingNode childNode, String parentId) {
        return new ArrayList<>();
    }

    @Override
    public List<String> validate(FundingNodeChild childNode, String parentId) {
        List<String> messages = new ArrayList<>();

        String fundingSourceId = childNode.fundingSourceRef.id;
        FundingSourceWrapper wrapper = fundingSourceManager.getFundingSourceById(fundingSourceId);
        FundingSource fundingSource = wrapper.fundingSource;
        String costCenter = fundingSource.sloa.costCenter;
        String responsibleCostCenter = fundingSource.getFinancialSystemField("responsibleCostCenter");

        AuthorizedOrg authorizedOrg = childNode.authorizedOrgs.get(0);
        String buyerCostCenter = authorizedOrg.costCenter;

        if (!StringUtil.isEmptyOrNull(costCenter) &&
                !StringUtil.isEmptyOrNull(responsibleCostCenter) &&
                !StringUtil.isEmptyOrNull(buyerCostCenter)
        ) {
            if (!(costCenter.equalsIgnoreCase(responsibleCostCenter) || costCenter.equalsIgnoreCase(buyerCostCenter))) {
                messages.add("This buyer's cost center does not have access to this Funsing Source");
            }
        }

        return messages;
    }

}
