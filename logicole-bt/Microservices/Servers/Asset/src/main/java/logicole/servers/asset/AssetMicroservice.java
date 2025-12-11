package logicole.servers.asset;

import logicole.apis.asset.IAssetMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.ManufacturerRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.classification.VendorRef;
import logicole.common.datamodels.asset.maintenance.procedure.RegulatoryComplianceSubject;
import logicole.common.datamodels.asset.management.AcquisitionInformation;
import logicole.common.datamodels.asset.management.AdditionalInformation;
import logicole.common.datamodels.asset.management.AssemblyInformation;
import logicole.common.datamodels.asset.management.Assessment;
import logicole.common.datamodels.asset.management.AssessmentOrganizationRef;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetBulkUpdateRequest;
import logicole.common.datamodels.asset.management.AssetGroup;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.asset.management.AssetInventoryStats;
import logicole.common.datamodels.asset.management.AssetProductInformation;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.AssetSearchResult;
import logicole.common.datamodels.asset.management.AssetSummary;
import logicole.common.datamodels.asset.management.AssetWarrantyInfo;
import logicole.common.datamodels.asset.management.AuditInformation;
import logicole.common.datamodels.asset.management.CapacityUnit;
import logicole.common.datamodels.asset.management.ConditionInformation;
import logicole.common.datamodels.asset.management.EEnvironmentalHazard;
import logicole.common.datamodels.asset.management.Features;
import logicole.common.datamodels.asset.management.LocationInformation;
import logicole.common.datamodels.asset.management.MaintenanceContractInformation;
import logicole.common.datamodels.asset.management.PrimeComponent;
import logicole.common.datamodels.asset.management.RealPropertyAsset;
import logicole.common.datamodels.asset.management.ReferenceDocument;
import logicole.common.datamodels.asset.management.Specification;
import logicole.common.datamodels.asset.management.SpecificationUnit;
import logicole.common.datamodels.asset.management.Warranty;
import logicole.common.datamodels.asset.management.dropDownFeeders.ConditionEntry;
import logicole.common.datamodels.asset.management.dropDownFeeders.RiskLevelEntry;
import logicole.common.datamodels.general.EActiveStatus;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.product.Capacity;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportData;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.workorder.Standards;
import logicole.common.servers.servers.Microservice;
import logicole.servers.asset.business.AssetManager;
import logicole.servers.asset.business.AssetParentManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.util.List;
import java.util.Set;

@ApplicationScoped
public class AssetMicroservice extends Microservice implements IAssetMicroserviceApi {

    @Inject
    private AssetManager assetManager;

    @Inject
    private AssetParentManager assetParentManager;

    public AssetMicroservice() {
        super("Asset");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = assetManager;
    }

    @Override
    public Asset addAssetNote(String assetId, Note note) {
        return assetManager.addAssetNote(assetId, note);
    }

    @Override
    public Asset addReferenceDocument(String assetId, ReferenceDocument referenceDocument) {
        return assetManager.addReferenceDocument(assetId, referenceDocument);
    }

    @Override
    public void addSectionRefToAsset(String assetId, SectionRef sectionRef) {
        assetManager.addSectionRefToAsset(assetId, sectionRef);
    }

    @Override
    public void removeSectionRefFromAsset(String assetId) {
        assetManager.removeSectionRefFromAsset(assetId);
    }

    @Override
    public Asset addStandard(String assetId, Standards standards) {
        return assetManager.addStandard(assetId, standards);
    }

    @Override
    public Asset addSubComponents(String assetId, List<String> subComponentIdList) {
        return assetManager.addSubComponents(assetId, subComponentIdList);
    }

    @Override
    public AssetGroup addAssetsToAssetGroup(String assetGroupId, List<String> assetIdList) {
        return assetManager.addAssetsToAssetGroup(assetGroupId, assetIdList);
    }

    @Override
    public void deleteEquipment(Asset asset) {
        assetManager.deleteEquipment(asset);
    }

    @Override
    public Asset getAssetById(String id) {
        return assetManager.getAssetById(id);
    }

    @Override
    public List<AssetSummary> getAssetsByIds(List<AssetRef> assetList) {
        return assetManager.getAssetsByIds(assetList);
    }

