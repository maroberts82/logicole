package logicole.servers.asset.business;

import com.mongodb.MongoWriteException;
import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.Skill;
import logicole.common.datamodels.asset.businesscontact.SkillRef;
import logicole.common.datamodels.asset.classification.*;
import logicole.common.datamodels.asset.maintenance.procedure.*;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.*;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import logicole.common.datamodels.system.frequency.FrequencyRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.SentenceCaseTransformer;
import logicole.common.general.util.string.StringUtil;
import logicole.common.general.util.string.TitleCaseTransformer;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.asset.dao.*;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@ApplicationScoped
public class AssetMaintenanceProcedureManager extends BaseManager {

    @Inject
    private MaintenanceProcedureDao maintenanceProcedureDao;
    @Inject
    private MaintenanceProcedureSummaryDao maintenanceProcedureSummaryDao;
    @Inject
    private AssemblyCategoryDao assemblyCategoryDao;
    @Inject
    private FacilitySubsystemDao facilitySubsystemDao;
    @Inject
    private FacilitySystemDao facilitySystemDao;
    @Inject
    private ItemRecipientDao itemRecipientDao;
    @Inject
    private NomenclatureDao nomenclatureDao;
    @Inject
    private RegulatoryComplianceActionDao regulatoryComplianceActionDao;
    @Inject
    private RegulatoryComplianceCodeDao regulatoryComplianceCodeDao;
    @Inject
    private RegulatoryComplianceSubjectDao regulatoryComplianceSubjectDao;
    @Inject
    private SkillDao skillDao;
    @Inject
    private SpecialtyDao specialtyDao;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    protected AssetConfigurationDao configurationDao;

    private static final String MESSAGE_STRING = "Procedure identifier %s: %s not found - %s | ";
    private static final String REGEX = "[^\\w\\s]";
    private static final String UNABLE_TO_DETERMINE_DATA_REF = "Unable to determine Data Reference event type (Delete or Update)";
    private static final String AUTHORITATIVE = "authoritative";
    private static final String AUTHORITATIVE_SOURCE_CODE_RPSS = "RPSS";

    public void loadRpssMaintenanceProcedure(MaintenanceProcedure mp) {
        if (!StringUtil.safeEquals(mp.authoritativeSourceRef.code, AUTHORITATIVE_SOURCE_CODE_RPSS) ||
                mp.owningOrganizationRef != null) {
            throw new ApplicationException(
                    String.format(
                            "For loading RPSS MaintenanceProcedure, must have authoritativeSourceRef %s and no owningOrganizationRef",
                            AUTHORITATIVE_SOURCE_CODE_RPSS));
        }
        MaintenanceProcedure persistedMp = getProcedureByLogicalKeyIncludingDeleted(
                mp.procedureIdentifier, mp.authoritativeSourceRef.getId(), null);

        if (persistedMp == null) {
            maintenanceProcedureDao.insert(mp);

        } else if (!Boolean.TRUE.equals(persistedMp.get_isDeleted())) {
            updateRpssMaintenanceProcedure(persistedMp, mp);
        } else {
            throw new ApplicationException(String.format(
                    "Attempting to update RPSS Maintenance Procedure %s, but existing DB record is marked as deleted",
                    mp.procedureIdentifier));
        }
    }

    private void updateRpssMaintenanceProcedure(MaintenanceProcedure persistedMp, MaintenanceProcedure updatedMp) {
        persistedMp.serviceSpecificMaint = updatedMp.serviceSpecificMaint;
        persistedMp.frequencyRef = updatedMp.frequencyRef;
        persistedMp.facilitySystemRef = updatedMp.facilitySystemRef;
        persistedMp.facilitySubsystemRef = updatedMp.facilitySubsystemRef;
        persistedMp.assemblyCategoryRef = updatedMp.assemblyCategoryRef;
        persistedMp.nomenclatureRef = updatedMp.nomenclatureRef;
        persistedMp.estimatedLaborHours = updatedMp.estimatedLaborHours;
        persistedMp.tasks = updatedMp.tasks;
        persistedMp.safetyPrecautions = updatedMp.safetyPrecautions;
        persistedMp.toolsAndMaterials = updatedMp.toolsAndMaterials;
        persistedMp.agencyName = updatedMp.agencyName;
        persistedMp.accreditationParagraph = updatedMp.accreditationParagraph;
        persistedMp.accreditationReference = updatedMp.accreditationReference;
        persistedMp.ambulatoryParagraph = updatedMp.ambulatoryParagraph;
        persistedMp.ambulatoryReference = updatedMp.ambulatoryReference;
        persistedMp.procedureType = updatedMp.procedureType;
        persistedMp.maintDriverAgency = updatedMp.maintDriverAgency;
        persistedMp.maintDriver = updatedMp.maintDriver;
        persistedMp.maintDriverPara = updatedMp.maintDriverPara;
        persistedMp.eProcedureOccupancyTypes = updatedMp.eProcedureOccupancyTypes;
        persistedMp.skillRef = updatedMp.skillRef;
        persistedMp.ipiCandidate = updatedMp.ipiCandidate;
        persistedMp.ipiNotes = updatedMp.ipiNotes;

        maintenanceProcedureDao.update(persistedMp);
    }

    public MaintenanceProcedure getProcedureByLogicalKey(String procedureIdentifier,
                                                         String authoritativeSourceId,
                                                         String owningOrganizationId) {
        if (procedureIdentifier == null || (authoritativeSourceId == null && owningOrganizationId == null)) {
            throw new ApplicationException(
                    "Must specify procedureIdentifier, and either authoritativeSourceId and/or owningOrganizationId");
        }
        return maintenanceProcedureDao.findByLogicalKey(procedureIdentifier, authoritativeSourceId, owningOrganizationId);
    }

