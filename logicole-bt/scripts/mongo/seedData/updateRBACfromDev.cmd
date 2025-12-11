:: Updates RBAC collections in dmlesUser and dmlesOrganization
:: Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
@echo off
for %%i in (
	Element
	Endpoint 
	Permission 
	Role 
	State
	Configuration
) do (
	echo; 
	echo Replacing local %%i collection... 
	mongodump --archive --host=dmeddb3302:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=dmlesUser --collection=%%i --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=dmlesUser.* --nsTo=dmlesUser.* --drop --preserveUUID
)
for %%i in (
	Node 
	ServiceProvider 
) do (
	echo; 
	echo Replacing local %%i collection...
	mongodump --archive --host=dmeddb3302:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=dmlesOrganization --collection=%%i --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=dmlesOrganization.* --nsTo=dmlesOrganization.* --drop --preserveUUID
)

