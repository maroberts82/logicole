package logicole.servers.asset.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.Manufacturer;
import logicole.common.datamodels.asset.classification.ManufacturerRef;
import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.classification.VendorRef;
import logicole.common.datamodels.asset.maintenance.procedure.RegulatoryComplianceSubject;
import logicole.common.datamodels.asset.management.AcquisitionInformation;
import logicole.common.datamodels.asset.management.AdditionalInformation;
import logicole.common.datamodels.asset.management.AssemblyInformation;
import logicole.common.datamodels.asset.management.Assessment;
import logicole.common.datamodels.asset.management.AssessmentOrganization;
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
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.asset.management.ECalendarType;
import logicole.common.datamodels.asset.management.ECondition;
import logicole.common.datamodels.asset.management.EEnvironmentalHazard;
import logicole.common.datamodels.asset.management.EQaQcInspectionMethod;
import logicole.common.datamodels.asset.management.ERiskLevel;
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
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.EActiveStatus;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.AggregateSearch;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.product.Capacity;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportData;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportDetails;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportNomenclature;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.workorder.Standards;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.CustomFieldUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.asset.dao.AssessmentOrganizationDao;
import logicole.servers.asset.dao.AssetDao;
import logicole.servers.asset.dao.AssetGroupDao;
import logicole.servers.asset.dao.BusinessContactDao;
import logicole.servers.asset.dao.BusinessEventHistoryDao;
import logicole.servers.asset.dao.CapacityUnitDao;
import logicole.servers.asset.dao.CustomFieldDao;
import logicole.servers.asset.dao.ManufacturerDao;
import logicole.servers.asset.dao.NomenclatureDao;
import logicole.servers.asset.dao.RegulatoryComplianceSubjectDao;
import logicole.servers.asset.dao.SpecificationUnitDao;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@ApplicationScoped
public class AssetManager extends BaseAssetManager {

    private static final String ASSET_CUSTOMIZABLE_TYPE_ID = "5fbc1626fa954c348feaf08e";
    private static final String RPE = "RPE";

    @Inject
    private AssetDao assetDao;
    @Inject
    private AssetGroupDao assetGroupDao;
    @Inject
    private AssessmentOrganizationDao assessmentOrganizationDao;
    @Inject
    private BusinessContactDao businessContactDao;
    @Inject
    private SpecificationUnitDao specificationUnitDao;
    @Inject
    private CapacityUnitDao capacityUnitDao;
    @Inject
    private CustomFieldDao customFieldDao;
    @Inject
    private NomenclatureDao nomenclatureDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private CustomFieldUtil customFieldUtil;
    @Inject
    private RegulatoryComplianceSubjectDao regulatoryComplianceSubjectDao;
    @Inject
    private ManufacturerDao manufacturerDao;
    @Inject
    private AssetScheduleManager assetScheduleManager;
    @Inject
    private AssetHelper assetHelper;
    @Inject
    private BusinessEventHistoryDao businessEventHistoryDao;

    public Asset addAssetNote(String assetId, Note note) {
        return assetDao.addAssetNote(assetId, note);
    }

    public Asset addReferenceDocument(String assetId, ReferenceDocument referenceDocument) {
        return assetDao.addReferenceDocument(assetId, referenceDocument);
    }

    public void addSectionRefToAsset(String assetId, SectionRef sectionRef) {
        assetDao.addSectionRefToAsset(assetId, sectionRef);
    }

    public void removeSectionRefFromAsset(String assetId) {
        assetDao.removeSectionRefFromAsset(assetId);
    }

    public Asset addStandard(String assetId, Standards standards) {
        return assetDao.addStandard(assetId, standards);
    }

    public Asset addSubComponents(String assetId, List<String> subComponentIdList) {
        Asset asset = getAssetById(assetId);
        AssetRef parentAssetGroupRef = new AssetRef();
        parentAssetGroupRef.id = asset.getId();
        parentAssetGroupRef.identifier = asset.identifier;
        parentAssetGroupRef.nomenclatureRef = asset.nomenclatureRef;
        parentAssetGroupRef.facilityRef = asset.locationInformation.facilityRef;
        parentAssetGroupRef.riskFactor = asset.additionalInformation.riskFactor;

        assetDao.bulkUpdateParentAssetRef(subComponentIdList, parentAssetGroupRef);

        for (String id : subComponentIdList) {
            assetDao.setPMPerformedOnParent(id, true);
        }

        return getAssetById(assetId);
    }

    public void deleteEquipment(Asset asset) {
        assetDao.delete(asset);
    }

    public Asset removeAssetNote(String assetId, Note note) {
        return assetDao.removeAssetNote(assetId, note);
    }

    public Asset getAssetById(String id) {
        return assetDao.findById(id);
    }

    public AssetInventoryStats getAssetInventoryStats() {
        String userNodeId = getCurrentUser().currentOrgId;

        AssetInventoryStats stats = new AssetInventoryStats();
        stats.partsWarrantyDaysRemainingConfig1 = getConfigurationIntValue("partsWarrantyDaysRemainingCheck1", 180);
        stats.partsWarrantyDaysRemainingConfig2 = getConfigurationIntValue("partsWarrantyDaysRemainingCheck2", 90);
        stats.laborWarrantyDaysRemainingConfig1 = getConfigurationIntValue("laborWarrantyDaysRemainingCheck1", 180);
        stats.laborWarrantyDaysRemainingConfig2 = getConfigurationIntValue("laborWarrantyDaysRemainingCheck2", 90);

        Date partsWarrantyMaxDate1 = dateUtil.manipulateDate(Calendar.DATE, stats.partsWarrantyDaysRemainingConfig1);
        stats.partsWarrantyCount1 = assetDao.getWarrantyCount(userNodeId, partsWarrantyMaxDate1, AssetDao.WARRANTY_PARTS_END_DATE);

        Date partsWarrantyMaxDate2 = dateUtil.manipulateDate(Calendar.DATE, stats.partsWarrantyDaysRemainingConfig2);
        stats.partsWarrantyCount2 = assetDao.getWarrantyCount(userNodeId, partsWarrantyMaxDate2, AssetDao.WARRANTY_PARTS_END_DATE);

        Date laborWarrantyMaxDate1 = dateUtil.manipulateDate(Calendar.DATE, stats.laborWarrantyDaysRemainingConfig1);
        stats.laborWarrantyCount1 = assetDao.getWarrantyCount(userNodeId, laborWarrantyMaxDate1, AssetDao.WARRANTY_LABOR_END_DATE);

        Date laborWarrantyMaxDate2 = dateUtil.manipulateDate(Calendar.DATE, stats.laborWarrantyDaysRemainingConfig2);
        stats.laborWarrantyCount2 = assetDao.getWarrantyCount(userNodeId, laborWarrantyMaxDate2, AssetDao.WARRANTY_LABOR_END_DATE);

        return stats;
    }

    public List<AssetWarrantyInfo> getAssetsByWarrantyInfo(@NotNull String assetWarrantyType, int daysRemainingCheck) {
        String userNodeId = getCurrentUser().currentOrgId;

        Date partsWarrantyMaxDate1 = dateUtil.manipulateDate(Calendar.DATE, daysRemainingCheck);

        return assetDao.getAssetByWarrantyInfo(userNodeId, partsWarrantyMaxDate1, assetWarrantyType);
    }

    private int getConfigurationIntValue(String propertyName, int defaultVal) {
        int returnVal = defaultVal;

        Configuration config = assetConfigurationDao.getConfigProperty(propertyName);

        if (config != null && !StringUtil.isEmptyOrNull(config.value)) {
            returnVal = Integer.parseInt(config.value);
        }

        return returnVal;
    }

    public List<Asset> getAssetsByAssetGroupId(String assetGroupId) {
        return assetDao.getAssetsByAssetGroupId(assetGroupId);
    }