    public MaintenanceProcedure getProcedureByLogicalKeyIncludingDeleted(String procedureIdentifier,
                                                                         String authoritativeSourceId,
                                                                         String owningOrganizationId) {
        if (procedureIdentifier == null || (authoritativeSourceId == null && owningOrganizationId == null)) {
            throw new ApplicationException(
                    "Must specify procedureIdentifier, and either authoritativeSourceId and/or owningOrganizationId");
        }
        return maintenanceProcedureDao.findByLogicalKeyIncludingDeleted(
                procedureIdentifier, authoritativeSourceId, owningOrganizationId);
    }

    public List<MaintenanceProcedure> findByOrgAndProcTypeAndDmlssSerial(String owningOrgId,
                                                                         String procedureType,
                                                                         Integer dmlssProcSerial) {
        return maintenanceProcedureDao.findByOrgAndProcTypeAndDmlssSerial(owningOrgId, procedureType, dmlssProcSerial);
    }

    public FacilitySubsystemRef getFacilitySubsystemRefByCode(String code) {
        FacilitySubsystemRef ref = null;
        FacilitySubsystem facilitySubsystem = facilitySubsystemDao.findByCode(code);
        if (facilitySubsystem != null) {
            ref = facilitySubsystem.getRef();
        }
        return ref;
    }

    public FacilitySystemRef getFacilitySystemRefByCode(String code) {
        FacilitySystemRef ref = null;
        FacilitySystem facilitySystem = facilitySystemDao.findByCode(code);
        if (facilitySystem != null) {
            ref = facilitySystem.getRef();
        }
        return ref;
    }

    public Nomenclature findNomenclatureByCodeAndText(String code, String text) {
        return nomenclatureDao.findByCodeAndText(code, text);
    }

    public NomenclatureRef getNomenclatureRefByCodeAndText(String code, String text) {
        NomenclatureRef ref = null;
        Nomenclature nomenclature = findNomenclatureByCodeAndText(code, text);
        if (nomenclature != null) {
            ref = nomenclature.getRef();
        }
        return ref;
    }

    public long getProcedureCountByNomenclature(String nomenclatureId) {
        return maintenanceProcedureDao.getProcedureCountByNomenclature(nomenclatureId, getCurrentUser().currentOrgId);
    }

    public long getCountByRegulatoryComplianceActionAndScope(String regulatoryComplianceActionId, List<String> orgIds) {
        return maintenanceProcedureDao.getCountByRegulatoryComplianceActionAndScope(regulatoryComplianceActionId, orgIds);
    }

    public long getCountByRegulatoryComplianceCodeAndScope(String regulatoryComplianceCodeId, List<String> orgIds) {
        return maintenanceProcedureDao.getCountByRegulatoryComplianceCodeAndScope(regulatoryComplianceCodeId, orgIds);
    }

    public List<MaintenanceProcedure> getMaintenanceProcedureDetailsList(DetailSearchCriteria searchCriteria) {
        return maintenanceProcedureDao.getMaintenanceProcedureDetailsList(searchCriteria);
    }

    public List<String> migrateAuthoritativeProcedure(AuthoritativeProcedure procedure) {

        MaintenanceProcedure maintenanceProcedure =
                maintenanceProcedureDao.findByLogicalKey(
                        procedure.procedureIdentifier, procedure.authoritativeSourceRef.getId(), null);
        List<String> errors;
        if (maintenanceProcedure == null) {
            maintenanceProcedure = new MaintenanceProcedure();
            maintenanceProcedure.frequencyRef = procedure.frequencyRef;
            maintenanceProcedure.authoritativeSourceRef = procedure.authoritativeSourceRef;
            errors = convertAuthoritativeProcedure(procedure, maintenanceProcedure, true);
            if (errors.isEmpty()) {
                maintenanceProcedureDao.insert(maintenanceProcedure);
            }
        } else {
            errors = convertAuthoritativeProcedure(procedure, maintenanceProcedure, false);
            if (errors.isEmpty()) {
                maintenanceProcedureDao.update(maintenanceProcedure);
            }
        }
        return errors;
    }

