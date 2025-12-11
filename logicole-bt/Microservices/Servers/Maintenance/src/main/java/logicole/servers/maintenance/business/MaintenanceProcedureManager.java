package logicole.servers.maintenance.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.catalog.CatalogRef;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.*;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanRef;
import logicole.common.datamodels.maintenance.procedure.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.maintenance.business.validator.GenericPartValidator;
import logicole.servers.maintenance.business.validator.MaintenanceProcedureValidator;
import logicole.servers.maintenance.business.validator.MiscellaneousSupplyValidator;
import logicole.servers.maintenance.business.validator.TestEquipmentSpecialToolValidator;
import logicole.servers.maintenance.dao.*;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
public class MaintenanceProcedureManager extends BaseManager {

    @Inject
    private MaintenanceProcedureDao maintenanceProcedureDao;
    @Inject
    private GenericPartDao genericPartDao;
    @Inject
    private MaintenanceProcedureValidator maintenanceProcedureValidator;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private MaintenanceConfigurationDao maintenanceConfigurationDao;
    @Inject
    private GenericPartValidator genericPartValidator;
    @Inject
    private TestEquipmentSpecialToolDao testEquipmentSpecialToolDao;
    @Inject
    private MiscellaneousSupplyDao miscellaneousSupplyDao;
    @Inject
    private MiscellaneousSupplyValidator miscellaneousSupplyValidator;
    @Inject
    private SpecialCharacterDao specialCharacterDao;
    @Inject
    private TestEquipmentSpecialToolValidator testEquipmentSpecialToolValidator;

    private static final String MEDICAL_MAINTENANCE_PROCEDURE_CENTRAL_PREFIX = "C";
    private static final String MEDICAL_MAINTENANCE_PROCEDURE_LOCAL_PREFIX = "L";
    private static final Integer AGENCY_LEVEL = 100;
    private static final String CALIBRATION = "calibration";
    private static final String TASKS_EXIST = "tasksExist";
    private static final String TASK_TYPE_FILTER = "taskTypeFilter";
    private static final String MISC_SUPPLY_REF_ORG_ID = "miscellaneousSupplies.miscellaneousSupplyRef.managedByNodeRef.id";
    private static final String MISC_SUPPLY_REF_ORG = "miscellaneousSupplies.$[element].miscellaneousSupplyRef.managedByNodeRef";
    private static final String MISC_SUPPLY_REF_ORG_ELEMENT = "element.miscellaneousSupplyRef.managedByNodeRef.id";
    private static final String TEST_EQUIP_SPECIAL_TOOLS_REF_ORG_ID = "testEquipmentSpecialTools.testEquipmentSpecialToolRef.managedByNodeRef.id";
    private static final String TEST_EQUIP_SPECIAL_TOOLS_REF_ORG = "testEquipmentSpecialTools.$[element].testEquipmentSpecialToolRef.managedByNodeRef";
    private static final String TEST_EQUIP_SPECIAL_TOOLS_REF_ORG_ELEMENT = "element.testEquipmentSpecialToolRef.managedByNodeRef.id";

    public MaintenanceProcedure createMaintenanceProcedureDraft(MaintenanceProcedure maintenanceProcedure) {
        if (EMaintenanceDomain.MEDICAL_EQUIPMENT.equals(maintenanceProcedure.maintenanceProcedureDomain)) {
            maintenanceProcedure.procedureIdentifier = generateNewDraftMaintenanceProcedureIdentifier(maintenanceProcedure.isAgencyLevel);
            maintenanceProcedure.isActive = true;
            maintenanceProcedure.isDraft = true;
            maintenanceProcedure.versionNumber = 1;
            maintenanceProcedure.author = getCurrentUser().fullName;
            maintenanceProcedureValidator.validateMaintenanceProcedureDraft(maintenanceProcedure);
        }
        return maintenanceProcedureDao.insert(maintenanceProcedure);
    }

    private String generateNewDraftMaintenanceProcedureIdentifier(boolean isAgencyLevel) {
        String prefix = getMaintenanceProcedureIdentifierPrefix(isAgencyLevel);
        String uniqueIdentifier = stringUtil.getUniqueIdentifier();
        return prefix + uniqueIdentifier;
    }

    private String getMaintenanceProcedureIdentifierPrefix(boolean isAgencyLevel) {
        return isAgencyLevel ? MEDICAL_MAINTENANCE_PROCEDURE_CENTRAL_PREFIX : MEDICAL_MAINTENANCE_PROCEDURE_LOCAL_PREFIX;
    }

    public MaintenanceProcedure finalizeMaintenanceProcedureDraft(String id) {
        MaintenanceProcedure maintenanceProcedure = maintenanceProcedureDao.findById(id);
        maintenanceProcedureValidator.validateFinalizeMaintenanceProcedureDraft(maintenanceProcedure);

        maintenanceProcedure.isDraft = false;
        maintenanceProcedure.isActive = true;

        MaintenanceProcedure latestProcedure = maintenanceProcedureDao.findLastFinalizedProcedureByIdentifier(maintenanceProcedure.procedureIdentifier);

        if (latestProcedure != null) {
            maintenanceProcedureDao.deleteById(latestProcedure.getId());
        }

        return maintenanceProcedureDao.update(maintenanceProcedure);
    }

