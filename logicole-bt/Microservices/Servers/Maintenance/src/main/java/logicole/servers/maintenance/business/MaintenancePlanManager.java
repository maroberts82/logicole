package logicole.servers.maintenance.business;

import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.plan.EMaintenanceIntervalType;
import logicole.common.datamodels.maintenance.plan.MaintenanceInterval;
import logicole.common.datamodels.maintenance.plan.MaintenancePlan;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanUpdateWrapper;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.maintenance.procedure.MedicalEquipmentMaintenanceProcedureSummary;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.maintenance.business.validator.MaintenancePlanValidator;
import logicole.servers.maintenance.dao.MaintenanceConfigurationDao;
import logicole.servers.maintenance.dao.MaintenancePlanDao;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@ApplicationScoped
public class MaintenancePlanManager extends BaseManager {

    @Inject
    private SearchHelper searchHelper;
    @Inject
    private MaintenanceConfigurationDao maintenanceConfigurationDao;
    @Inject
    private MaintenancePlanDao maintenancePlanDao;
    @Inject
    private MaintenancePlanValidator maintenancePlanValidator;

    private static final Integer AGENCY_LEVEL = 100;

    public MaintenancePlan findById(String id) {
        MaintenancePlan maintenancePlan = maintenancePlanDao.findById(id);

        if (maintenancePlan == null) {
            throw new ApplicationException("Maintenance Plan not found");
        }

        maintenancePlan.localProcedureSummary = getLocalProcedure(maintenancePlan);
        return maintenancePlan;
    }

    private MedicalEquipmentMaintenanceProcedureSummary getLocalProcedure(MaintenancePlan maintenancePlan) {
        MedicalEquipmentMaintenanceProcedureSummary localProcedure = null;

        if (maintenancePlan.localProcedureSummaries == null) {
            maintenancePlan.localProcedureSummaries = new ArrayList<>();
        }

        if (!maintenancePlan.localProcedureSummaries.isEmpty()) {
            localProcedure = maintenancePlan.localProcedureSummaries.stream()
                    .filter(Objects::nonNull)
                    .filter(localProcedureSummary -> localProcedureSummary.managedByNodeId != null
                            && getCurrentUser().currentOrgId.equals(localProcedureSummary.managedByNodeId))
                    .findFirst()
                    .orElse(null);
        }

        return localProcedure;
    }

    private void setLocalProcedure(MaintenancePlan maintenancePlan, MedicalEquipmentMaintenanceProcedureSummary localProcedureSummary) {
        maintenancePlan.localProcedureSummaries.removeIf(localProcedure -> getCurrentUser().currentOrgId.equals(localProcedure.managedByNodeId));

        if (localProcedureSummary != null) {
            maintenancePlan.localProcedureSummaries.add(localProcedureSummary);
        }
    }

    public MaintenancePlan createMaintenancePlan(MaintenancePlan maintenancePlan) {
        maintenancePlanValidator.validate(maintenancePlan);
        maintenancePlanValidator.validateMaintenancePlanNotDuplicate(maintenancePlan);
        maintenancePlan.createdByUserProfileRef = getCurrentUserRef();
        maintenancePlan.revisedByUserProfileRef = getCurrentUserRef();
        maintenancePlan.localProcedureSummaries = new ArrayList<>();
        setLocalProcedure(maintenancePlan, maintenancePlan.localProcedureSummary);
        MaintenancePlan persistedPlan = maintenancePlanDao.insert(maintenancePlan);
        // Setting the localProcedureSummary here allows for the gateway to make the Plan associations on the Procedure
        persistedPlan.localProcedureSummary = maintenancePlan.localProcedureSummary;
        return persistedPlan;
    }

    public MaintenancePlan cloneMaintenancePlan(String id, Integer level) {
        MaintenancePlan originalMaintenancePlan = maintenancePlanDao.findById(id);
        return copyMaintenancePlanFields(originalMaintenancePlan, level);
    }

    private MaintenancePlan copyMaintenancePlanFields(MaintenancePlan fromMaintenancePlan, Integer level) {
        MaintenancePlan maintenancePlan = new MaintenancePlan();
        maintenancePlan.nomenclatureRef = fromMaintenancePlan.nomenclatureRef;
        maintenancePlan.assetRef = fromMaintenancePlan.assetRef;
        maintenancePlan.maintenanceResponsibility = fromMaintenancePlan.maintenanceResponsibility;
        maintenancePlan.procedureSummary = fromMaintenancePlan.procedureSummary;

        if (!AGENCY_LEVEL.equals(level)) {
            maintenancePlan.localProcedureSummaries = fromMaintenancePlan.localProcedureSummaries;
        }else {
            maintenancePlan.isAgencyLevel = true;
        }

        maintenancePlan.maintenanceIntervals = fromMaintenancePlan.maintenanceIntervals;
        maintenancePlan.itemRef = fromMaintenancePlan.itemRef;
        return maintenancePlan;
    }

