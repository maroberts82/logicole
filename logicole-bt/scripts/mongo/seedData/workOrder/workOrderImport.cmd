mongoimport --db workOrder --collection ClassificationType --mode upsert --file workOrder\ClassificationType.json --host localhost --port 27017 --drop
mongoimport --db workOrder --collection WorkOrder --mode upsert --file workOrder\WorkOrder.json --host localhost --port 27017 --drop
mongoimport --db workOrder --collection PriorityGroup --mode upsert --file workOrder\PriorityGroup.json --host localhost --port 27017 --drop
mongoimport --db workOrder --collection Severity --mode upsert --file workOrder\Severity.json --host localhost --port 27017 --drop
mongoimport --db workOrder --collection Configuration --mode upsert --file workOrder\Configuration.json --host localhost --port 27017 --drop
mongoimport --db workOrder --collection WorkflowDefinition --mode upsert --file workOrder\WorkflowDefinition.json --host localhost --port 27017 --drop
mongoimport --db workOrder --collection ImpactType --mode upsert --file workOrder\ImpactType.json --host localhost --port 27017 --drop
mongoimport --db workOrder --collection ImpactReason --mode upsert --file workOrder\ImpactReason.json --host localhost --port 27017 --drop
mongoimport --db workOrder --collection WorkOrderType --mode upsert --file workOrder\WorkOrderType.json --host localhost --port 27017 --drop
mongoimport --db workOrder --collection LaborRateFactor --mode upsert --file workOrder\LaborRateFactor.json --host localhost --port 27017 --drop
mongoimport --db workOrder --collection CmmsErrorType --mode upsert --file workOrder\CmmsErrorType.json --host localhost --port 27017 --drop
mongoimport --db workOrder --collection CmmsError --mode upsert --file workOrder\CmmsError.json --host localhost --port 27017 --drop


call workOrderCreateIndexes.cmd