    @Override
    public List<Asset> getAssetsByAssetIds(List<String> ids) {
        return assetManager.getAssetsByAssetIds(ids);
    }

    @Override
    public AssetInventoryStats getAssetInventoryStats() {
        return assetManager.getAssetInventoryStats();
    }

    @Override
    public List<AssetWarrantyInfo> getAssetsByWarrantyInfo(String assetWarrantyType, int daysRemainingCheck) {
        return assetManager.getAssetsByWarrantyInfo(assetWarrantyType, daysRemainingCheck);
    }

    @Override
    public List<Asset> getAssetsByAssetGroupId(String assetGroupId) {
        return assetManager.getAssetsByAssetGroupId(assetGroupId);
    }

    @Override
    public List<PrimeComponent> getPrimeComponents(String assetId, String facilityId) {
        return assetManager.getPrimeComponents(assetId, facilityId);
    }

    @Override
    public List<Asset> getRpeAssetsWithNoAssetGroup(String nomenclatureId, String facilityId) {
        return assetManager.getRpeAssetsWithNoAssetGroup(nomenclatureId, facilityId);
    }

    @Override
    public List<BusinessContactRef> getRPEManufacturerNames() {
        return assetManager.getRPEManufacturerNames();
    }

    @Override
    public List<BusinessContactRef> getAllRPEBusinessContacts() {
        return assetManager.getAllRPEBusinessContacts();
    }

    @Override
    public Integer getMaxAttachmentSize() {
        return assetManager.getMaxAttachmentSize();
    }

    @Override
    public List<RegulatoryComplianceSubject> getRcSubjects() {
        return assetManager.getRcSubjects();
    }

    @Override
    public List<AssetSummary> getRpeAssetsByFacilityId(String facilityId, EActiveStatus activeStatus) {
        return assetManager.getRpeAssetsByFacilityId(facilityId, activeStatus);
    }

    @Override
    public List<AssetSummary> getRpeAssetSummariesByFacilityIdWithNoAssetGroup(String facilityId) {
        return assetManager.getRpeAssetSummariesByFacilityIdWithNoAssetGroup(facilityId);
    }

    @Override
    public List<AssetSummary> getRpeAssetsForSections(String sectionId, String facilityId) {
        return assetManager.getRpeAssetsForSections(sectionId, facilityId);
    }

    @Override
    public List<AssetSummary> getRpeAssetsByFacilityIds(List<FacilityRef> facilityList) {
        return assetManager.getRpeAssetsByFacilityIds(facilityList);
    }

    @Override
    public List<AssetSummary> getRpeAssetsForSpace(String facilityId, String roomId) {
        return assetManager.getRpeAssetsForSpace(facilityId, roomId);
    }

    @Override
    public List<Asset> getSubComponentsForPrime(String assetId) {
        return assetManager.getSubComponentsForPrime(assetId);
    }

    @Override
    public List<Asset> getSubComponentsNoPrime(String assetId, String facilityId, String primeId) {
        return assetManager.getSubComponentsNoPrime(assetId, facilityId, primeId);
    }

    @Override
    public Asset removeAssetNote(String assetId, Note note) {
        return assetManager.removeAssetNote(assetId, note);
    }

    @Override
    public boolean removeAttachment(String id, String fileId) {
        return assetManager.removeAttachment(id, fileId);
    }

    @Override
    public Asset removeReferenceDocument(String assetId, ReferenceDocument referenceDocument) {
        return assetManager.removeReferenceDocument(assetId, referenceDocument);
    }

    @Override
    public Asset removeStandard(String assetId, Standards standards) {
        return assetManager.removeStandard(assetId, standards);
    }

    @Override
    public Asset removeSubComponents(String assetId, List<String> subComponentIdList) {
        return assetManager.removeSubComponents(assetId, subComponentIdList);
    }

    @Override
    public Asset saveAdditionalInformation(String id, AdditionalInformation additionalInformation) {
        return assetManager.saveAdditionalInformation(id, additionalInformation);
    }

    @Override
    public Asset saveAsset(Asset asset) {
        return assetManager.saveAsset(asset);
    }

