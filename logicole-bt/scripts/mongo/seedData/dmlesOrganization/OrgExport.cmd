echo off
:: Deprecated... just pull from Dev 3 Mongo using updateRBACfromDev.cmd 
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData\3.0.0"
set tempDir="c:\workspace\temp\DevelopmentData\3.0.0"

mongoexport --db dmlesOrganization --collection DmlssHost --sort "{_id: 1}" --pretty --out %tempDir%\dmlesOrganization\DmlssHost.json
mongoexport --db dmlesOrganization --collection Node --sort "{_id: 1}" --out %tempDir%\dmlesOrganization\Node.json
mongoexport --db dmlesOrganization --collection NodeTreeStructure --sort "{_id: 1}" --pretty --out dmlesOrganization\NodeTreeStructure.json
mongoexport --db dmlesOrganization --collection NodeType --sort "{_id: 1}" --pretty --out dmlesOrganization\NodeType.json
mongoexport --db dmlesOrganization --collection Provider --sort "{_id: 1}" --pretty --out dmlesOrganization\Provider.json
mongoexport --db dmlesOrganization --collection ServiceProvider --sort "{_id: 1}" --pretty --out dmlesOrganization\ServiceProvider.json
mongoexport --db dmlesOrganization --collection StandardStructureCode --sort "{_id: 1}" --pretty --out %tempDir%\dmlesOrganization\StandardStructureCode.json
mongoexport --db dmlesOrganization --collection Configuration --sort "{_id: 1}" --pretty --out dmlesOrganization\Configuration.json


xcopy %xdriveDir%\dmlesOrganization %xdriveDir%\dmlesOrganization\backup
copy %tempDir%\dmlesOrganization\DmlssHost.json %xdriveDir%\dmlesOrganization
copy %tempDir%\dmlesOrganization\Node.json %xdriveDir%\dmlesOrganization
:: copy %tempDir%\dmlesOrganization\NodeTreeStructure.json %xdriveDir%\dmlesOrganization
:: copy %tempDir%\dmlesOrganization\NodeType.json %xdriveDir%\dmlesOrganization
:: copy %tempDir%\dmlesOrganization\Provider.json %xdriveDir%\dmlesOrganization
:: copy %tempDir%\dmlesOrganization\ServiceProvider.json %xdriveDir%\dmlesOrganization
copy %tempDir%\dmlesOrganization\StandardStructureCode.json %xdriveDir%\dmlesOrganization