    public MaintenanceProcedure createDraftFromId(String id) {
        MaintenanceProcedure maintenanceProcedure = maintenanceProcedureDao.findById(id);
        maintenanceProcedureValidator.validateCreateDraftFromProcedure(maintenanceProcedure, getCurrentUser().currentOrgId);
        maintenanceProcedure.versionNumber = maintenanceProcedure.versionNumber != null ? maintenanceProcedure.versionNumber + 1 : 1;
        maintenanceProcedure.isDraft = true;
        return maintenanceProcedureDao.insert(maintenanceProcedure);
    }

    public MaintenanceProcedure inactivateMaintenanceProcedure(String id, String userOrgNodeId) {
        MaintenanceProcedure maintenanceProcedure = maintenanceProcedureDao.findById(id);
        maintenanceProcedureValidator.validateInactivateMaintenanceProcedure(maintenanceProcedure, userOrgNodeId);
        return maintenanceProcedureDao.inactivateMaintenanceProcedure(id);
    }

    public MaintenanceProcedure findById(String id) {
        MaintenanceProcedure maintenanceProcedure = maintenanceProcedureDao.findById(id);
        if (maintenanceProcedure == null) {
            throw new ApplicationException("MaintenanceProcedure not found");
        }
        return maintenanceProcedure;
    }

    public MaintenanceProcedure saveMaintenanceProcedureHeaderInformation(MaintenanceProcedure maintenanceProcedure) {
        maintenanceProcedureValidator.validateMaintenanceProcedureDraft(maintenanceProcedure);
        MaintenanceProcedure persisted = findById(maintenanceProcedure.getId());
        persisted.procedureTitle = maintenanceProcedure.procedureTitle;
        return maintenanceProcedureDao.update(persisted);
    }

    public SearchResult<MaintenanceProcedure> getMaintenanceProcedureSearchResults(SearchInput searchInput, String ancestry, Integer level) {
        SearchResult<MaintenanceProcedure> searchResult = new SearchResult<>();

        if (AGENCY_LEVEL.equals(level)) {
            searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);
        }