    @Override
    public SearchResult<AssetSearchResult> getAssetSearchResults(SearchInput searchInput) {
        return assetManager.getAssetSearchResults(searchInput);
    }

    @Override
    public int saveBulkUpdateRecordStatus(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateRecordStatus(request);
    }

    @Override
    public List<Asset> saveBulkUpdateRemoveRecords(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateRemoveRecords(request);
    }

    @Override
    public List<Asset> saveBulkUpdateSpaceRef(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateSpaceRef(request);
    }

    @Override
    public List<Asset> saveBulkUpdateOtherLocation(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateOtherLocation(request);
    }

    @Override
    public List<Asset> saveBulkUpdateZone(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateZone(request);
    }

    @Override
    public List<Asset> saveBulkUpdateAcquisitionCost(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateAcquisitionCost(request);
    }

    @Override
    public List<Asset> saveBulkUpdateNomenclatureRef(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateNomenclatureRef(request);
    }

    @Override
    public List<Asset> saveBulkUpdateRealPropertyEquipmentSpare(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateRealPropertyEquipmentSpare(request);
    }

    @Override
    public List<Asset> saveBulkUpdateRealPropertyEquipmentGroup(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateRealPropertyEquipmentGroup(request);
    }

    @Override
    public List<Asset> saveBulkUpdateMaintenanceContractNumber(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateMaintenanceContractNumber(request);
    }

    @Override
    public List<Asset> saveBulkUpdateMaintenanceContractor(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateMaintenanceContractor(request);
    }

    @Override
    public List<Asset> saveBulkUpdateMaintenanceContractStartDate(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateMaintenanceContractStartDate(request);
    }

    @Override
    public List<Asset> saveBulkUpdateMaintenanceContractTitle(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateMaintenanceContractTitle(request);
    }

    @Override
    public List<Asset> saveBulkUpdateMaintenanceContractEndDate(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateMaintenanceContractEndDate(request);
    }

    @Override
    public List<Asset> saveBulkUpdateProductManufacturerName(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateProductManufacturerName(request);
    }

    @Override
    public List<Asset> saveBulkUpdateProductManufacturerSerialNumber(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateProductManufacturerSerialNumber(request);
    }

    @Override
    public List<Asset> saveBulkUpdateProductModelNumber(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateProductModelNumber(request);
    }

    @Override
    public List<Asset> saveBulkUpdateProductCatalogNumber(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateProductCatalogNumber(request);
    }

    @Override
    public List<Asset> saveBulkUpdateSectionName(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateSectionName(request);
    }

    @Override
    public List<Asset> saveBulkUpdateBarcode(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateBarcode(request);
    }

    @Override
    public List<Asset> saveBulkUpdateParentAssetRef(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateParentAssetRef(request);
    }

    @Override
    public List<Asset> saveBulkUpdateEngineeringRpeId(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateEngineeringRpeId(request);
    }

    @Override
    public List<Asset> saveBulkUpdatePmScheduleRequired(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdatePmScheduleRequired(request);
    }

    @Override
    public List<Asset> saveBulkUpdatePmPerformedOnPrimeComponent(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdatePmPerformedOnPrimeComponent(request);
    }

    @Override
    public List<Asset> saveBulkUpdateRiskFactor(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateRiskFactor(request);
    }

    @Override
    public List<Asset> saveBulkUpdateAuditBy(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateAuditBy(request);
    }

    @Override
    public List<Asset> saveBulkUpdateAuditDate(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateAuditDate(request);
    }

    @Override
    public List<Asset> saveBulkUpdateQaInspectionMethod(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateQaInspectionMethod(request);
    }

    @Override
    public List<Asset> saveBulkUpdateQcInspectionMethod(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateQcInspectionMethod(request);
    }

    @Override
    public List<Asset> saveBulkUpdateInstallDate(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateInstallDate(request);
    }

    @Override
    public List<Asset> saveBulkUpdateLifeExpectancyInYears(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateLifeExpectancyInYears(request);
    }

