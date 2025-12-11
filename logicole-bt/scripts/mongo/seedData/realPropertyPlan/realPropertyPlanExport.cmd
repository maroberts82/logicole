mongoexport --db realPropertyPlan --collection Requirement --sort "{_id: 1}" --out realPropertyPlan\Requirement.json

mongoexport --db realPropertyPlan --collection RequirementType --sort "{_id: 1}" --out realPropertyPlan\RequirementType.json
mongoexport --db realPropertyPlan --collection RequirementCode --sort "{_id: 1}" --out realPropertyPlan\RequirementCode.json
mongoexport --db realPropertyPlan --collection Configuration --sort "{_id: 1}" --out realPropertyPlan\Configuration.json
mongoexport --db realPropertyPlan --collection RequirementWorkMethod --sort "{_id: 1}" --out realPropertyPlan\RequirementWorkMethod.json
mongoexport --db realPropertyPlan --collection RequirementCategory --sort "{_id: 1}" --out realPropertyPlan\RequirementCategory.json
mongoexport --db realPropertyPlan --collection RequirementExecutionMethod --sort "{_id: 1}" --out realPropertyPlan\RequirementExecutionMethod.json
mongoexport --db realPropertyPlan --collection RequirementFundingSource --sort "{_id: 1}" --out realPropertyPlan\RequirementFundingSource.json

mongoexport --db realPropertyPlan --collection ProjectType --sort "{_id: 1}"  --out realPropertyPlan\ProjectType.json
mongoexport --db realPropertyPlan --collection ProjectCode --sort "{_id: 1}" --out realPropertyPlan\ProjectCode.json
mongoexport --db realPropertyPlan --collection Milestone --sort "{_id: 1}" --out realPropertyPlan\Milestone.json
mongoexport --db realPropertyPlan --collection CapitalImproveReason --sort "{_id: 1}" --out realPropertyPlan\CapitalImproveReason.json

mongoexport --db realPropertyPlan --collection RealPropertyProject --sort "{_id: 1}" --out realPropertyPlan\RealPropertyProject.json

mongoexport --db realPropertyPlan --collection WorkflowDefinition --sort "{_id: 1}" --out realPropertyPlan\WorkflowDefinition.json

