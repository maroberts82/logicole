package logicole.apis.asset;

import logicole.common.api.IMicroserviceApi;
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
import org.apache.kafka.clients.admin.OffsetSpec;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;
import java.util.Set;

@Path("/asset")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAssetMicroserviceApi extends IMicroserviceApi {
    @POST
    @Path("/addAssetNote")
    Asset addAssetNote(@QueryParam("id") String assetId, Note note);

    @POST
    @Path("/addAssetsToAssetGroup")
    AssetGroup addAssetsToAssetGroup(@QueryParam("assetGroupId") String assetGroupId,
                                     List<String> assetIdList);

    @POST
    @Path("/addReferenceDocument")
    Asset addReferenceDocument(@QueryParam("id") String assetId, ReferenceDocument referenceDocument);

    @POST
    @Path("/addSectionRefToAsset")
    void addSectionRefToAsset(@QueryParam("assetId") String assetId, SectionRef sectionRef);

    @POST
    @Path("/removeSectionRefFromAsset")
    void removeSectionRefFromAsset(@QueryParam("assetId") String assetId);

    @POST
    @Path("/addStandard")
    Asset addStandard(@QueryParam("id") String assetId, Standards standards);

    @POST
    @Path("/addSubComponents")
    Asset addSubComponents(@QueryParam("id") String assetId, List<String> subComponentIdList);

    @POST
    @Path("/deleteEquipment")
    void deleteEquipment(Asset asset);

    @GET
    @Path("/getAssetById")
    Asset getAssetById(@QueryParam("id") String id);

    @POST
    @Path("/getAssetsByIds")
    List<AssetSummary> getAssetsByIds(List<AssetRef> assetList);

    @POST
    @Path("/getAssetsByAssetIds")
    List<Asset> getAssetsByAssetIds(List<String> ids);

    @GET
    @Path("/getAssetInventoryStats")
    AssetInventoryStats getAssetInventoryStats();

    @GET
    @Path("/getAssetsByWarrantyInfo")
    List<AssetWarrantyInfo> getAssetsByWarrantyInfo(@QueryParam("assetWarrantyType") String assetWarrantyType, @QueryParam("daysRemainingCheck") int daysRemainingCheck);

    @GET
    @Path("/getAssetsByAssetGroupId")
    List<Asset> getAssetsByAssetGroupId(@QueryParam("assetGroupId") String assetGroupId);

    @GET
    @Path("/getPrimeComponents")
    List<PrimeComponent> getPrimeComponents(@QueryParam("assetId") String assetId, @QueryParam("facilityId") String facilityId);

    @GET
    @Path("/getRcSubjects")
    List<RegulatoryComplianceSubject> getRcSubjects();

    @GET
    @Path("/getRpeAssetsWithNoAssetGroup")
    List<Asset> getRpeAssetsWithNoAssetGroup(@QueryParam("nomenclatureId") String nomenclatureId,
                                             @QueryParam("facilityId") String facilityId);

    @GET
    @Path("/getRpeAssetsByFacilityId")
    List<AssetSummary> getRpeAssetsByFacilityId(@QueryParam("facilityId") String facilityId, @QueryParam("activeStatus") EActiveStatus activeStatus);

    @GET
    @Path("/getRpeAssetsForSections")
    List<AssetSummary> getRpeAssetsForSections(@QueryParam("sectionId") String sectionId,
                                               @QueryParam("facilityId") String facilityId);

    @GET
    @Path("/getRpeAssetSummariesByFacilityIdWithNoAssetGroup")
    List<AssetSummary> getRpeAssetSummariesByFacilityIdWithNoAssetGroup(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/getRpeAssetsByFacilityIds")
    List<AssetSummary> getRpeAssetsByFacilityIds(List<FacilityRef> facilityList);


    @GET
    @Path("/getRpeAssetsForSpace")
    List<AssetSummary> getRpeAssetsForSpace(@QueryParam("facilityId") String facilityId,
                                            @QueryParam("roomId") String roomId);

    @GET
    @Path("/getSubComponentsForPrime")
    List<Asset> getSubComponentsForPrime(@QueryParam("assetId") String assetId);

    @GET
    @Path("/getSubComponentsNoPrime")
    List<Asset> getSubComponentsNoPrime(@QueryParam("assetId") String assetId,
                                        @QueryParam("facilityId") String facilityId,
                                        @QueryParam("primeId") String primeId);

    @POST
    @Path("/saveAsset")
    Asset saveAsset(Asset assetRecord);

    @POST
    @Path("/getAssetSearchResults")
    SearchResult<AssetSearchResult> getAssetSearchResults(SearchInput searchInput);

    @POST
    @Path("/saveBulkUpdateRecordStatus")
    int saveBulkUpdateRecordStatus(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateRemoveRecords")
    List<Asset> saveBulkUpdateRemoveRecords(AssetBulkUpdateRequest request);

//    @POST
//    @Path("/saveBulkUpdateLocationInformation")
//    List<Asset> saveBulkUpdateLocationInformation(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateSpaceRef")
    List<Asset> saveBulkUpdateSpaceRef(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateOtherLocation")
    List<Asset> saveBulkUpdateOtherLocation(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateZone")
    List<Asset> saveBulkUpdateZone(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateAcquisitionCost")
    List<Asset> saveBulkUpdateAcquisitionCost(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateNomenclatureRef")
    List<Asset> saveBulkUpdateNomenclatureRef(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateRealPropertyEquipmentSpare")
    List<Asset> saveBulkUpdateRealPropertyEquipmentSpare(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateRealPropertyEquipmentGroup")
    List<Asset> saveBulkUpdateRealPropertyEquipmentGroup(AssetBulkUpdateRequest request);


    @POST
    @Path("/saveBulkUpdateMaintenanceContractNumber")
    List<Asset> saveBulkUpdateMaintenanceContractNumber(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateMaintenanceContractor")
    List<Asset> saveBulkUpdateMaintenanceContractor(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateMaintenanceContractStartDate")
    List<Asset> saveBulkUpdateMaintenanceContractStartDate(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateMaintenanceContractTitle")
    List<Asset> saveBulkUpdateMaintenanceContractTitle(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateMaintenanceContractEndDate")
    List<Asset> saveBulkUpdateMaintenanceContractEndDate(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateProductManufacturerName")
    List<Asset> saveBulkUpdateProductManufacturerName(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateProductManufacturerSerialNumber")
    List<Asset> saveBulkUpdateProductManufacturerSerialNumber(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateProductModelNumber")
    List<Asset> saveBulkUpdateProductModelNumber(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateProductCatalogNumber")
    List<Asset> saveBulkUpdateProductCatalogNumber(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateSectionName")
    List<Asset> saveBulkUpdateSectionName(AssetBulkUpdateRequest request);


    @POST
    @Path("/saveBulkUpdateBarcode")
    List<Asset> saveBulkUpdateBarcode(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateParentAssetRef")
    List<Asset> saveBulkUpdateParentAssetRef(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateEngineeringRpeId")
    List<Asset> saveBulkUpdateEngineeringRpeId(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdatePmScheduleRequired")
    List<Asset> saveBulkUpdatePmScheduleRequired(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdatePmPerformedOnPrimeComponent")
    List<Asset> saveBulkUpdatePmPerformedOnPrimeComponent(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateRiskFactor")
    List<Asset> saveBulkUpdateRiskFactor(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateAuditBy")
    List<Asset> saveBulkUpdateAuditBy(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateAuditDate")
    List<Asset> saveBulkUpdateAuditDate(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateQaInspectionMethod")
    List<Asset> saveBulkUpdateQaInspectionMethod(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateQcInspectionMethod")
    List<Asset> saveBulkUpdateQcInspectionMethod(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateInstallDate")
    List<Asset> saveBulkUpdateInstallDate(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateLifeExpectancyInYears")
    List<Asset> saveBulkUpdateLifeExpectancyInYears(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateAssessmentRequired")
    List<Asset> saveBulkUpdateAssessmentRequired(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateEquipmentIdentifier")
    List<Asset> saveBulkUpdateEquipmentIdentifier(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateCostInformationReplacementCost")
    List<Asset> saveBulkUpdateCostInformationReplacementCost(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateWarrantyPurchaseOrderNumber")
    List<Asset> saveBulkUpdateWarrantyPurchaseOrderNumber(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateWarrantyVendorContact")
    List<Asset> saveBulkUpdateWarrantyVendorContact(AssetBulkUpdateRequest request);

    @POST
    @Path("/saveBulkUpdateWarrantyLaborDuration")
    Asset saveBulkUpdateWarrantyLaborDuration(@QueryParam("id") String assetId, Warranty warranty);

    @POST
    @Path("/saveBulkUpdateWarrantyStartDate")
    Asset saveBulkUpdateWarrantyStartDate(@QueryParam("id") String assetId, Warranty warranty);

    @POST
    @Path("/saveBulkUpdateWarrantyPartsDuration")
    Asset saveBulkUpdateWarrantyPartsDuration(@QueryParam("id") String assetId, Warranty warranty);

    @POST
    @Path("/saveBulkUpdateConditionAssessments")
    Asset saveBulkUpdateConditionAssessments(@QueryParam("id") String id, List<Assessment> assessments);

    @POST
    @Path("/saveBulkUpdateHazards")
    Asset saveBulkUpdateHazards(@QueryParam("id") String id, Set<EEnvironmentalHazard> hazards);

    @POST
    @Path("/saveBulkUpdateCustomFields")
    Asset saveBulkUpdateCustomFields(@QueryParam("id") String id, List<CustomFieldValue> customFieldValues);

    @POST
    @Path("/saveBulkUpdateCapacities")
    Asset saveBulkUpdateCapacities(@QueryParam("id") String id, List<Capacity> capacities);

    @POST
    @Path("/saveBulkUpdateSpecifications")
    Asset saveBulkUpdateSpecifications(@QueryParam("id") String id, List<Specification> specifications);

    @POST
    @Path("/saveBulkUpdateReferenceDocuments")
    Asset saveBulkUpdateReferenceDocuments(@QueryParam("id") String id, List<ReferenceDocument> referenceDocuments);

    @POST
    @Path("/saveBulkUpdateStandards")
    Asset saveBulkUpdateStandards(@QueryParam("id") String id, List<Standards> standards);

    @POST
    @Path("/saveBulkUpdateSpaceRooms")
    Asset saveBulkUpdateSpaceRooms(@QueryParam("id") String id, List<SpaceRef> spaceRefList);

    @POST
    @Path("/saveBulkUpdateSpaceZones")
    Asset saveBulkUpdateSpaceZones(@QueryParam("id") String id, List<ZoneRef> zoneRefList);

    @GET
    @Path("/getAssetSearchEngine")
    ESearchEngine getAssetSearchEngine();

    @POST
    @Path("/removeAssetNote")
    Asset removeAssetNote(@QueryParam("id") String assetId, Note note);

    @POST
    @Path("/saveAssetConditionInformation")
    Asset saveAssetConditionInformation(@QueryParam("id") String id, ConditionInformation conditionInformation);

    @POST
    @Path("/saveAssetConditionAssessments")
    Asset saveAssetConditionAssessments(@QueryParam("id") String id, ConditionInformation conditionInformation);

    @POST
    @Path("/saveAssetCost")
    Asset saveAssetCost(@QueryParam("id") String id, AcquisitionInformation acquisitionInformation);

    @POST
    @Path("/saveAssetNote")
    Asset saveAssetNote(@QueryParam("id") String assetId, Note note);

    @POST
    @Path("/saveAssetMaintenanceContractInformation")
    Asset saveAssetMaintenanceContractInformation(@QueryParam("id") String id, MaintenanceContractInformation maintenanceContractInformation);

    @POST
    @Path("/saveAssetWarranty")
    Asset saveAssetWarranty(@QueryParam("id") String id, AcquisitionInformation acquisitionInformation);

    @POST
    @Path("/updateWarrantyEndDates")
    AcquisitionInformation updateWarrantyEndDates(AcquisitionInformation acquisitionInformation);

    @POST
    @Path("/saveEquipmentTags")
    Asset saveEquipmentTags(@QueryParam("id") String id, List<TagRef> tagRefList);

    @POST
    @Path("/saveEquipmentIdentifier")
    Asset saveEquipmentIdentifier(@QueryParam("id") String id, String identifier);

    @GET
    @Path("/getRiskLevels")
    List<RiskLevelEntry> getRiskLevels();

    @POST
    @Path("/getSpecificationUnits")
    List<SpecificationUnit> getSpecificationUnits(List<String> nodeIds);

    @POST
    @Path("/getCapacityUnits")
    List<CapacityUnit> getCapacityUnits(List<String> nodeIds);

    @GET
    @Path("/getConditions")
    List<ConditionEntry> getConditions();

    @GET
    @Path("/getRPEManufacturerNames")
    List<BusinessContactRef> getRPEManufacturerNames();

    @GET
    @Path("/getAllRPEBusinessContacts")
    List<BusinessContactRef> getAllRPEBusinessContacts();

    @GET
    @Path("/getMaxAttachmentSize")
    Integer getMaxAttachmentSize();

    @GET
    @Path("/getAssessmentOrganizationRefs")
    List<AssessmentOrganizationRef> getAssessmentOrganizationRefs();

    @GET
    @Path("/removeAttachment")
    boolean removeAttachment(@QueryParam("id") String id, @QueryParam("fileId") String fileId);

    @POST
    @Path("/removeReferenceDocument")
    Asset removeReferenceDocument(@QueryParam("id") String assetId, ReferenceDocument referenceDocument);

    @POST
    @Path("/removeStandard")
    Asset removeStandard(@QueryParam("id") String assetId, Standards standards);

    @POST
    @Path("/removeSubComponents")
    Asset removeSubComponents(@QueryParam("id") String assetId, List<String> subComponentIdList);

    @POST
    @Path("/saveAdditionalInformation")
    Asset saveAdditionalInformation(@QueryParam("id") String id, AdditionalInformation additionalInformation);

    @POST
    @Path("/saveAssemblyInformation")
    Asset saveAssemblyInformation(@QueryParam("id") String id, AssemblyInformation assemblyInformation);

    @POST
    @Path("/saveAttachment")
    Attachment saveAttachment(@QueryParam("id") String id, Attachment attachmentToSave);

    @POST
    @Path("/saveAuditInformation")
    Asset saveAuditInformation(@QueryParam("id") String id, AuditInformation auditInformation);

    @GET
    @Path("/getAllCustomFields")
    List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId);

    @GET
    @Path("/getAllCustomFieldValues")
    List<CustomFieldValue> getAllCustomFieldValues(@QueryParam("id") String id);

    @POST
    @Path("/addCustomField")
    CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
                               @NotNull CustomField customField);

    @POST
    @Path("/updateCustomField")
    CustomField updateCustomField(@NotNull CustomField customField);

    @POST
    @Path("/deleteCustomField")
    void deleteCustomField(@NotNull CustomField customField);

    @GET
    @Path("/checkIfCustomFieldValuesExist")
    boolean checkIfCustomFieldValuesExist(@NotNull @QueryParam("customFieldId") String customFieldId);

    @GET
    @Path("/checkDuplicateLabel")
    boolean checkDuplicateLabel(@NotNull @QueryParam("customizableTypeId") String customizableTypeId,
                                @QueryParam("label") String label);

    @POST
    @Path("/saveCustomFieldValues")
    List<CustomFieldValue> saveCustomFieldValues(@QueryParam("id") String id, List<CustomFieldValue> customFieldValues);

    @POST
    @Path("/saveCapacityInformation")
    Asset saveCapacityInformation(@QueryParam("id") String id, Features features);

    @POST
    @Path("/saveHazardsInformation")
    Asset saveHazardsInformation(@QueryParam("id") String id, List<String> hazards);

    @POST
    @Path("/saveLocationInformation")
    Asset saveLocationInformation(@QueryParam("id") String id, LocationInformation locationInformation);

    @POST
    @Path("/saveSpecificationsInformation")
    Asset saveSpecificationsInformation(@QueryParam("id") String id, Features features);

    @POST
    @Path("/saveProductCapacity")
    Asset saveProductCapacity(@QueryParam("id") String id, Capacity capacity);

    @POST
    @Path("/saveMEProductInformation")
    Asset saveMEProductInformation(@QueryParam("id") String id, AssetProductInformation assetProductInformation);

    @POST
    @Path("/saveRoomsSupported")
    Asset saveRoomsSupported(@QueryParam("id") String id, List<SpaceRef> roomsToSave);

    @POST
    @Path("/saveRPEProductInformation")
    Asset saveRPEProductInformation(@QueryParam("id") String id, RealPropertyAsset realPropertyAsset);

    @POST
    @Path("/saveProductSpecifications")
    Asset saveProductSpecifications(@QueryParam("id") String id, List<Specification> productSpecifications);

    @POST
    @Path("/saveReferenceDocument")
    Asset saveReferenceDocument(@QueryParam("id") String assetId, ReferenceDocument referenceDocument);

    @POST
    @Path("/saveStandard")
    Asset saveStandard(@QueryParam("id") String assetId, Standards standards);

    @POST
    @Path("/saveZonesSupported")
    Asset saveZonesSupported(@QueryParam("id") String id, List<ZoneRef> zonesToSave);

    @POST
    @Path("/removeAssetFromAssetGroup")
    Asset removeAssetFromAssetGroup(@QueryParam("assetId") String assetId,
                                    @QueryParam("assetGroupId") String assetGroupId);

    @POST
    @Path("/removeAssetsFromAssetGroup")
    AssetGroup removeAssetsFromAssetGroup(@QueryParam("assetGroupId") String assetGroupId,
                                          List<String> assetIdList);

    @POST
    @Path("/deleteAssetRefFromAssets")
    void deleteAssetRefFromAssets(AssetRef assetRef);

    @POST
    @Path("/updateAssetRefInAssets")
    void updateAssetRefInAssets(AssetRef assetRef);

    @POST
    @Path("/updateSectionRefInAssets")
    void updateSectionRefInAssets(List<String> assetIdList, SectionRef sectionRef);

    @POST
    @Path("/deleteAssetGroupRefFromAssets")
    void deleteAssetGroupRefFromAssets(AssetGroupRef assetGroupRef);

    @POST
    @Path("/updateAssetGroupRefInAssets")
    void updateAssetGroupRefInAssets(AssetGroupRef assetGroupRef);

    @POST
    @Path("/updateAssemblyCategoryRefsInAssets")
    void updateAssemblyCategoryRefsInAssets(AssemblyCategoryRef assemblyCategoryRef);

    @POST
    @Path("/updateManufacturerRefsInAssets")
    void updateManufacturerRefsInAssets(ManufacturerRef manufacturerRef);

    @POST
    @Path("/updateNomenclatureRefsInAssets")
    void updateNomenclatureRefsInAssets(NomenclatureRef nomenclatureRef);

    @POST
    @Path("/updateFacilityRefsInAssets")
    void updateFacilityRefsInAssets(FacilityRef facilityRef);

    @POST
    @Path("/updateOrganizationRefsInAssets")
    void updateOrganizationRefsInAssets(OrganizationRef organizationRef);

    @POST
    @Path("/updateSpaceRefsInAssets")
    void updateSpaceRefsInAssets(SpaceRef spaceRef);

    @POST
    @Path("/updateTagRefInAssets")
    void updateTagRefInAssets(TagRef tagRef);

    @POST
    @Path("/updateCustomFieldRefInAssets")
    void updateCustomFieldRefInAssets(CustomFieldRef customFieldRef);

    @POST
    @Path("/updateInstallationRefsInAssets")
    void updateInstallationRefsInAssets(InstallationRef installationRef);

    @POST
    @Path("/updateInstallationSiteRefsInAssets")
    void updateInstallationSiteRefsInAssets(SiteRef installationSiteRef);

    @POST
    @Path("/deleteVendorRefsInAssets")
    void deleteVendorRefsInAssets(VendorRef vendorRef);

    @POST
    @Path("/updateVendorRefInAssets")
    void updateVendorRefsInAssets(VendorRef vendorRef);

    @POST
    @Path("/deleteZoneRefsInAssets")
    void deleteZoneRefsInAssets(ZoneRef zoneRef);

    @POST
    @Path("/updateZoneRefsInAssets")
    void updateZoneRefsInAssets(ZoneRef zoneRef);

    @POST
    @Path("/addTagToAsset")
    Asset addTagToAsset(@QueryParam("assetId") String assetId, TagRef tagRef);

    @POST
    @Path("/removeTagFromAsset")
    Asset removeTagFromAsset(@QueryParam("assetId") String assetId, TagRef tagRef);

    @POST
    @Path("/removeCustomFieldRefFromAssets")
    void removeCustomFieldRefFromAssets(CustomFieldRef customFieldRef);

    @GET
    @Path("/setAssetActive")
    Asset setAssetActive(@QueryParam("assetId") String assetId);

    @GET
    @Path("/setAssetInactive")
    Asset setAssetInactive(@QueryParam("assetId") String assetId);

    @GET
    @Path("/getAssetsByFacilityIdAndNomenclatureId")
    List<AssetSummary> getAssetsByFacilityIdAndNomenclatureId(@QueryParam("facilityId") String facilityId, @QueryParam("nomenclatureId") String nomenclatureId);

    @GET
    @Path("/getAssetSummariesByAssetGroupId")
    List<AssetSummary> getAssetSummariesByAssetGroupId(@NotNull @QueryParam("assetGroupId") String assetGroupId);

    @GET
    @Path("/getAssetCountInSpace")
    long getAssetCountInSpace(@QueryParam("spaceId") String spaceId, @QueryParam("spaceIdentifier") String spaceIdentifier);

    @POST
    @Path("/getAssetCountByUniqueIndex")
    long getAssetCountByUniqueIndex(Asset asset);

    @GET
    @Path("/getCOBieExportData")
    AssetCOBieExportData getCOBieExportData(@QueryParam("facilityId") String facilityId);

    @GET
    @Path("/getAssetByIdentifier")
    Asset getAssetByIdentifier(@NotNull @QueryParam("facilityId") String facilityId, @NotNull @QueryParam("assetIdentifier") String assetIdentifier);

    @GET
    @Path("/getAssetStatusCountByFacilityId")
    long getAssetStatusCountByFacilityId(@QueryParam("facilityId") String facilityId, @QueryParam("isActive") Boolean isActive);

    @POST
    @Path("/setAssetsActiveByFacilityIds")
    long setAssetsActiveByFacilityIds(List<String> facilityIds);

    @POST
    @Path("/getManufacturerRefListByManufacturerNameList")
    List<ManufacturerRef> getManufacturerRefListByManufacturerNameList(List<String> manufacturerNameList);

    @POST
    @Path("/getParentManagedChildAssets")
    List<AssetRef> getParentManagedChildAssets(List<String> assetIds, @QueryParam("facilityId") String facilityId);

    @POST
    @Path("/syncFacilityManagedByNodeRef")
    int syncFacilityManagedByNodeRef(@NotNull @QueryParam("facilityId") String facilityId, @NotNull OrganizationRef organizationRef);

    @GET
    @Path("/getMedicalAssetRefsByNomenclatureId")
    List<AssetRef> getMedicalAssetRefsByNomenclatureId(@QueryParam("nomenclatureId") String nomenclatureId);

    @GET
    @Path("/getMedicalAssetRefsByItemId")
    List<AssetRef> getMedicalAssetRefsByItemId(@QueryParam("itemId") String itemId);

    @POST
    @Path("/getMedicalEquipmentAssets")
    SearchResult<Asset> getMedicalEquipmentAssets(SearchInput searchInput);

}
