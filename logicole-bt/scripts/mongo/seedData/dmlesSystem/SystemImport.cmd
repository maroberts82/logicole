echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData"

rem mongoimport --db dmlesSystem --collection Configuration --file %xdriveDir%\dmlesSystem\Configuration.json --host localhost --port 27017 --drop
rem mongoimport --db dmlesSystem --collection Tag --mode upsert --file %xdriveDir%\dmlesSystem\Tag.json --host localhost --port 27017 --drop
rem mongoimport --db dmlesSystem --collection CustomizableType --mode upsert --file %xdriveDir%\dmlesSystem\CustomizableType.json --host localhost --port 27017 --drop
rem mongoimport --db dmlesSystem --collection AuthoritativeSource --file %xdriveDir%\dmlesSystem\AuthoritativeSource.json --host localhost --port 27017 --drop
rem mongoimport --db dmlesSystem --collection Frequency --mode upsert --file %xdriveDir%\dmlesSystem\Frequency.json --host localhost --port 27017 --drop

mongoimport --db dmlesSystem --collection AuthoritativeSource --file dmlesSystem\AuthoritativeSource.json --host localhost --port 27017 --drop
mongoimport --db dmlesSystem --collection Frequency --file dmlesSystem\Frequency.json --host localhost --port 27017 --drop
mongoimport --db dmlesSystem --collection Configuration --file dmlesSystem\Configuration.json --host localhost --port 27017 --drop
mongoimport --db dmlesSystem --collection Tag --mode upsert --file dmlesSystem\Tag.json --host localhost --port 27017 --drop
mongoimport --db dmlesSystem --collection CustomizableType --mode upsert --file dmlesSystem\CustomizableType.json --host localhost --port 27017 --drop
mongoimport --db dmlesSystem --collection FeatureFlag --mode upsert --file dmlesSystem\FeatureFlag.json --host localhost --port 27017 --drop

call systemCreateIndexes.cmd