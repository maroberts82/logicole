:: copyCollectionFromDev
:: Updates specified collection. Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
:: example: "copyCollectionFromDev catalog Configuration"
@echo off
mongodump --archive --host=dmeddb3302:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=%1 --collection=%2 --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=* --nsTo=* --drop --preserveUUID

