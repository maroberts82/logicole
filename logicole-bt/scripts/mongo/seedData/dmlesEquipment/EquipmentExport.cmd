echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData"

mongoexport --db dmlesEquipment --collection Configuration --out %xdriveDir%\dmlesEquipment\Configuration.json
mongoexport --db dmlesEquipment --collection Device --out %xdriveDir%\dmlesEquipment\Device.json
mongoexport --db dmlesEquipment --collection EquipManufacturer --out %xdriveDir%\dmlesEquipment\EquipManufacturer.json
mongoexport --db dmlesEquipment --collection EquipMountingType --out %xdriveDir%\dmlesEquipment\EquipMountingType.json
mongoexport --db dmlesEquipment --collection EquipRequestReason --out %xdriveDir%\dmlesEquipment\EquipRequestReason.json
mongoexport --db dmlesEquipment --collection EquipRequestType --out %xdriveDir%\dmlesEquipment\EquipRequestType.json
mongoexport --db dmlesEquipment --collection EquipTraineeType --out %xdriveDir%\dmlesEquipment\EquipTraineeType.json
mongoexport --db dmlesEquipment --collection EquipmentOptionCategory --out %xdriveDir%\dmlesEquipment\EquipmentOptionCategory.json
mongoexport --db dmlesEquipment --collection EquipmentRequestWorkflowDefinition --out dmlesEquipment\EquipmentRequestWorkflowDefinition.json
mongoexport --db dmlesEquipment --collection EquipmentRequestWorkflowStateRule --out %xdriveDir%\dmlesEquipment\EquipmentRequestWorkflowStateRule.json
mongoexport --db dmlesEquipment --collection LiteratureType --out %xdriveDir%\dmlesEquipment\LiteratureType.json
mongoexport --db dmlesEquipment --collection MaintenanceType --out %xdriveDir%\dmlesEquipment\MaintenanceType.json
mongoexport --db dmlesEquipment --collection RequestCriticality --out %xdriveDir%\dmlesEquipment\RequestCriticality.json
mongoexport --db dmlesEquipment --collection ReviewResponse --out %xdriveDir%\dmlesEquipment\ReviewResponse.json
mongoexport --db dmlesEquipment --collection SiteNerCustomer --out %xdriveDir%\dmlesEquipment\SiteNerCustomer.json
mongoexport --db dmlesEquipment --collection Specialty --out %xdriveDir%\dmlesEquipment\Specialty.json
mongoexport --db dmlesEquipment --collection TraineeLocationType --out %xdriveDir%\dmlesEquipment\TraineeLocationType.json