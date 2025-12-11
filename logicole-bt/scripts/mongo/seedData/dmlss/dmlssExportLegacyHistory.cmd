echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData"

:: mongoexport --db dmlss --collection Configuration --out %xdriveDir%\dmlss\Configuration.json
mongoexport --db dmlss --collection Configuration --sort "{_id: 1}" --out dmlss\Configuration.json
mongoexport --db dmlss --collection EquipmentArchiveTransactions --sort "{_id: 1}" --out dmlss\EquipmentArchiveTransactions.json
mongoexport --db dmlss --collection LegacyMaterialManagementHistory --sort "{_id: 1}" --out dmlss\LegacyMaterialManagementHistory.json
mongoexport --db dmlss --collection LegacyTransactionCode --sort "{_id: 1}" --out dmlss\LegacyTransactionCode.json

