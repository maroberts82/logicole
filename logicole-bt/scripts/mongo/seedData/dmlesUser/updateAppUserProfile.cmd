:: Updates AppUserProfile collection in dmlesUser
:: Pipes from remote db directly to local. Replaces local copy. Preserves _id of source.
@echo off
mongodump --archive --host=dmetdb4501:27017 --username=svcMongoDevLocalSeed --password=S33dMePreeze...wd8t8 --db=dmlesUser --collection=AppUserProfile --ssl --sslAllowInvalidCertificates --authenticationDatabase=admin | mongorestore --archive  --nsFrom=dmlesUser.* --nsTo=dmlesUser.* --drop --preserveUUID

