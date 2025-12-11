mongoimport --db realPropertyPlan --collection Requirement --file realPropertyPlan\Requirement.json --host localhost --port 27017 --drop

mongoimport --db realPropertyPlan --collection RequirementType --file realPropertyPlan\RequirementType.json --host localhost --port 27017 --drop
mongoimport --db realPropertyPlan --collection RequirementCode --file realPropertyPlan\RequirementCode.json --host localhost --port 27017 --drop
mongoimport --db realPropertyPlan --collection Configuration --file realPropertyPlan\Configuration.json --host localhost --port 27017 --drop
mongoimport --db realPropertyPlan --collection RequirementWorkMethod --file realPropertyPlan\RequirementWorkMethod.json --host localhost --port 27017 --drop
mongoimport --db realPropertyPlan --collection RequirementCategory --file realPropertyPlan\RequirementCategory.json --host localhost --port 27017 --drop
mongoimport --db realPropertyPlan --collection RequirementExecutionMethod --file realPropertyPlan\RequirementExecutionMethod.json --host localhost --port 27017 --drop
mongoimport --db realPropertyPlan --collection RequirementFundingSource --file realPropertyPlan\RequirementFundingSource.json --host localhost --port 27017 --drop

mongoimport --db realPropertyPlan --collection ProjectType --file realPropertyPlan\ProjectType.json --host localhost --port 27017 --drop
mongoimport --db realPropertyPlan --collection ProjectCode --file realPropertyPlan\ProjectCode.json --host localhost --port 27017 --drop
mongoimport --db realPropertyPlan --collection Milestone --file realPropertyPlan\Milestone.json --host localhost --port 27017 --drop
mongoimport --db realPropertyPlan --collection CapitalImproveReason --file realPropertyPlan\CapitalImproveReason.json --host localhost --port 27017 --drop

mongoimport --db realPropertyPlan --collection RealPropertyProject --file realPropertyPlan\RealPropertyProject.json --host localhost --port 27017 --drop

mongoimport --db realPropertyPlan --collection WorkflowDefinition --file realPropertyPlan\WorkflowDefinition.json --host localhost --port 27017 --drop

call realPropertyPlanCreateIndexes.cmd