    public MaintenancePlanUpdateWrapper updateMaintenancePlanDetail(MaintenancePlan maintenancePlan) {
        maintenancePlanValidator.validate(maintenancePlan);
        maintenancePlanValidator.validateCanBeEdited(maintenancePlan, getCurrentUser());

        MaintenancePlan persistedPlan = findById(maintenancePlan.getId());
        MedicalEquipmentMaintenanceProcedureSummary oldLocalProcedure = persistedPlan.localProcedureSummary;
        MedicalEquipmentMaintenanceProcedureSummary oldProcedure = persistedPlan.procedureSummary;

        boolean isLocalProcedureChanged = isChangeToProcedure(oldLocalProcedure, maintenancePlan.localProcedureSummary);
        boolean isProcedureChanged = isChangeToProcedure(oldProcedure, maintenancePlan.procedureSummary);

        persistedPlan.maintenanceResponsibility = maintenancePlan.maintenanceResponsibility;
        persistedPlan.maintenanceIntervals = maintenancePlan.maintenanceIntervals;
        persistedPlan.revisedByUserProfileRef = getCurrentUserRef();
        persistedPlan.procedureSummary = maintenancePlan.procedureSummary;
        setLocalProcedure(persistedPlan, maintenancePlan.localProcedureSummary);

        MaintenancePlanUpdateWrapper maintenancePlanUpdate = new MaintenancePlanUpdateWrapper(maintenancePlanDao.update(persistedPlan));
        maintenancePlanUpdate.maintenancePlan.localProcedureSummary = getLocalProcedure(maintenancePlanUpdate.maintenancePlan);
        maintenancePlanUpdate.isLocalProcedureChanged = isLocalProcedureChanged;
        maintenancePlanUpdate.oldLocalProcedure = oldLocalProcedure;
        maintenancePlanUpdate.isProcedureChanged = isProcedureChanged;
        maintenancePlanUpdate.oldProcedure = oldProcedure;
        return maintenancePlanUpdate;
    }

    public MaintenancePlanUpdateWrapper updateSiteProcedureForAgencyPlan(MaintenancePlan maintenancePlan, String ancestry) {
        maintenancePlanValidator.validateProcedures(maintenancePlan, getCurrentUser(), ancestry);
        MaintenancePlan persistedPlan = findById(maintenancePlan.getId());

        MedicalEquipmentMaintenanceProcedureSummary oldLocalProcedure = persistedPlan.localProcedureSummary;
        boolean isLocalProcedureChanged = isChangeToProcedure(oldLocalProcedure, maintenancePlan.localProcedureSummary);
        setLocalProcedure(persistedPlan, maintenancePlan.localProcedureSummary);

        MaintenancePlanUpdateWrapper maintenancePlanUpdate = new MaintenancePlanUpdateWrapper(maintenancePlanDao.update(persistedPlan));
        maintenancePlanUpdate.maintenancePlan.localProcedureSummary = getLocalProcedure(maintenancePlanUpdate.maintenancePlan);
        maintenancePlanUpdate.isLocalProcedureChanged = isLocalProcedureChanged;
        maintenancePlanUpdate.oldLocalProcedure = oldLocalProcedure;
        return maintenancePlanUpdate;
    }

    private boolean isChangeToProcedure(MedicalEquipmentMaintenanceProcedureSummary oldProcSummary,
                                        MedicalEquipmentMaintenanceProcedureSummary newProcSummary) {
        return (oldProcSummary != null || newProcSummary != null) &&
                (oldProcSummary == null || newProcSummary == null || !oldProcSummary.id.equals(newProcSummary.id));
    }

    private UserProfileRef getCurrentUserRef() {
        UserProfileRef userProfileRef = new UserProfileRef();
        userProfileRef.fullName = getCurrentUser().fullName;
        userProfileRef.id = getCurrentUser().id;
        return userProfileRef;
    }

    public SearchResult<MaintenancePlan> getMaintenancePlanSearchResults(SearchInput searchInput, String ancestry, Integer level) {
        SearchResult<MaintenancePlan> searchResult = new SearchResult<>();

        if (AGENCY_LEVEL.equals(level)) {
            searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);
        } else {
            searchHelper.includeHigherOrgsSearchCriteria(searchInput, getCurrentUser().currentOrgId, ancestry);
        }

