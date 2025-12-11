:: copyCollectionFromDev
:: Updates specified collection. Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
@echo off

set db=%1
if [%1]==[] (
   set /p db= Database to use:
)

set collection=%2
if [%2]==[] (
   set /p collection= Collection to copy:
)

mongodump --archive --host=dmeddb3302:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=%db% --collection=%collection% --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=* --nsTo=* --drop --preserveUUID

