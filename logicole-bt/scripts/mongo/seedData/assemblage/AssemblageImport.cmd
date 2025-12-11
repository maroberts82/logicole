echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData\3.0.0"


mongoimport --db assemblage --collection Configuration --mode upsert --file assemblage\Configuration.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection CriticalCode --mode upsert --file assemblage\CriticalCode.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection DeferredCode --mode upsert --file assemblage\DeferredCode.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection CommingledCode --mode upsert --file assemblage\CommingledCode.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection EquipmentReportingCode --mode upsert --file assemblage\EquipmentReportingCode.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection OperationalStatus --mode upsert --file assemblage\OperationalStatus.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection Scope --mode upsert --file assemblage\Scope.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection Managed --mode upsert --file assemblage\Managed.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection WorkflowDefinition --mode upsert --file assemblage\WorkflowDefinition.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection AuthoritativeAssemblage --mode upsert --file %xdriveDir%\assemblage\AuthoritativeAssemblage.json --drop
mongoimport --db assemblage --collection AuthoritativeAssemblageProduct --mode upsert --file %xdriveDir%\assemblage\AuthoritativeAssemblageProduct.json --drop
mongoimport --db assemblage --collection Assemblage --mode upsert --file %xdriveDir%\assemblage\Assemblage.json --drop
mongoimport --db assemblage --collection AssemblageItem --mode upsert --file %xdriveDir%\assemblage\AssemblageItem.json --drop
mongoimport --db assemblage --collection AssociatedOrganization --mode upsert --file assemblage\AssociatedOrganization.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection AuthoritativeAssemblageStaging --mode upsert --file %xdriveDir%\assemblage\AuthoritativeAssemblageStaging.json --drop
mongoimport --db assemblage --collection AuthoritativeAssemblageProductStaging --mode upsert --file %xdriveDir%\assemblage\AuthoritativeAssemblageProductStaging.json --drop
mongoimport --db assemblage --collection AllowanceImport --mode upsert --file %xdriveDir%\assemblage\AllowanceImport.json --drop
mongoimport --db assemblage --collection AllowanceItemImport --mode upsert --file %xdriveDir%\assemblage\AllowanceItemImport.json --drop
mongoimport --db assemblage --collection Priority --mode upsert --file assemblage\Priority.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection Shipper --mode upsert --file assemblage\Shipper.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection AssemblageType --mode upsert --file assemblage\AssemblageType.json --drop
mongoimport --db assemblage --collection Capability --mode upsert --file assemblage\Capability.json --drop
mongoimport --db assemblage --collection PackType --mode upsert --file assemblage\PackType.json --drop
mongoimport --db assemblage --collection RoleOfCare --mode upsert --file assemblage\RoleOfCare.json --host localhost --port 27017 --drop
mongoimport --db assemblage --collection Status --mode upsert --file assemblage\Status.json --host localhost --port 27017 --drop