:: Updates communications collections in dmlesCommunications
:: Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
@echo off
for %%i in (
	ProcessCode
	X12CodeField 
	X12CodeValue 
	X12DataFieldReference 
	X12DataField
	X12Document
	X12Element
	X12Group
	TransmitProperty
	EntityGlobalLocationNumber
	Configuration
	CommunicationsDmlssHost
) do (
	echo;
	echo Replacing local %%i collection...
	mongodump --archive --host=dmeddb3301:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=dmlesCommunications --collection=%%i --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=dmlesCommunications.* --nsTo=dmlesCommunications.* --drop --preserveUUID
)
