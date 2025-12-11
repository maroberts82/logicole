:: Updates finance collections
:: Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
:: Let off  BusinessEventHistory and Commitment since they are so big
@echo off
for %%i in (
    AccountingClassification
    BilledServiceCode
    BudgetLineItem
    CommodityCode
    Configuration
    CostCenter
    Credit
    Expense
    FinanceDecision
    FinanceValidation
    FinanceValidationGroup
    FinancialSystem
    ForeignCurrency
    FunctionalArea
    FundCode
    FundIdentification
    FundUsageType
    FundingNode
    FundingNodeConfig
    FundingSequences
    FundingSource
    FundingSourceContinuation
    LineOfAccountingTemplate
    MainAccountCode
    MainAccountTemplate
    MainAccountType
    MemorandumReason
    MigrationCrossReference    
    NSale
    Obligation
    OutputDataRequest
    PurchaseCard
    PurchaseCardRegister
    RSale
    ReconciliationHistory
    ReconciliationPeriod
    RefDataList
    SalesCodeType
	SubAllocationHolder 
	SubClass
	TreasuryDepartment
	WorkflowDefinition 
) do (
	echo;
	echo Replacing local %%i collection... 
	mongodump --archive --host=dmeddb3301:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=finance --collection=%%i --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=finance.* --nsTo=finance.* --drop --preserveUUID
)
