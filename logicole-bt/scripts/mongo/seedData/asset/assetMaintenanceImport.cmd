echo off

mongoimport --db asset --collection AuthoritativeProcedure --mode upsert --file asset\AuthoritativeProcedure.json --host localhost --port 27017 --drop
mongoimport --db asset --collection BusinessContact --mode upsert --file asset\BusinessContact.json --host localhost --port 27017 --drop
mongoimport --db asset --collection Configuration --mode upsert --file asset\Configuration.json --host localhost --port 27017 --drop
mongoimport --db asset --collection ItemRecipient --mode upsert --file asset\ItemRecipient.json --host localhost --port 27017 --drop
mongoimport --db asset --collection MaintenanceProcedure --mode upsert --file asset\MaintenanceProcedure.json --host localhost --port 27017 --drop
mongoimport --db asset --collection RegulatoryComplianceAction --mode upsert --file asset\RegulatoryComplianceAction.json --host localhost --port 27017 --drop
mongoimport --db asset --collection RegulatoryComplianceCode --mode upsert --file asset\RegulatoryComplianceCode.json --host localhost --port 27017 --drop
mongoimport --db asset --collection RegulatoryComplianceSubject --mode upsert --file asset\RegulatoryComplianceSubject.json --host localhost --port 27017 --drop
mongoimport --db asset --collection Schedule --mode upsert --file asset\Schedule.json --host localhost --port 27017 --drop
mongoimport --db asset --collection Skill --mode upsert --file asset\Skill.json --host localhost --port 27017 --drop

call createIndexes_asset.cmd