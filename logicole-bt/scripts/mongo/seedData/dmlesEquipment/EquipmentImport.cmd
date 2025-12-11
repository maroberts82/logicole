echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData"

mongoimport --db dmlesEquipment --collection Configuration --mode upsert --file %xdriveDir%\dmlesEquipment\Configuration.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection Device --mode upsert --file %xdriveDir%\dmlesEquipment\Device.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection EquipManufacturer --mode upsert --file %xdriveDir%\dmlesEquipment\EquipManufacturer.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection EquipMountingType --mode upsert --file %xdriveDir%\dmlesEquipment\EquipMountingType.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection EquipRequestReason --mode upsert --file %xdriveDir%\dmlesEquipment\EquipRequestReason.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection EquipRequestType --mode upsert --file %xdriveDir%\dmlesEquipment\EquipRequestType.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection EquipTraineeType --mode upsert --file %xdriveDir%\dmlesEquipment\EquipTraineeType.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection EquipmentOptionCategory --mode upsert --file %xdriveDir%\dmlesEquipment\EquipmentOptionCategory.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection EquipmentRequestWorkflowDefinition --mode upsert --file dmlesEquipment\EquipmentRequestWorkflowDefinition.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection EquipmentRequestWorkflowStateRule --mode upsert --file %xdriveDir%\dmlesEquipment\EquipmentRequestWorkflowStateRule.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection LiteratureType --mode upsert --file %xdriveDir%\dmlesEquipment\LiteratureType.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection MaintenanceType --mode upsert --file %xdriveDir%\dmlesEquipment\MaintenanceType.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection RequestCriticality --mode upsert --file %xdriveDir%\dmlesEquipment\RequestCriticality.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection ReviewResponse --mode upsert --file %xdriveDir%\dmlesEquipment\ReviewResponse.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection SiteNerCustomer --mode upsert --file %xdriveDir%\dmlesEquipment\SiteNerCustomer.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection Specialty --mode upsert --file %xdriveDir%\dmlesEquipment\Specialty.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection TraineeLocationType --mode upsert --file %xdriveDir%\dmlesEquipment\TraineeLocationType.json --host localhost --port 27017 --drop
mongoimport --db dmlesEquipment --collection EquipmentRecords --mode upsert --file %xdriveDir%\dmlesEquipment\EquipmentRecords.json --host localhost --port 27017 --drop

call equipmentCreateIndexes.cmd
