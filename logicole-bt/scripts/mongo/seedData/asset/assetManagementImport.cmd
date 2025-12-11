echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData\3.0.0"

mongoimport --db asset --collection Accountability --mode upsert --file asset\Accountability.json --host localhost --port 27017 --drop
mongoimport --db asset --collection AccountingStatus --mode upsert --file asset\AccountingStatus.json --host localhost --port 27017 --drop
mongoimport --db asset --collection AssemblyCategory --mode upsert --file asset\AssemblyCategory.json --host localhost --port 27017 --drop
mongoimport --db asset --collection Asset --mode upsert --file asset\Asset.json --host localhost --port 27017 --drop
mongoimport --db asset --collection AssetGroup --mode upsert --file %xdriveDir%\asset\AssetGroup.json --host localhost --port 27017 --drop
mongoimport --db asset --collection AuthoritativeSpaceEquipmentCriteria --mode upsert --file asset\AuthoritativeSpaceEquipmentCriteria.json --host localhost --port 27017 --drop
mongoimport --db asset --collection CapacityUnit --mode upsert --file asset\CapacityUnit.json --host localhost --port 27017 --drop
mongoimport --db asset --collection CommonModel --mode upsert --file %xdriveDir%\asset\CommonModel.json --host localhost --port 27017 --drop
mongoimport --db asset --collection CommonModelLiterature --mode upsert --file %xdriveDir%\asset\CommonModelLiterature.json --host localhost --port 27017 --drop
mongoimport --db asset --collection Condition --mode upsert --file asset\Condition.json --host localhost --port 27017 --drop
mongoimport --db asset --collection Configuration --mode upsert --file asset\Configuration.json --host localhost --port 27017 --drop
mongoimport --db asset --collection DurableItemsOnLoan --mode upsert --file %xdriveDir%\asset\DurableItemsOnLoan.json --drop
mongoimport --db asset --collection EquipmentLegacyTransactionHistory --mode upsert --file asset\EquipmentLegacyTransactionHistory.json --host localhost --port 27017 --drop
mongoimport --db asset --collection EquipmentType --mode upsert --file asset\EquipmentType.json --host localhost --port 27017 --drop
mongoimport --db asset --collection FacilitySubsystem --mode upsert --file asset\FacilitySubsystem.json --host localhost --port 27017 --drop
mongoimport --db asset --collection FacilitySystem --mode upsert --file asset\FacilitySystem.json --host localhost --port 27017 --drop
mongoimport --db asset --collection FederalSupplyClass --mode upsert --file asset\FederalSupplyClass.json --host localhost --port 27017 --drop
mongoimport --db asset --collection Manufacturer --mode upsert --file asset\Manufacturer.json --host localhost --port 27017 --drop
mongoimport --db asset --collection ManufacturerRequest --mode upsert --file asset\ManufacturerRequest.json --host localhost --port 27017 --drop
mongoimport --db asset --collection MedicalEquipmentAssetLoan --mode upsert --file %xdriveDir%\asset\MedicalEquipmentAssetLoan.json --drop
mongoimport --db asset --collection MedicalEquipmentItemsOnLoan --mode upsert --file %xdriveDir%\asset\MedicalEquipmentItemsOnLoan.json --drop
mongoimport --db asset --collection MedicalEquipmentSoftware --mode upsert --file %xdriveDir%\asset\MedicalEquipmentSoftware.json --drop
mongoimport --db asset --collection MilitaryStandard1691 --mode upsert --file asset\MilitaryStandard1691.json --host localhost --port 27017 --drop
mongoimport --db asset --collection MinimumEssentialCharacteristics --mode upsert --file asset\MinimumEssentialCharacteristics.json --host localhost --port 27017 --drop
mongoimport --db asset --collection Nomenclature --mode upsert --file asset\Nomenclature.json --host localhost --port 27017 --drop
mongoimport --db asset --collection NomenclatureClassName --mode upsert --file asset\NomenclatureClassName.json --host localhost --port 27017 --drop
mongoimport --db asset --collection NomenclatureRequest --mode upsert --file asset\NomenclatureRequest.json --host localhost --port 27017 --drop
mongoimport --db asset --collection OperatingSystem --mode upsert --file %xdriveDir%\asset\OperatingSystem.json --drop
mongoimport --db asset --collection Ownership --mode upsert --file asset\Ownership.json --host localhost --port 27017 --drop
mongoimport --db asset --collection RiskLevel --mode upsert --file asset\RiskLevel.json --host localhost --port 27017 --drop
mongoimport --db asset --collection SoftwareCompany --mode upsert --file %xdriveDir%\asset\SoftwareCompany.json --drop
mongoimport --db asset --collection SoftwareNomenclature --mode upsert --file %xdriveDir%\asset\SoftwareNomenclature.json --drop
mongoimport --db asset --collection SpaceEquipmentCriteria --mode upsert --file asset\SpaceEquipmentCriteria.json --host localhost --port 27017 --drop
mongoimport --db asset --collection Specialty --mode upsert --file asset\Specialty.json --host localhost --port 27017 --drop
mongoimport --db asset --collection SpecificationUnit --mode upsert --file asset\SpecificationUnit.json --host localhost --port 27017 --drop
mongoimport --db asset --collection TransactionReason --mode upsert --file asset\TransactionReason.json --host localhost --port 27017 --drop

call createIndexes_asset.cmd