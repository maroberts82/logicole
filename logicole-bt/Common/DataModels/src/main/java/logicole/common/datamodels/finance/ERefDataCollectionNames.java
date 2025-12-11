package logicole.common.datamodels.finance;

public enum ERefDataCollectionNames {
    ACCOUNTING_CLASSIFICATION("AccountingClassification"),
    BILLED_SERVICE_CODE("BilledServiceCode"),
    BUDGET_LINE_ITEM("BudgetLineItem"),
    COMMODITY_CODE("CommodityCode"),
    COST_CENTER("CostCenter"),
    FINANCIAL_SYSTEM("FinancialSystem"),
    FOREIGN_CURRENCY("ForeignCurrency"),
    FUND_CODE("FundCode"),
    FUND_USAGE_TYPE("FundUsageType"),
    MAIN_ACCOUNT_CODE("MainAccountCode"),
    MAIN_ACCOUNT_TYPE("MainAccountType"),
    SALES_CODE_TYPE("SalesCodeType"),
    SUB_ALLOCATION_HOLDER("SubAllocationHolder"),
    SUB_CLASS("SubClass"),
    TREASURY_DEPARTMENT("TreasuryDepartment"),
    MEMORANDUM_REASON("MemorandumReason"),
    MAIN_ACCOUNT_TEMPLATE("MainAccountTemplate"),
    FUND_IDENTIFICATION("FundIdentification"),
    LINE_OF_ACCOUNTING_TEMPLATE("LineOfAccountingTemplate");

    public final String displayText;

    ERefDataCollectionNames(String displayText) {
        this.displayText = displayText;
    }

    @com.fasterxml.jackson.annotation.JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}

