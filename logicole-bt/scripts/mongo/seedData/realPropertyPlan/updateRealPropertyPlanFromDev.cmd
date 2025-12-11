:: Updates realPropertyPlan collections from dev in local mongo realPropertyPlan 
:: Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
@echo off
for %%i in (
	BusinessEventHistory
	CapitalImproveReason
	Configuration
	Milestone
	ProjectCode
	ProjectType
	RealPropertyProject
	Requirement
	RequirementCategory
	RequirementCode
	RequirementExecutionMethod
	RequirementFundingSource
	RequirementType
	RequirementWorkMethod
	WorkflowDefinition
) do (
	echo;
	echo Replacing local %%i collection...
	mongodump --archive --host=dmeddb3301:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=realPropertyPlan --collection=%%i --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=realPropertyPlan.* --nsTo=realPropertyPlan.* --drop --preserveUUID
)