        if (searchInput.searchCriteria == null) {
            searchInput.searchCriteria = new ArrayList<>();
        }

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("maintenancePlanSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("maintenancePlanSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("maintenancePlanSearchTextFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("maintenancePlanSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("maintenancePlanSearchSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("maintenancePlanSearchResultLimit"));
        List<Document> returnDocuments = maintenancePlanDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, MaintenancePlan.class, searchResult);

        return searchResult;
    }

    private String getConfigValue(String name) {
        Configuration config = maintenanceConfigurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public List<MaintenanceInterval> getMaintenanceIntervals() {
        List<MaintenanceInterval> maintenanceIntervals = new ArrayList<>();

        for (EMaintenanceIntervalType intervalType : EMaintenanceIntervalType.values()) {
            if (!isMaintenanceIntervalOnPlan(intervalType, maintenanceIntervals)) {
                MaintenanceInterval newMaintenanceInterval = new MaintenanceInterval();
                newMaintenanceInterval.intervalType = intervalType;
                maintenanceIntervals.add(newMaintenanceInterval);
            }
        }

        return maintenanceIntervals;
    }

    private boolean isMaintenanceIntervalOnPlan(EMaintenanceIntervalType intervalType, List<MaintenanceInterval> maintenanceIntervals) {
        boolean maintenanceIntervalOnPlan = false;

        if (maintenanceIntervals != null && !maintenanceIntervals.isEmpty()) {
            Optional<MaintenanceInterval> maintenanceInterval = maintenanceIntervals.stream().filter(Objects::nonNull)
                    .filter(interval -> intervalType.equals(interval.intervalType)).findFirst();
            maintenanceIntervalOnPlan = maintenanceInterval.isPresent();
        }

        return maintenanceIntervalOnPlan;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int recsUpdated = 0;
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "NomenclatureRef":
                recsUpdated = processNomenclatureRefUpdate(dataReferenceUpdate);
                break;
            case "AssetRef":
                recsUpdated = processAssetRefUpdate(dataReferenceUpdate);
                break;
            case "OrganizationRef":
                recsUpdated = processOrganizationRefUpdate(dataReferenceUpdate);
                break;
            case "ItemRef":
                recsUpdated = processItemRefUpdate(dataReferenceUpdate);
                break;
            case "UserProfileRef":
                recsUpdated = processUserProfileRefUpdate(dataReferenceUpdate);
                break;
            default:
                logger.warn(String.format("Invalid DataReferenceUpdate object type specified (%s)", dataReferenceUpdate.getRefObjectName()));
        }
        logger.info("Processed {} data reference updates in MaintenancePlan for Ref type {}",
                recsUpdated, dataReferenceUpdate.getRefObjectName());
    }

    private int processNomenclatureRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        NomenclatureRef nomenclatureRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), NomenclatureRef.class);
        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            throw new ApplicationException("Not valid to delete a NomenclatureRef");
        }
        return maintenancePlanDao.updateNomenclatureRef(nomenclatureRef);
    }

    private int processAssetRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        AssetRef assetRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), AssetRef.class);
        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            return maintenancePlanDao.deleteAssetRef(assetRef);
        } else {
            return maintenancePlanDao.updateAssetRef(assetRef);
        }
    }

    private int processOrganizationRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            throw new ApplicationException("Not valid to delete an OrganizationRef");
        }
        return maintenancePlanDao.updateManagedByOrgRef(organizationRef);
    }

    private int processItemRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        ItemRef itemRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), ItemRef.class);
        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            throw new ApplicationException("Not valid to delete an ItemRef");
        }
        return maintenancePlanDao.updateItemRef(itemRef);
    }

    private int processUserProfileRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        UserProfileRef userProfileRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), UserProfileRef.class);
        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            throw new ApplicationException("Not valid to delete a UserRef");
        }
        int totalUpdates = 0;
        totalUpdates += maintenancePlanDao.updateCreatedByUserProfileRef(userProfileRef);
        totalUpdates += maintenancePlanDao.updateRevisedByUserProfileRef(userProfileRef);
        return totalUpdates;
    }

    public MaintenancePlan deleteById(String id) {
        MaintenancePlan maintenancePlan = maintenancePlanDao.findById(id);
        maintenancePlanValidator.validateCanBeDeleted(maintenancePlan, getCurrentUser());
        maintenancePlanDao.deleteById(id);
        return maintenancePlan;
    }

    public List<MaintenancePlan> getMaintenancePlansForMaintenanceProcedure(String id) {
        return maintenancePlanDao.getMaintenancePlansForMaintenanceProcedure(id);
    }

    public void updateMaintenanceProcedureReferences(MaintenanceProcedure maintenanceProcedure) {
        maintenancePlanDao.updateLocalProcedureVersion(maintenanceProcedure);
        maintenancePlanDao.updateProcedureVersion(maintenanceProcedure);
    }
}
