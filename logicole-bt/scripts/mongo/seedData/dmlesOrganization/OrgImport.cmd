echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData\3.0.0"

mongoimport --db dmlesOrganization --collection Configuration --mode upsert --file %xdriveDir%\dmlesOrganization\Configuration.json
mongoimport --db dmlesOrganization --collection Node --mode upsert --file %xdriveDir%\dmlesOrganization\Node.json
mongoimport --db dmlesOrganization --collection NodeTreeStructure --mode upsert --file dmlesOrganization\NodeTreeStructure.json
mongoimport --db dmlesOrganization --collection NodeType --mode upsert --file dmlesOrganization\NodeType.json
mongoimport --db dmlesOrganization --collection Provider --mode upsert --file dmlesOrganization\Provider.json
mongoimport --db dmlesOrganization --collection ServiceProvider --mode upsert --file dmlesOrganization\ServiceProvider.json
mongoimport --db dmlesOrganization --collection StandardStructureCode --mode upsert --file %xdriveDir%\dmlesOrganization\StandardStructureCode.json

call ..\..\indexes\databaseX_createIndexes.cmd dmlesOrganization