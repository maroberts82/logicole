echo off

mongoexport --db finance --collection AccountingClassification --pretty --sort "{_id: 1}" --out finance\AccountingClassification.json
mongoexport --db finance --collection BilledServiceCode --pretty --sort "{_id: 1}" --out finance\BilledServiceCode.json
mongoexport --db finance --collection BudgetLineItem --pretty --sort "{_id: 1}" --out finance\BudgetLineItem.json
mongoexport --db finance --collection Configuration --pretty --sort "{_id: 1}" --out finance\Configuration.json
mongoexport --db finance --collection CommodityCode --pretty --sort "{_id: 1}" --out finance\CommodityCode.json
mongoexport --db finance --collection CostCenter --pretty --sort "{_id: 1}" --out finance\CostCenter.json
mongoexport --db finance --collection FinanceDecision --pretty --sort "{_id: 1}" --out finance\FinanceDecision.json
mongoexport --db finance --collection FinanceValidation --pretty --sort "{_id: 1}" --out finance\FinanceValidation.json
mongoexport --db finance --collection FinanceValidationGroup --pretty --sort "{_id: 1}" --out finance\FinanceValidationGroup.json
mongoexport --db finance --collection FinancialSystem --pretty --sort "{_id: 1}" --out finance\FinancialSystem.json
mongoexport --db finance --collection ForeignCurrency --pretty --sort "{_id: 1}" --out finance\ForeignCurrency.json
mongoexport --db finance --collection FunctionalArea --pretty --sort "{_id: 1}" --out finance\FunctionalArea.json
mongoexport --db finance --collection FundCode --pretty --sort "{_id: 1}" --out finance\FundCode.json
mongoexport --db finance --collection FundIdentification --pretty --sort "{_id: 1}" --out finance\FundIdentification.json
mongoexport --db finance --collection FundingNodeConfig --pretty --sort "{_id: 1}" --out finance\FundingNodeConfig-lower.json
mongoexport --db finance --collection FundUsageType --pretty --sort "{_id: 1}" --out finance\FundUsageType.json
mongoexport --db finance --collection LineOfAccountingTemplate --pretty --sort "{_id: 1}" --pretty --out finance\LineOfAccountingTemplate.json
mongoexport --db finance --collection MainAccountCode --pretty --sort "{_id: 1}" --out finance\MainAccountCode.json
mongoexport --db finance --collection MainAccountType --pretty --sort "{_id: 1}" --out finance\MainAccountType.json
mongoexport --db finance --collection MainAccountTemplate --pretty --sort "{_id: 1}" --out finance\MainAccountTemplate.json
mongoexport --db finance --collection MemorandumReason --pretty --sort "{_id: 1}" --out finance\MemorandumReason.json
mongoexport --db finance --collection RefDataList --pretty --sort "{_id: 1}" --out finance\RefDataList.json
mongoexport --db finance --collection SalesCodeType --pretty --sort "{_id: 1}" --out finance\SalesCodeType.json
mongoexport --db finance --collection SubAllocationHolder --pretty --sort "{_id: 1}" --out finance\SubAllocationHolder.json
mongoexport --db finance --collection SubClass --pretty --sort "{_id: 1}" --out finance\SubClass.json
mongoexport --db finance --collection TreasuryDepartment --pretty --sort "{_id: 1}" --out finance\TreasuryDepartment.json
mongoexport --db finance --collection WorkflowDefinition --pretty --sort "{_id: 1}" --out finance\WorkflowDefinition.json
mongoexport --db finance --collection RefDataList --pretty --sort "{_id: 1}" --pretty --out finance\RefDataList.json

