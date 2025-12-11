:: Updates dmlesEquipment collections from Dev, EquipmentRecords is not listed, since it takes a long time, but can be if needed. 
:: Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
@echo off
for %%i in (
	Configuration 
	Device
    EquipManufacturer
    EquipMountingType
    EquipRequestReason
    EquipRequestType
    EquipTraineeType
    EquipmentOptionCategory
    EquipmentRequest
    EquipmentRequestWorkflowDefinition
    EquipmentRequestWorkflowProcess
    EquipmentRequestWorkflowStateRule
    LiteratureType
    MaintenanceType
    RequestCriticality
    RequestPrioritization
    ReviewResponse
    SiteNerCustomer
    Specialty
    TraineeLocationType
) do (
	echo;
	echo Replacing local %%i collection... 
	mongodump --archive --host=dmeddb3301:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=dmlesEquipment --collection=%%i --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=dmlesEquipment.* --nsTo=dmlesEquipment.* --drop --preserveUUID
)