    @Override
    public Asset saveBulkUpdateConditionAssessments(String id, List<Assessment> assessments) {
        return assetManager.saveBulkUpdateConditionAssessments(id, assessments);
    }

    @Override
    public Asset saveBulkUpdateHazards(String id, Set<EEnvironmentalHazard> hazards) {
        return assetManager.saveBulkUpdateHazards(id, hazards);
    }

    @Override
    public Asset saveBulkUpdateCustomFields(String id, List<CustomFieldValue> customFieldValues) {
        return assetManager.saveBulkUpdateCustomFields(id, customFieldValues);
    }

    @Override
    public Asset saveBulkUpdateCapacities(String id, List<Capacity> capacities) {
        return assetManager.saveBulkUpdateCapacities(id, capacities);
    }

    @Override
    public Asset saveBulkUpdateSpecifications(String id, List<Specification> specifications) {
        return assetManager.saveBulkUpdateSpecifications(id, specifications);
    }

    @Override
    public Asset saveBulkUpdateReferenceDocuments(String id, List<ReferenceDocument> referenceDocuments) {
        return assetManager.saveBulkUpdateReferenceDocuments(id, referenceDocuments);
    }

    @Override
    public Asset saveBulkUpdateStandards(String id, List<Standards> standards) {
        return assetManager.saveBulkUpdateStandards(id, standards);
    }

    @Override
    public Asset saveBulkUpdateSpaceRooms(String id, List<SpaceRef> spaceRefList) {
        return assetManager.saveBulkUpdateSpaceRooms(id, spaceRefList);
    }

    @Override
    public Asset saveBulkUpdateSpaceZones(String id, List<ZoneRef> zoneRefList) {
        return assetManager.saveBulkUpdateSpaceZones(id, zoneRefList);
    }

    @Override
    public List<Asset> saveBulkUpdateAssessmentRequired(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateAssessmentRequired(request);
    }

    @Override
    public List<Asset> saveBulkUpdateEquipmentIdentifier(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateEquipmentIdentifier(request);
    }

    @Override
    public List<Asset> saveBulkUpdateCostInformationReplacementCost(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateCostInformationReplacementCost(request);
    }

    @Override
    public List<Asset> saveBulkUpdateWarrantyPurchaseOrderNumber(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateWarrantyPurchaseOrderNumber(request);
    }

    @Override
    public List<Asset> saveBulkUpdateWarrantyVendorContact(AssetBulkUpdateRequest request) {
        return assetManager.saveBulkUpdateWarrantyVendorContact(request);
    }

    @Override
    public Asset saveBulkUpdateWarrantyStartDate(String assetId, Warranty warranty) {
        return assetManager.saveBulkUpdateWarrantyStartDate(assetId, warranty);
    }

    @Override
    public Asset saveBulkUpdateWarrantyLaborDuration(String assetId, Warranty warranty) {
        return assetManager.saveBulkUpdateWarrantyLaborDuration(assetId, warranty);
    }

    @Override
    public Asset saveBulkUpdateWarrantyPartsDuration(String assetId, Warranty warranty) {
        return assetManager.saveBulkUpdateWarrantyPartsDuration(assetId, warranty);
    }

    @Override
    public ESearchEngine getAssetSearchEngine() {
        return assetManager.getSearchEngine("assetSearchEngine");
    }

    public Asset saveAssetConditionInformation(String id, ConditionInformation conditionInformation) {
        return assetManager.saveAssetConditionInformation(id, conditionInformation);
    }

    @Override
    public Asset saveAssetConditionAssessments(String id, ConditionInformation conditionInformation) {
        return assetManager.saveAssetConditionAssessments(id, conditionInformation);
    }

    @Override
    public Asset saveAssetCost(String id, AcquisitionInformation acquisitionInformation) {
        return assetManager.saveAssetCost(id, acquisitionInformation);
    }

    @Override
    public Asset saveAssetNote(String assetId, Note note) {
        return assetManager.saveAssetNote(assetId, note);
    }

    @Override
    public Asset saveAssetMaintenanceContractInformation(String id, MaintenanceContractInformation maintenanceContractInformation) {
        return assetManager.saveAssetMaintenanceContractInformation(id, maintenanceContractInformation);
    }