        if (searchInput.searchCriteria == null) {
            searchInput.searchCriteria = new ArrayList<>();
        }

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("maintenanceProcedureSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("maintenanceProcedureSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("maintenanceProcedureSearchTextFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("maintenanceProcedureSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("maintenanceProcedureSearchSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("maintenanceProcedureSearchResultLimit"));
        if (!AGENCY_LEVEL.equals(level)) {
            includeCurrentAndHigherLevelProcedures(searchInput, criteriaMap, ancestry);
        }
        List<Document> returnDocuments = maintenanceProcedureDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, MaintenanceProcedure.class, searchResult);

        return searchResult;
    }

    protected void includeCurrentAndHigherLevelProcedures(SearchInput searchInput, Map<String, SearchCategory> criteriaMap, String ancestry) {
        SearchCriterion typeCriteria = new SearchCriterion();
        typeCriteria.propName = "managedByNodeBson";
        typeCriteria.propValues = List.of().toArray();
        typeCriteria.method = SearchCriterion.CUSTOM_BSON_ONLY;
        searchInput.searchCriteria.add(typeCriteria);
        SearchCategory tasksExistCategory = criteriaMap.get("managedByNodeBson");
        tasksExistCategory.customizedBson = createCurrentAndHigherLevelProceduresBson(ancestry);
    }

    private String createCurrentAndHigherLevelProceduresBson(String ancestry) {
        List<String> userNodeAncestorIds = StringUtil.convertCsvToList(ancestry, StringUtil.EIncludeEmpty.No);
        String currentOrg = userNodeAncestorIds.get(userNodeAncestorIds.size() - 1);
        List<String> upperNodeIds = userNodeAncestorIds.stream().limit(userNodeAncestorIds.size() - 1L).map(id -> String.format("\"%s\"", id)).collect(Collectors.toUnmodifiableList());
        String t = "$or: [{\"managedByNodeRef.id\": \"%s\"},{$and: [{\"isDraft\": false},{\"managedByNodeRef.id\": {$in: %s}}]}]";
        return String.format(t, currentOrg, upperNodeIds);
    }

    private String getConfigValue(String name) {
        Configuration config = maintenanceConfigurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public MaintenanceProcedure updateGeneralInformation(MaintenanceProcedure maintenanceProcedure) {
        maintenanceProcedureValidator.validateGeneralInformation(maintenanceProcedure);
        MaintenanceProcedure persisted = maintenanceProcedureDao.findById(maintenanceProcedure.getId());
        persisted.inspectionHoursRequired = maintenanceProcedure.inspectionHoursRequired;
        persisted.preventativeMaintenanceHoursRequired = maintenanceProcedure.preventativeMaintenanceHoursRequired;
        persisted.calibrationHoursRequired = maintenanceProcedure.calibrationHoursRequired;
        persisted.scheduledPartsReplacementHoursRequired = maintenanceProcedure.scheduledPartsReplacementHoursRequired;
        persisted.scope = maintenanceProcedure.scope;
        persisted.precautions = maintenanceProcedure.precautions;
        persisted.specialTraining = maintenanceProcedure.specialTraining;
        persisted.author = getCurrentUser().fullName;
        return maintenanceProcedureDao.update(persisted);
    }

    public MaintenanceProcedure deleteById(String id) {
        MaintenanceProcedure maintenanceProcedure = maintenanceProcedureDao.findById(id);
        maintenanceProcedureValidator.validateDelete(maintenanceProcedure);

        if (maintenanceProcedure.isDraft) {
            maintenanceProcedureDao.delete(maintenanceProcedure, true);
        } else {
            maintenanceProcedureDao.deleteById(id);
        }
        return maintenanceProcedure;
    }

    public List<GenericPart> getGenericParts() {
        return genericPartDao.getGenericPartsByNode(this.getCurrentUser().currentOrgId);
    }

    public GenericPart addGenericPart(GenericPart genericPart) {
        genericPartValidator.validateUpdate(genericPart);
        return genericPartDao.insert(genericPart);
    }

    public GenericPart updateGenericPart(GenericPart genericPart) {
        genericPartValidator.validateUpdate(genericPart);
        return genericPartDao.update(genericPart);
    }

    public boolean deleteGenericPart(String id) {
        genericPartValidator.validateDelete(id);
        genericPartDao.deleteById(id);
        return true;
    }

    public List<MedicalEquipmentMaintenanceProcedureSummary> getMedicalEquipmentMaintenanceProcedureSummaries(String nodeId) {
        return maintenanceProcedureDao.getMedicalEquipmentMaintenanceProcedureSummaries(nodeId);
    }

    public List<MedicalEquipmentMaintenanceProcedureSummary> getAgencyMedicalEquipmentMaintenanceProcedureSummaries(String nodeId) {
        return maintenanceProcedureDao.getAgencyMedicalEquipmentMaintenanceProcedureSummaries(nodeId);
    }

    public MaintenanceProcedure associateMaintenancePlan(String id, MaintenancePlanRef maintenancePlanRef) {
        MaintenanceProcedure maintenanceProcedure;
        MaintenanceProcedure persisted = findById(id);
        maintenanceProcedureValidator.validateAssociationOfMaintenancePlan(persisted, maintenancePlanRef);

        if (!isMaintenancePlanAlreadyAssociated(persisted, maintenancePlanRef)) {
            maintenanceProcedure = maintenanceProcedureDao.addMaintenancePlanRef(id, maintenancePlanRef);
        } else {
            maintenanceProcedure = persisted;
            logger.info(String.format(
                    "MaintenancePlanRef %s is already associated with MaintenanceProcedure %s, no update needed",
                    maintenancePlanRef.getId(), id));
        }

        return maintenanceProcedure;
    }

    public MaintenanceProcedure unassociateMaintenancePlan(String id, MaintenancePlanRef maintenancePlanRef) {
        MaintenanceProcedure maintenanceProcedure;
        MaintenanceProcedure persisted = findById(id);

        if (!ListUtil.isEmpty(persisted.maintenancePlanRefs) && maintenancePlanRef != null) {
            persisted.maintenancePlanRefs.removeIf(mpRef -> mpRef.id.equals(maintenancePlanRef.getId()));
            maintenanceProcedure = maintenanceProcedureDao.updateMaintenancePlanRefs(id, persisted.maintenancePlanRefs);
        } else {
            maintenanceProcedure = persisted;
            logger.info("MaintenancePlanRef was already not associated to this MaintenanceProcedure");
        }
        return maintenanceProcedure;
    }

    private boolean isMaintenancePlanAlreadyAssociated(MaintenanceProcedure maintenanceProcedure, MaintenancePlanRef maintenancePlanRef) {
        if (!ListUtil.isEmpty(maintenanceProcedure.maintenancePlanRefs)) {
            List<MaintenancePlanRef> alreadyExistingMatchingRefs = maintenanceProcedure.maintenancePlanRefs.stream()
                    .filter(ref -> ref.id.equals(maintenancePlanRef.getId()))
                    .collect(Collectors.toList());
            return !ListUtil.isEmpty(alreadyExistingMatchingRefs);
        }
        return false;
    }

    public MaintenanceProcedure addMaintenanceProcedureGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        maintenanceProcedureValidator.validateAddGenericPart(id, genericPart);
        return maintenanceProcedureDao.addMaintenanceProcedureGenericPart(id, genericPart);
    }

    public MaintenanceProcedure updateMaintenanceProcedureGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        maintenanceProcedureValidator.validateUpdateGenericPart(id, genericPart);
        return maintenanceProcedureDao.updateMaintenanceProcedureGenericPart(id, genericPart);
    }

