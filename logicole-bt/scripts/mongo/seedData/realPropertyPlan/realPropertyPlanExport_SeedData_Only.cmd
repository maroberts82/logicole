mongoexport --db realPropertyPlan --collection RequirementType --sort "{_id: 1}" --pretty --out realPropertyPlan\RequirementType.json
mongoexport --db realPropertyPlan --collection RequirementCode --sort "{_id: 1}" --pretty --out realPropertyPlan\RequirementCode.json
mongoexport --db realPropertyPlan --collection RequirementWorkMethod --sort "{_id: 1}" --pretty --out realPropertyPlan\RequirementWorkMethod.json
mongoexport --db realPropertyPlan --collection RequirementCategory --sort "{_id: 1}" --pretty --out realPropertyPlan\RequirementCategory.json
mongoexport --db realPropertyPlan --collection RequirementExecutionMethod --sort "{_id: 1}" --pretty --out realPropertyPlan\RequirementExecutionMethod.json
mongoexport --db realPropertyPlan --collection RequirementFundingSource --sort "{_id: 1}" --pretty --out realPropertyPlan\RequirementFundingSource.json

mongoexport --db realPropertyPlan --collection ProjectType --sort "{_id: 1}"  --pretty--out realPropertyPlan\ProjectType.json
mongoexport --db realPropertyPlan --collection ProjectCode --sort "{_id: 1}" --pretty --out realPropertyPlan\ProjectCode.json
mongoexport --db realPropertyPlan --collection Milestone --sort "{_id: 1}" --pretty --out realPropertyPlan\Milestone.json
mongoexport --db realPropertyPlan --collection CapitalImproveReason --sort "{_id: 1}" --pretty --out realPropertyPlan\CapitalImproveReason.json

mongoexport --db realPropertyPlan --collection Configuration --sort "{_id: 1}" --pretty --out realPropertyPlan\Configuration.json

mongoexport --db realPropertyPlan --collection WorkflowDefinition --sort "{_id: 1}" --pretty --out realPropertyPlan\WorkflowDefinition.json

