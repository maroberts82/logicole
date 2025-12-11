:: Updates communications collections in dmlesCommunications
:: Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
@echo off
for %%i in (
    BusinessEventHistory
) do (
	echo;
	echo Replacing local %%i collection...
	mongodump --archive --host=dmeddb3301:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=asset --collection=%%i --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=asset.* --nsTo=asset.* --drop --preserveUUID
)
