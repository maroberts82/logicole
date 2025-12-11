echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData\3.0.0"

mongoimport --db finance --collection AccountingClassification --mode upsert --file finance\AccountingClassification.json --drop
mongoimport --db finance --collection BilledServiceCode --mode upsert --file finance\BilledServiceCode.json --drop
mongoimport --db finance --collection BudgetLineItem --mode upsert --file finance\BudgetLineItem.json --drop
mongoimport --db finance --collection Configuration --mode upsert --file finance\Configuration.json --drop
mongoimport --db finance --collection CommodityCode --mode upsert --file finance\CommodityCode.json --drop
mongoimport --db finance --collection CostCenter --mode upsert --file finance\CostCenter.json --drop
mongoimport --db finance --collection FinanceDecision --mode upsert --file finance\FinanceDecision.json --drop
mongoimport --db finance --collection FinanceValidation --mode upsert --file finance\FinanceValidation.json --drop
mongoimport --db finance --collection FinanceValidationGroup --mode upsert --file finance\FinanceValidationGroup.json --drop
mongoimport --db finance --collection FinancialSystem --mode upsert --file finance\FinancialSystem.json --drop
mongoimport --db finance --collection ForeignCurrency --mode upsert --file finance\ForeignCurrency.json --drop
mongoimport --db finance --collection FunctionalArea --mode upsert --file finance\FunctionalArea.json --drop
mongoimport --db finance --collection FundCode --mode upsert --file finance\FundCode.json --drop
mongoimport --db finance --collection FundingNode --mode upsert --file %xdriveDir%\finance\FundingNode.json --drop
mongoimport --db finance --collection FundingNodeConfig --mode upsert --file finance\FundingNodeConfig-lower.json --drop
mongoimport --db finance --collection FundingSource --mode upsert --file %xdriveDir%\finance\FundingSource.json --drop
mongoimport --db finance --collection FundingSourceContinuation --mode upsert --file %xdriveDir%\finance\FundingSourceContinuation.json --drop
mongoimport --db finance --collection FundUsageType --mode upsert --file finance\FundUsageType.json --drop
mongoimport --db finance --collection MainAccountCode --mode upsert --file finance\MainAccountCode.json --drop
mongoimport --db finance --collection MainAccountType --mode upsert --file finance\MainAccountType.json --drop
mongoimport --db finance --collection MemorandumReason --mode upsert --file finance\MemorandumReason.json --drop
mongoimport --db finance --collection RefDataList --mode upsert --file finance\RefDataList.json --drop
mongoimport --db finance --collection SalesCodeType --mode upsert --file finance\SalesCodeType.json --drop
mongoimport --db finance --collection SubAllocationHolder --mode upsert --file finance\SubAllocationHolder.json --drop
mongoimport --db finance --collection SubClass --mode upsert --file finance\SubClass.json --drop
mongoimport --db finance --collection TreasuryDepartment --mode upsert --file finance\TreasuryDepartment.json --drop
mongoimport --db finance --collection WorkflowDefinition --mode upsert --file finance\WorkflowDefinition.json --drop
mongoimport --db finance --collection RefDataList --mode upsert --file finance\RefDataList.json --drop
