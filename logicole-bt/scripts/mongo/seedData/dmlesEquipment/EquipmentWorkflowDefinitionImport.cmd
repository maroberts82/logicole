echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData"

mongoimport --db dmlesEquipment --collection EquipmentRequestWorkflowDefinition --mode upsert --file dmlesEquipment\EquipmentRequestWorkflowDefinition.json --host localhost --port 27017 --drop


call equipmentCreateIndexes.cmd
