echo off

mongoimport --db maintenance --collection Configuration    --mode upsert --file maintenance\Configuration.json    --host localhost --port 27017 --drop
mongoimport --db maintenance --collection JobClass         --mode upsert --file maintenance\JobClass.json         --host localhost --port 27017 --drop
mongoimport --db maintenance --collection SpecialCharacter --mode upsert --file maintenance\SpecialCharacter.json --host localhost --port 27017 --drop

call createIndexes_maintenance.cmd