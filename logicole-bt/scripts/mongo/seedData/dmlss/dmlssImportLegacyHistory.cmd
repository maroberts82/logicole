echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData"
mongoimport --db dmlss --collection Configuration --file dmlss\Configuration.json --host localhost --port 27017 --drop
mongoimport --db dmlss --collection EquipmentArchiveTransactions --file dmlss\EquipmentArchiveTransactions.json --host localhost --port 27017 --drop
mongoimport --db dmlss --collection LegacyMaterialManagementHistory --file dmlss\LegacyMaterialManagementHistory.json --host localhost --port 27017 --drop
mongoimport --db dmlss --collection LegacyTransactionCode --file dmlss\LegacyTransactionCode.json --host localhost --port 27017 --drop
