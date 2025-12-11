package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.FundingNodeConfigChild;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.servers.finance.business.FundingNodeManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
@Named("fundingNodeCategoryTargetValidator")
public class FundingNodeCategoryTargetValidator implements IFundingNodeValidation {

    @Inject
    private FundingNodeManager fundingNodeManager;

    @Override
    public List<String> validate(FundingNode fundingNode, String parentId) {
        List<String> messages = new ArrayList<>();

        if (fundingNode.fundingSourceRefs == null) {
            messages.add("Unable to get funding source for funding node");
            return messages;
        }

        FundingSourceRef fundingSourceRef = fundingNode.fundingSourceRefs.get(0);
        String financialSystemId = fundingSourceRef.financialSystemRef.id;
        EFundingSourceType type = fundingSourceRef.type;
        EFundingSourceSubType subType = fundingSourceRef.subType;
        FundingNodeConfig config = fundingNodeManager.getFundingNodeConfigByType(financialSystemId, type, subType);

        if (config == null) {
            messages.add("Unable to get funding node configuration for funding node");
            return messages;
        }

        FundingNodeConfigChild nodeConfig = fundingNodeManager.getConfigChild("PROJECT", config);
        MonetaryValue target = fundingNode.target;
        MonetaryValue categoryTotal = new MonetaryValue();

        for (FundingCategory category : fundingNode.categories) {
            categoryTotal = categoryTotal.add(category.target);
            messages.addAll(validateAgainstChildren(category, fundingNode));
        }

        if (nodeConfig == null) {
            messages.add("Unable to get funding node configuration for funding node");
        } else {
            if (nodeConfig.requireCategoryTargets && !categoryTotal.equals(target)) {
                messages.add("Financial Commodity targets are required for this funding node");
            }

            if (!nodeConfig.allowCategoryTargets && categoryTotal.compareTo(new MonetaryValue()) > 0) {
                messages.add("Financial Commodity targets are not allowed for this funding node");
            }

            if (nodeConfig.allowCategoryTargets &&
                    categoryTotal.compareTo(new MonetaryValue()) > 0 && !categoryTotal.equals(target)) {
                messages.add("Financial commodity target total must equal the funding node target");
            }
        }

        return messages;
    }

    @Override
    public List<String> validate(FundingNodeChild fundingNodeChild, String parentId) {
        return new ArrayList<>();
    }

    private List<String> validateAgainstChildren(FundingCategory category, FundingNode fundingNode) {
        List<String> messages = new ArrayList<>();
        MonetaryValue totalChildTargets = new MonetaryValue(0);
        //MonetaryValue totalChildTargets = new MonetaryValue();

        for (FundingNodeChild child : fundingNode.children) {
            for (FundingCategory childCategory : child.categories) {
                if (childCategory.commodityCodeRef.code.equals(category.commodityCodeRef.code)) {
                    totalChildTargets = totalChildTargets.add(childCategory.target);
                }
            }
        }

        if (totalChildTargets.compareTo(category.target) > 0) {
            messages.add("Child Financial Commodity targets exceed parent target amount");
        }

        return messages;
    }

}
