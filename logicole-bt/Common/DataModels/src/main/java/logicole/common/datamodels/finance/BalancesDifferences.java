package logicole.common.datamodels.finance;

import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.response.Balances;

import java.util.ArrayList;
import java.util.List;

public class BalancesDifferences {
    public Balances parentDiff = new Balances();
    public Balances childDiff = new Balances();
    public List<FundingCategory> parentCategories = new ArrayList<>();
    public List<FundingCategory> childCategories = new ArrayList<>();

    public boolean hasDifferences() {
        boolean hasParentCategoryDifferences = hasCategoryDifferences(parentCategories);
        boolean hasChildCategoryDifferences = hasCategoryDifferences(childCategories);
        return parentDiff.hasBalances() || childDiff.hasBalances() || hasParentCategoryDifferences || hasChildCategoryDifferences;
    }

    private boolean hasCategoryDifferences(List<FundingCategory> categories) {
        boolean hasDifference = false;

        for (FundingCategory cat: categories) {
            hasDifference = hasDifference || cat.balances.hasBalances();
        }
        return hasDifference;
    }
}