    List<String> convertAuthoritativeProcedure(AuthoritativeProcedure procedure, MaintenanceProcedure maintProc, boolean isNew) {

        final String NOT_APPLICABLE = "Not Applicable";
        List<String> errors = new ArrayList<>();
        Map<String, String> replacements = new HashMap<>();
        replacements.put("STD", "Standard");
        replacements.put("N/A", NOT_APPLICABLE);
        replacements.put("NA", NOT_APPLICABLE);
        List<String> excludes = new ArrayList<>();
        SentenceCaseTransformer sentenceCaseTransformer = new SentenceCaseTransformer(excludes, replacements);
        TitleCaseTransformer titleCaseTransformer = new TitleCaseTransformer(excludes, replacements);

        maintProc.accreditationParagraph = procedure.accreditationParagraph;
        maintProc.accreditationReference = procedure.accreditationReference;
        maintProc.agencyName = stringUtil.transformString(procedure.agencyName, titleCaseTransformer);

        String val = procedure.assemblyCategory.split(" ")[0];
        AssemblyCategory assemblyCategory = assemblyCategoryDao.getByCode(val);
        if (assemblyCategory == null) {
            errors.add(String.format(MESSAGE_STRING, procedure.procedureIdentifier, "Assembly category", val));
            errors.add("Assembly category not found - " + val);
        } else {
            maintProc.assemblyCategoryRef = assemblyCategory.getRef();
        }

        maintProc.estimatedLaborHours = Float.parseFloat(procedure.estimatedLaborHours);

        val = procedure.facilitySubsystem.split(" ")[0];
        FacilitySubsystem facilitySubsystem = facilitySubsystemDao.findByCode(val);
        if (facilitySubsystem == null) {
            errors.add(String.format(MESSAGE_STRING, procedure.procedureIdentifier, "facility subsystem", val));
        } else {
            maintProc.facilitySubsystemRef = facilitySubsystem.getRef();
        }

        val = procedure.facilitySystem.split(" ")[0];
        FacilitySystem facilitySystem = facilitySystemDao.findByCode(val);
        if (facilitySystem == null) {
            errors.add(String.format(MESSAGE_STRING, procedure.procedureIdentifier, "facility system", val));
        } else {
            maintProc.facilitySystemRef = facilitySystem.getRef();
        }

        maintProc.ipiCandidate = stringUtil.convertYesNoStringToBoolean(procedure.ipiCandidate);
        maintProc.ipiNotes = stringUtil.transformString(procedure.ipiNotes, titleCaseTransformer);
        if (StringUtil.isBlankOrNull(maintProc.ipiNotes)) {
            maintProc.ipiNotes = NOT_APPLICABLE;
        }
        maintProc.maintDriver = procedure.maintDriver;
        maintProc.maintDriverAgency = stringUtil.transformString(procedure.maintDriverAgency, titleCaseTransformer);
        maintProc.maintDriverPara = procedure.maintDriverPara;
        maintProc.ambulatoryParagraph = procedure.ambulatoryParagraph;
        maintProc.ambulatoryReference = procedure.ambulatoryReference;

        String nomValue = procedure.nomenclature.trim();
        int spacePos = nomValue.indexOf(' ');
        String nomenclatureCode = nomValue.substring(0, spacePos).trim();
        String nomenclatureText = nomValue.substring(spacePos + 1).trim();

        Nomenclature nomenclature = nomenclatureDao.findByCodeAndText(nomenclatureCode, nomenclatureText);
        if (nomenclature == null) {
            errors.add(String.format(MESSAGE_STRING, procedure.procedureIdentifier, "nomenclature", procedure.nomenclature));
        } else {
            maintProc.nomenclatureRef = nomenclature.getRef();
        }

        maintProc.procedureIdentifier = procedure.procedureIdentifier;
        maintProc.procedureType = stringUtil.transformString(procedure.procedureType, titleCaseTransformer);
        maintProc.serviceSpecificMaint = stringUtil.transformString(procedure.serviceSpecificMaint, titleCaseTransformer);

        List<Skill> skills = skillDao.findByCode(procedure.specialtyShop);
        Skill skill = skills.get(0);
        if (skill == null) {
            errors.add(String.format(MESSAGE_STRING, procedure.procedureIdentifier, "specialty shop", procedure.specialtyShop));
        } else {
            maintProc.skillRef = skill.getRef();
        }

        maintProc.safetyPrecautions = stringUtil.
                transformString(procedure.safetyPrecautions, sentenceCaseTransformer);
        maintProc.tasks = convertProcedureTasks(procedure.tasks, sentenceCaseTransformer);

        String toolsAndMateriel = stringUtil.
                transformString(procedure.toolsAndMateriel, sentenceCaseTransformer);
        if (!isNew) {
            maintProc.toolsAndMaterials = new ArrayList<>();
        }
        maintProc.toolsAndMaterials.add(new ToolsAndMaterial(toolsAndMateriel));

        maintProc.isActive = true;

        return errors;
    }

    List<String> convertProcedureTasks(String tasks, SentenceCaseTransformer sentenceCaseTransformer) {

        String[] taskArray = tasks.split("[0-9]\\. ");

        List<String> convertedTasks = new ArrayList<>();
        for (String val : taskArray) {
            if (val != null && val.trim().length() > 0) {
                String convertedString = stringUtil.transformString(val, sentenceCaseTransformer);
                convertedTasks.add(convertedString);
            }
        }

        return convertedTasks;
    }

