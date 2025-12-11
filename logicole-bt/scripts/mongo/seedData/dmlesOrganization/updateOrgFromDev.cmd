:: Updates RBAC collections in dmlesOrganization
:: Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
@echo off
for %%i in (
    ArchiveOrganization
	Node 
	NodeType
	NodeTreeStructure
	ServiceProvider 
) do (
	echo;
	echo Replacing local %%i collection... 
	mongodump --archive --host=dmeddb3301:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=dmlesOrganization --collection=%%i --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=dmlesOrganization.* --nsTo=dmlesOrganization.* --drop --preserveUUID
)
