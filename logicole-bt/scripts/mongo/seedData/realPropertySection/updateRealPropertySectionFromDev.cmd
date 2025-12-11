:: Updates realPropertyPlan collections from dev in local mongo realPropertyPlan 
:: Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
@echo off
for %%i in (
    ComponentSubtype
	ComponentSubtypeHierarchy
	Configuration
	CustomField
	PaintType
	Section
) do (
	echo;
	echo Replacing local %%i collection...
	mongodump --archive --host=dmeddb3301:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=realPropertySection --collection=%%i --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=realPropertySection.* --nsTo=realPropertySection.* --drop --preserveUUID
)
