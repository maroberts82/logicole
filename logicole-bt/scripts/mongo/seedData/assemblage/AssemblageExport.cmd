echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData\3.0.0"
set tempDir="c:\workspace\temp\DevelopmentData\3.0.0"

mongoexport --db assemblage --collection AuthoritativeAssemblage --sort "{_id: 1}" --out %tempDir%\assemblage\AuthoritativeAssemblage.json
mongoexport --db assemblage --collection AuthoritativeAssemblageProduct --sort "{_id: 1}" --out %tempDir%\assemblage\AuthoritativeAssemblageProduct.json
mongoexport --db assemblage --collection AuthoritativeAssemblageStaging --sort "{_id: 1}" --out %tempDir%\assemblage\AuthoritativeAssemblageStaging.json
mongoexport --db assemblage --collection AuthoritativeAssemblageProductStaging --sort "{_id: 1}" --out %tempDir%\assemblage\AuthoritativeAssemblageProductStaging.json
mongoexport --db assemblage --collection Assemblage --sort "{_id: 1}" --out %tempDir%\assemblage\Assemblage.json
mongoexport --db assemblage --collection AssemblageItem --sort "{_id: 1}" --out %tempDir%\assemblage\AssemblageItem.json
mongoexport --db assemblage --collection AllowanceImport --sort "{_id: 1}" --out %tempDir%\assemblage\AllowanceImport.json
mongoexport --db assemblage --collection AllowanceItemImport --sort "{_id: 1}" --out %tempDir%\assemblage\AllowanceItemImport.json
mongoexport --db assemblage --collection Priority --sort "{_id: 1}" --out %tempDir%\assemblage\Priority.json
mongoexport --db assemblage --collection Shipper --sort "{_id: 1}" --out %tempDir%\assemblage\Shipper.json
mongoexport --db assemblage --collection AssemblageType --sort "{_id: 1}" --out %tempDir%\assemblage\AssemblageType.json
mongoexport --db assemblage --collection Capability --sort "{_id: 1}" --out %tempDir%\assemblage\Capability.json
mongoexport --db assemblage --collection PackType --sort "{_id: 1}" --out %tempDir%\assemblage\PackType.json
mongoexport --db assemblage --collection RoleOfCare --sort "{_id: 1}" --out %tempDir%\assemblage\RoleOfCare.json
mongoexport --db assemblage --collection Status --sort "{_id: 1}" --out %tempDir%\assemblage\Status.json

xcopy %xdriveDir%\assemblage %xdriveDir%\assemblage\backup
copy %tempDir%\assemblage\AuthoritativeAssemblage.json %xdriveDir%\assemblage
copy %tempDir%\assemblage\AuthoritativeAssemblageProduct.json %xdriveDir%\assemblage
copy %tempDir%\assemblage\AuthoritativeAssemblageStaging.json %xdriveDir%\assemblage
copy %tempDir%\assemblage\AuthoritativeAssemblageProductStaging.json %xdriveDir%\assemblage
copy %tempDir%\assemblage\Assemblage.json %xdriveDir%\assemblage
copy %tempDir%\assemblage\AssemblageItem.json %xdriveDir%\assemblage
copy %tempDir%\assemblage\AllowanceImport.json %xdriveDir%\assemblage
copy %tempDir%\assemblage\AllowanceItemImport.json %xdriveDir%\assemblage
copy %tempDir%\assemblage\AssemblageType.json %xdriveDir%\assemblage
copy %tempDir%\assemblage\Capability.json %xdriveDir%\assemblage
copy %tempDir%\assemblage\PackType.json %xdriveDir%\assemblage
copy %tempDir%\assemblage\RoleOfCare.json %xdriveDir%\assemblage
copy %tempDir%\assemblage\Status.json %xdriveDir%\assemblage