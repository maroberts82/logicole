echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData\3.0.0"
set tempDir="c:\workspace\temp\DevelopmentData\3.0.0"

mongoexport --db finance --collection AccountingClassification --sort "{_id: 1}" --out finance\AccountingClassification.json
mongoexport --db finance --collection BilledServiceCode --sort "{_id: 1}" --out finance\BilledServiceCode.json
mongoexport --db finance --collection BudgetLineItem --sort "{_id: 1}" --out finance\BudgetLineItem.json
mongoexport --db finance --collection Configuration --sort "{_id: 1}" --out finance\Configuration.json
mongoexport --db finance --collection CommodityCode --sort "{_id: 1}" --out finance\CommodityCode.json
mongoexport --db finance --collection CostCenter --sort "{_id: 1}" --out finance\CostCenter.json
mongoexport --db finance --collection FinanceDecision --sort "{_id: 1}" --out finance\FinanceDecision.json
mongoexport --db finance --collection FinanceValidation --sort "{_id: 1}" --out finance\FinanceValidation.json
mongoexport --db finance --collection FinanceValidationGroup --sort "{_id: 1}" --out finance\FinanceValidationGroup.json
mongoexport --db finance --collection FinancialSystem --sort "{_id: 1}" --out finance\FinancialSystem.json
mongoexport --db finance --collection ForeignCurrency --sort "{_id: 1}" --out finance\ForeignCurrency.json
mongoexport --db finance --collection FunctionalArea --sort "{_id: 1}" --out finance\FunctionalArea.json
mongoexport --db finance --collection FundCode --sort "{_id: 1}" --out finance\FundCode.json
mongoexport --db finance --collection FundingNode --sort "{_id: 1}" --out %tempDir%\finance\FundingNode.json
mongoexport --db finance --collection FundingNodeConfig --sort "{_id: 1}" --out finance\FundingNodeConfig-lower.json
mongoexport --db finance --collection FundingSource --sort "{_id: 1}" --out %tempDir%\finance\FundingSource.json
mongoexport --db finance --collection FundingSourceContinuation --sort "{_id: 1}" --out %tempDir%\finance\FundingSourceContinuation.json
mongoexport --db finance --collection FundUsageType --sort "{_id: 1}" --out finance\FundUsageType.json
mongoexport --db finance --collection MainAccountCode --sort "{_id: 1}" --out finance\MainAccountCode.json
mongoexport --db finance --collection MainAccountType --sort "{_id: 1}" --out finance\MainAccountType.json
mongoexport --db finance --collection MemorandumReason --sort "{_id: 1}" --out finance\MemorandumReason.json
mongoexport --db finance --collection RefDataList --sort "{_id: 1}" --out finance\RefDataList.json
mongoexport --db finance --collection SalesCodeType --sort "{_id: 1}" --out finance\SalesCodeType.json
mongoexport --db finance --collection SubAllocationHolder --sort "{_id: 1}" --out finance\SubAllocationHolder.json
mongoexport --db finance --collection SubClass --sort "{_id: 1}" --out finance\SubClass.json
mongoexport --db finance --collection TreasuryDepartment --sort "{_id: 1}" --out finance\TreasuryDepartment.json
mongoexport --db finance --collection WorkflowDefinition --sort "{_id: 1}" --out finance\WorkflowDefinition.json
mongoexport --db finance --collection RefDataList --sort "{_id: 1}" --out finance\RefDataList.json

xcopy %xdriveDir%\finance %xdriveDir%\finance\backup
copy %tempDir%\finance\FundingNode.json %xdriveDir%\finance
copy %tempDir%\finance\FundingSource.json %xdriveDir%\finance
copy %tempDir%\finance\FundingSourceContinuation.json %xdriveDir%\finance
