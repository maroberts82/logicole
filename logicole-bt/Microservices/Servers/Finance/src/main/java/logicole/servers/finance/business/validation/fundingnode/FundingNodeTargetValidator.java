package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.response.Balances;
import logicole.common.datamodels.finance.validation.FinanceValidationResponse;
import logicole.servers.finance.business.balance.ProcessingBalanceFactory;
import org.apache.commons.text.WordUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class FundingNodeTargetValidator {

    @Inject
    ProcessingBalanceFactory processingBalanceFactory;

    public void validate(FundingNode fundingNode, FinanceValidationResponse financeValidationResponse) {
        List<String> errors = new ArrayList<>();
        String parentType = WordUtils.capitalizeFully(fundingNode.fundingNodeType);
        //validate project target against usage
        Balances parentBalances = fundingNode.balances;
        if (parentBalances == null) {
            parentBalances = new Balances();
        }
        if (fundingNode.target.compareTo(parentBalances.total) < 0) {
            errors.add(parentType + " target must be greater than the total usage");
        }
        //validate project target against Funding Category targets
        checkFundingCategoryTargetsShallow(fundingNode.categories, fundingNode.target, errors, parentType);
        //validate project target against expense targets
        ProcessingBalance parentProcessingBalance = processingBalanceFactory.getProcessingBalance(fundingNode);
        if (fundingNode.target.compareTo(parentProcessingBalance.childTargets) < 0) {
            errors.add(
                    parentType
                            + " target must be greater than the total of the child targets");
        }
        //validate expense targets against Funding Category targets
        for (FundingNodeChild child: fundingNode.children) {
            String childType = WordUtils.capitalizeFully(child.fundingNodeType);
            checkFundingCategoryTargetsShallow(child.categories, child.target, errors, childType);
            checkTargetUsage(child, errors, childType);
        }
        //validate project center Funding Category targets >= sum Expense Center Funding Category targets
        checkFundingCategoryTargetsDeep(fundingNode, errors);
        financeValidationResponse.errors = errors;
    }

    void checkTargetUsage(FundingNodeChild child, List<String> errors, String type) {
        if (child.target.greaterThanZero() && child.target.compareTo(child.balances.total) < 0) {
            errors.add(String.format("%s %s target must be greater than the total usage"
            , type, child.name));
        }
    }

    void checkFundingCategoryTargetsDeep(FundingNode fundingNode, List<String> errors) {
        for (FundingCategory parentFundingCategory: fundingNode.categories) {
            MonetaryValue sumSpecificCategoryTarget =
                    getSumSpecificCategoryTarget(fundingNode.children,
                            parentFundingCategory.commodityCodeRef.id);
            if (parentFundingCategory.target.compareTo(sumSpecificCategoryTarget) < 0) {
                String msg = String.format("Commodity code %s"
                        + " has a target that doesn't match the sum of the children's commodity targets. Parent target - %s, sum of children - %s"
                        ,parentFundingCategory.commodityCodeRef.code, parentFundingCategory.target.getStringVal(), sumSpecificCategoryTarget.getStringVal());
                errors.add(msg);
            }
        }
    }

    MonetaryValue getSumSpecificCategoryTarget(List<FundingNodeChild> children, String fundingCategoryId) {
        MonetaryValue sum = new MonetaryValue();
        for (FundingNodeChild child: children) {
            Optional<FundingCategory> cat = child.categories.stream()
                    .filter(c -> c.commodityCodeRef.id.equals(fundingCategoryId))
                    .findFirst();
            if (cat.isPresent()) {
                sum = sum.add(cat.get().target);
            }
        }
        return sum;
    }

    void checkFundingCategoryTargetsShallow(List<FundingCategory> categories, MonetaryValue target, List<String> errors, String type) {
        if (categories == null) {
            return;
        }
        boolean allCategoryTargetsZero = isCategoryTargetsZero(categories);
        if (target.equalZero()) {
            if (!allCategoryTargetsZero) {
                errors.add(type + " when target equal zero then all category targets must equal zero");
            }
        } else {
            MonetaryValue sumCatetoryTargets = getSumCategoryTargets(categories);
            if (sumCatetoryTargets.greaterThanZero() && !target.equals(sumCatetoryTargets)) {
                String tmpType = type == null ? "": type + " - ";
                errors.add(tmpType
                        + "Financial Commodity targets must equal parent target amount");
            }
        }
        for (FundingCategory cat: categories) {
            if (!cat.target.equalZero() && cat.target.compareTo(cat.balances.total) < 0) {
                String tmpType = type == null ? "": type + " ";
                errors.add(
                        String.format(
                                "%scategory target for %s must be greater than the total usage"
                                , tmpType, cat.commodityCodeRef.code));
            }
        }
    }

    boolean isCategoryTargetsZero(List<FundingCategory> categories) {
        if (categories == null || categories.isEmpty()) {
            return true;
        }
        return categories.stream()
                .noneMatch(c -> c.target.greaterThanZero());
    }

    MonetaryValue getSumCategoryTargets(List<FundingCategory> categories) {
        MonetaryValue sumCategoryTargets = new MonetaryValue();
        for (FundingCategory category: categories) {
            sumCategoryTargets = sumCategoryTargets.add(category.target);
        }
        return sumCategoryTargets;
    }

    public void checkForZeroOutTargets(FundingNode fundingNode, FinanceValidationResponse financeValidationResponse) {
        if (isZeroOutChildTargets(fundingNode)) {
            financeValidationResponse.warnings.add(String.format(
                    "Changing the %s target to %s will cause all expense targets to be set to 0",
                    fundingNode.name, fundingNode.target.getStringVal()
            ));
            financeValidationResponse.isResetChildTargets = true;
        }
    }

    public boolean isZeroOutChildTargets(FundingNode fundingNode) {
        if (fundingNode.balances == null) {
            fundingNode.balances = new Balances();
        }
        ProcessingBalance parentProcessingBalance = processingBalanceFactory.getProcessingBalance(fundingNode);
        return  fundingNode.target.compareTo(parentProcessingBalance.childTargets) < 0
                && fundingNode.target.compareTo(fundingNode.balances.total) > 0;
        }
}
