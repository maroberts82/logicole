package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.FundingNodeConfigChild;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.servers.finance.business.FundingNodeManager;
import org.apache.commons.collections4.CollectionUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
@Named("fundingChildCategoryTargetValidator")
public class FundingChildCategoryTargetValidator implements IFundingNodeValidation {

    @Inject
    private FundingNodeManager fundingNodeManager;

    @Override
    public List<String> validate(FundingNode fundingNode, String parentId) {
        return new ArrayList<>();
    }

    @Override
    public List<String> validate(FundingNodeChild fundingNodeChild, String parentId) {
        List<String> messages = new ArrayList<>();
        ProcessingBalance parentNode = fundingNodeManager.getFundingNodeById(parentId);

        if (parentNode == null) {
            messages.add("Unable to get parent funding node for the funding child");
            return messages;
        }

        if (fundingNodeChild.fundingSourceRef == null) {
            messages.add("Unable to get funding source for funding child");
            return messages;
        }

        FundingSourceRef ref = fundingNodeChild.fundingSourceRef;

        EFundingSourceType type = ref.type;
        EFundingSourceSubType subType = ref.subType;
        FundingNodeConfig config = fundingNodeManager.getFundingNodeConfigByType(ref.financialSystemRef.id, type, subType);

        if (config == null) {
            messages.add("Unable to get funding child configuration for funding child");
            return messages;
        }

        FundingNodeConfigChild nodeConfig = fundingNodeManager.getConfigChild("EXPENSE", config);

        MonetaryValue fundingChildTarget = fundingNodeChild.target;

        MonetaryValue categoryTargetTotal = new MonetaryValue();

        for (FundingCategory category : fundingNodeChild.categories) {
            categoryTargetTotal = categoryTargetTotal.add(category.target);
        }

        if (nodeConfig == null) {
            messages.add("Unable to get funding child configuration for funding child");
            return messages;
        }

        if (nodeConfig.requireCategoryTargets && !categoryTargetTotal.equals(fundingChildTarget)) {
            messages.add("Financial Commodity targets are required for this funding child");
        }

        if (!nodeConfig.allowCategoryTargets && categoryTargetTotal.compareTo(new MonetaryValue()) > 0) {
            messages.add("Financial Commodity targets are not allowed for this funding child");
        }

        if (nodeConfig.allowCategoryTargets && CollectionUtils.isNotEmpty(fundingNodeChild.categories) &&
                !categoryTargetTotal.equals(fundingChildTarget) &&
                categoryTargetTotal.compareTo(new MonetaryValue()) > 0) {
            messages.add("Financial commodity target total must equal the funding child target");
        }

        return messages;
    }

}