    public SearchResult<MaintenanceProcedureSummary> findMaintenanceProcedures(SearchInput searchInput) {
        SearchResult<MaintenanceProcedureSummary> searchResult = new SearchResult<>();
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("maintenanceProcedureSearchFacetCategories"));
        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("maintenanceProcedureSearchCriteriaFields"));
        applyAuthoritativeFilter(searchInput, criteriaMap);
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("maintenanceProcedureSearchTextFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("maintenanceProcedureSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("maintenanceProcedureSearchSortFields"));
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));

        List<Document> returnDocuments = maintenanceProcedureSummaryDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, MaintenanceProcedureSummary.class, searchResult);

        return searchResult;
    }

    private void applyAuthoritativeFilter(SearchInput searchInput, Map<String, SearchCategory> criteriaMap) {
        Optional<SearchCriterion> authoritativeProcedures = searchInput.searchCriteria.stream()
                .filter(searchCriteria -> AUTHORITATIVE.equals(searchCriteria.propName))
                .findFirst();
        String authoritativeFilterValue = "";
        SearchCategory authoritativeCategory = criteriaMap.get(AUTHORITATIVE);

        if (authoritativeProcedures.isPresent()
                && authoritativeProcedures.get().propValues != null
                && authoritativeProcedures.get().propValues.length > 0
                && authoritativeProcedures.get().propValues[0] != null) {
            authoritativeFilterValue = authoritativeProcedures.get().propValues[0].toString();
            authoritativeProcedures.get().propValues[0] = null;
        }

        if ("Yes".equals(authoritativeFilterValue)) {
            authoritativeCategory.customizedBson = "authoritativeSourceRef : {$exists: true}";
        } else if ("No".equals(authoritativeFilterValue)) {
            searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);
            authoritativeCategory.customizedBson = "authoritativeSourceRef : {$exists: false}";
        } else if (!OrganizationConstants.DEV_ORG_ID.equals(getCurrentUser().currentOrgId)) {
            StringBuilder customizedBson = new StringBuilder(100);
            customizedBson.append("$or: [");
            customizedBson.append("{\"owningOrganizationRef.ancestry\" : {$regex: \"");
            customizedBson.append(searchHelper.buildContainsRegex(getCurrentUser().currentOrgId));
            customizedBson.append("\"}},");

            customizedBson.append("{authoritativeSourceRef : {$exists: true}}]");
            authoritativeCategory.customizedBson = customizedBson.toString();
        } else {
            searchInput.searchCriteria.removeIf(searchCriteria -> AUTHORITATIVE.equals(searchCriteria.propName));
        }
    }

    public ESearchEngine getMaintenanceProcedureSearchEngine() {
        String workOrderSearchEngine = getConfigValue("maintenanceProcedureSearchEngine");

        if (workOrderSearchEngine != null) {
            return searchHelper.getSearchEngine(workOrderSearchEngine);
        } else {
            return null;
        }
    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public Integer getMaxUploadSize() {
        String rawValue = getConfigValue("maximumFileUploadSize");
        if (!StringUtil.isEmptyOrNull(rawValue)) {
            return Integer.valueOf(rawValue);
        }
        return null;
    }

    public MaintenanceProcedure cloneProcedure(String id) {
        MaintenanceProcedure cloned = maintenanceProcedureDao.findById(id);

        Note note = new Note();
        note.dateCreated = new Date();
        note.firstName = "";
        note.lastName = "";
        note.noteId = ObjectId.get().toHexString();
        note.section = "";
        note.noteText = "Procedure created from ProcedureIdentifier - " + cloned.procedureIdentifier;

        cloned._id = null;
        cloned.procedureIdentifier = null;
        cloned.clonedProcedureId = id;
        cloned.authoritativeSourceRef = null;
        cloned.notes.add(note);
        return cloned;
    }

    public MaintenanceProcedure setProcedureIsActive(String id, boolean isActive) {
        return maintenanceProcedureDao.setProcedureIsActive(id, isActive);
    }

    public void setProcedureIsDeleted(String id) {
        // TODO: Before deleting make sure this procedure is not referenced by another collection
        maintenanceProcedureDao.deleteById(id);
    }

    public MaintenanceProcedure findById(String id) {
        return maintenanceProcedureDao.findById(id);
    }

    public List<MaintenanceProcedure> findByIds(List<String> ids) {
        return maintenanceProcedureDao.findByIds(ids);
    }

    public MaintenanceProcedure save(MaintenanceProcedure procedure) {
        return maintenanceProcedureDao.save(procedure);
    }

    public List<ItemRecipient> getItemRecipients() {
        return itemRecipientDao.findAll();
    }

    public List<MaintenanceProcedure> getProceduresForAssemblyCategory(String id) {
        return maintenanceProcedureDao.getProceduresForAssemblyCategory(id, getCurrentUser().currentOrgId);
    }

    public List<MaintenanceProcedure> getProceduresForFrequency(String id) {
        return maintenanceProcedureDao.getProceduresForFrequency(id, getCurrentUser().currentOrgId);
    }

    public List<MaintenanceProcedure> getProceduresForOrganization(String id) {
        return maintenanceProcedureDao.getProceduresForOrganization(id);
    }

    public List<MaintenanceProcedure> getProceduresForFacilitySystem(String id) {
        return maintenanceProcedureDao.getProceduresForFacilitySystem(id, getCurrentUser().currentOrgId);
    }

    public List<MaintenanceProcedure> getProceduresForFacilitySubsystem(String id) {
        return maintenanceProcedureDao.getProceduresForFacilitySubsystem(id, getCurrentUser().currentOrgId);
    }

    public List<MaintenanceProcedure> getProceduresForNomenclature(String id) {
        return maintenanceProcedureDao.getProceduresForNomenclature(id, getCurrentUser().currentOrgId);
    }

    public List<MaintenanceProcedureRef> getProcedureRefsWithSameNomenclature(String nomenclatureId) {
        return getProceduresForNomenclature(nomenclatureId).stream()
                .map(MaintenanceProcedure::getRef).collect(Collectors.toList());
    }

    public List<MaintenanceProcedure> getRegulatoryComplianceProcedures() {
        return maintenanceProcedureDao.getRegulatoryComplianceProcedures(getCurrentUser().currentOrgId);
    }

    public List<MaintenanceProcedureRef> getRegulatoryComplianceProcedureRefs() {
        return getRegulatoryComplianceProcedures().stream()
                .map(MaintenanceProcedure::getRef).collect(Collectors.toList());
    }

    public NomenclatureRef getNomenclatureRef(String id) {
        return nomenclatureDao.findById(id).getRef();
    }

    public List<Nomenclature> getNomenclatures(String searchInput) {
        searchInput = searchInput.trim().replaceAll(REGEX, " ");
        boolean firstToken = true;
        StringBuilder patternString = new StringBuilder();
        String[] tokenArray = searchInput.split("\\s+");
        for (String token : tokenArray) {
            token = token.trim();
            if (token.length() < 1) continue;
            if (firstToken) {
                patternString = new StringBuilder(token);
                firstToken = false;
            } else {
                patternString.append("|").append(token);
            }
        }
        Pattern pattern = Pattern.compile(patternString.toString(), Pattern.CASE_INSENSITIVE);

        return nomenclatureDao.getNomenclaturesByPattern(pattern);
    }

    public RegulatoryComplianceAction addRegulatoryComplianceAction(RegulatoryComplianceAction action) {
        return regulatoryComplianceActionDao.insert(action);
    }

    public RegulatoryComplianceAction updateRegulatoryComplianceAction(RegulatoryComplianceAction action) {
        return regulatoryComplianceActionDao.update(action);
    }

    public void deleteRegulatoryComplianceAction(String actionId) {
        regulatoryComplianceActionDao.deleteById(actionId);
    }

    public List<RegulatoryComplianceAction> getRegulatoryComplianceActions() {
        return regulatoryComplianceActionDao.getRegulatoryComplianceActions();
    }

    public RegulatoryComplianceAction getRegulatoryComplianceActionById(String id) {
        return regulatoryComplianceActionDao.findById(id);
    }

    public RegulatoryComplianceAction getRegulatoryComplianceActionByName(String name) {
        return regulatoryComplianceActionDao.findByNameIgnoreCase(name);
    }

    public RegulatoryComplianceCode addRegulatoryComplianceCode(RegulatoryComplianceCode code) {
        return regulatoryComplianceCodeDao.insert(code);
    }

    public RegulatoryComplianceCode updateRegulatoryComplianceCode(RegulatoryComplianceCode code) {
        return regulatoryComplianceCodeDao.update(code);
    }

    public void deleteRegulatoryComplianceCode(String codeId) {
        regulatoryComplianceCodeDao.deleteById(codeId);
    }

    public List<RegulatoryComplianceCode> getRegulatoryComplianceCodes() {
        return regulatoryComplianceCodeDao.getRegulatoryComplianceCodes();
    }

    public RegulatoryComplianceCode getRegulatoryComplianceCodeById(String id) {
        return regulatoryComplianceCodeDao.findById(id);
    }

    public RegulatoryComplianceCode getRegulatoryComplianceCodeByName(String name) {
        return regulatoryComplianceCodeDao.findByNameIgnoreCase(name);
    }

    public List<RegulatoryComplianceSubject> getRegulatoryComplianceSubjects() {
        return regulatoryComplianceSubjectDao.findAll();
    }

    public AssemblyCategory addAssemblyCategory(AssemblyCategory assemblyCategory) {
        return assemblyCategoryDao.insert(assemblyCategory);

    }

    public AssemblyCategory updateAssemblyCategory(AssemblyCategory assemblyCategory) {
        return assemblyCategoryDao.update(assemblyCategory);
    }

    public void deleteAssemblyCategory(String assemblyCategoryId) {
        AssemblyCategory assemblyCategory = assemblyCategoryDao.findById(assemblyCategoryId);
        if (assemblyCategory != null) {
            assemblyCategoryDao.delete(assemblyCategory);
        }
    }

    public List<AssemblyCategory> getAllAssemblyCategories() {
        return assemblyCategoryDao.findAll();
    }

    public AssemblyCategory getAssemblyCategoryById(String id) {
        return assemblyCategoryDao.findById(id);
    }

    public AssemblyCategoryRef getAssemblyCategoryRefByCode(String code) {
        AssemblyCategoryRef ref = null;
        AssemblyCategory assemblyCategory = assemblyCategoryDao.getByCode(code);
        if (assemblyCategory != null) {
            ref = assemblyCategory.getRef();
        }
        return ref;
    }

    public AssemblyCategory getAssemblyCategoryByCodeAndDescription(String code, String description) {
        return assemblyCategoryDao.findByCodeAndDescriptionIgnoreCase(code, description);
    }

    public void loadAssemblyCategory(AssemblyCategory assemblyCategory) {
        AssemblyCategory persistedAssemblyCat = assemblyCategoryDao.findById(assemblyCategory.getId());
        if (persistedAssemblyCat == null) {
            assemblyCategoryDao.insert(assemblyCategory, false);
        } else {
            updateAssemblyCategory(assemblyCategory);
        }
    }

    public void loadFacilitySubsystem(FacilitySubsystem facilitySubsystem) {
        FacilitySubsystem persisted = facilitySubsystemDao.findById(facilitySubsystem.getId());
        if (persisted == null) {
            facilitySubsystemDao.insert(facilitySubsystem, false);
        } else {
            updateFacilitySubsystem(facilitySubsystem);
        }
    }

    public void loadFacilitySystem(FacilitySystem facilitySystem) {
        FacilitySystem persisted = facilitySystemDao.findById(facilitySystem.getId());
        if (persisted == null) {
            facilitySystemDao.insert(facilitySystem, false);
        } else {
            updateFacilitySystem(facilitySystem);
        }
    }

    public FacilitySubsystem addFacilitySubsystem(FacilitySubsystem facilitySubsystem) {
        facilitySubsystem.isActive = true;
        return facilitySubsystemDao.insert(facilitySubsystem);
    }

    public FacilitySubsystem updateFacilitySubsystem(FacilitySubsystem facilitySubsystem) {
        return facilitySubsystemDao.update(facilitySubsystem);
    }

    public void deleteFacilitySubsystem(String facilitySubsystemId) {
        FacilitySubsystem facilitySubsystem = facilitySubsystemDao.findById(facilitySubsystemId);
        if (facilitySubsystem != null) {
            facilitySubsystemDao.delete(facilitySubsystem);
        }
    }

    public List<FacilitySubsystem> getAllFacilitySubsystems() {
        return facilitySubsystemDao.findAllActive();
    }

    public FacilitySubsystem getFacilitySubsystemById(String id) {
        return facilitySubsystemDao.findById(id);
    }

    public FacilitySubsystem getFacilitySubsystemByCodeAndDescription(String code, String description) {
        return facilitySubsystemDao.findByCodeAndDescriptionIgnoreCase(code, description);
    }

    public FacilitySystem addFacilitySystem(FacilitySystem facilitySystem) {
        facilitySystem.isActive = true;
        return facilitySystemDao.insert(facilitySystem);
    }

    public FacilitySystem updateFacilitySystem(FacilitySystem facilitySystem) {
        return facilitySystemDao.update(facilitySystem);
    }

    public void deleteFacilitySystem(String facilitySystemId) {
        FacilitySystem facilitySystem = facilitySystemDao.findById(facilitySystemId);
        if (facilitySystem != null) {
            facilitySystemDao.delete(facilitySystem);
        }
    }

    public List<FacilitySystem> getAllFacilitySystems() {
        return facilitySystemDao.findAllActive();
    }

    public FacilitySystem getFacilitySystemById(String id) {
        return facilitySystemDao.findById(id);
    }

    public FacilitySystem getFacilitySystemByCodeAndDescription(String code, String description) {
        return facilitySystemDao.findByCodeAndDescriptionIgnoreCase(code, description);
    }

    public Attachment saveAttachment(String id, Attachment attachmentToSave) {
        MaintenanceProcedure maintenanceProcedure = findById(id);
        Attachment returnVal = new Attachment();

        if (maintenanceProcedure != null) {
            boolean attachmentFound = false;
            //This is updating the existing attachment with a new description
            for (int i = 0; i < maintenanceProcedure.attachments.size(); i++) {
                if (attachmentToSave.fileRef.fileId.equals(maintenanceProcedure.attachments.get(i).fileRef.fileId)) {
                    maintenanceProcedure.attachments.set(i, attachmentToSave);
                    attachmentFound = true;
                    break;
                }
            }
            //This is adding the attachment to the array if it doesn't already exist
            if (!attachmentFound) {
                maintenanceProcedure.attachments.add(attachmentToSave);
            }
            maintenanceProcedure = maintenanceProcedureDao.save(maintenanceProcedure);

            // Return the updated attachment
            for (int i = 0; i < maintenanceProcedure.attachments.size(); i++) {
                if (attachmentToSave.fileRef.fileId.equals(maintenanceProcedure.attachments.get(i).fileRef.fileId)) {
                    returnVal = maintenanceProcedure.attachments.get(i);
                    break;
                }
            }
        }

        return returnVal;
    }

    public List<Attachment> removeAttachment(String id, @NotNull String fileId) {
        MaintenanceProcedure maintenanceProcedure = findById(id);

        int attachmentIndex = 0;
        Attachment removeAttachment = null;

        List<Attachment> attachments = maintenanceProcedure.attachments;
        for (Attachment attachment : attachments) {
            if (attachment.fileRef != null && attachment.fileRef.fileId.equalsIgnoreCase(fileId)) {
                removeAttachment = attachment;
                break;
            } else {
                attachmentIndex++;
            }
        }

        List<Attachment> returnAttach = new ArrayList<>();
        if (removeAttachment != null) {
            attachments.remove(attachmentIndex);
            returnAttach = (maintenanceProcedureDao.save(maintenanceProcedure)).attachments;
        }

        return returnAttach;
    }

    public MaintenanceProcedure saveToolsAndMaterials(String id, List<ToolsAndMaterial> toolsAndMaterials) {
        return maintenanceProcedureDao.setToolsAndMaterials(id, toolsAndMaterials);
    }

    public MaintenanceProcedure saveResources(String id, List<Resource> resources) {
        for (Resource resource : resources) {
            if (StringUtil.isEmptyOrNull(resource.id)) {
                resource.id = stringUtil.getUUID();
            }
        }
        return maintenanceProcedureDao.setResources(id, resources);
    }

    public MaintenanceProcedure saveReview(String id, Review review) {
        return maintenanceProcedureDao.setReview(id, review);
    }

    public MaintenanceProcedure saveProcedureHeader(MaintenanceProcedure procedure) {
        MaintenanceProcedure persisted = findById(procedure.getId());

        persisted.nomenclatureRef = procedure.nomenclatureRef;
        persisted.procedureIdentifier = procedure.procedureIdentifier;
        persisted.frequencyRef = procedure.frequencyRef;
        persisted.skillRef = procedure.skillRef;
        persisted.eProcedureOccupancyTypes = procedure.eProcedureOccupancyTypes;
        persisted.procedureType = procedure.procedureType;
        persisted.itemRecipient = procedure.itemRecipient;
        persisted.regulatoryComplianceActionRef = procedure.regulatoryComplianceActionRef;
        persisted.regulatoryComplianceCodeRef = procedure.regulatoryComplianceCodeRef;
        persisted.regulatoryComplianceSubject = procedure.regulatoryComplianceSubject;
        persisted.regulatoryParagraphNumber = procedure.regulatoryParagraphNumber;
        persisted.regulatoryParagraphText = procedure.regulatoryParagraphText;
        persisted.estimatedLaborHours = procedure.estimatedLaborHours;
        persisted.estimatedMaterialCost = procedure.estimatedMaterialCost;
        persisted.owningOrganizationRef = procedure.owningOrganizationRef;
        persisted.agencyName = procedure.agencyName;
        persisted.maintDriver = procedure.maintDriver;
        persisted.maintDriverAgency = procedure.maintDriverAgency;
        persisted.maintDriverPara = procedure.maintDriverPara;
        persisted.accreditationParagraph = procedure.accreditationParagraph;
        persisted.accreditationReference = procedure.accreditationReference;
        persisted.ambulatoryParagraph = procedure.ambulatoryParagraph;
        persisted.ambulatoryReference = procedure.ambulatoryReference;
        persisted.isActive = procedure.isActive;
        persisted.assemblyCategoryRef = procedure.assemblyCategoryRef;
        persisted.facilitySystemRef = procedure.facilitySystemRef;
        persisted.facilitySubsystemRef = procedure.facilitySubsystemRef;
        persisted.serviceSpecificMaint = procedure.serviceSpecificMaint;
        persisted.ipiCandidate = procedure.ipiCandidate;
        persisted.ipiNotes = procedure.ipiNotes;

        return maintenanceProcedureDao.save(persisted);
    }

    public List<SpecialtyRef> getAllSpecialties() {
        List<Specialty> specialtyShops = specialtyDao.findAll();
        List<SpecialtyRef> refs = new ArrayList<>();
        for (Specialty specialtyShop : specialtyShops) {
            refs.add(specialtyShop.getRef());
        }
        return refs;
    }

    public MaintenanceProcedureSummary getMaintenanceProcedureSummaryById(String id) {
        return maintenanceProcedureSummaryDao.findById(id);
    }


    public MaintenanceProcedure saveTasks(String id, List<String> tasks) {
        return maintenanceProcedureDao.saveTasks(id, tasks);
    }

    public MaintenanceProcedure saveSafety(String id, String editSafety) {
        return maintenanceProcedureDao.saveSafety(id, editSafety);
    }

    public Skill addSkill(Skill skill) {
        return skillDao.insert(skill);
    }

    public Skill updateSkill(Skill skill) {
        return skillDao.update(skill);
    }

    public void deleteSkill(String skillId) {
        Skill skill = skillDao.findById(skillId);
        if (skill != null) {
            skillDao.delete(skill);
        }
    }

    public void loadSkill(Skill skill) {
        Skill persistedSkill = skillDao.findById(skill.getId());
        if (persistedSkill == null) {
            skillDao.insert(skill, false);
        } else {
            updateSkill(skill);
        }
    }

    public List<Skill> getAllSkills() {
        return skillDao.findAllWithDefaultSort();
    }

    public Skill getSkillById(String id) {
        return skillDao.findById(id);
    }

    public Skill getSkillByCodeAndName(String code, String name) {
        return skillDao.findByCodeAndNameIgnoreCase(code, name);
    }

    public SkillRef getSkillRefByCode(String code) {
        SkillRef ref = null;
        List<Skill> skills = skillDao.findByCode(code);
        // TODO Better handle possibility of multiple skills w/same code (since skills will go beyond just asset area)
        if (!ListUtil.isEmpty(skills)) {
            ref = skills.get(0).getRef();
        }
        return ref;
    }

    public SkillRef getSkillRefByCodeOrNameIgnoreCase(String value) {
        SkillRef ref = null;
        List<Skill> skills = skillDao.findByCodeIgnoreCase(value);

        if (!ListUtil.isEmpty(skills)) {
            ref = skills.get(0).getRef();
        } else {
            skills = skillDao.findByNameIgnoreCase(value);
            if (!ListUtil.isEmpty(skills)) {
                ref = skills.get(0).getRef();
            }
        }
        return ref;
    }

    public List<MaintenanceProcedure> getProceduresForSkill(String id) {
        return maintenanceProcedureDao.getProceduresForSkill(id, getCurrentUser().currentOrgId);
    }

    public MaintenanceProcedure saveNote(String id, Note note) {
        return maintenanceProcedureDao.saveNote(id, note);
    }

    public MaintenanceProcedure removeNote(String id, Note note) {
        return maintenanceProcedureDao.removeNote(id, note);
    }

    public MaintenanceProcedure saveInspection(String id, String candidate, String notes) {
        return maintenanceProcedureDao.saveInspection(id, candidate, notes);
    }

    public List<MaintenanceProcedure> getProceduresByAuthoritativeSourceId(String id) {
        return maintenanceProcedureDao.getProceduresByAuthoritativeSourceId(id);
    }

    public MaintenanceProcedure saveNewProcedure(MaintenanceProcedure procedure) {
        return maintenanceProcedureDao.insert(procedure);
    }

    public boolean procedureIdentifierExists(String procedureIdentifier, String owningOrgId) {
        boolean exists = false;

        try {
            List<MaintenanceProcedure> list = maintenanceProcedureDao.getByProcedureIdentifier(procedureIdentifier, owningOrgId);
            if (!list.isEmpty()) {
                exists = true;
            }
        } catch (MongoWriteException ex) {
            if (ex.getMessage().contains("E11000 duplicate key error collection")) {
                exists = true;
            } else {
                throw ex;
            }
        }

        return exists;
    }

    public MaintenanceProcedure saveAssemblyCategoryRef(String id, AssemblyCategoryRef assemblyCategoryRef) {
        return maintenanceProcedureDao.saveAssemblyCategoryRef(id, assemblyCategoryRef);
    }

    public MaintenanceProcedure saveAuthoritativeSourceRef(String id, AuthoritativeSourceRef authoritativeSourceRef) {
        return maintenanceProcedureDao.saveAuthoritativeSourceRef(id, authoritativeSourceRef);
    }

    public MaintenanceProcedure saveFacilitySystemRef(String id, FacilitySystemRef facilitySystemRef) {
        return maintenanceProcedureDao.saveFacilitySystemRef(id, facilitySystemRef);
    }

    public MaintenanceProcedure saveFacilitySubsystemRef(String id, FacilitySubsystemRef facilitySubsystemRef) {
        return maintenanceProcedureDao.saveFacilitySubsystemRef(id, facilitySubsystemRef);
    }

    public MaintenanceProcedure saveFrequencyRef(String id, FrequencyRef frequencyRef) {
        return maintenanceProcedureDao.saveFrequencyRef(id, frequencyRef);
    }

    public MaintenanceProcedure saveNomenclatureRef(String id, NomenclatureRef nomenclatureRef) {
        return maintenanceProcedureDao.saveNomenclatureRef(id, nomenclatureRef);
    }

    public MaintenanceProcedure saveOwningOrganizationRef(String id, OrganizationRef owningOrganizationRef) {
        return maintenanceProcedureDao.saveOwningOrganizationRef(id, owningOrganizationRef);
    }

    public MaintenanceProcedure saveSkillRef(String id, SkillRef skillRef) {
        return maintenanceProcedureDao.saveSkillRef(id, skillRef);
    }

    public void processOrganizationRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        OrganizationRef organizationRef =
                jsonUtil.deserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);

        id = organizationRef.getId();

        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
            affectedRecords = maintenanceProcedureDao.deleteOwningOrganizationRef(organizationRef);
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedRecords = maintenanceProcedureDao.updateOwningOrganizationRef(organizationRef);
        } else {
            throw new ApplicationException(UNABLE_TO_DETERMINE_DATA_REF);
        }

        logger.info("Processed {} MaintenanceProcedure records for {} of owningOrganizationRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, organizationRef.getId());

        affectedRecords = regulatoryComplianceActionDao.updateOrgRefs(organizationRef);
        logger.info("Updated {} {} in {} RegulatoryComplianceAction(s)", refObjectName, id, affectedRecords);

        affectedRecords = regulatoryComplianceCodeDao.updateOrgRefs(organizationRef);
        logger.info("Updated {} {} in {} RegulatoryComplianceCode(s)", refObjectName, id, affectedRecords);

    }

    public void processFrequencyRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        FrequencyRef frequencyRef =
                jsonUtil.deserialize(dataReferenceUpdate.getObject(), FrequencyRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
            affectedRecords = maintenanceProcedureDao.deleteFrequencyRef(frequencyRef);
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedRecords = maintenanceProcedureDao.updateFrequencyRef(frequencyRef);
        } else {
            throw new ApplicationException(UNABLE_TO_DETERMINE_DATA_REF);
        }

        logger.info("Processed {} MaintenanceProcedure records for {} of frequencyRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, frequencyRef.getId());
    }

    public void processRegulatoryComplianceActionRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        RegulatoryComplianceActionRef regulatoryComplianceActionRef =
                jsonUtil.deserialize(dataReferenceUpdate.getObject(), RegulatoryComplianceActionRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords;

        if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedRecords = maintenanceProcedureDao.updateRegulatoryComplianceActionRef(regulatoryComplianceActionRef);
        } else {
            throw new ApplicationException(UNABLE_TO_DETERMINE_DATA_REF);
        }

        logger.info("Processed {} MaintenanceProcedure records for {} of regulatoryComplianceActionRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, regulatoryComplianceActionRef.getId());
    }

    public void processRegulatoryComplianceCodeRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        RegulatoryComplianceCodeRef regulatoryComplianceCodeRef =
                jsonUtil.deserialize(dataReferenceUpdate.getObject(), RegulatoryComplianceCodeRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords;

        if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedRecords = maintenanceProcedureDao.updateRegulatoryComplianceCodeRef(regulatoryComplianceCodeRef);
        } else {
            throw new ApplicationException(UNABLE_TO_DETERMINE_DATA_REF);
        }

        logger.info("Processed {} MaintenanceProcedure records for {} of regulatoryComplianceCodeRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, regulatoryComplianceCodeRef.getId());
    }

    public List<NomenclatureRef> getAllNomenclatureRefs() {
        List<Nomenclature> nomenclatures = nomenclatureDao.getAllNomenclatures();
        List<NomenclatureRef> nomenclatureRefs = new ArrayList<>();
        for (Nomenclature nomenclature : nomenclatures) {
            nomenclatureRefs.add(nomenclature.getRef());
        }
        return nomenclatureRefs;
    }

    public Nomenclature getNomenclatureById(String id) {
        return nomenclatureDao.findById(id);
    }

    public int getBulkUpdateRecordLimit() {
        int limit = 100;
        String rawValue = getConfigValue("bulkUpdateRecordLimit");
        if (!StringUtil.isEmptyOrNull(rawValue)) {
            limit = Integer.parseInt(rawValue);
        }
        return limit;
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

                count = skillDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} Skill(s)", refObjectName, id, count);

                break;
            default:
                logger.warn("no {} case found for switch to update data reference", refObjectName);
                break;
        }
    }
}
