package logicole.servers.asset.business;

import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.classification.Accountability;
import logicole.common.datamodels.asset.classification.AssemblyCategory;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.AssetClassificationReview;
import logicole.common.datamodels.asset.classification.AssetClassificationReviewer;
import logicole.common.datamodels.asset.classification.ClassificationRequestDashboardInfo;
import logicole.common.datamodels.asset.classification.Consultant;
import logicole.common.datamodels.asset.classification.EClassificationRequestFilterType;
import logicole.common.datamodels.asset.classification.EClassificationRequestStatus;
import logicole.common.datamodels.asset.classification.FacilitySubsystem;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystem;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.classification.FederalSupplyClass;
import logicole.common.datamodels.asset.classification.FederalSupplyClassRef;
import logicole.common.datamodels.asset.classification.Manufacturer;
import logicole.common.datamodels.asset.classification.ManufacturerContact;
import logicole.common.datamodels.asset.classification.ManufacturerRef;
import logicole.common.datamodels.asset.classification.ManufacturerRequest;
import logicole.common.datamodels.asset.classification.Modality;
import logicole.common.datamodels.asset.classification.ModalityDTO;
import logicole.common.datamodels.asset.classification.ModalityRef;
import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.classification.NomenclatureClassName;
import logicole.common.datamodels.asset.classification.NomenclatureClassNameRef;
import logicole.common.datamodels.asset.classification.NomenclatureForDropdown;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.classification.NomenclatureRequest;
import logicole.common.datamodels.asset.classification.RiskLevel;
import logicole.common.datamodels.asset.classification.Specialty;
import logicole.common.datamodels.asset.classification.Vendor;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.AggregateSearch;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchCriterion;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.asset.dao.AccountabilityDao;
import logicole.servers.asset.dao.AssemblyCategoryDao;
import logicole.servers.asset.dao.AssetConfigurationDao;
import logicole.servers.asset.dao.ConsultantDao;
import logicole.servers.asset.dao.FacilitySubsystemDao;
import logicole.servers.asset.dao.FacilitySystemDao;
import logicole.servers.asset.dao.FederalSupplyClassDao;
import logicole.servers.asset.dao.ManufacturerContactDao;
import logicole.servers.asset.dao.ManufacturerDao;
import logicole.servers.asset.dao.ManufacturerRequestDao;
import logicole.servers.asset.dao.ModalityDao;
import logicole.servers.asset.dao.NomenclatureClassNameDao;
import logicole.servers.asset.dao.NomenclatureDao;
import logicole.servers.asset.dao.NomenclatureRequestDao;
import logicole.servers.asset.dao.RiskLevelDao;
import logicole.servers.asset.dao.SpecialtyDao;
import logicole.servers.asset.dao.VendorDao;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class AssetClassificationManager extends BaseAssetManager {

    private static final String MANUFACTURER_REQUEST_DOES_NOT_EXIST = "Manufacturer Request not found with id = ";
    private static final String NOMENCLATURE_REQUEST_DOES_NOT_EXIST = "Nomenclature Request not found with id = ";
    private static final String MEDICAL_EQUIPMENT_ELEMENT = "asset-nomenclature-medical-equipment";
    private static final String REAL_PROPERTY_EQUIPMENT_ELEMENT = "asset-nomenclature";
    private static final String REQUESTOR = "requestor";
    private static final String UNABLE_TO_DETERMINE_DATA_REFERENCE_EVENT_TYPE = "Unable to determine Data Reference event type (Delete or Update)";

    @Inject
    private ModalityDao modalityDao;
    @Inject
    private NomenclatureDao nomenclatureDao;
    @Inject
    private NomenclatureRequestDao nomenclatureRequestDao;
    @Inject
    private ManufacturerDao manufacturerDao;
    @Inject
    private ManufacturerRequestDao manufacturerRequestDao;
    @Inject
    private SpecialtyDao specialtyDao;
    @Inject
    private RiskLevelDao riskLevelDao;
    @Inject
    private AccountabilityDao accountabilityDao;
    @Inject
    private FacilitySystemDao facilitySystemDao;
    @Inject
    private FacilitySubsystemDao facilitySubsystemDao;
    @Inject
    private AssemblyCategoryDao assemblyCategoryDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private VendorDao vendorDao;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private AssetConfigurationDao assetConfigDao;
    @Inject
    private FederalSupplyClassDao federalSupplyClassDao;
    @Inject
    private NomenclatureClassNameDao nomenclatureClassNameDao;
    @Inject
    private ManufacturerContactDao manufacturerContactDao;
    @Inject
    private ConsultantDao consultantDao;

    public FacilitySystem getFacilitySystemById(@NotNull String id) {
        return facilitySystemDao.findById(id);
    }

    public List<FacilitySystem> getAllActiveFacilitySystems() {
        return facilitySystemDao.getAllActiveFacilitySystems();
    }

    public FacilitySubsystem getFacilitySubsystemById(@NotNull String id) {
        return facilitySubsystemDao.findById(id);
    }

    public List<FacilitySubsystem> getFacilitySubsystemsForFacilitySystem(String facilitySystemCode) {
        return facilitySubsystemDao.getFacilitySubsystemForFacilitySystem(facilitySystemCode);
    }

    public AssemblyCategory getAssemblyCategoryById(@NotNull String id) {
        return assemblyCategoryDao.findById(id);
    }

    public List<AssemblyCategory> getAssemblyCategoriesForFacilitySubsystem(String facilitySubsystemCode) {
        return assemblyCategoryDao.getAssemblyCategoriesForFacilitySubsystem(facilitySubsystemCode);
    }

    public List<Nomenclature> getRealPropertyEquipmentNomenclatures() {
        return nomenclatureDao.getNomenclaturesByType(EAssetType.RPE.name());
    }

    public List<Nomenclature> getRealPropertyEquipmentNomenclaturesByNodes(List<String> nodeIds) {
        return nomenclatureDao.getNomenclaturesByTypeAndNodes(EAssetType.RPE.name(), nodeIds);
    }

    public List<Nomenclature> getMedicalEquipmentNomenclatures() {
        return nomenclatureDao.getNomenclaturesByType(EAssetType.MEDICAL_EQUIPMENT.name());
    }

    public SearchResult<Nomenclature> getMedicalEquipmentNomenclatures(SearchInput searchInput, String currentNodeAncestry) {
        searchHelper.includeHigherOrgsSearchCriteria(searchInput, getCurrentUser().currentOrgId, currentNodeAncestry);
        includeAssetTypeInSearchCriteria(searchInput, EAssetType.MEDICAL_EQUIPMENT);
        String searchCriteria = "ancestry:managedByNodeRef.ancestry,assetType:assetType";

        AggregateSearch<Nomenclature> aggregateSearch = new AggregateSearch<>();
        aggregateSearch.searchInput = searchInput;
        aggregateSearch.objectType = Nomenclature.class;
        aggregateSearch.limit = 1000;
        aggregateSearch.isPhraseUsedInTextSearch = true;
        aggregateSearch.searchFieldNames = List.of("nomenclatureText");
        aggregateSearch.sort = List.of("nomenclatureText:1");
        aggregateSearch.criteriaMap = searchHelper.getSearchCategoryMap(searchCriteria);

        return nomenclatureDao.getSearchResults(aggregateSearch);
    }

    public List<Nomenclature> getMedicalEquipmentNomenclaturesByNodes(List<String> nodeIds) {
        return nomenclatureDao.getNomenclaturesByTypeAndNodes(EAssetType.MEDICAL_EQUIPMENT.name(), nodeIds);
    }

    public void processModalityRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        ModalityRef modalityRef =
                jsonUtil.deserialize(dataReferenceUpdate.getObject(), ModalityRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedConsultantRecords = 0;
        int affectedRecords = 0;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
            affectedRecords = nomenclatureDao.deleteModalityRef(modalityRef);
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedConsultantRecords = consultantDao.updateModalityRef(modalityRef);
            affectedRecords = nomenclatureDao.updateModalityRef(modalityRef);
        } else {
            throw new ApplicationException(UNABLE_TO_DETERMINE_DATA_REFERENCE_EVENT_TYPE);
        }

        logger.info("Processed {} Consultant records for {} of modalityRef, id {}",
                affectedConsultantRecords, eDataReferenceEventType.displayText, modalityRef.getId());

        logger.info("Processed {} Nomenclature records for {} of modalityRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, modalityRef.getId());
    }

    public int updateUserProfileRef(UserProfileRef userProfileRef) {
        return consultantDao.updateUserProfileRef(userProfileRef);
    }

    public int deleteNomenclatureModalityRef(ModalityRef modalityRef) {
        return nomenclatureDao.deleteModalityRef(modalityRef);
    }

    public List<Nomenclature> getNomenclaturesForAssemblyCategory(String assemblyCategoryId) {
        return nomenclatureDao.getNomenclaturesForAssemblyCategory(assemblyCategoryId);
    }

    public List<Nomenclature> getNomenclaturesForAssemblyCategoryByNodes(String assemblyCategoryId, List<String> nodeIds) {
        return nomenclatureDao.getNomenclaturesForAssemblyCategoryByNodes(assemblyCategoryId, nodeIds);
    }

    public List<Nomenclature> getNomenclaturesByCode(String code, List<String> nodeIds) {
        return nomenclatureDao.getNomenclaturesByCode(code, nodeIds);
    }

    public List<NomenclatureForDropdown> getNomenclaturesForDropdown() {
        List<NomenclatureForDropdown> nomenclaturesForDropdown = new ArrayList<>();
        List<Nomenclature> nomenclatures = nomenclatureDao.getAllNomenclatures();

        for (Nomenclature nomenclature : nomenclatures) {
            NomenclatureForDropdown nomenForDropdown = new NomenclatureForDropdown();

            nomenForDropdown.id = nomenclature.getId();
            nomenForDropdown.nomenclatureCode = nomenclature.nomenclatureCode;
            nomenForDropdown.nomenclatureText = nomenclature.nomenclatureText;

            if (nomenclature.facilitySystemRef != null) {
                nomenForDropdown.facilitySystemCode = nomenclature.facilitySystemRef.code;
                nomenForDropdown.facilitySystemDescription = nomenclature.facilitySystemRef.description;
            }
            if (nomenclature.facilitySubsystemRef != null) {
                nomenForDropdown.facilitySubsystemCode = nomenclature.facilitySubsystemRef.code;
                nomenForDropdown.facilitySubsystemDescription = nomenclature.facilitySubsystemRef.description;
            }
            if (nomenclature.assemblyCategoryRef != null) {
                nomenForDropdown.assemblyCategoryCode = nomenclature.assemblyCategoryRef.code;
                nomenForDropdown.assemblyCategoryDescription = nomenclature.assemblyCategoryRef.description;
            }
            if (nomenclature.facilitySystemRef != null) {
                nomenclaturesForDropdown.add(nomenForDropdown);
            }
        }
        return nomenclaturesForDropdown;
    }

    public Nomenclature getNomenclatureById(@NotNull String id) {
        return nomenclatureDao.findById(id);
    }

    public void loadNomenclature(Nomenclature nomenclature) {
        Nomenclature persisted = nomenclatureDao.findById(nomenclature.getId());
        if (persisted == null) {
            nomenclatureDao.insert(nomenclature, false);
        } else {
            updateNomenclature(nomenclature);
        }
    }

    public void deleteNomenclature(String nomenclatureId) {
        Nomenclature nomenclature = nomenclatureDao.findById(nomenclatureId);
        if (nomenclature != null) {
            nomenclatureDao.delete(nomenclature);
        }
    }

    public Nomenclature updateNomenclature(Nomenclature nomenclature) {
        return nomenclatureDao.updateNomenclatureDetail(nomenclature);
    }

    public SearchResult<Consultant> aggregateSearchConsultant(SearchInput searchInput, List<String> elementsList) {
        SearchResult<Consultant> searchResult = new SearchResult<>();

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("consultantTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("consultantTextSearchFacetCategories"));

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("consultantTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("consultantTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("consultantTextSearchSortFields"));
        searchResult.limit = getSearchResultLimit();
        searchInput.searchCriteria.add(createSearchCriterionForAssetType(elementsList));

        List<Document> rtnDocs = consultantDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);

        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, Consultant.class, searchResult);

        return searchResult;
    }

    public SearchResult<Modality> aggregateSearchModality(SearchInput searchInput, List<String> elementsList) {
        SearchResult<Modality> searchResult = new SearchResult<>();

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("modalityTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("modalityTextSearchFacetCategories"));

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("modalityTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("modalityTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("modalityTextSearchSortFields"));
        searchResult.limit = getSearchResultLimit();
        searchInput.searchCriteria.add(createSearchCriterionForAssetType(elementsList));

        List<Document> rtnDocs = modalityDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);

        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, Modality.class, searchResult);

        return searchResult;
    }

    public List<Modality> getModalitiesByAgency(String agencyId) {
        return modalityDao.getModalitiesByAgency(agencyId);
    }

    public ModalityRef getModalityRefByNomenclatureId(@NotNull String nomenclatureId) {
        return nomenclatureDao.getModalityRefByNomenclatureId(nomenclatureId);
    }

    public SearchResult<Nomenclature> aggregateSearchNomenclature(SearchInput searchInput, List<String> elementsList) {
        SearchResult<Nomenclature> searchResult = new SearchResult<>();

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("nomenclatureTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("nomenclatureTextSearchFacetCategories"));

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("nomenclatureTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("nomenclatureTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("nomenclatureTextSearchSortFields"));
        searchResult.limit = getSearchResultLimit();
        searchInput.searchCriteria.add(createSearchCriterionForAssetType(elementsList));

        List<Document> rtnDocs = nomenclatureDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);

        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, Nomenclature.class, searchResult);

        return searchResult;
    }

    public NomenclatureRequest getNomenclatureRequestById(@NotNull String id) {
        NomenclatureRequest nomenclatureRequest = nomenclatureRequestDao.findById(id);
        if (nomenclatureRequest == null) {
            throw new ApplicationException(NOMENCLATURE_REQUEST_DOES_NOT_EXIST + id);
        }
        return nomenclatureRequest;
    }

    public ManufacturerRequest removeManufacturerRequestNote(String id, Note note) {
        return manufacturerRequestDao.removeManufacturerRequestNote(id, note);
    }

    public NomenclatureRequest removeNomenclatureRequestNote(String id, Note note) {
        return nomenclatureRequestDao.removeNomenclatureRequestNote(id, note);
    }

    public ManufacturerRequest saveManufacturerRequestNote(String id, Note note) {
        return manufacturerRequestDao.saveManufacturerRequestNote(id, note);
    }

    public NomenclatureRequest saveNomenclatureRequestNote(String id, Note note) {
        return nomenclatureRequestDao.saveNomenclatureRequestNote(id, note);
    }

    public NomenclatureRequest getNomenclatureRequestByCode(String code) {
        return nomenclatureRequestDao.findByCode(code);
    }

    public NomenclatureRequest getNomenclatureRequestByText(String text) {
        return nomenclatureRequestDao.findByText(text);
    }

    private UserProfileRef getCurrentUserProfileRef() {
        UserProfileRef userProfileRef = new UserProfileRef();
        userProfileRef.id = getCurrentUser().getId();
        userProfileRef.fullName = getCurrentUser().fullName;
        return userProfileRef;
    }

    public List<ManufacturerRequest> getAllHistoricalManufacturerRequests(String activeFilter) {
        CurrentUserBtRef currentUser = getCurrentUser();
        String id = currentUser.id;
        String currentOrgId = currentUser.currentOrgId;
        List<ManufacturerRequest> requestList;

        if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_REQUESTS.displayText)) {
            requestList = manufacturerRequestDao.getAllMyHistoricalManufacturerRequests(activeFilter, id);
        } else if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_ACTION_REQUIRED.displayText)) {
            requestList = new ArrayList<>();
        } else if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_ORG_REQUESTS.displayText)) {
            requestList = manufacturerRequestDao.getAllHistoricalManufacturerRequestsMyOrg(currentOrgId);
        } else {
            requestList = manufacturerRequestDao.getAllHistoricalManufacturerRequests();
        }

        return requestList;
    }

    public List<NomenclatureRequest> getAllHistoricalNomenclatureRequests(String activeFilter) {
        CurrentUserBtRef currentUser = getCurrentUser();
        String id = currentUser.id;
        String currentOrgId = currentUser.currentOrgId;
        List<NomenclatureRequest> requestList;

        if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_REQUESTS.displayText)) {
            requestList = nomenclatureRequestDao.getAllMyHistoricalNomenclatureRequests(activeFilter, id);
        } else if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_ACTION_REQUIRED.displayText)) {
            requestList = new ArrayList<>();
        } else if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_ORG_REQUESTS.displayText)) {
            requestList = nomenclatureRequestDao.getAllHistoricalNomenclatureRequestsMyOrg(currentOrgId);
        } else {
            requestList = nomenclatureRequestDao.getAllHistoricalNomenclatureRequests();
        }

        return requestList;
    }

    public List<ManufacturerRequest> getAllOutstandingManufacturerRequests(String activeFilter, String type) {
        CurrentUserBtRef currentUser = getCurrentUser();
        String id = currentUser.id;
        String currentOrgId = currentUser.currentOrgId;
        List<ManufacturerRequest> requestList = null;

        if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_REQUESTS.displayText)) {
            requestList = manufacturerRequestDao.getAllMyOutstandingManufacturerRequests(id);
        } else if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_ACTION_REQUIRED.displayText) && type.equalsIgnoreCase(REQUESTOR)) {
            requestList = manufacturerRequestDao.getManufacturerRequestsMyActionRequired(activeFilter, id, type, currentOrgId);
        } else if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_ORG_REQUESTS.displayText) && type.equalsIgnoreCase(REQUESTOR)) {
            requestList = manufacturerRequestDao.getAllOutstandingManufacturerRequestsMyOrg(currentOrgId);
        } else if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.ALL_REQUESTS.displayText)) {
            requestList = manufacturerRequestDao.getAllOutstandingManufacturerRequests();
        } else {
            requestList = manufacturerRequestDao.getAllOutstandingManufacturerRequestsByLevel(type);
        }

        return requestList;
    }

    public List<NomenclatureRequest> getAllOutstandingNomenclatureRequests(String activeFilter, String type) {
        CurrentUserBtRef currentUser = getCurrentUser();
        String id = currentUser.id;
        String currentOrgId = currentUser.currentOrgId;
        List<NomenclatureRequest> requestList = null;

        if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_REQUESTS.displayText)) {
            requestList = nomenclatureRequestDao.getAllMyOutstandingNomenclatureRequests(id);
        } else if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_ACTION_REQUIRED.displayText) && type.equalsIgnoreCase(REQUESTOR)) {
            requestList = nomenclatureRequestDao.getNomenclatureRequestsMyActionRequired(activeFilter, id, type, currentOrgId);
        } else if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_ORG_REQUESTS.displayText) && type.equalsIgnoreCase(REQUESTOR)) {
            requestList = nomenclatureRequestDao.getAllOutstandingNomenclatureRequestsMyOrg(currentOrgId);
        } else if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.ALL_REQUESTS.displayText)) {
            requestList = nomenclatureRequestDao.getAllOutstandingNomenclatureRequests();
        } else {
            requestList = nomenclatureRequestDao.getAllOutstandingNomenclatureRequestsByLevel(type);
        }

        return requestList;
    }

    public NomenclatureRequest updateNomenclatureRequest(NomenclatureRequest nomenclatureRequest) {
        return nomenclatureRequestDao.update(nomenclatureRequest);
    }

    public ManufacturerRequest rejectManufacturerRequest(@NotNull String id, String reason) {
        ManufacturerRequest manufacturerRequest = getManufacturerRequestById(id);
        if (StringUtil.isEmptyOrNull(reason)) {
            throw new ApplicationException("A reason must be provided");
        }
        manufacturerRequest.rejectReason = reason;
        manufacturerRequest.status = EClassificationRequestStatus.REJECTED;
        manufacturerRequest.reviewedBy = getCurrentUserProfileRef();
        manufacturerRequest.reviewedDateTime = new Date();
        return manufacturerRequestDao.update(manufacturerRequest);
    }

    public NomenclatureRequest rejectNomenclatureRequest(@NotNull String id, String reason) {
        NomenclatureRequest nomenclatureRequest = getNomenclatureRequestById(id);
        if (StringUtil.isEmptyOrNull(reason)) {
            throw new ApplicationException("A reason must be provided");
        }
        nomenclatureRequest.rejectReason = reason;
        nomenclatureRequest.status = EClassificationRequestStatus.REJECTED;
        nomenclatureRequest.reviewedBy = getCurrentUserProfileRef();
        nomenclatureRequest.reviewedDateTime = new Date();
        return nomenclatureRequestDao.update(nomenclatureRequest);
    }

    public List<ManufacturerRef> getManufacturerRefsExcludingCurrentRecord(@NotNull String id) {
        String organizationId = getCurrentUser().currentOrgId;
        List<Manufacturer> manufacturers = manufacturerDao.getManufacturersExcludingCurrentRecord(id, organizationId);
        return manufacturers.stream().map(Manufacturer::getRef).collect(Collectors.toList());
    }

    public List<ManufacturerRef> getAllManufacturerRefs(String organizationId) {
        List<Manufacturer> manufacturers = manufacturerDao.getAllManufacturersAtAgency(organizationId);
        return manufacturers.stream().map(Manufacturer::getRef).collect(Collectors.toList());
    }

    public Manufacturer getManufacturerById(@NotNull String id) {
        return manufacturerDao.findById(id);
    }

    public Manufacturer getManufacturerByManufacturerCode(String manufacturerCode) {
        return manufacturerDao.getManufacturerByManufacturerCode(manufacturerCode);
    }

    public Manufacturer getManufacturerByCageCode(String cageCode) {
        return manufacturerDao.getManufacturerByCageCode(cageCode);
    }

    public Manufacturer getManufacturerByDunsCode(String dunsCode) {
        return manufacturerDao.getManufacturerByDunsCode(dunsCode);
    }

    public ManufacturerRequest getManufacturerRequestByManufacturerCodeAndOrg(String dunsCode, String organizationId) {
        return manufacturerRequestDao.getManufacturerRequestByManufacturerCodeAndOrg(dunsCode, organizationId);
    }

    public ManufacturerRequest getManufacturerRequestByCageCodeAndOrg(String dunsCode, String organizationId) {
        return manufacturerRequestDao.getManufacturerRequestByCageCodeAndOrg(dunsCode, organizationId);
    }

    public ManufacturerRequest getManufacturerRequestByDunsCodeAndOrg(String dunsCode, String organizationId) {
        return manufacturerRequestDao.getManufacturerRequestByDunsCodeAndOrg(dunsCode, organizationId);
    }

    public SearchResult<Manufacturer> aggregateSearchManufacturer(SearchInput searchInput) {
        SearchResult<Manufacturer> searchResult = new SearchResult<>();

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("manufacturerTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("manufacturerTextSearchFacetCategories"));

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("manufacturerTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("manufacturerTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("manufacturerTextSearchSortFields"));
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));

        List<Document> returnDocuments = manufacturerDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, Manufacturer.class, searchResult);

        return searchResult;
    }

    public Manufacturer updateManufacturer(Manufacturer manufacturer) {
        return manufacturerDao.update(manufacturer);
    }

    public Manufacturer saveManufacturer(Manufacturer manufacturer) {
        return manufacturerDao.save(manufacturer);
    }

    public Manufacturer getManufacturerByNames(String name, String id) {
        return manufacturerDao.getManufacturerByNames(name, id);
    }

    public Manufacturer getManufacturerByNameCodeAndOrg(String name, String code, String organizationId) {
        return manufacturerDao.getManufacturerByNameCodeAndOrg(name, code, organizationId);
    }

    public Manufacturer getManufacturerByCageCodeAndOrg(String cageCode, String organizationId) {
        return manufacturerDao.getManufacturerByCageCodeAndOrg(cageCode, organizationId);
    }

    public Manufacturer getManufacturerByDunsCodeAndOrg(String dunsCode, String organizationId) {
        return manufacturerDao.getManufacturerByDunsCodeAndOrg(dunsCode, organizationId);
    }

    public ManufacturerRequest getManufacturerRequestById(@NotNull String id) {
        ManufacturerRequest manufacturerRequest = manufacturerRequestDao.findById(id);
        if (manufacturerRequest == null) {
            throw new ApplicationException(MANUFACTURER_REQUEST_DOES_NOT_EXIST + id);
        }
        return manufacturerRequest;
    }

    public ManufacturerRequest updateManufacturerRequest(ManufacturerRequest manufacturerRequest) {
        return manufacturerRequestDao.update(manufacturerRequest);
    }

    public void updateAssemblyCategoryRefsInNomenclatures(AssemblyCategoryRef assemblyCategoryRef) {
        int count = nomenclatureDao.updateAssemblyCategoryRefInNomenclature(assemblyCategoryRef);
        logger.info("Updated AssemblyCategoryRef {} in {} Nomenclatures.", assemblyCategoryRef.getId(), count);
    }

    public void updateFacilitySubsystemRefsInNomenclatures(FacilitySubsystemRef facilitySubsystemRef) {
        int count = nomenclatureDao.updateFacilitySubsystemRefInNomenclature(facilitySubsystemRef);
        logger.info("Updated FacilitySubsystemRef {} in {} Nomenclatures.", facilitySubsystemRef.getId(), count);
    }

    public void updateFacilitySystemRefInNomenclatures(FacilitySystemRef facilitySystemRef) {
        int count = nomenclatureDao.updateFacilitySystemRefInNomenclature(facilitySystemRef);
        logger.info("Updated FacilitySystemRef {} in {} Nomenclatures.", facilitySystemRef.getId(), count);
    }

    public void updateManufacturerRefs(ManufacturerRef manufacturerRef) {
        updatePreviousManufacturerRefInManufacturer(manufacturerRef);
        updateCurrentManufacturerRefInManufacturer(manufacturerRef);
    }

    private void updatePreviousManufacturerRefInManufacturer(ManufacturerRef manufacturerRef) {
        int count = manufacturerDao.updatePreviousManufacturerRef(manufacturerRef);
        logger.info("Updated previousManufacturerRef {} in {} Manufacturer.", manufacturerRef.getId(), count);
    }

    private void updateCurrentManufacturerRefInManufacturer(ManufacturerRef manufacturerRef) {
        int count = manufacturerDao.updateCurrentManufacturerRef(manufacturerRef);
        logger.info("Updated currentManufacturerRef {} in {} Manufacturer.", manufacturerRef.getId(), count);
    }

    public List<Specialty> getAllSpecialtyRecords() {
        return specialtyDao.getAllSpecialtyRecords();
    }

    public List<RiskLevel> getAllRiskLevelRecords() {
        return riskLevelDao.getAllRiskLevelRecords();
    }

    public List<Accountability> getAllAccountabilityRecords() {
        return accountabilityDao.getAllAccountabilityRecords();
    }

    public List<Vendor> getVendorList(String siteIdentifier) {
        return vendorDao.getVendorList(siteIdentifier);
    }

    public FacilitySystem updateFacilitySystem(FacilitySystem facilitySystem) {
        return facilitySystemDao.update(facilitySystem);
    }

    public FacilitySubsystem updateFacilitySubsystem(FacilitySubsystem facilitySubsystem) {
        return facilitySubsystemDao.update(facilitySubsystem);
    }

    public ClassificationRequestDashboardInfo getClassificationRequestDashboardStats() {
        ClassificationRequestDashboardInfo dashboardInfo = new ClassificationRequestDashboardInfo();
        dashboardInfo.submittedForReviewNomenclatureRequests = nomenclatureRequestDao.getCountsByState(EClassificationRequestStatus.SUBMITTED_FOR_REVIEW);
        dashboardInfo.acceptedNomenclatureRequests = nomenclatureRequestDao.getCountsByState(EClassificationRequestStatus.ACCEPTED);
        dashboardInfo.declinedNomenclatureRequests = nomenclatureRequestDao.getCountsByState(EClassificationRequestStatus.REJECTED);

        dashboardInfo.submittedForReviewManufacturerRequests = manufacturerRequestDao.getCountsByState(EClassificationRequestStatus.SUBMITTED_FOR_REVIEW);
        dashboardInfo.acceptedManufacturerRequests = manufacturerRequestDao.getCountsByState(EClassificationRequestStatus.ACCEPTED);
        dashboardInfo.declinedManufacturerRequests = manufacturerRequestDao.getCountsByState(EClassificationRequestStatus.REJECTED);
        return dashboardInfo;
    }

    public ManufacturerRequest cancelManufacturerRequest(@NotNull String id, String reason) {
        ManufacturerRequest manufacturerRequest = getManufacturerRequestById(id);
        manufacturerRequest.cancelReason = reason;
        manufacturerRequest.status = EClassificationRequestStatus.CANCELLED;
        manufacturerRequest.updatedBy = getCurrentUserProfileRef().fullName;
        manufacturerRequest.updatedDateTime = new Date();
        return manufacturerRequestDao.update(manufacturerRequest);
    }

    public NomenclatureRequest cancelNomenclatureRequest(@NotNull String id, String reason) {
        NomenclatureRequest nomenclatureRequest = getNomenclatureRequestById(id);
        nomenclatureRequest.cancelReason = reason;
        nomenclatureRequest.status = EClassificationRequestStatus.CANCELLED;
        nomenclatureRequest.updatedBy = getCurrentUserProfileRef().fullName;
        nomenclatureRequest.updatedDateTime = new Date();
        return nomenclatureRequestDao.update(nomenclatureRequest);
    }

    public NomenclatureRequest reworkNomenclatureRequest(@NotNull String id, @NotNull String reason) {
        NomenclatureRequest nomenclatureRequest = getNomenclatureRequestById(id);
        nomenclatureRequest.status = EClassificationRequestStatus.REWORK;
        nomenclatureRequest.updatedBy = getCurrentUser().fullName;
        nomenclatureRequest.updatedDateTime = new Date();

        Note note = createRequestReworkNote(reason);
        nomenclatureRequest.notes.add(note);

        return nomenclatureRequestDao.update(nomenclatureRequest);
    }

    public ManufacturerRequest reworkManufacturerRequest(@NotNull String id, @NotNull String reason) {
        ManufacturerRequest manufacturerRequest = getManufacturerRequestById(id);
        manufacturerRequest.status = EClassificationRequestStatus.REWORK;
        manufacturerRequest.updatedBy = getCurrentUser().fullName;
        manufacturerRequest.updatedDateTime = new Date();

        Note note = createRequestReworkNote(reason);
        manufacturerRequest.notes.add(note);

        return manufacturerRequestDao.update(manufacturerRequest);
    }

    public ManufacturerRequest submitManufacturerRequestForReview(@NotNull ManufacturerRequest manufacturerRequest) {
        return manufacturerRequestDao.save(manufacturerRequest);
    }

    public NomenclatureRequest submitNomenclatureRequestForReview(NomenclatureRequest nomenclatureRequest) {
        return nomenclatureRequestDao.save(nomenclatureRequest);
    }

    public ManufacturerRequest saveManufacturerRequestComment(@NotNull String id, @NotNull String serviceOrgId, String comment) {
        ManufacturerRequest manufacturerRequest = getManufacturerRequestById(id);
        return manufacturerRequest;
    }

    public ManufacturerRequest deleteManufacturerRequestComment(@NotNull String id, @NotNull String serviceOrgId, String commentId) {
        ManufacturerRequest manufacturerRequest = getManufacturerRequestById(id);
        return manufacturerRequest;
    }

    public NomenclatureRequest saveNomenclatureRequestComment(@NotNull String id, @NotNull String serviceOrgId, String comment) {
        NomenclatureRequest nomenclatureRequest = getNomenclatureRequestById(id);
        return nomenclatureRequest;
    }

    public NomenclatureRequest deleteNomenclatureRequestComment(@NotNull String id, @NotNull String serviceOrgId, String commentId) {
        NomenclatureRequest nomenclatureRequest = getNomenclatureRequestById(id);
        return nomenclatureRequest;
    }

    String getUserFirstName(String fullName) {
        String[] split = fullName.trim().split(",");
        String firstName = " ";
        if (split.length > 0) {
            firstName = split[1].trim();
        }
        return firstName;
    }

    String getUserLastName(String fullName) {
        String[] split = fullName.trim().split(",");
        String lastName = " ";
        if (split.length > 0) {
            lastName = split[0].trim();
        }
        return lastName;
    }

    private String getConfigValue(String name) {
        Configuration config = assetConfigDao.getConfigProperty(name);
        if (config != null) {
            return config.value;
        } else {
            return null;
        }
    }

    private SearchCriterion createSearchCriterionForAssetType(List<String> elementsList) {
        SearchCriterion searchCriterion = new SearchCriterion();
        searchCriterion.propName = "type";
        searchCriterion.method = SearchCriterion.SEARCH_METHOD_IN;
        List<String> assetTypes = new ArrayList<>();

        for (String element : elementsList) {
            if (element.equalsIgnoreCase(REAL_PROPERTY_EQUIPMENT_ELEMENT)) {
                assetTypes.add(EAssetType.RPE.name());
            }

            if (element.equalsIgnoreCase(MEDICAL_EQUIPMENT_ELEMENT)) {
                assetTypes.add(EAssetType.MEDICAL_EQUIPMENT.name());
            }
        }

        searchCriterion.propValues = assetTypes.toArray();
        return searchCriterion;
    }

    private SearchCriterion createSearchCriterionForAssetType() {
        SearchCriterion searchCriterion = new SearchCriterion();
        searchCriterion.propName = "type";
        searchCriterion.method = SearchCriterion.SEARCH_METHOD_IN;
        List<String> assetTypes = new ArrayList<>();

        assetTypes.add(EAssetType.MEDICAL_EQUIPMENT.name());
        searchCriterion.propValues = assetTypes.toArray();
        return searchCriterion;
    }

    public Nomenclature getNomenclatureByCodeAndType(String code, String type) {
        return nomenclatureDao.getNomenclatureByCodeAndType(code, type);
    }

    public List<Nomenclature> getNomenclaturesByOrgIds(List<String> organizationIds) {
        return nomenclatureDao.getNomenclaturesByOrgIds(organizationIds);
    }

    public List<Nomenclature> getAllNomenclatures() {
        return nomenclatureDao.getAllNomenclatures();
    }

    public Nomenclature getNomenclatureByCodeTypeAndOrg(String code, String type, String organizationId) {
        return nomenclatureDao.getNomenclatureByCodeTypeAndOrg(code, type, organizationId);
    }

    public Nomenclature getNomenclatureByCodeTypeAndOrg(String code, String type, OrganizationRef org) {
        return nomenclatureDao.getNomenclatureByCodeTypeAndOrg(code, type, org);
    }

    public NomenclatureRef getNomenclatureRefByTextAndOrg(String text, String organizationId) {
        NomenclatureRef ref = null;
        Nomenclature nomenclature = findNomenclatureByTextAndOrg(text, organizationId);
        if (nomenclature != null) {
            ref = nomenclature.getRef();
        }
        return ref;
    }

    public Nomenclature saveNomenclature(Nomenclature nomenclature) {
        return nomenclatureDao.save(nomenclature);
    }

    public List<FederalSupplyClassRef> getFederalSupplyClass() {
        return federalSupplyClassDao.findAll().stream().map(FederalSupplyClass::getRef).collect(Collectors.toList());
    }

    public List<NomenclatureClassNameRef> getNomenclatureClassNames(List<String> nodeIds) {
        return nomenclatureClassNameDao.getNomenclatureClassNames(nodeIds)
                .stream().map(NomenclatureClassName::getRef).collect(Collectors.toList());
    }

    public Nomenclature setNomenclatureIsActive(String id, boolean isActive) {
        return nomenclatureDao.setNomenclatureIsActive(id, isActive, getCurrentUser().fullName);
    }

    public Manufacturer setManufacturerIsActive(String id, boolean isActive) {
        return manufacturerDao.setManufacturerIsActive(id, isActive, getCurrentUser().fullName);
    }

    private Nomenclature findNomenclatureByTextAndOrg(String text, String organizationId) {
        return nomenclatureDao.findByTextAndOrg(text, organizationId);
    }

    public ManufacturerContact saveManufacturerContact(ManufacturerContact contact) {
        ManufacturerContact persistedContact;
        if (StringUtil.isEmptyOrNull(contact.getId())) {
            validateManufacturerContactNotes(contact);
            persistedContact = manufacturerContactDao.save(contact);
        } else {
            persistedContact = manufacturerContactDao.saveManufacturerContactDetails(contact);
        }
        return persistedContact;
    }

    private void validateManufacturerContactNotes(ManufacturerContact contact) {
        for (Note note : contact.notes) {
            if (StringUtil.isEmptyOrNull(note.noteId)) {
                note.noteId = stringUtil.getUUID();
            }
        }
    }

    public List<ManufacturerContact> getManufacturerContacts(String manufacturerId, String siteId) {
        return manufacturerContactDao.getManufacturerContacts(manufacturerId, siteId);
    }

    public boolean removeManufacturerContact(String manufacturerContactId) {
        manufacturerContactDao.deleteById(manufacturerContactId);
        return true;
    }

    public ManufacturerContact saveManufacturerContactNote(String id, Note note) {
        return manufacturerContactDao.saveNote(id, note);
    }

    public ManufacturerContact removeManufacturerContactNote(String id, Note note) {
        return manufacturerContactDao.removeNote(id, note);
    }

    private Note createRequestReworkNote(String reason) {
        Note note = new Note();
        note.noteId = UUID.randomUUID().toString();
        note.dateCreated = new Date();
        String userName = getCurrentUser().fullName;
        String[] parts = userName.split(",");
        note.firstName = (parts.length > 1) ? parts[1].trim() : null;
        note.lastName = (parts.length > 0) ? parts[0].trim() : null;
        note.noteText = reason;
        note.userId = getCurrentUser().getId();
        return note;
    }

    public Modality getModalityById(String id) {
        return modalityDao.findById(id);
    }

    public Modality getModalityByNameAndOrg(String name, String orgId) {
        return modalityDao.findByNameAndOrg(name, orgId);
    }

    public Modality createModality(ModalityDTO modalityDTO) {
        Modality modality = modalityDao.insert(modalityDTO.modality);
        if (!ListUtil.isEmpty(modalityDTO.nomenclatureIds)) {
            nomenclatureDao.setModalityRef(modalityDTO.nomenclatureIds, modality.getRef());
        }
        if (!ListUtil.isEmpty(modalityDTO.consultantIds)) {
            consultantDao.addModalityRef(modalityDTO.consultantIds, modality.getRef());
        }
        return modality;
    }

    public Modality saveModality(ModalityDTO modalityDTO) {
        Modality modality = modalityDao.save(modalityDTO.modality);
        List<String> existingNomenclatures = nomenclatureDao.getNomenclaturesByModality(modalityDTO.modality.getId()).stream().map(PersistedEntity::getId).collect(Collectors.toList());
        List<String> existingConsultants = consultantDao.getAllConsultantsByModality(modalityDTO.modality.getId()).stream().map(PersistedEntity::getId).collect(Collectors.toList());

        // Clear out previous nomenclatures
        if (!ListUtil.isEmpty(existingNomenclatures)) {
            nomenclatureDao.setModalityRef(existingNomenclatures, null);
        }
        // Set modalityRef for new nomenclatures
        if (!ListUtil.isEmpty(modalityDTO.nomenclatureIds)) {
            nomenclatureDao.setModalityRef(modalityDTO.nomenclatureIds, modality.getRef());
        }

        // Clear out from previous consultants
        if (!ListUtil.isEmpty(existingConsultants)) {
            consultantDao.removeModalityRef(existingConsultants, modality.getRef());
        }

        // Set modalityRef for new consultants
        if (!ListUtil.isEmpty(modalityDTO.consultantIds)) {
            consultantDao.addModalityRef(modalityDTO.consultantIds, modality.getRef());
        }
        return modality;
    }

    public List<Nomenclature> getNomenclaturesWithoutModality(List<String> nodeIds) {
        return nomenclatureDao.getNomenclaturesWithoutModality(nodeIds);
    }

    public List<Nomenclature> getNomenclaturesByModality(String modalityId) {
        return nomenclatureDao.getNomenclaturesByModality(modalityId);
    }

    public Modality setModalityIsActive(String id, boolean isActive) {
        return modalityDao.setModalityIsActive(id, isActive, getCurrentUser().fullName);
    }

    public List<Consultant> getActiveConsultantsByModality(String modalityId) {
        return consultantDao.getActiveConsultantsByModality(modalityId);
    }

    public List<Consultant> getAllConsultantsByModality(String modalityId) {
        return consultantDao.getAllConsultantsByModality(modalityId);
    }

    public Consultant getConsultantById(String id) {
        return consultantDao.findById(id);
    }

    public List<Consultant> getAllActiveConsultantsByOrg(String orgId) {
        return consultantDao.getAllActiveConsultantsByOrg(orgId);
    }

    public List<Consultant> getAllConsultantsByOrg(String orgId) {
        return consultantDao.getAllConsultantsByOrg(orgId);
    }

    public Consultant createConsultant(Consultant consultant) {
        return consultantDao.insert(consultant);
    }

    public Consultant saveConsultant(Consultant consultant) {
        return consultantDao.update(consultant);
    }

    public Consultant getConsultantByProfileIdAndOrg(String userProfileId, String orgId) {
        return consultantDao.findByUserIdAndOrg(userProfileId, orgId);
    }

    public Boolean getHasConsultantsByModalityAndOrg(String modalityId, String orgId) {
        return consultantDao.getHasConsultantsByModalityAndOrg(modalityId, orgId);
    }

    public Consultant setConsultantIsActive(String id, boolean isActive) {
        return consultantDao.setConsultantIsActive(id, isActive);
    }

    public int deleteConsultantModalityRef(ModalityRef modalityRef) {
        return consultantDao.removeModalityRef(modalityRef);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        switch (refObjectName) {
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = assemblyCategoryDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} AssemblyCategory(ies)", refObjectName, id, count);

                count = consultantDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} Consultant(ies)", refObjectName, id, count);

                count = facilitySubsystemDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} FacilitySubsystem(s)", refObjectName, id, count);

                count = facilitySystemDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} FacilitySystem(s)", refObjectName, id, count);

                count = manufacturerDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} Manufacturer(s)", refObjectName, id, count);

                count = manufacturerContactDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} ManufacturerContact(s)", refObjectName, id, count);

                count = manufacturerRequestDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} ManufacturerRequest(s)", refObjectName, id, count);

                count = modalityDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} Modality(ies)", refObjectName, id, count);

                count = nomenclatureDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} Nomenclature(s)", refObjectName, id, count);

                count = nomenclatureClassNameDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} NomenclatureClassName(s)", refObjectName, id, count);

                count = nomenclatureRequestDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} NomenclatureRequest(s)", refObjectName, id, count);

                break;
            case "UserProfileRef":
                UserProfileRef userProfileRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), UserProfileRef.class);
                id = userProfileRef.getId();
                count = consultantDao.updateUserProfileRef(userProfileRef);
                logger.info("Updated {} {} in {} Consultant(ies)", refObjectName, id, count);
                break;
            default:
                logger.warn("no {} case found for switch to update data reference", refObjectName);
                break;
        }
    }
}