    public List<PrimeComponent> getPrimeComponents(String assetId, String facilityId) {
        return assetDao.getPrimeComponents(assetId, facilityId);
    }

    public List<Asset> getSubComponentsForPrime(String assetId) {
        return assetDao.getSubComponentsForPrime(assetId);
    }

    public List<Asset> getSubComponentsNoPrime(String assetId, String facilityId, String primeId) {
        return assetDao.getSubComponentsNoPrime(assetId, facilityId, primeId);
    }

    public List<AssetSummary> getAssetsByIds(List<AssetRef> assetList) {
        List<String> idList = new ArrayList<>();
        List<Asset> result = new ArrayList<>();

        if ((assetList != null) && !assetList.isEmpty()) {
            assetList.forEach(asset ->
                    idList.add(asset.id)
            );
            result = assetDao.findByIds(idList);
        }
        return convertAssetsToAssetSummaries(result);

    }

    public List<Asset> getAssetsByAssetIds(List<String> ids) {
        List<Asset> assets = new ArrayList<>();

        if (!ids.isEmpty()) {
            assets = assetDao.findByIds(ids);
        }
        return assets;
    }

    public List<RegulatoryComplianceSubject> getRcSubjects() {
        return regulatoryComplianceSubjectDao.findAll();
    }

    public List<AssetSummary> getRpeAssetsByFacilityId(String facilityId, EActiveStatus activeStatus) {
        List<Asset> assetList = assetDao.getRpeAssetsByFacilityId(facilityId, activeStatus);
        return convertAssetsToAssetSummaries(assetList);
    }

    public List<AssetSummary> getRpeAssetsForSections(String sectionId, String facilityId) {
        List<Asset> assetList = assetDao.getRpeAssetsForSections(sectionId, facilityId);
        return convertAssetsToAssetSummaries(assetList);
    }

    public List<AssetSummary> getRpeAssetSummariesByFacilityIdWithNoAssetGroup(String facilityId) {
        List<Asset> assetList = assetDao.getRpeAssetsByFacilityIdWithNoAssetGroup(facilityId);
        return convertAssetsToAssetSummaries(assetList);
    }

    public List<AssetSummary> getRpeAssetsByFacilityIds(List<FacilityRef> facilityList) {
        List<String> idList = new ArrayList<>();
        List<Asset> assetList;
        if (!facilityList.isEmpty())
            facilityList.forEach(facility ->
                    idList.add(facility.id)
            );
        assetList = assetDao.getRpeAssetsByFacilityIds(idList);
        return convertAssetsToAssetSummaries(assetList);
    }

    public List<AssetSummary> getRpeAssetsForSpace(String facilityId, String roomId) {
        List<Asset> assetList = assetDao.getRpeAssetsForSpace(facilityId, roomId, getCurrentUser().currentOrgId);
        return convertAssetsToAssetSummaries(assetList);
    }

    public List<Asset> getRpeAssetsWithNoAssetGroup(String nomenclatureId, String facilityId) {
        return assetDao.getRpeAssetsWithNoAssetGroup(nomenclatureId, facilityId);
    }

    private List<AssetSummary> convertAssetsToAssetSummaries(List<Asset> assetList) {
        List<String> nomenclatureIdList = new ArrayList<>();
        List<AssetSummary> summaryList = new ArrayList<>();
        for (Asset asset : assetList) {
            AssetSummary assetSummary = new AssetSummary();
            assetSummary.id = asset.getId();
            assetSummary.identifier = asset.identifier;
            assetSummary.assetType = asset.assetType;
            assetSummary.isActive = asset.isActive;
            assetSummary.isLinkedToSMS = asset.realPropertyAsset.isLinkedToSMS;
            assetSummary.nomenclatureRef = asset.nomenclatureRef;
            assetSummary.facilityRef = asset.locationInformation.facilityRef;
            if (asset.conditionInformation != null) {
                assetSummary.installDate = asset.conditionInformation.installDate;
            }
            if (asset.locationInformation != null) {
                assetSummary.roomNumber = (asset.locationInformation.spaceRef != null) ? asset.locationInformation.spaceRef.identifier : "";
                assetSummary.roomName = (asset.locationInformation.spaceRef != null) ? asset.locationInformation.spaceRef.localName : "";
                assetSummary.otherLocation = asset.locationInformation.otherLocation;
            } else {
                assetSummary.roomNumber = "";
                assetSummary.roomName = "";
                assetSummary.otherLocation = "";
            }
            assetSummary.assetRef = asset.getRef();
            assetSummary.assetGroupRef = asset.assetGroupRef;
            summaryList.add(assetSummary);
            nomenclatureIdList.add(asset.nomenclatureRef.id);
        }
        List<Nomenclature> nomenclatureList = nomenclatureDao.findByIds(nomenclatureIdList);
        for (AssetSummary assetSummary : summaryList) {
            for (Nomenclature nomenclature : nomenclatureList) {
                if (assetSummary.nomenclatureRef.id.equals(nomenclature.getId())) {
                    assetSummary.facilitySystemRef = nomenclature.facilitySystemRef;
                    assetSummary.facilitySubsystemRef = nomenclature.facilitySubsystemRef;
                    assetSummary.assemblyCategoryRef = nomenclature.assemblyCategoryRef;
                    break;
                }
            }
        }
        return summaryList;
    }

    public Asset saveAsset(Asset asset) {
        Asset returnedAsset;

        if (StringUtil.isEmptyOrNull(asset.getId())) {
            if (asset.additionalInformation == null) {
                asset.additionalInformation = new AdditionalInformation();
            }
            if (isInvalidQaQcInspectionMethod(asset.additionalInformation.qaInspectionMethod)) {
                asset.additionalInformation.qaInspectionMethod = EQaQcInspectionMethod.RANDOM;
            }
            if (isInvalidQaQcInspectionMethod(asset.additionalInformation.qcInspectionMethod)) {
                asset.additionalInformation.qcInspectionMethod = EQaQcInspectionMethod.RANDOM;
            }
            returnedAsset = assetDao.insert(asset);

            if (asset.parentAssetRef != null && !StringUtil.isEmptyOrNull(asset.parentAssetRef.getId())) {
                assetScheduleManager.addAssetToSchedule(asset.getRef(), asset.parentAssetRef.id);
            }
        } else {
            updateScheduleForAsset(asset);

            returnedAsset = assetDao.update(asset);
        }
        return returnedAsset;
    }

    private boolean isInvalidQaQcInspectionMethod(EQaQcInspectionMethod methodVal) {
        return (methodVal == null ||
                (!methodVal.equals(EQaQcInspectionMethod.RANDOM) &&
                        !methodVal.equals(EQaQcInspectionMethod.AUTOMATIC)));
    }

