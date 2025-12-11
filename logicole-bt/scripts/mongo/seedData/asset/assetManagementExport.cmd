echo off
set xdriveDir="\\jwsrv110\public\Software Engineering\DevelopmentData\3.0.0"
set tempDir="c:\workspace\temp\DevelopmentData\3.0.0"

mongoexport --db asset --collection Accountability --sort "{accountabilityCode: 1}" --out asset\Accountability.json
mongoexport --db asset --collection AccountingStatus --sort "{text: 1}" --out asset\AccountingStatus.json
mongoexport --db asset --collection AssemblyCategory --sort "{_id: 1}" --out asset\AssemblyCategory.json
mongoexport --db asset --collection Asset --sort "{_id: 1}" --out asset\Asset.json
mongoexport --db asset --collection AssetGroup --sort "{assetGroupName: 1}" --out %tempDir%\asset\AssetGroup.json
mongoexport --db asset --collection AuthoritativeSpaceEquipmentCriteria --sort "{jsn: 1}" --out asset\AuthoritativeSpaceEquipmentCriteria.json
mongoexport --db asset --collection CapacityUnit --sort "{capacityUnitText: 1}" --out asset\CapacityUnit.json
mongoexport --db asset --collection CommonModel --sort "{commonModelName: 1}" --out %tempDir%\asset\CommonModel.json
mongoexport --db asset --collection CommonModelLiterature --sort "{commonModelName: 1}" --out %tempDir%\asset\CommonModelLiterature.json
mongoexport --db asset --collection Condition --sort "{code: 1}" --out asset\Condition.json
mongoexport --db asset --collection Configuration --sort "{property: 1}" --out asset\Configuration.json
mongoexport --db asset --collection DurableItemsOnLoan --sort "{_id: 1}" --out %tempDir%\asset\DurableItemsOnLoan.json
mongoexport --db asset --collection EquipmentLegacyTransactionHistory --sort "{text: 1}" --out asset\EquipmentLegacyTransactionHistory.json
mongoexport --db asset --collection EquipmentType --sort "{text: 1}" --out asset\EquipmentType.json
mongoexport --db asset --collection FacilitySystem --sort "{_id: 1}" --out asset\FacilitySystem.json
mongoexport --db asset --collection FacilitySubsystem --sort "{_id: 1}" --out asset\FacilitySubsystem.json
mongoexport --db asset --collection FederalSupplyClass --sort "{_id: 1}" --out asset\FederalSupplyClass.json
mongoexport --db asset --collection Manufacturer --sort "{manufacturerName: 1}" --out asset\Manufacturer.json
mongoexport --db asset --collection ManufacturerRequest --sort "{_id: 1}" --out asset\ManufacturerRequest.json
mongoexport --db asset --collection MedicalEquipmentAssetLoan --sort "{loanIdentifier: 1}" --out %tempDir%\asset\MedicalEquipmentAssetLoan.json
mongoexport --db asset --collection MedicalEquipmentItemsOnLoan --sort "{identifier: 1}" --out %tempDir%\asset\MedicalEquipmentItemsOnLoan.json
mongoexport --db asset --collection MedicalEquipmentSoftware --out --sort "{text: 1}" %tempDir%\asset\MedicalEquipmentSoftware.json
mongoexport --db asset --collection MilitaryStandard1691 --sort "{jsn: 1}" --out asset\MilitaryStandard1691.json
mongoexport --db asset --collection MinimumEssentialCharacteristics --sort "{jsn: 1}" --out asset\MinimumEssentialCharacteristics.json
mongoexport --db asset --collection Nomenclature --sort "{_id: 1}" --out asset\Nomenclature.json
mongoexport --db asset --collection NomenclatureClassName --sort "{_id: 1}" --out asset\NomenclatureClassName.json
mongoexport --db asset --collection NomenclatureRequest --sort "{_id: 1}" --out asset\NomenclatureRequest.json
mongoexport --db asset --collection OperatingSystem --sort "{text: 1}" --out %tempDir%\asset\OperatingSystem.json
mongoexport --db asset --collection Ownership --sort "{text: 1}" --out asset\Ownership.json
mongoexport --db asset --collection RiskLevel --sort "{code: 1}" --out asset\RiskLevel.json
mongoexport --db asset --collection SoftwareCompany --sort "{jsn: 1}" --out %tempDir%\asset\SoftwareCompany.json
mongoexport --db asset --collection SoftwareNomenclature --sort "{jsn: 1}" --out %tempDir%\asset\SoftwareNomenclature.json
mongoexport --db asset --collection SpaceEquipmentCriteria --sort "{jsn: 1}" --out asset\SpaceEquipmentCriteria.json
mongoexport --db asset --collection Specialty --sort "{code: 1}" --out asset\Specialty.json
mongoexport --db asset --collection SpecificationUnit --sort "{specificationUnitText: 1}" --out asset\SpecificationUnit.json
mongoexport --db asset --collection TransactionReason --sort "{reasonCode: 1}" --out asset\TransactionReason.json

xcopy %xdriveDir%\asset %xdriveDir%\asset\backup
copy %tempDir%\asset\AssetGroup.json %xdriveDir%\asset
copy %tempDir%\asset\CommonModel.json %xdriveDir%\asset
copy %tempDir%\asset\CommonModelLiterature.json %xdriveDir%\asset
copy %tempDir%\asset\DurableItemsOnLoan.json %xdriveDir%\asset
copy %tempDir%\asset\Manufacturer.json %xdriveDir%\asset
copy %tempDir%\asset\MedicalEquipmentAssetLoan.json %xdriveDir%\asset
copy %tempDir%\asset\MedicalEquipmentItemsOnLoan.json %xdriveDir%\asset
copy %tempDir%\asset\MedicalEquipmentSoftware.json %xdriveDir%\asset
copy %tempDir%\asset\OperatingSystem.json %xdriveDir%\asset
copy %tempDir%\asset\SoftwareCompany.json %xdriveDir%\asset
copy %tempDir%\asset\SoftwareNomenclature.json %xdriveDir%\asset