    public MaintenanceProcedure deleteMaintenanceProcedureGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        maintenanceProcedureValidator.validateDeleteGenericPart(id, genericPart);
        return maintenanceProcedureDao.deleteMaintenanceProcedureGenericPart(id, genericPart);
    }

    public MaintenanceProcedure addMaintenanceProcedureCatalogPart(String id,
                                                                   MaintenanceProcedureCatalogedPart mpCatalogPart) {
        maintenanceProcedureValidator.validateAddCatalogPart(id, mpCatalogPart);
        return maintenanceProcedureDao.addMaintenanceProcedureCatalogPart(id, mpCatalogPart);
    }

    public MaintenanceProcedure updateMaintenanceProcedureCatalogPart(String id,
                                                                      MaintenanceProcedureCatalogedPart mpCatalogPart) {
        maintenanceProcedureValidator.validateUpdateCatalogPart(id, mpCatalogPart);
        return maintenanceProcedureDao.updateMaintenanceProcedureCatalogPart(id, mpCatalogPart);
    }

    public MaintenanceProcedure deleteMaintenanceProcedureCatalogPart(String id,
                                                                      MaintenanceProcedureCatalogedPart mpCatalogPart) {
        maintenanceProcedureValidator.validateDeleteCatalogPart(id, mpCatalogPart);
        return maintenanceProcedureDao.deleteMaintenanceProcedureCatalogPart(id, mpCatalogPart);
    }

    public List<TestEquipmentSpecialTool> getTestEquipmentSpecialTools() {
        String managedByNodeId = getCurrentUser().currentOrgId;
        return testEquipmentSpecialToolDao.getTestEquipmentSpecialTools(managedByNodeId);
    }

    public TestEquipmentSpecialTool createTestEquipmentSpecialTool(TestEquipmentSpecialTool testEquipmentSpecialTool) {
        testEquipmentSpecialToolValidator.validateAdd(testEquipmentSpecialTool);
        return testEquipmentSpecialToolDao.insert(testEquipmentSpecialTool);
    }

    public TestEquipmentSpecialTool updateTestEquipmentSpecialTool(TestEquipmentSpecialTool testEquipmentSpecialTool) {
        testEquipmentSpecialToolValidator.validateUpdate(getCurrentUser().currentOrgId, testEquipmentSpecialTool);
        TestEquipmentSpecialTool persisted = testEquipmentSpecialToolDao.findById(testEquipmentSpecialTool.getId());
        persisted.description = testEquipmentSpecialTool.description;
        return testEquipmentSpecialToolDao.update(persisted);
    }

    public void deleteTestEquipmentSpecialToolById(String id) {
        TestEquipmentSpecialTool testEquipmentSpecialTool = testEquipmentSpecialToolDao.findById(id);
        testEquipmentSpecialToolValidator.validateDelete(getCurrentUser().currentOrgId, testEquipmentSpecialTool);
        testEquipmentSpecialToolDao.deleteById(id);
    }

    public List<MiscellaneousSupply> getMiscellaneousSupplies() {
        return miscellaneousSupplyDao.getMiscellaneousSuppliesByNode(this.getCurrentUser().currentOrgId);
    }

    public MiscellaneousSupply addMiscellaneousSupply(MiscellaneousSupply miscellaneousSupply) {
        miscellaneousSupplyValidator.validateUpdate(miscellaneousSupply);
        return miscellaneousSupplyDao.insert(miscellaneousSupply);
    }

    public MiscellaneousSupply updateMiscellaneousSupply(MiscellaneousSupply miscellaneousSupply) {
        miscellaneousSupplyValidator.validateUpdate(miscellaneousSupply);
        return miscellaneousSupplyDao.update(miscellaneousSupply);
    }

    public boolean deleteMiscellaneousSupply(String id) {
        miscellaneousSupplyValidator.validateDelete(id);
        miscellaneousSupplyDao.deleteById(id);
        return true;
    }

    public List<SpecialCharacter> getSpecialCharacters() {
        List<SpecialCharacter> specialCharacters = specialCharacterDao.findAll();
        specialCharacters.sort((character1, character2) -> character1.description.compareToIgnoreCase(character2.description));
        return specialCharacters;
    }

    public MaintenanceProcedure addPreventiveMaintenanceTask(String id, Task task) {
        maintenanceProcedureValidator.validateAddTask(id, task);
        return maintenanceProcedureDao.addPreventiveMaintenanceTask(id, task);
    }

    public MaintenanceProcedure updatePreventiveMaintenanceTask(String id, Task task) {
        maintenanceProcedureValidator.validateUpdateTask(id, task);
        return maintenanceProcedureDao.updatePreventiveMaintenanceTask(id, task);
    }

    public MaintenanceProcedure deletePreventiveMaintenanceTask(String id, Task task) {
        maintenanceProcedureValidator.validateDeleteTask(id);
        return maintenanceProcedureDao.deletePreventiveMaintenanceTask(id, task);
    }

    public MaintenanceProcedure addMaintenanceProcedureTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        maintenanceProcedureValidator.validateAddTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
        return maintenanceProcedureDao.addMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    public MaintenanceProcedure updateMaintenanceProcedureTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        maintenanceProcedureValidator.validateUpdateTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
        return maintenanceProcedureDao.updateMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    public MaintenanceProcedure deleteMaintenanceProcedureTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        maintenanceProcedureValidator.validateDeleteTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
        return maintenanceProcedureDao.deleteMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    public MaintenanceProcedure createMaintenanceProcedureTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        maintenanceProcedureValidator.validateAddTestEquipmentSpecialTool(id, testEquipmentSpecialTool);

        TestEquipmentSpecialTool newTestEquipmentSpecialTool = new TestEquipmentSpecialTool();
        newTestEquipmentSpecialTool.description = testEquipmentSpecialTool.testEquipmentSpecialToolRef.description;
        newTestEquipmentSpecialTool.managedByNodeRef = testEquipmentSpecialTool.testEquipmentSpecialToolRef.managedByNodeRef;
        newTestEquipmentSpecialTool = createTestEquipmentSpecialTool(newTestEquipmentSpecialTool);

        if (newTestEquipmentSpecialTool != null) {
            testEquipmentSpecialTool.testEquipmentSpecialToolRef = newTestEquipmentSpecialTool.getRef();
        }

        return maintenanceProcedureDao.addMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    public MaintenanceProcedure addInspectionTask(String id, Task task) {
        maintenanceProcedureValidator.validateAddTask(id, task);
        return maintenanceProcedureDao.addInspectionTask(id, task);
    }

    public MaintenanceProcedure updateInspectionTask(String id, Task task) {
        maintenanceProcedureValidator.validateUpdateTask(id, task);
        return maintenanceProcedureDao.updateInspectionTask(id, task);
    }

    public MaintenanceProcedure deleteInspectionTask(String id, Task task) {
        maintenanceProcedureValidator.validateDeleteTask(id);
        return maintenanceProcedureDao.deleteInspectionTask(id, task);
    }

    public MaintenanceProcedure addAcceptanceInspectionTask(String id, Task task) {
        maintenanceProcedureValidator.validateAddTask(id, task);
        return maintenanceProcedureDao.addAcceptanceInspectionTask(id, task);
    }

    public MaintenanceProcedure updateAcceptanceInspectionTask(String id, Task task) {
        maintenanceProcedureValidator.validateUpdateTask(id, task);
        return maintenanceProcedureDao.updateAcceptanceInspectionTask(id, task);
    }

    public MaintenanceProcedure deleteAcceptanceInspectionTask(String id, Task task) {
        maintenanceProcedureValidator.validateDeleteTask(id);
        return maintenanceProcedureDao.deleteAcceptanceInspectionTask(id, task);
    }

    public MaintenanceProcedure addAcceptanceCalibrationTask(String id, CalibrationTask calibrationTask) {
        maintenanceProcedureValidator.validateAddCalibrationTask(id, calibrationTask);
        return maintenanceProcedureDao.addAcceptanceCalibrationTask(id, calibrationTask);
    }

    public MaintenanceProcedure updateAcceptanceCalibrationTask(String id, CalibrationTask calibrationTask) {
        maintenanceProcedureValidator.validateUpdateCalibrationTask(id, calibrationTask);
        return maintenanceProcedureDao.updateAcceptanceCalibrationTask(id, calibrationTask);
    }

    public MaintenanceProcedure deleteAcceptanceCalibrationTask(String id, CalibrationTask calibrationTask) {
        maintenanceProcedureValidator.validateDeleteCalibrationTask(id, calibrationTask);
        return maintenanceProcedureDao.deleteAcceptanceCalibrationTask(id, calibrationTask);
    }

    public MaintenanceProcedure addMaintenanceProcedureMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        maintenanceProcedureValidator.validateAddMiscellaneousSupply(id, miscellaneousSupply);
        return maintenanceProcedureDao.addMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    public MaintenanceProcedure updateMaintenanceProcedureMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        maintenanceProcedureValidator.validateUpdateMiscellaneousSupply(id, miscellaneousSupply);
        return maintenanceProcedureDao.updateMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    public MaintenanceProcedure deleteMaintenanceProcedureMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        maintenanceProcedureValidator.validateDeleteMiscellaneousSupply(id, miscellaneousSupply);
        return maintenanceProcedureDao.deleteMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    public MaintenanceProcedure createMaintenanceProcedureMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        maintenanceProcedureValidator.validateAddMiscellaneousSupply(id, miscellaneousSupply);

        MiscellaneousSupply newMiscellaneousSupply = new MiscellaneousSupply();
        newMiscellaneousSupply.description = miscellaneousSupply.miscellaneousSupplyRef.description;
        newMiscellaneousSupply.managedByNodeRef = miscellaneousSupply.miscellaneousSupplyRef.managedByNodeRef;
        newMiscellaneousSupply = addMiscellaneousSupply(newMiscellaneousSupply);

        if (newMiscellaneousSupply != null) {
            miscellaneousSupply.miscellaneousSupplyRef = newMiscellaneousSupply.getRef();
        }

        return maintenanceProcedureDao.addMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    public MaintenanceProcedure addCalibrationTask(String id, CalibrationTask calibrationTask) {
        maintenanceProcedureValidator.validateAddCalibrationTask(id, calibrationTask);
        return maintenanceProcedureDao.addCalibrationTask(id, calibrationTask);
    }

    public MaintenanceProcedure updateCalibrationTask(String id, CalibrationTask calibrationTask) {
        maintenanceProcedureValidator.validateUpdateCalibrationTask(id, calibrationTask);
        return maintenanceProcedureDao.updateCalibrationTask(id, calibrationTask);
    }

    public MaintenanceProcedure deleteCalibrationTask(String id, CalibrationTask calibrationTask) {
        maintenanceProcedureValidator.validateDeleteCalibrationTask(id, calibrationTask);
        return maintenanceProcedureDao.deleteCalibrationTask(id, calibrationTask);
    }

    public MaintenanceProcedure addScheduledPartsReplacementTask(String id, Task task) {
        maintenanceProcedureValidator.validateAddTask(id, task);
        return maintenanceProcedureDao.addScheduledPartsReplacementTask(id, task);
    }

    public MaintenanceProcedure updateScheduledPartsReplacementTask(String id, Task task) {
        maintenanceProcedureValidator.validateUpdateTask(id, task);
        return maintenanceProcedureDao.updateScheduledPartsReplacementTask(id, task);
    }

    public MaintenanceProcedure deleteScheduledPartsReplacementTask(String id, Task task) {
        maintenanceProcedureValidator.validateDeleteTask(id);
        return maintenanceProcedureDao.deleteScheduledPartsReplacementTask(id, task);
    }

    public SearchResult<MaintenanceProcedure> getSiteMaintenanceProcedures(SearchInput searchInput, String currentNodeAncestry, Integer level) {

        if (AGENCY_LEVEL.equals(level)) {
            searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);
        }
        includeDomainTypeInSearchCriteria(searchInput);
        String searchCriteria = "tasksExist:temp:Boolean,managedByNodeBson:managedByNodeBson,ancestry:managedByNodeRef.ancestry,managedByNodeRefId:managedByNodeRef.id,maintenanceProcedureDomain:maintenanceProcedureDomain";

        AggregateSearch<MaintenanceProcedure> aggregateSearch = new AggregateSearch<>();
        aggregateSearch.searchInput = searchInput;
        aggregateSearch.objectType = MaintenanceProcedure.class;
        aggregateSearch.limit = 500;
        aggregateSearch.isPhraseUsedInTextSearch = true;
        aggregateSearch.searchFieldNames = List.of("procedureTitle");
        aggregateSearch.sort = List.of("procedureTitle:1");
        aggregateSearch.criteriaMap = searchHelper.getSearchCategoryMap(searchCriteria);
        includeTasksCriteria(searchInput, aggregateSearch.criteriaMap);
        if (!AGENCY_LEVEL.equals(level)) {
            includeCurrentAndHigherLevelProcedures(searchInput, aggregateSearch.criteriaMap, currentNodeAncestry);
        }

        return maintenanceProcedureDao.getSearchResults(aggregateSearch);
    }

    private void includeTasksCriteria(SearchInput searchInput, Map<String, SearchCategory> criteriaMap) {
        SearchCriterion typeCriteria = new SearchCriterion();
        typeCriteria.propName = TASKS_EXIST;
        typeCriteria.propValues = List.of().toArray();
        typeCriteria.method = SearchCriterion.CUSTOM_BSON_ONLY;
        searchInput.searchCriteria.add(typeCriteria);
        SearchCategory tasksExistCategory = criteriaMap.get(TASKS_EXIST);
        tasksExistCategory.customizedBson = createTaskExistBson(searchInput);
    }

    private String createTaskExistBson(SearchInput searchInput) {
        String taskTypeFilter = getTaskTypeFilter(searchInput);
        String taskExistBson;

        if (CALIBRATION.equals(taskTypeFilter)) {
            taskExistBson = "$or: [" +
                    "{\"calibrationTasks.taskId\": {$exists: true}}," +
                    "{\"acceptanceCalibrationTasks.taskId\": {$exists: true}}" +
                    "]";
        } else {
            taskExistBson = "$or: [" +
                    "{\"inspectionTasks.taskId\": {$exists: true}}," +
                    "{\"preventiveMaintenanceTasks.taskId\": {$exists: true}}," +
                    "{\"scheduledPartsReplacementTasks.taskId\": {$exists: true}}," +
                    "{\"acceptanceInspectionTasks.taskId\": {$exists: true}}," +
                    "]";
        }

        return taskExistBson;
    }

    private String getTaskTypeFilter(SearchInput searchInput) {
        Optional<SearchCriterion> taskTypeFilterCriterion = searchInput.searchCriteria.stream()
                .filter(searchCriteria -> TASK_TYPE_FILTER.equals(searchCriteria.propName))
                .findFirst();

        String taskTypeFilter = "";

        if (taskTypeFilterCriterion.isPresent()
                && taskTypeFilterCriterion.get().propValues != null
                && taskTypeFilterCriterion.get().propValues.length > 0
                && taskTypeFilterCriterion.get().propValues[0] != null) {
            taskTypeFilter = taskTypeFilterCriterion.get().propValues[0].toString();
        }

        return taskTypeFilter;
    }

    protected void includeDomainTypeInSearchCriteria(SearchInput searchInput) {
        if (searchInput.searchCriteria == null) {
            searchInput.searchCriteria = new ArrayList<>();
        }

        SearchCriterion typeCriteria = new SearchCriterion();
        typeCriteria.propName = "maintenanceProcedureDomain";
        typeCriteria.propValues = new String[]{EAssetType.MEDICAL_EQUIPMENT.toString()};
        typeCriteria.method = SearchCriterion.SEARCH_METHOD_IN;
        searchInput.searchCriteria.add(typeCriteria);
    }

    public MaintenanceProcedure copyTasks(String id, String type, List<Task> tasks) {
        for (Task task : tasks) {
            if (ETaskType.INSPECTION.displayText.equals(type)) {
                addInspectionTask(id, task);
            }
            if (ETaskType.PREVENTIVE_MAINTENANCE.displayText.equals(type)) {
                addPreventiveMaintenanceTask(id, task);
            }
            if (ETaskType.SCHEDULED_PARTS_REPLACEMENT.displayText.equals(type)) {
                addScheduledPartsReplacementTask(id, task);
            }
            if (ETaskType.ACCEPTANCE_INSPECTION.displayText.equals(type)) {
                addAcceptanceInspectionTask(id, task);
            }
        }
        return maintenanceProcedureDao.findById(id);
    }

    public MaintenanceProcedure clone(CloneMaintenanceProcedure cloneMaintenanceProcedure) {
        Integer userLevel = cloneMaintenanceProcedure.userLevel;
        boolean isPromote = !cloneMaintenanceProcedure.isProcedureAgencyLevel && AGENCY_LEVEL.equals(userLevel);
        boolean isAgencyToSite = cloneMaintenanceProcedure.isProcedureAgencyLevel && !AGENCY_LEVEL.equals(userLevel);

        if (isPromote) {
            return promoteSiteToAgency(cloneMaintenanceProcedure);
        } else if (isAgencyToSite) {
            return cloneAgencyToSite(cloneMaintenanceProcedure);
        } else {
            // TODO - Site to Site scenario
            // TODO - Agency to Agency scenario
            throw new ApplicationException("Not Implemented");
        }
    }

    private MaintenanceProcedure promoteSiteToAgency(CloneMaintenanceProcedure cloneMaintenanceProcedure) {
        maintenanceProcedureValidator.validateExistingSitePromotedProcedure(cloneMaintenanceProcedure.id);
        MaintenanceProcedure maintenanceProcedure = findById(cloneMaintenanceProcedure.id);
        maintenanceProcedureValidator.validateAbleToPromote(maintenanceProcedure, cloneMaintenanceProcedure.currentUserNodeRef.id);
        setCloneToAgencyProcedure(maintenanceProcedure, cloneMaintenanceProcedure.currentUserNodeRef);
        maintenanceProcedure.isAgencyLevel = true;
        return createMaintenanceProcedureDraft(maintenanceProcedure);
    }

    private MaintenanceProcedure cloneAgencyToSite(CloneMaintenanceProcedure cloneMaintenanceProcedure) {
        maintenanceProcedureValidator.validateExistingAgencyClonedProcedure(cloneMaintenanceProcedure.id);
        MaintenanceProcedure maintenanceProcedure = findById(cloneMaintenanceProcedure.id);
        maintenanceProcedureValidator.validateProcedureIsActive(maintenanceProcedure);
        MaintenanceProcedure procedureToClone = setCloneFromAgencyProcedure(maintenanceProcedure, cloneMaintenanceProcedure.currentUserNodeRef);
        procedureToClone.isAgencyLevel = false;
        return createMaintenanceProcedureDraft(procedureToClone);
    }

    private MaintenanceProcedure setCloneToAgencyProcedure(MaintenanceProcedure maintenanceProcedure, OrganizationRef currentUserNodeRef) {
        maintenanceProcedure.managedByNodeRef = currentUserNodeRef;
        maintenanceProcedure.maintenancePlanRefs = new ArrayList<>();
        maintenanceProcedure.catalogedParts = new ArrayList<>();
        maintenanceProcedure.genericParts = new ArrayList<>();
        maintenanceProcedure.testEquipmentSpecialTools = new ArrayList<>();
        maintenanceProcedure.miscellaneousSupplies = new ArrayList<>();
        maintenanceProcedure.derivedFromProcedureSummary = maintenanceProcedure.getSummary();
        return maintenanceProcedure;
    }

    private MaintenanceProcedure setCloneFromAgencyProcedure(MaintenanceProcedure maintenanceProcedure, OrganizationRef currentUserNodeRef) {
        return setCloneToAgencyProcedure(maintenanceProcedure, currentUserNodeRef);
    }

    public MaintenanceProcedure copyCalibrationTasks(String id, String type, List<CalibrationTask> calibrationTasks) {
        for (CalibrationTask task : calibrationTasks) {
            if (ETaskType.ACCEPTANCE_CALIBRATION.displayText.equals(type)) {
                addAcceptanceCalibrationTask(id, task);
            }
            if (ETaskType.CALIBRATION.displayText.equals(type)) {
                addCalibrationTask(id, task);
            }
        }
        return maintenanceProcedureDao.findById(id);
    }

    public Integer getMaxUploadSize() {
        String rawValue = getConfigValue("maximumFileUploadSize");
        if (!StringUtil.isEmptyOrNull(rawValue)) {
            return Integer.valueOf(rawValue);
        }
        return null;
    }

    public List<Attachment> addAttachment(String id, Attachment attachment) {
        maintenanceProcedureValidator.validateAttachment(id, attachment);
        return maintenanceProcedureDao.addAttachment(id, attachment);
    }

    public List<Attachment> saveAttachment(String id, Attachment attachment) {
        maintenanceProcedureValidator.validateAttachment(id, attachment);
        return maintenanceProcedureDao.saveAttachment(id, attachment);
    }

    public List<Attachment> removeAttachment(String id, String fileId) {
        return maintenanceProcedureDao.removeAttachment(id, fileId);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int numberOfRecordsUpdated = 0;
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "CatalogRef":
                numberOfRecordsUpdated = processCatalogRefUpdate(dataReferenceUpdate);
                break;
            case "GenericPartRef":
                numberOfRecordsUpdated = processGenericPartRefUpdate(dataReferenceUpdate);
                break;
            case "TestEquipmentSpecialToolRef":
                numberOfRecordsUpdated = processTestEquipmentSpecialToolRefUpdate(dataReferenceUpdate);
                break;
            case "MiscellaneousSupplyRef":
                numberOfRecordsUpdated = processMiscellaneousSupplyRefUpdate(dataReferenceUpdate);
                break;
            case "NomenclatureRef":
                numberOfRecordsUpdated = processNomenclatureRefUpdate(dataReferenceUpdate);
                break;
            case "OrganizationRef":
                numberOfRecordsUpdated = processOrganizationRefUpdate(dataReferenceUpdate);
                break;
            // TODO - uncomment once common model can be updated
            //  case "ItemRef":
            //       numberOfRecordsUpdated = processItemRefUpdate(dataReferenceUpdate);
            //       break;
            default:
                logger.warn(String.format("Invalid DataReferenceUpdate object type specified (%s)", dataReferenceUpdate.getRefObjectName()));
        }
        logger.info("Processed {} data reference updates in Maintenance Procedure for Ref type {}",
                numberOfRecordsUpdated, dataReferenceUpdate.getRefObjectName());
    }

    private int processCatalogRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        CatalogRef catalogRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), CatalogRef.class);
        return maintenanceProcedureDao.updateCatalogedPart(catalogRef);
    }

    private int processGenericPartRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        GenericPartRef genericPartRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), GenericPartRef.class);
        return maintenanceProcedureDao.updateGenericPartRef(genericPartRef);
    }

    private int processTestEquipmentSpecialToolRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        TestEquipmentSpecialToolRef testEquipmentSpecialToolRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), TestEquipmentSpecialToolRef.class);
        return maintenanceProcedureDao.updateTestEquipmentSpecialToolRef(testEquipmentSpecialToolRef);
    }

    private int processMiscellaneousSupplyRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        MiscellaneousSupplyRef miscellaneousSupplyRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), MiscellaneousSupplyRef.class);
        return maintenanceProcedureDao.updateMiscellaneousSupplyRef(miscellaneousSupplyRef);
    }

    private int processNomenclatureRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        NomenclatureRef nomenclatureRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), NomenclatureRef.class);
        return maintenanceProcedureDao.updateNomenclature(nomenclatureRef);
    }

    private int processOrganizationRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int recordsUpdated = 0;
        OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            throw new ApplicationException("Not valid to delete an OrganizationRef");
        }

        recordsUpdated = recordsUpdated + maintenanceProcedureDao.updateManagedByOrgRef(organizationRef);
        recordsUpdated = recordsUpdated + maintenanceProcedureDao.updateDeepOrgRef(organizationRef, MISC_SUPPLY_REF_ORG_ID, MISC_SUPPLY_REF_ORG, MISC_SUPPLY_REF_ORG_ELEMENT);
        recordsUpdated = recordsUpdated + maintenanceProcedureDao.updateDeepOrgRef(organizationRef, TEST_EQUIP_SPECIAL_TOOLS_REF_ORG_ID, TEST_EQUIP_SPECIAL_TOOLS_REF_ORG, TEST_EQUIP_SPECIAL_TOOLS_REF_ORG_ELEMENT);
        recordsUpdated = recordsUpdated + testEquipmentSpecialToolDao.updateOrganizationRef(organizationRef);
        recordsUpdated = recordsUpdated + miscellaneousSupplyDao.updateOrganizationRef(organizationRef);
        recordsUpdated = recordsUpdated + genericPartDao.updateOrganizationRef(organizationRef);

        return recordsUpdated;
    }

// TODO - uncomment once common model can be updated
//    private int processItemRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
//        ItemRef itemRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), ItemRef.class);
//        return maintenanceProcedureDao.updateItem(itemRef);
//    }
}