    void updateScheduleForAsset(Asset asset) {
        if (asset.parentAssetRef != null && !StringUtil.isEmptyOrNull(asset.parentAssetRef.getId())) {
            if (asset.maintenanceInformation.isMaintenancePerformedOnParentAsset) {
                assetScheduleManager.addAssetToSchedule(asset.getRef(), asset.parentAssetRef.id);
            } else {
                assetScheduleManager.removeAssetFromSchedule(asset.getRef(), asset.parentAssetRef.id);
            }
        }
    }

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = assetDao;
    }

    public SearchResult<AssetSearchResult> getAssetSearchResults(SearchInput searchInput) {
        SearchResult<AssetSearchResult> searchResult = new SearchResult<>();

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("assetTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("assetTextSearchFacetCategories"));
        customizedFacetCategoryMap(facetCategoryMap);

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("assetTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("assetTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("assetTextSearchSortFields"));
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));

        searchInput.searchCriteria.add(assetHelper.createSearchCriterionForAssetType(EAssetType.RPE));

        List<Document> returnDocuments = assetDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, AssetSearchResult.class, searchResult);

        return searchResult;
    }

    private String getConfigValue(String name) {
        Configuration config = assetConfigurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public int saveBulkUpdateRecordStatus(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateActiveStatus(request.assetIds, request.isActive);
    }

    public List<Asset> saveBulkUpdateRemoveRecords(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateRemoveRecords(request.assetIds);
    }

    public List<Asset> saveBulkUpdateSpaceRef(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateSpaceRef(request.assetIds, request.spaceRef);
    }

    public List<Asset> saveBulkUpdateOtherLocation(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateOtherLocation(request.assetIds, request.otherLocation);
    }

    public List<Asset> saveBulkUpdateZone(AssetBulkUpdateRequest request) {
        return assetDao.saveBulkUpdateZone(request.assetIds, request.zoneRef);
    }

    public List<Asset> saveBulkUpdateAcquisitionCost(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateAcquisitionCost(request.assetIds, request.acquisitionCost);
    }

    public List<Asset> saveBulkUpdateNomenclatureRef(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateNomenclatureRef(request.assetIds, request.nomenclatureRef);
    }

    public List<Asset> saveBulkUpdateRealPropertyEquipmentSpare(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateRealPropertyEquipmentSpare(request.assetIds, request.realPropertyEquipmentSpare);
    }

    public List<Asset> saveBulkUpdateRealPropertyEquipmentGroup(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateRealPropertyEquipmentGroup(request.assetIds, request.realPropertyEquipmentGroup);
    }

    public List<Asset> saveBulkUpdateMaintenanceContractNumber(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateMaintenanceContractNumber(request.assetIds, request.maintenanceContractNumber);
    }

    public List<Asset> saveBulkUpdateMaintenanceContractor(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateMaintenanceContractor(request.assetIds, request.maintenanceContractor);
    }

    public List<Asset> saveBulkUpdateMaintenanceContractStartDate(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateMaintenanceContractStartDate(request.assetIds, request.maintenanceContractStartDate);
    }

    public List<Asset> saveBulkUpdateMaintenanceContractTitle(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateMaintenanceContractTitle(request.assetIds, request.maintenanceContractTitle);
    }

    public List<Asset> saveBulkUpdateMaintenanceContractEndDate(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateMaintenanceContractEndDate(request.assetIds, request.maintenanceContractEndDate);
    }

    public List<Asset> saveBulkUpdateEquipmentIdentifier(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateEquipmentIdentifier(request.assetIds, request.equipmentIdentifier);
    }

    public List<Asset> saveBulkUpdateCostInformationReplacementCost(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateCostInformationReplacementCost(request.assetIds, request.costInformationReplacementCost);
    }

    public List<Asset> saveBulkUpdateWarrantyPurchaseOrderNumber(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateWarrantyPurchaseOrderNumber(request.assetIds, request.warrantyPurchaseOrderNumber);
    }

    public List<Asset> saveBulkUpdateWarrantyVendorContact(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateWarrantyVendorContact(request.assetIds, request.warrantyVendorId, request.warrantyContact);
    }

    public Asset saveBulkUpdateWarrantyStartDate(String assetId, Warranty warranty) {
        return assetDao.bulkUpdateWarrantyStartDate(assetId, warranty);
    }

    public Asset saveBulkUpdateWarrantyLaborDuration(String assetId, Warranty warranty) {
        return assetDao.bulkUpdateWarrantyLaborDuration(assetId, warranty);
    }

    public Asset saveBulkUpdateWarrantyPartsDuration(String assetId, Warranty warranty) {
        return assetDao.bulkUpdateWarrantyPartsDuration(assetId, warranty);
    }

    public List<Asset> saveBulkUpdateProductManufacturerName(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateProductManufacturerName(request.assetIds, request.productManufacturerName);
    }

    public List<Asset> saveBulkUpdateProductManufacturerSerialNumber(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateProductManufacturerSerialNumber(request.assetIds, request.productManufacturerSerialNumber);
    }

    public List<Asset> saveBulkUpdateProductModelNumber(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateProductModelNumber(request.assetIds, request.productModelNumber);
    }

    public List<Asset> saveBulkUpdateProductCatalogNumber(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateProductCatalogNumber(request.assetIds, request.productCatalogNumber);
    }

    public List<Asset> saveBulkUpdateSectionName(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateSectionName(request.assetIds, request.sectionRef);
    }

    public List<Asset> saveBulkUpdateParentAssetRef(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateParentAssetRef(request.assetIds, request.parentAssetRef);
    }

    public List<Asset> saveBulkUpdateBarcode(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateBarcode(request.assetIds, request.barcode);
    }

    public List<Asset> saveBulkUpdateEngineeringRpeId(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateEngineeringRpeId(request.assetIds, request.rpssEngineeringId);
    }

    public List<Asset> saveBulkUpdatePmScheduleRequired(AssetBulkUpdateRequest request) {
        return assetDao.saveBulkUpdatePmScheduleRequired(request.assetIds, request.pmScheduleRequired);
    }

    public List<Asset> saveBulkUpdatePmPerformedOnPrimeComponent(AssetBulkUpdateRequest request) {
        return assetDao.saveBulkUpdatePmPerformedOnPrimeComponent(request.assetIds, request.pmPerformedWithPrimeComponent);
    }

    public List<Asset> saveBulkUpdateRiskFactor(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateRiskFactor(request.assetIds, request.riskFactor);
    }

    public List<Asset> saveBulkUpdateAuditBy(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateAuditBy(request.assetIds, request.auditBy);
    }

    public List<Asset> saveBulkUpdateAuditDate(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateAuditDate(request.assetIds, request.auditDate);
    }

    public List<Asset> saveBulkUpdateQaInspectionMethod(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateQaInspectionMethod(request.assetIds, request.qaInspectionMethod);
    }

    public List<Asset> saveBulkUpdateQcInspectionMethod(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateQcInspectionMethod(request.assetIds, request.qcInspectionMethod);
    }

    public List<Asset> saveBulkUpdateInstallDate(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateInstallDate(request.assetIds, request.installDate);
    }

    public List<Asset> saveBulkUpdateLifeExpectancyInYears(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateLifeExpectancyInYears(request.assetIds, request.lifeExpectancyInYears);
    }

    public List<Asset> saveBulkUpdateAssessmentRequired(AssetBulkUpdateRequest request) {
        return assetDao.bulkUpdateAssessmentRequired(request.assetIds, request.isAssessmentRequired);
    }

    public Asset saveBulkUpdateConditionAssessments(String id, List<Assessment> assessments) {
        return assetDao.saveBulkUpdateConditionAssessments(id, assessments);
    }

    public Asset saveBulkUpdateHazards(String id, Set<EEnvironmentalHazard> hazards) {
        Set<String> hazardNames = hazards.stream().map(Enum::name).collect(Collectors.toSet());
        return assetDao.saveBulkUpdateHazards(id, hazardNames);
    }

    public Asset saveBulkUpdateCustomFields(String id, List<CustomFieldValue> customFieldValues) {
        return assetDao.saveBulkUpdateCustomFields(id, customFieldValues);
    }

    public Asset saveBulkUpdateCapacities(String id, List<Capacity> capacities) {
        return assetDao.saveBulkUpdateCapacities(id, capacities);
    }

    public Asset saveBulkUpdateSpecifications(String id, List<Specification> specifications) {
        return assetDao.saveBulkUpdateSpecifications(id, specifications);
    }

    public Asset saveBulkUpdateReferenceDocuments(String id, List<ReferenceDocument> referenceDocuments) {
        return assetDao.saveBulkUpdateReferenceDocuments(id, referenceDocuments);
    }

    public Asset saveBulkUpdateStandards(String id, List<Standards> standards) {
        return assetDao.saveBulkUpdateStandards(id, standards);
    }

    public Asset saveBulkUpdateSpaceRooms(String id, List<SpaceRef> spaceRefList) {
        return assetDao.saveBulkUpdateSpaceRooms(id, spaceRefList);
    }

    public Asset saveBulkUpdateSpaceZones(String id, List<ZoneRef> zoneRefList) {
        return assetDao.saveBulkUpdateSpaceZones(id, zoneRefList);
    }

    public List<RiskLevelEntry> getRiskLevels() {
        List<RiskLevelEntry> riskLevelEntries = new ArrayList<>();
        for (ERiskLevel riskLevel : ERiskLevel.values()) {
            RiskLevelEntry riskLevelEntry = new RiskLevelEntry();
            riskLevelEntry.code = riskLevel.code;
            riskLevelEntry.name = riskLevel.displayText;
            riskLevelEntries.add(riskLevelEntry);
        }
        return riskLevelEntries;
    }

    public List<ConditionEntry> getConditions() {
        List<ConditionEntry> conditionEntries = new ArrayList<>();
        for (ECondition condition : ECondition.values()) {
            ConditionEntry conditionEntry = new ConditionEntry();
            conditionEntry.name = condition.name();
            conditionEntry.visibleName = condition.displayText;
            conditionEntry.conditionText = condition.conditionText;
            conditionEntries.add(conditionEntry);
        }
        return conditionEntries;
    }

    public List<SpecificationUnit> getAllSpecificationUnits(List<String> nodeIds) {
        return specificationUnitDao.getAllSpecificationUnitRecords(nodeIds);
    }

    public List<CapacityUnit> getAllCapacityUnits(List<String> nodeIds) {
        return capacityUnitDao.getAllCapacityUnitRecords(nodeIds);
    }

    public List<AssessmentOrganizationRef> getAssessmentOrganizationRefs() {
        List<AssessmentOrganizationRef> refs = new ArrayList<>();
        List<AssessmentOrganization> assessmentOrganizations = assessmentOrganizationDao.getAssessmentOrganizations();
        for (AssessmentOrganization org : assessmentOrganizations) {
            refs.add(org.getRef());
        }
        return refs;
    }

    public List<BusinessContactRef> getRPEManufacturerNames() {
        return businessContactDao.getRPEManufacturerNames(this.getCurrentUser().currentOrgId);
    }

    public List<BusinessContactRef> getAllRPEBusinessContacts() {
        return businessContactDao.getAllRPEBusinessContacts(this.getCurrentUser().currentOrgId);
    }

    public Integer getMaxAttachmentSize() {
        Configuration config = assetConfigurationDao.getMaxUploadSize();
        return Integer.valueOf(config.value);
    }

    public boolean removeAttachment(String id, String fileId) {

        Asset asset = getAssetById(id);

        boolean attachmentFound = false;
        if (null != asset) {
            for (int i = 0; i < asset.attachments.size(); i++) {
                if (fileId.equals(asset.attachments.get(i).fileRef.fileId)) {
                    asset.attachments.remove(i);
                    attachmentFound = true;
                    break;
                }
            }
            assetDao.update(asset);
        }

        return attachmentFound;

    }

    public Asset removeReferenceDocument(String assetId, ReferenceDocument referenceDocument) {
        return assetDao.removeReferenceDocument(assetId, referenceDocument);
    }

    public Asset removeStandard(String assetId, Standards standards) {
        return assetDao.removeStandard(assetId, standards);
    }

    public Asset removeSubComponents(String assetId, List<String> subComponentIdList) {
        for (String id : subComponentIdList) {
            assetDao.deleteAssetRef(id);
            assetDao.setPMPerformedOnParent(id, false);
        }
        return getAssetById(assetId);
    }

    public Asset saveAdditionalInformation(String id, AdditionalInformation additionalInformation) {
        return assetDao.saveAdditionalInformation(id, additionalInformation);
    }

    public Asset saveAssetConditionInformation(String id, ConditionInformation conditionInformation) {
        return assetDao.saveAssetConditionInformation(id, conditionInformation);
    }

    public Asset saveAssetConditionAssessments(String id, ConditionInformation conditionInformation) {
        return assetDao.saveAssetConditionAssessment(id, conditionInformation);
    }

    public Asset saveAssetCost(String id, AcquisitionInformation acquisitionInformation) {
        return assetDao.saveAssetCost(id, acquisitionInformation);
    }

    public Asset saveAssetNote(String assetId, Note note) {
        return assetDao.saveAssetNote(assetId, note);
    }

    public Asset saveAssetMaintenanceContractInformation(String id, MaintenanceContractInformation maintenanceContractInformation) {
        return assetDao.saveAssetMaintenanceContractInformation(id, maintenanceContractInformation);
    }

    public Asset saveAssetWarranty(String id, AcquisitionInformation acquisitionInformation) {
        acquisitionInformation = updateWarrantyEndDates(acquisitionInformation);
        return assetDao.saveAssetWarranty(id, acquisitionInformation);
    }

    public AcquisitionInformation updateWarrantyEndDates(AcquisitionInformation acquisitionInformation) {
        int partsCalendarType = getCalendarType(acquisitionInformation.warranty.warrantyPartsCalendarType);
        int laborCalendarType = getCalendarType(acquisitionInformation.warranty.warrantyLaborCalendarType);
        if (partsCalendarType > 0
                && acquisitionInformation.warranty.warrantyBeginDate != null
                && acquisitionInformation.warranty.warrantyPartsDuration != null) {
            acquisitionInformation.warranty.warrantyPartsEndDate = dateUtil.manipulateDate(
                    acquisitionInformation.warranty.warrantyBeginDate,
                    partsCalendarType,
                    acquisitionInformation.warranty.warrantyPartsDuration);
        } else {
            acquisitionInformation.warranty.warrantyPartsEndDate = null;
        }
        if (laborCalendarType > 0
                && acquisitionInformation.warranty.warrantyBeginDate != null
                && acquisitionInformation.warranty.warrantyLaborDuration != null) {
            acquisitionInformation.warranty.warrantyLaborEndDate = dateUtil.manipulateDate(
                    acquisitionInformation.warranty.warrantyBeginDate,
                    laborCalendarType,
                    acquisitionInformation.warranty.warrantyLaborDuration);
        } else {
            acquisitionInformation.warranty.warrantyLaborEndDate = null;
        }
        return acquisitionInformation;
    }

    public Asset saveEquipmentIdentifier(String id, String identifier) {
        return assetDao.saveEquipmentIdentifier(id, identifier);
    }

    public Asset saveEquipmentTags(String id, List<TagRef> tagRefList) {
        return assetDao.saveEquipmentTags(id, tagRefList);
    }

    private int getCalendarType(ECalendarType calendarType) {
        int type;
        if (ECalendarType.DAYS.equals(calendarType)) {
            type = Calendar.DATE;
        } else if (ECalendarType.MONTHS.equals(calendarType)) {
            type = Calendar.MONTH;
        } else if (ECalendarType.YEARS.equals(calendarType)) {
            type = Calendar.YEAR;
        } else {
            type = -1;
        }
        return type;
    }

    public Asset saveAssemblyInformation(String id, AssemblyInformation assemblyInformation) {
        return assetDao.saveAssemblyInformation(id, assemblyInformation);
    }

    public Attachment saveAttachment(String id, Attachment attachmentToSave) {
        assetDao.saveAssetAttachment(id, attachmentToSave);
        return attachmentToSave;
    }

    public Asset saveAuditInformation(String id, AuditInformation auditInformation) {
        return assetDao.saveAuditInformation(id, auditInformation);
    }

    public List<CustomField> getAllCustomFields(@NotNull String customizableTypeId) {
        return customFieldDao.getAllCustomFields(customizableTypeId);
    }

    public List<CustomFieldValue> getAllCustomFieldValues(String id) {
        List<CustomField> availableCustomFields = customFieldDao.getAllCustomFields(ASSET_CUSTOMIZABLE_TYPE_ID);

        Asset asset = StringUtil.isEmptyOrNull(id) ? null : assetDao.findById(id);
        List<CustomFieldValue> savedCustomFieldValues = asset == null ? new ArrayList<>() : asset.customFieldValues;

        return customFieldUtil.buildAvailableCustomFieldValues(availableCustomFields, savedCustomFieldValues);
    }


    public CustomField addCustomField(Integer maxCustomFieldRecords,
                                      @NotNull CustomField customField) {
        Integer customFieldRecordCount = customFieldDao.getCustomFieldRecordCount(customField.customizableTypeId);

        if (customFieldRecordCount >= maxCustomFieldRecords) {
            throw new ApplicationException("Custom Field limit has been reached. Only " + maxCustomFieldRecords + " Custom Fields are allowed");
        }

        CustomField newCustomField = customFieldDao.insert(customField);

        CustomFieldValue newCustomFieldValue = new CustomFieldValue();
        newCustomFieldValue.customFieldRef = new CustomFieldRef();
        newCustomFieldValue.customFieldRef.id = newCustomField.getId();
        newCustomFieldValue.customFieldRef.label = newCustomField.label;
        newCustomFieldValue.customFieldRef.fieldType = newCustomField.fieldType;

        return newCustomField;
    }

    public CustomField updateCustomField(@NotNull CustomField customField) {
        CustomField persistedCustomField = customFieldDao.findById(customField.getId());
        CustomFieldRef customFieldRef = persistedCustomField.getRef();

        if (!persistedCustomField.fieldType.equals(customField.fieldType)) {
            removeCustomFieldRefFromAssets(customFieldRef);
        }

        return customFieldDao.update(customField);
    }

    public void deleteCustomField(@NotNull CustomField customField) {
        customFieldDao.delete(customField);
    }

    public boolean checkIfCustomFieldValuesExist(@NotNull String customFieldId) {
        return assetDao.checkIfCustomFieldValuesExist(customFieldId);
    }

    public boolean checkDuplicateLabel(@NotNull String customizableTypeId,
                                       @NotNull String label) {
        List<CustomField> labels = customFieldDao.findByLabel(customizableTypeId, label);

        return !(labels == null || labels.isEmpty());
    }

    public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        customFieldUtil.stripNullAndEmptyCustomFieldValues(customFieldValues);
        Asset asset = assetDao.saveCustomFieldValues(id, customFieldValues);
        return asset.customFieldValues;
    }

    public Asset saveCapacityInformation(String id, Features features) {
        return assetDao.saveCapacityInformation(id, features);
    }

    public Asset saveHazardsInformation(String id, List<String> eHazardsSelected) {
        return assetDao.saveHazardsInformation(id, eHazardsSelected);
    }

    public Asset saveLocationInformation(String id, LocationInformation locationInformation) {
        return assetDao.saveLocationInformation(id, locationInformation);
    }

    public Asset saveSpecificationsInformation(String id, Features features) {
        return assetDao.saveSpecificationsInformation(id, features);
    }

    public Asset saveProductCapacity(String id, Capacity capacity) {
        return assetDao.saveProductCapacity(id, capacity);
    }

    public Asset saveMEProductInformation(String id, AssetProductInformation assetProductInformation) {
        return assetDao.saveMEProductInformation(id, assetProductInformation);
    }

    public Asset saveRoomsSupported(String id, List<SpaceRef> roomsToSave) {
        return assetDao.saveRoomsSupported(id, roomsToSave);
    }

    public Asset saveRPEProductInformation(String id, RealPropertyAsset realPropertyAsset) {
        return assetDao.saveRPEProductInformation(id, realPropertyAsset);
    }

    public Asset saveProductSpecifications(String id, List<Specification> productSpecifications) {
        return assetDao.saveProductSpecifications(id, productSpecifications);
    }

    public Asset saveReferenceDocument(String assetId, ReferenceDocument referenceDocument) {
        return assetDao.saveReferenceDocument(assetId, referenceDocument);
    }

    public Asset saveStandard(String assetId, Standards standards) {
        return assetDao.saveStandard(assetId, standards);
    }

    public Asset saveZonesSupported(String id, List<ZoneRef> zonesToSave) {
        return assetDao.saveZonesSupported(id, zonesToSave);
    }

    public Asset removeAssetFromAssetGroup(String assetId, String assetGroupId) {
        Asset asset = assetDao.deleteAssetGroupRef(assetId);
        Long groupCount = assetDao.getAssetCountInAssetGroup(assetGroupId);
        if (groupCount <= 0) {
            assetGroupDao.deleteById(assetGroupId);
        }
        return asset;
    }

    public AssetGroup addAssetsToAssetGroup(String assetGroupId, List<String> assetIdList) {
        AssetGroupRef assetGroupRef = assetGroupDao.getAssetGroupRefById(assetGroupId);
        assetIdList.forEach(assetId ->
                assetDao.updateAssetGroupRef(assetId, assetGroupRef)
        );

        return assetGroupDao.getAssetGroupById(assetGroupId);
    }

    public AssetGroup removeAssetsFromAssetGroup(String assetGroupId, List<String> assetIdList) {
        assetIdList.forEach(assetId ->
                assetDao.deleteAssetGroupRef(assetId)
        );

        return assetGroupDao.getAssetGroupById(assetGroupId);
    }

    public void deleteAssetRefFromAssets(AssetRef assetRef) {
        List<Asset> assetList = assetDao.getAssetsByAssetRefId(assetRef.id);
        for (Asset asset : assetList) {
            if (assetRef.hashCode() != asset.assetGroupRef.hashCode()) {
                logger.info("Deleting AssetRef for {} in asset {}", assetRef.getId(), asset.getId());
                assetDao.deleteAssetRef(asset.getId());
            }
        }
    }

    public void updateAssetRefInAssets(AssetRef assetRef) {
        int count = assetDao.updateAssetRef(assetRef);
        logger.info("Updated AssetRef {} in {} Assets.", assetRef.getId(), count);
    }

    public void updateSectionRefInAssets(List<String> assetIdList, SectionRef sectionRef) {
        List<Asset> assetList = new ArrayList<>();
        List<Asset> assetDeleteList;

        if (assetIdList.isEmpty()) {
            assetDeleteList = assetDao.getAssetsBySectionRefId(sectionRef.getId());
            for (Asset asset : assetDeleteList) {
                if (sectionRef.hashCode() != asset.sectionRef.hashCode()) {
                    logger.info("Deleting sectionRef for {} from asset {}", sectionRef.getId(), asset.getId());
                    assetDao.deleteSectionRef(asset.getId());
                }
            }
        } else {
            assetIdList.forEach(assetId -> assetList.add(getAssetById(assetId)));
            for (Asset asset : assetList) {
                if (sectionRef.hashCode() != asset.sectionRef.hashCode()) {
                    logger.info("Updating sectionRef for {} in asset {}", sectionRef.getId(), asset.getId());
                    assetDao.updateSectionRef(asset.getId(), sectionRef);
                }
            }
        }
    }

    public void deleteAssetGroupRefFromAssets(AssetGroupRef assetGroupRef) {
        List<Asset> assetList = assetDao.getAssetsByAssetGroupId(assetGroupRef.getId());
        for (Asset asset : assetList) {
            if (assetGroupRef.hashCode() != asset.assetGroupRef.hashCode()) {
                logger.info("Deleting AssetGroupRef for {} from asset {}", assetGroupRef.getId(), asset.getId());
                assetDao.deleteAssetGroupRef(asset.getId());
            }
        }
    }

    public void updateAssetGroupRefInAssets(AssetGroupRef assetGroupRef) {
        List<Asset> assetList = assetDao.getAssetsByAssetGroupId(assetGroupRef.getId());
        for (Asset asset : assetList) {
            if (assetGroupRef.hashCode() != asset.assetGroupRef.hashCode()) {
                logger.info("Updating AssetGroupRef for {} in asset {}", assetGroupRef.getId(), asset.getId());
                assetDao.updateAssetGroupRef(asset.getId(), assetGroupRef);
            }
        }
    }

    public void updateAssemblyCategoryRefsInAssets(AssemblyCategoryRef assemblyCategoryRef) {
        int count = assetDao.updateAssemblyCategoryRef(assemblyCategoryRef);
        logger.info("Updated AssemblyCategoryRef {} in {} Assets.", assemblyCategoryRef.getId(), count);
    }

    public void updateFacilityRefsInAssets(FacilityRef facilityRef) {
        int count = assetDao.updateFacilityRefs(facilityRef);
        logger.info("Updated FacilityRef {} in {} Assets.", facilityRef.getId(), count);
    }

    public void updateInstallationRefsInAssets(InstallationRef installationRef) {
        int count = assetDao.updateInstallationRef(installationRef);
        logger.info("Updated InstallationRef {} in {} Assets.", installationRef.getId(), count);
    }

    public void updateInstallationSiteRefsInAssets(SiteRef installationSiteRef) {
        int count = assetDao.updateInstallationSiteRef(installationSiteRef);
        logger.info("Updated InstallationSiteRef {} in {} Assets.", installationSiteRef.getId(), count);
    }

    public void updateManufacturerRefsInAssets(ManufacturerRef manufacturerRef) {
        int count = assetDao.updateManufacturerRef(manufacturerRef);
        logger.info("Updated ManufacturerRef {} in {} Assets.", manufacturerRef.getId(), count);
    }

    public void updateNomenclatureRefsInAssets(NomenclatureRef nomenclatureRef) {
        int count = assetDao.updateNomenclatureRef(nomenclatureRef);
        logger.info("Updated NomenclatureRef {} in {} Assets.", nomenclatureRef.getId(), count);
    }

    public void updateOrganizationRefInAssets(OrganizationRef organizationRef) {
        updateOrganizationRefInAssetRecords(organizationRef);
        updateManagedByNodeRefInCustomFieldRecords(organizationRef);
        updateManagedByNodeRefInCapacityUnitRecords(organizationRef);
        updateManagedByNodeRefInSpecificationUnitRecords(organizationRef);

        updateAssetBusinessEventCustomerRefInBusinessEventHistory(organizationRef);
        updateManagedByNodeRefInBusinessEventHistory(organizationRef);
        updateItemRefManagedByNodeRefInBusinessEventHistory(organizationRef);
        updateFinanceItemItemManagedByNodeRefInBusinessEventHistory(organizationRef);
        updateNomenclatureRefListManagedByNodeRefs(organizationRef);
        updateItemCatalogBuyerRefCurrentNodeRef(organizationRef);
        updateItemCatalogBuyerRefManagedByNodeRef(organizationRef);
        updateItemCatalogItemRefManagedByNodeRef(organizationRef);
        updateProjectCenterRefFundingSourceRefsOwningOrg(organizationRef);
        updateExpenseCenterRefFundingSourceRefsOwningOrg(organizationRef);

        updateMedicalEquipmentAssetCustomerRef(organizationRef);
        updateAssetProductNomenclatureManagedByRef(organizationRef);
        updateRegulatoryComplianceCodeRefManagedByNodeRef(organizationRef);
    }

    private void updateRegulatoryComplianceCodeRefManagedByNodeRef(OrganizationRef organizationRef) {
        int count = assetDao.updateRegulatoryComplianceCodeRefManagedByNodeRef(organizationRef);
        logger.info("Updated regulatoryComplianceCodeRef.managedByRef {} in {} Assets.", organizationRef.getId(), count);
    }

    private void updateAssetProductNomenclatureManagedByRef(OrganizationRef organizationRef) {
        int count = assetDao.updateAssetProductNomenclatureManagedByRef(organizationRef);
        logger.info("Updated assetProduct.nomenclatureRef.managedByRef {} in {} Assets.", organizationRef.getId(), count);
    }

    private void updateMedicalEquipmentAssetCustomerRef(OrganizationRef organizationRef) {
        int count = assetDao.updateMedicalEquipmentAssetCustomerRef(organizationRef);
        logger.info("Updated CustomerRef {} in {} Assets.", organizationRef.getId(), count);
    }

    private void updateAssetBusinessEventCustomerRefInBusinessEventHistory(OrganizationRef organizationRef) {
        int count = businessEventHistoryDao.updateAssetBusinessEventCustomerRefs(organizationRef);
        logger.info("assetBusinessEvent.customerRef {} in {} BusinessEventHistory.", organizationRef.getId(), count);
    }

    private void updateManagedByNodeRefInBusinessEventHistory(OrganizationRef organizationRef) {
        int count = businessEventHistoryDao.updateManagedByNodeRefs(organizationRef);
        logger.info("managedByNodeRef {} in {} BusinessEventHistory.", organizationRef.getId(), count);
    }

    private void updateItemRefManagedByNodeRefInBusinessEventHistory(OrganizationRef organizationRef) {
        int count = businessEventHistoryDao.updateItemRefManagedByNodeRefs(organizationRef);
        logger.info("itemRef.managedByNodeRef {} in {} BusinessEventHistory.", organizationRef.getId(), count);
    }

    private void updateFinanceItemItemManagedByNodeRefInBusinessEventHistory(OrganizationRef organizationRef) {
        int count = businessEventHistoryDao.updateFinanceItemItemManagedByNodeRefs(organizationRef);
        logger.info("financeItem.item.managedByNodeRef {} in {} BusinessEventHistory.", organizationRef.getId(), count);
    }

    private void updateNomenclatureRefListManagedByNodeRefs(OrganizationRef organizationRef) {
        int count = businessEventHistoryDao.updateNomenclatureRefListManagedByNodeRefs(organizationRef);
        logger.info("financeItem.item.nomenclatureRefList.managedByNodeRef {} in {} BusinessEventHistory.", organizationRef.getId(), count);
    }

    private void updateItemCatalogBuyerRefCurrentNodeRef(OrganizationRef organizationRef) {
        int count = businessEventHistoryDao.updateItemCatalogBuyerRefCurrentNodeRef(organizationRef);
        logger.info("financeItem.item.catalog.buyerRef.currentNodeRef {} in {} BusinessEventHistory.", organizationRef.getId(), count);
    }

    private void updateItemCatalogBuyerRefManagedByNodeRef(OrganizationRef organizationRef) {
        int count = businessEventHistoryDao.updateItemCatalogBuyerRefManagedByNodeRef(organizationRef);
        logger.info("financeItem.item.catalog.buyerRef.managedByNodeRef {} in {} BusinessEventHistory.", organizationRef.getId(), count);
    }

    private void updateItemCatalogItemRefManagedByNodeRef(OrganizationRef organizationRef) {
        int count = businessEventHistoryDao.updateItemCatalogItemRefManagedByNodeRef(organizationRef);
        logger.info("financeItem.item.catalog.itemRef.managedByNodeRef {} in {} BusinessEventHistory.", organizationRef.getId(), count);
    }

    private void updateProjectCenterRefFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        int count = businessEventHistoryDao.updateProjectCenterRefFundingSourceRefsOwningOrg(organizationRef);
        logger.info("projectCenterRef.fundingSourceRefs.owningOrg {} in {} BusinessEventHistory.", organizationRef.getId(), count);
    }

    private void updateExpenseCenterRefFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        int count = businessEventHistoryDao.updateExpenseCenterRefFundingSourceRefsOwningOrg(organizationRef);
        logger.info("expenseCenterRef.fundingSourceRefs.owningOrg {} in {} BusinessEventHistory.", organizationRef.getId(), count);
    }

    private void updateOrganizationRefInAssetRecords(OrganizationRef organizationRef) {
        int count = assetDao.updateAssetManagedByOrgRef(organizationRef);
        logger.info("Updated assetManagedByOrgRef {} in {} Assets.", organizationRef.getId(), count);
    }

    private void updateManagedByNodeRefInCustomFieldRecords(OrganizationRef organizationRef) {
        int count = customFieldDao.updateManagedByNodeRefInCustomFieldRecords(organizationRef);
        logger.info("Updated ManagedByNodeRef {} in {} CustomFields.", organizationRef.getId(), count);
    }

    private void updateManagedByNodeRefInCapacityUnitRecords(OrganizationRef organizationRef) {
        int count = capacityUnitDao.updateManagedByNodeRefInCapacityUnit(organizationRef);
        logger.info("Updated ManagedByNodeRef {} in {} CapacityUnits.", organizationRef.getId(), count);
    }

    private void updateManagedByNodeRefInSpecificationUnitRecords(OrganizationRef organizationRef) {
        int count = specificationUnitDao.updateManagedByNodeRefInSpecificationUnit(organizationRef);
        logger.info("Updated siteRef {} in {} SpecificationUnits.", organizationRef.getId(), count);
    }

    public void updateSpaceRefsInAssets(SpaceRef spaceRef) {
        int count = assetDao.updateSpaceRef(spaceRef);
        logger.info("Updated SpaceRef {} in {} Assets.", spaceRef.getId(), count);
    }

    public void updateTagRefInAssets(TagRef tagRef) {
        List<Asset> assetList = assetDao.getAssetsByTagId(tagRef.id);
        for (Asset asset : assetList) {
            logger.info("Updating {} {} in Asset {}}.", EReferences.TAG.toString(), tagRef.id, asset.getId());
            for (int index = 0; index < asset.tagRefList.size(); index++) {
                if (asset.tagRefList.get(index).id.equals(tagRef.id)) {
                    asset.tagRefList.set(index, tagRef);
                    assetDao.saveTagRefList(asset.getId(), asset.tagRefList);
                    break;
                }
            }
        }
    }

    public void updateCustomFieldRefInAssets(CustomFieldRef customFieldRef) {
        List<Asset> assetList = assetDao.getAssetsByCustomFieldId(customFieldRef.id);
        for (Asset asset : assetList) {
            logger.info("Updating {} {} in Asset {}.", EReferences.CUSTOM_FIELD.toString(), customFieldRef.id, asset.getId());
            for (int index = 0; index < asset.customFieldValues.size(); index++) {
                if (asset.customFieldValues.get(index).customFieldRef.id.equals(customFieldRef.id)) {
                    CustomFieldValue customFieldValue = asset.customFieldValues.get(index);
                    customFieldValue.customFieldRef = customFieldRef;
                    asset.customFieldValues.set(index, customFieldValue);
                    assetDao.saveCustomFieldRefList(asset.getId(), asset.customFieldValues);
                    break;
                }
            }
        }
    }

    public void deleteVendorRefsInAssets(VendorRef vendorRef) {
        // TODO: Shouldn't this delete vendor refs?
        assetDao.getAssetsByVendorId(vendorRef.getId());
    }

    public void updateVendorRefsInAssets(VendorRef vendorRef) {
        assetDao.getAssetsByVendorId(vendorRef.id);
    }

    public void deleteZoneRefsInAssets(ZoneRef zoneRef) {
        List<Asset> assetList = assetDao.getAssetsByZoneId(zoneRef.getId());
        for (Asset asset : assetList) {
            if (zoneRef.hashCode() != asset.locationInformation.zoneRef.hashCode()) {
                logger.info("Deleting VendorRef for {} from asset {}", zoneRef.getId(), asset.getId());
                assetDao.deleteZoneRef(asset.getId());
            }
        }
    }

    public void updateZoneRefsInAssets(ZoneRef zoneRef) {
        int count = assetDao.updateZoneRef(zoneRef);
        logger.info("Updated ZoneRef {} in {} Assets.", zoneRef.getId(), count);
    }

    public Asset addTagToAsset(String assetId, TagRef tagRef) {
        Asset asset = assetDao.findById(assetId);
        if (!asset.tagRefList.contains(tagRef)) {
            asset.tagRefList.add(tagRef);
            assetDao.saveTagRefList(assetId, asset.tagRefList);
        } else {
            throw new ApplicationException("Tag is already attached to this asset.");
        }
        return asset;
    }

    public Asset removeTagFromAsset(String assetId, TagRef tagRef) {
        Asset asset = assetDao.findById(assetId);
        if (asset.tagRefList.contains(tagRef)) {
            asset.tagRefList.remove(tagRef);
            assetDao.saveTagRefList(assetId, asset.tagRefList);
        }
        return asset;
    }

    public void removeCustomFieldRefFromAssets(CustomFieldRef customFieldRef) {
        List<Asset> assetList = assetDao.getAssetsByCustomFieldId(customFieldRef.id);
        for (Asset asset : assetList) {
            logger.info("Removing {} {} from Asset {}.", EReferences.CUSTOM_FIELD.toString(), customFieldRef.id, asset.getId());
            for (CustomFieldValue customFieldValue : asset.customFieldValues) {
                if (customFieldValue.customFieldRef.id.equals(customFieldRef.id)) {
                    asset.customFieldValues.remove(customFieldValue);
                    assetDao.saveCustomFieldRefList(asset.getId(), asset.customFieldValues);
                    break;
                }
            }
        }
    }

    public Asset setAssetActive(String assetId) {
        return assetDao.updateIsActive(assetId, true);
    }

    public Asset setAssetInactive(String assetId) {
        return assetDao.updateIsActive(assetId, false);
    }

    private void customizedFacetCategoryMap(Map<String, SearchCategory> facetCategoryMap) {
        SearchCategory capacityUnit = facetCategoryMap.get("capacityUnit");
        capacityUnit.customizedBson = "{$unwind: {path:\"$features.capacity\", preserveNullAndEmptyArrays:true}}, {$sortByCount:\"$features.capacity.capacityUnit\"}";

        SearchCategory capacityValue = facetCategoryMap.get("capacityValue");
        capacityValue.customizedBson = "{$unwind: {path:\"$features.capacity\", preserveNullAndEmptyArrays:true}}, {$sortByCount:\"$features.capacity.capacityValue\"}";

        SearchCategory hazards = facetCategoryMap.get("hazards");
        hazards.customizedBson = "{$unwind: {path:\"$features.hazards\", preserveNullAndEmptyArrays:true}}, {$sortByCount:\"$features.hazards\"}";

        SearchCategory specificationUnit = facetCategoryMap.get("specificationUnit");
        specificationUnit.customizedBson = "{$unwind: {path:\"$features.specifications\", preserveNullAndEmptyArrays:true}}, {$sortByCount:\"$features.specifications.specificationUnit\"}";

        SearchCategory specificationValue = facetCategoryMap.get("specificationValue");
        specificationValue.customizedBson = "{$unwind: {path:\"$features.specifications\", preserveNullAndEmptyArrays:true}}, {$sortByCount:\"$features.specifications.specificationValue\"}";
    }

    public List<AssetSummary> getRpeAssetsByFacilityIdAndNomenclatureId(String facilityId, String nomenclatureId) {
        List<Asset> assets = assetDao.getRpeAssetsWithNoAssetGroup(nomenclatureId, facilityId);
        return convertAssetsToAssetSummaries(assets);
    }

    public List<AssetSummary> getAssetSummariesByAssetGroupId(String assetGroupId) {
        List<Asset> assets = assetDao.getAssetsByAssetGroupId(assetGroupId);
        return convertAssetsToAssetSummaries(assets);
    }

    public long getAssetCountInSpace(String spaceId, String spaceIdentifier) {
        return assetDao.countAssetsInSpace(spaceId, spaceIdentifier, getCurrentUser().currentOrgId);
    }

    public long getAssetCountByUniqueIndex(Asset asset) {
        return assetDao.getAssetCountByUniqueIndex(asset);
    }

    public AssetCOBieExportData getCOBieExportData(String facilityId) {
        List<Asset> assetList = assetDao.getAssetsByFacilityId(facilityId);
        AssetCOBieExportData data = new AssetCOBieExportData();
        for (Asset asset : assetList) {
            AssetCOBieExportDetails details = new AssetCOBieExportDetails();
            details.assetIdentifier = asset.identifier;
            details.spaceRefList = asset.spaceRefList;
            details.features = asset.features;
            if (asset.assetProduct != null) {
                setAssetProductData(asset, details);
            }
            if (asset.managedByNodeRef != null) {
                details.warrantyVendor = asset.managedByNodeRef.name;
            }
            if (asset.acquisitionInformation != null) {
                setAcquisitionInformationData(asset, details);
            }
            if (asset.conditionInformation != null) {
                details.lifeExpectancyInYears = asset.conditionInformation.lifeExpectancyInYears;
                details.installDate = asset.conditionInformation.installDate;
            }
            if (asset.identification != null) {
                details.serialNumber = asset.identification.serialNumber;
                details.barCode = asset.identification.barcode;
            }
            if (asset.nomenclatureRef != null) {
                setAssetNomenclatureData(asset, details);
            }
            data.assetList.add(details);
        }
        data.nomenclatureList = getCOBieNomenclatureData();
        return data;
    }

    public Asset getAssetByIdentifier(String facilityId, String assetIdentifier) {
        return assetDao.getAssetByIdentifier(facilityId, assetIdentifier);
    }

    public long getAssetStatusCountByFacilityId(String facilityId, Boolean isActive) {
        return assetDao.getAssetStatusCountByFacilityId(facilityId, isActive);
    }

    public long setAssetsActiveByFacilityIds(List<String> facilityIds) {
        return assetDao.setAssetsActiveByFacilityIds(facilityIds);
    }

    public List<ManufacturerRef> getManufacturerRefListByManufacturerNameList(List<String> manufacturerNameList) {
        List<ManufacturerRef> manufacturerRefList = new ArrayList<>();
        for (String mfr : manufacturerNameList) {
            ManufacturerRef ref = getManufacturerRefByName(mfr);
            if (ref != null) {
                manufacturerRefList.add(ref);
            }
        }
        return manufacturerRefList;
    }

    protected ManufacturerRef getManufacturerRefByName(String manufacturerName) {
        ManufacturerRef ref = null;
        if (!StringUtil.isBlankOrNull(manufacturerName)) {
            Manufacturer mfr = manufacturerDao.getManufacturerByNames(manufacturerName, null);
            if (mfr != null) {
                ref = mfr.getRef();
            }
        }
        return ref;
    }

    public int syncFacilityManagedByNodeRef(String facilityId, OrganizationRef organizationRef) {
        return assetDao.syncFacilityManagedByNodeRef(facilityId, organizationRef);
    }

    private void setAcquisitionInformationData(Asset asset, AssetCOBieExportDetails details) {
        if (asset.acquisitionInformation.warranty != null) {
            details.warrantyPartsDuration = asset.acquisitionInformation.warranty.warrantyPartsDuration;
            details.warrantyPartsCalendarType = asset.acquisitionInformation.warranty.warrantyPartsCalendarType;
            details.warrantyLaborDuration = asset.acquisitionInformation.warranty.warrantyLaborDuration;
            details.warrantyLaborCalendarType = asset.acquisitionInformation.warranty.warrantyLaborCalendarType;

            details.warrantyBeginDate = asset.acquisitionInformation.warranty.warrantyBeginDate;
        }
        details.replacementCost = asset.acquisitionInformation.replacementCost;
        details.purchaseOrderNumber = asset.acquisitionInformation.purchaseOrderNumber;
        details.acquisitionCost = asset.acquisitionInformation.acquisitionCost;
    }

    private void setAssetProductData(Asset asset, AssetCOBieExportDetails details) {
        if (asset.assetProduct.manufacturerRef != null) {
            details.manufacturerName = asset.assetProduct.manufacturerRef.manufacturerName;
        }
        details.modelNumber = asset.assetProduct.modelNumber;
        details.catalogNumber = asset.assetProduct.catalogNumber;
    }

    private List<AssetCOBieExportNomenclature> getCOBieNomenclatureData() {
        List<AssetCOBieExportNomenclature> dataList = new ArrayList<>();
        List<Nomenclature> nomenclatureList = nomenclatureDao.getNomenclaturesByType(RPE);
        for (Nomenclature nomenclature : nomenclatureList) {
            AssetCOBieExportNomenclature exportData = new AssetCOBieExportNomenclature();
            updateNomenclature(exportData, nomenclature);
            dataList.add(exportData);
        }
        return dataList;
    }

    protected void setAssetNomenclatureData(Asset asset, AssetCOBieExportDetails details) {
        Nomenclature nomenclature = nomenclatureDao.findById(asset.nomenclatureRef.id);
        updateNomenclature(details, nomenclature);
    }

    private void updateNomenclature(AssetCOBieExportNomenclature exportData, Nomenclature nomenclature) {
        exportData.facilitySystemCode = nomenclature.facilitySystemRef.code;
        exportData.facilitySystemDescription = nomenclature.facilitySystemRef.description;
        exportData.facilitySubsystemCode = nomenclature.facilitySubsystemRef.code;
        exportData.facilitySubsystemDescription = nomenclature.facilitySubsystemRef.description;
        exportData.assemblyCategoryCode = nomenclature.assemblyCategoryRef.code;
        exportData.assemblyCategoryDescription = nomenclature.assemblyCategoryRef.description;
        exportData.nomenclatureCode = nomenclature.nomenclatureCode;
        exportData.nomenclatureText = nomenclature.nomenclatureText;
    }

    public List<AssetRef> getMedicalAssetRefsByNomenclatureId(String nomenclatureId) {
        return assetDao.getMedicalAssetRefsByNomenclatureId(nomenclatureId);
    }

    public List<AssetRef> getMedicalAssetRefsByItemId(String itemId) {
        return assetDao.getMedicalAssetRefsByItemId(itemId);
    }

    public SearchResult<Asset> getMedicalEquipmentAssets(SearchInput searchInput) {
        includeAssetTypeInSearchCriteria(searchInput, EAssetType.MEDICAL_EQUIPMENT);
        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);
        String searchCriteria = "assetType:assetType,itemId:itemRef.id,nomenclatureId:nomenclatureRef.id,ancestry:managedByNodeRef.id";

        AggregateSearch<Asset> aggregateSearch = new AggregateSearch<>();
        aggregateSearch.searchInput = searchInput;
        aggregateSearch.objectType = Asset.class;
        aggregateSearch.limit = 1000;
        aggregateSearch.isPhraseUsedInTextSearch = true;
        aggregateSearch.searchFieldNames = List.of("identifier");
        aggregateSearch.sort = List.of("identifier:1");
        aggregateSearch.criteriaMap = searchHelper.getSearchCategoryMap(searchCriteria);
        aggregateSearch.projection = List.of("identifier", "assetType", "itemRef", "nomenclatureRef", "managedByNodeRef");

        return assetDao.getSearchResults(aggregateSearch);
    }
}