    @Override
    public Asset saveAssetWarranty(String id, AcquisitionInformation acquisitionInformation) {
        return assetManager.saveAssetWarranty(id, acquisitionInformation);
    }

    @Override
    public AcquisitionInformation updateWarrantyEndDates(AcquisitionInformation acquisitionInformation) {
        acquisitionInformation = assetManager.updateWarrantyEndDates(acquisitionInformation);
        return acquisitionInformation;
    }

    @Override
    public Asset saveAssemblyInformation(String id, AssemblyInformation assemblyInformation) {
        return assetManager.saveAssemblyInformation(id, assemblyInformation);
    }

    @Override
    public Attachment saveAttachment(String id, Attachment attachmentToSave) {
        return assetManager.saveAttachment(id, attachmentToSave);
    }

    @Override
    public Asset saveAuditInformation(String id, AuditInformation auditInformation) {
        return assetManager.saveAuditInformation(id, auditInformation);
    }

    @Override
    public Asset saveEquipmentIdentifier(String id, String identifier) {
        return assetManager.saveEquipmentIdentifier(id, identifier);
    }

    @Override
    public Asset saveEquipmentTags(String id, List<TagRef> tagRefList) {
        return assetManager.saveEquipmentTags(id, tagRefList);
    }

    @Override
    public List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId) {
        return assetManager.getAllCustomFields(customizableTypeId);
    }

    @Override
    public List<CustomFieldValue> getAllCustomFieldValues(String id) {
        return assetManager.getAllCustomFieldValues(id);
    }

    @Override
    public CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
                                      @NotNull CustomField customField) {
        return assetManager.addCustomField(maxCustomFieldRecords, customField);
    }

    @Override
    public CustomField updateCustomField(@NotNull CustomField customField) {
        return assetManager.updateCustomField(customField);
    }

    @Override
    public void deleteCustomField(@NotNull CustomField customField) {
        assetManager.deleteCustomField(customField);
    }

    @Override
    public boolean checkIfCustomFieldValuesExist(@NotNull @QueryParam("customFieldId") String customFieldId) {
        return assetManager.checkIfCustomFieldValuesExist(customFieldId);
    }

    @Override
    public boolean checkDuplicateLabel(@NotNull @QueryParam("customizableTypeId") String customizableTypeId,
                                       String label) {
        return assetManager.checkDuplicateLabel(customizableTypeId, label);
    }

    @Override
    public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        return assetManager.saveCustomFieldValues(id, customFieldValues);
    }

    @Override
    public Asset saveCapacityInformation(String id, Features features) {
        return assetManager.saveCapacityInformation(id, features);
    }

    @Override
    public Asset saveHazardsInformation(String id, List<String> hazards) {
        return assetManager.saveHazardsInformation(id, hazards);
    }

    @Override
    public Asset saveLocationInformation(String id, LocationInformation locationInformation) {
        return assetManager.saveLocationInformation(id, locationInformation);
    }

    @Override
    public Asset saveSpecificationsInformation(String id, Features features) {
        return assetManager.saveSpecificationsInformation(id, features);
    }

    @Override
    public Asset saveProductCapacity(String id, Capacity capacity) {
        return assetManager.saveProductCapacity(id, capacity);
    }

    @Override
    public Asset saveMEProductInformation(String id, AssetProductInformation assetProductInformation) {
        return assetManager.saveMEProductInformation(id, assetProductInformation);
    }

    @Override
    public Asset saveRoomsSupported(String id, List<SpaceRef> roomsToSave) {
        return assetManager.saveRoomsSupported(id, roomsToSave);
    }

    @Override
    public Asset saveRPEProductInformation(String id, RealPropertyAsset realPropertyAsset) {
        return assetManager.saveRPEProductInformation(id, realPropertyAsset);
    }

    @Override
    public Asset saveProductSpecifications(String id, List<Specification> productSpecifications) {
        return assetManager.saveProductSpecifications(id, productSpecifications);
    }

    @Override
    public Asset saveReferenceDocument(String assetId, ReferenceDocument referenceDocument) {
        return assetManager.saveReferenceDocument(assetId, referenceDocument);
    }

    @Override
    public Asset saveStandard(String assetId, Standards standards) {
        return assetManager.saveStandard(assetId, standards);
    }

    @Override
    public Asset saveZonesSupported(String id, List<ZoneRef> zonesToSave) {
        return assetManager.saveZonesSupported(id, zonesToSave);
    }

    @Override
    public void updateNomenclatureRefsInAssets(NomenclatureRef nomenclatureRef) {
        assetManager.updateNomenclatureRefsInAssets(nomenclatureRef);
    }

    @Override
    public List<RiskLevelEntry> getRiskLevels() {
        return assetManager.getRiskLevels();
    }

    @Override
    public List<SpecificationUnit> getSpecificationUnits(List<String> nodeIds) {
        return assetManager.getAllSpecificationUnits(nodeIds);
    }

    @Override
    public List<CapacityUnit> getCapacityUnits(List<String> nodeIds) {
        return assetManager.getAllCapacityUnits(nodeIds);
    }

    @Override
    public List<ConditionEntry> getConditions() {
        return assetManager.getConditions();
    }

    @Override
    public List<AssessmentOrganizationRef> getAssessmentOrganizationRefs() {
        return assetManager.getAssessmentOrganizationRefs();
    }

    @Override
    public Asset addTagToAsset(String assetId, TagRef tagRef) {
        return assetManager.addTagToAsset(assetId, tagRef);
    }

    @Override
    public Asset removeTagFromAsset(String assetId, TagRef tagRef) {
        return assetManager.removeTagFromAsset(assetId, tagRef);
    }

    @Override
    public Asset removeAssetFromAssetGroup(String assetId, String assetGroupId) {
        return assetManager.removeAssetFromAssetGroup(assetId, assetGroupId);
    }

    @Override
    public AssetGroup removeAssetsFromAssetGroup(String assetGroupId, List<String> assetIdList) {
        return assetManager.removeAssetsFromAssetGroup(assetGroupId, assetIdList);
    }

    @Override
    public void deleteAssetRefFromAssets(AssetRef assetRef) {
        assetManager.deleteAssetRefFromAssets(assetRef);
    }

    @Override
    public void updateAssetRefInAssets(AssetRef assetRef) {
        assetManager.updateAssetRefInAssets(assetRef);
    }

    @Override
    public void updateSectionRefInAssets(List<String> assetIdList, SectionRef sectionRef) {
        assetManager.updateSectionRefInAssets(assetIdList, sectionRef);
    }

    @Override
    public void deleteAssetGroupRefFromAssets(AssetGroupRef assetGroupRef) {
        assetManager.deleteAssetGroupRefFromAssets(assetGroupRef);
    }

    @Override
    public void updateAssemblyCategoryRefsInAssets(AssemblyCategoryRef assemblyCategoryRef) {
        assetManager.updateAssemblyCategoryRefsInAssets(assemblyCategoryRef);
    }

    @Override
    public void updateAssetGroupRefInAssets(AssetGroupRef assetGroupRef) {
        assetManager.updateAssetGroupRefInAssets(assetGroupRef);
    }

    @Override
    public void updateManufacturerRefsInAssets(ManufacturerRef manufacturerRef) {
        assetManager.updateManufacturerRefsInAssets(manufacturerRef);
    }

    @Override
    public void updateFacilityRefsInAssets(FacilityRef facilityRef) {
        assetManager.updateFacilityRefsInAssets(facilityRef);
    }

    @Override
    public void updateInstallationRefsInAssets(InstallationRef installationRef) {
        assetManager.updateInstallationRefsInAssets(installationRef);
    }

    @Override
    public void updateInstallationSiteRefsInAssets(SiteRef installationSiteRef) {
        assetManager.updateInstallationSiteRefsInAssets(installationSiteRef);
    }

    @Override
    public void updateOrganizationRefsInAssets(OrganizationRef organizationRef) {
        assetManager.updateOrganizationRefInAssets(organizationRef);
    }

    @Override
    public void updateTagRefInAssets(TagRef tagRef) {
        assetManager.updateTagRefInAssets(tagRef);
    }

    @Override
    public void updateCustomFieldRefInAssets(CustomFieldRef customFieldRef) {
        assetManager.updateCustomFieldRefInAssets(customFieldRef);
    }

    @Override
    public void updateSpaceRefsInAssets(SpaceRef spaceRef) {
        assetManager.updateSpaceRefsInAssets(spaceRef);
    }

    @Override
    public void deleteVendorRefsInAssets(VendorRef vendorRef) {
        assetManager.deleteVendorRefsInAssets(vendorRef);
    }

    @Override
    public void updateVendorRefsInAssets(VendorRef vendorRef) {
        assetManager.updateVendorRefsInAssets(vendorRef);
    }

    @Override
    public void deleteZoneRefsInAssets(ZoneRef zoneRef) {
        assetManager.deleteZoneRefsInAssets(zoneRef);
    }

    @Override
    public void updateZoneRefsInAssets(ZoneRef zoneRef) {
        assetManager.updateZoneRefsInAssets(zoneRef);
    }

    @Override
    public void removeCustomFieldRefFromAssets(CustomFieldRef customFieldRef) {
        assetManager.removeCustomFieldRefFromAssets(customFieldRef);
    }

    @Override
    public Asset setAssetActive(String assetId) {
        return assetManager.setAssetActive(assetId);
    }

    @Override
    public Asset setAssetInactive(String assetId) {
        return assetManager.setAssetInactive(assetId);
    }

    @Override
    public List<AssetSummary> getAssetsByFacilityIdAndNomenclatureId(String facilityId, String nomenclatureId) {
        return assetManager.getRpeAssetsByFacilityIdAndNomenclatureId(facilityId, nomenclatureId);
    }

    @Override
    public List<AssetSummary> getAssetSummariesByAssetGroupId(String assetGroupId) {
        return assetManager.getAssetSummariesByAssetGroupId(assetGroupId);
    }

    @Override
    public long getAssetCountInSpace(String spaceId, String spaceIdentifier) {
        return assetManager.getAssetCountInSpace(spaceId, spaceIdentifier);
    }

    @Override
    public long getAssetCountByUniqueIndex(Asset asset) {
        return assetManager.getAssetCountByUniqueIndex(asset);
    }

    @Override
    public AssetCOBieExportData getCOBieExportData(String facilityId) {
        return assetManager.getCOBieExportData(facilityId);
    }

    @Override
    public Asset getAssetByIdentifier(String facilityId, String assetIdentifier) {
        return assetManager.getAssetByIdentifier(facilityId, assetIdentifier);
    }

    @Override
    public long setAssetsActiveByFacilityIds(List<String> facilityIds) {
        return assetManager.setAssetsActiveByFacilityIds(facilityIds);
    }

    @Override
    public long getAssetStatusCountByFacilityId(String facilityId, Boolean isActive) {
        return assetManager.getAssetStatusCountByFacilityId(facilityId, isActive);
    }

    @Override
    public List<ManufacturerRef> getManufacturerRefListByManufacturerNameList(List<String> manufacturerNameList) {
        return assetManager.getManufacturerRefListByManufacturerNameList(manufacturerNameList);
    }

    @Override
    public List<AssetRef> getParentManagedChildAssets(List<String> assetIds, String facilityId) {
        return assetParentManager.getParentManagedChildAssets(assetIds, facilityId);
    }

    @Override
    public int syncFacilityManagedByNodeRef(String facilityId, OrganizationRef organizationRef) {
        return assetManager.syncFacilityManagedByNodeRef(facilityId, organizationRef);
    }

    @Override
    public List<AssetRef> getMedicalAssetRefsByNomenclatureId(String nomenclatureId) {
        return assetManager.getMedicalAssetRefsByNomenclatureId(nomenclatureId);
    }

    @Override
    public List<AssetRef> getMedicalAssetRefsByItemId(String itemId) {
        return assetManager.getMedicalAssetRefsByItemId(itemId);
    }

    @Override
    public SearchResult<Asset> getMedicalEquipmentAssets(SearchInput searchInput) {
        return assetManager.getMedicalEquipmentAssets(searchInput);
    }
}