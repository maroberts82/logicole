echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData"


mongoexport --db dmlesEquipment --collection EquipmentRequestWorkflowDefinition --out dmlesEquipment\EquipmentRequestWorkflowDefinition.json
