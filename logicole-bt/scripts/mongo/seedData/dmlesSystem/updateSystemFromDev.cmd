:: Updates dmlesSystem collections
:: Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
@echo off
for %%i in (
	ApplicationNotification
	AuthoritativeSource 
	Configuration 
	CustomizableType 
	FeatureFlag
    Frequency
    InitializationRoutine
    RecurringFunction
    SystemNotification
    Tag
) do (
	echo;
	echo Replacing local %%i collection...
	mongodump --archive --host=dmeddb3301:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=dmlesSystem --collection=%%i --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=dmlesSystem.* --nsTo=dmlesSystem.* --drop --preserveUUID
)
