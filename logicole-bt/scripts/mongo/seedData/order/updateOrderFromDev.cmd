:: Updates order collections from dev in local mongo order db 
:: Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
@echo off
for %%i in (
	BusinessEventHistory,
	CartItem,
	OrderInformation,
	OrderItem
) do (
	echo;
	echo Replacing local %%i collection...
	mongodump --archive --host=dmeddb3301:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=order --collection=%%i --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=order.* --nsTo=order.* --drop --preserveUUID
)
