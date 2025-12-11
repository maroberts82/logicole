echo off

mongoimport --db dmlesFilemanager --collection Configuration --file dmlesFilemanager\Configuration.json --host localhost --port 27017 --drop

mongoimport --db dmlesFilemanager --collection FileManagerConfig --file dmlesFilemanager\FileManagerConfig.json --host localhost --port 27017 --drop

mongoimport --db dmlesFilemanager --collection FileSequence --file dmlesFilemanager\FileSequence.json --host localhost --port 27017 --drop

::mongoimport --db dmlesFilemanager --collection FileManager --file dmlesFilemanager\FileManager.json --host localhost --port 27017 --drop
