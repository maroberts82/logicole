echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData"

mongoexport --db dmlss --collection Configuration --out dmlss\Configuration.json
mongoexport --db dmlss --collection DmlssHost --out %xdriveDir%\dmlss\DmlssHost.json
mongoexport --db dmlss --collection DmlssServer --out %xdriveDir%\dmlss\DmlssServer.json