:: copyDbFromDev
:: Updates specified database. Pipes from remote db directly to local. Replaces local copy. Preserves _id of source. Does not drop extra collections (exist on local but not remote)
:: example: "copyDbFromDev catalog"
@echo off
set db=%1
if [%1]==[] (
   set /p db= Database to copy:
)
:copyDb
mongodump --archive --host=dmeddb3302:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=%db% --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=* --nsTo=* --drop --preserveUUID
