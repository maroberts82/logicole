package logicole.servers.maintenance.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchCriterion;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanRef;
import logicole.common.datamodels.maintenance.procedure.CalibrationTask;
import logicole.common.datamodels.maintenance.procedure.CloneMaintenanceProcedure;
import logicole.common.datamodels.maintenance.procedure.GenericPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureCatalogedPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureGenericPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureMiscellaneousSupply;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureTestEquipmentSpecialTool;
import logicole.common.datamodels.maintenance.procedure.MedicalEquipmentMaintenanceProcedureSummary;
import logicole.common.datamodels.maintenance.procedure.MiscellaneousSupply;
import logicole.common.datamodels.maintenance.procedure.MiscellaneousSupplyRef;
import logicole.common.datamodels.maintenance.procedure.SpecialCharacter;
import logicole.common.datamodels.maintenance.procedure.Task;
import logicole.common.datamodels.maintenance.procedure.TestEquipmentSpecialTool;
import logicole.common.datamodels.maintenance.procedure.TestEquipmentSpecialToolRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.maintenance.business.validator.GenericPartValidator;
import logicole.servers.maintenance.business.validator.MaintenanceProcedureValidator;
import logicole.servers.maintenance.business.validator.MiscellaneousSupplyValidator;
import logicole.servers.maintenance.business.validator.TestEquipmentSpecialToolValidator;
import logicole.servers.maintenance.dao.GenericPartDao;
import logicole.servers.maintenance.dao.MaintenanceConfigurationDao;
import logicole.servers.maintenance.dao.MaintenanceProcedureDao;
import logicole.servers.maintenance.dao.MiscellaneousSupplyDao;
import logicole.servers.maintenance.dao.SpecialCharacterDao;
import logicole.servers.maintenance.dao.TestEquipmentSpecialToolDao;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.AdditionalAnswers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MaintenanceProcedureManagerTest {

    @Spy
    @InjectMocks
    private MaintenanceProcedureManager maintenanceProcedureManager;
    @Mock
    private MaintenanceProcedureDao maintenanceProcedureDao;
    @Mock
    private GenericPartDao genericPartDao;
    @Mock
    private MaintenanceProcedureValidator maintenanceProcedureValidator;
    @Mock
    private TestEquipmentSpecialToolValidator testEquipmentSpecialToolValidator;
    @Mock
    private MaintenanceConfigurationDao maintenanceConfigurationDao;
    @Mock
    private SearchHelper searchHelper;
    @Mock
    public CurrentUserBtRef currentUser;
    @Mock
    public TestEquipmentSpecialToolDao testEquipmentSpecialToolDao;
    @Mock
    public StringUtil stringUtil;
    @Mock
    public SpecialCharacterDao specialCharacterDao;
    @Mock
    private GenericPartValidator genericPartValidator;
    @Mock
    private MiscellaneousSupplyDao miscellaneousSupplyDao;
    @Mock
    private MiscellaneousSupplyValidator miscellaneousSupplyValidator;
    @Mock
    protected ILogger logger;
    @Mock
    public DataReferenceUpdate dataReferenceUpdate;
    @Mock
    public JSONUtil jsonUtil;

    private MaintenanceProcedure maintenanceProcedure;
    private TestEquipmentSpecialTool testEquipmentSpecialTool;
    private final Integer level = 0;

    @Before
    public void setUp() {
        maintenanceProcedure = new MaintenanceProcedure();
        maintenanceProcedure._id = new ObjectId();
        maintenanceProcedure.maintenanceProcedureDomain = EMaintenanceDomain.MEDICAL_EQUIPMENT;
        maintenanceProcedure.managedByNodeRef = new OrganizationRef();
        maintenanceProcedure.managedByNodeRef.id = new ObjectId().toString();
        maintenanceProcedure.derivedFromProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();

        currentUser.currentOrgId = "currentOrgId";
        currentUser.id = "currentUserId";
        currentUser.fullName = "Full Name";
        currentUser.organizationRef = new OrganizationRef();
        currentUser.organizationRef.id = "currentOrgId";
        doReturn(currentUser).when(maintenanceProcedureManager).getCurrentUser();
        when(stringUtil.getUniqueIdentifier()).thenReturn("_UniqueIdentifier");

        testEquipmentSpecialTool = new TestEquipmentSpecialTool();
        testEquipmentSpecialTool.description = "Test";
        testEquipmentSpecialTool._id = new ObjectId();
        testEquipmentSpecialTool.managedByNodeRef = new OrganizationRef();
        testEquipmentSpecialTool.managedByNodeRef.id = "Test";
    }

    @Test
    public void whenFindingById_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.findById(maintenanceProcedure.getId())).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actual = maintenanceProcedureManager.findById(maintenanceProcedure.getId());
        assertSame(maintenanceProcedure, actual);
    }

    @Test
    public void whenCreatingMaintenanceProcedureDraft_shouldReturnMaintenanceProcedure() {
        whenDaoInsertThenReturnMaintenanceProcedure(maintenanceProcedure);
        MaintenanceProcedure actual = maintenanceProcedureManager.createMaintenanceProcedureDraft(maintenanceProcedure);
        assertEquals(maintenanceProcedure, actual);
    }

    private void whenDaoInsertThenReturnMaintenanceProcedure(MaintenanceProcedure maintenanceProcedure) {
        when(maintenanceProcedureDao.insert(maintenanceProcedure)).thenReturn(maintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingMaintenanceProcedureDraft_shouldThrowExceptionIfInvalid() {
        doThrow(new ValidationException("test exception")).when(maintenanceProcedureValidator).validateMaintenanceProcedureDraft(any());
        maintenanceProcedureManager.createMaintenanceProcedureDraft(maintenanceProcedure);
    }

    @Test
    public void whenCreatingMaintenanceProcedureDraft_shouldPopulateAuthor() {
        whenDaoInsertThenReturnMaintenanceProcedure(maintenanceProcedure);
        MaintenanceProcedure actual = maintenanceProcedureManager.createMaintenanceProcedureDraft(maintenanceProcedure);
        assertEquals(currentUser.fullName, actual.author);
    }

    @Test(expected = ValidationException.class)
    public void whenFinalizingMaintenanceProcedureDraft_shouldThrowExceptionIfInvalid() {
        whenFindingById_shouldReturnMaintenanceProcedure();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateFinalizeMaintenanceProcedureDraft(maintenanceProcedure);
        maintenanceProcedureManager.finalizeMaintenanceProcedureDraft(maintenanceProcedure.getId());
    }

    @Test
    public void whenFinalizingMaintenanceProcedureDraft_shouldReturnFinalizedMaintenanceProcedure() {
        MaintenanceProcedure finalizedMaintenanceProcedure = whenFinalizingValidMaintenanceProcedureThenReturnProcedure();
        assertSame(maintenanceProcedure, finalizedMaintenanceProcedure);
    }

    private MaintenanceProcedure whenFinalizingValidMaintenanceProcedureThenReturnProcedure() {
        whenFindingById_shouldReturnMaintenanceProcedure();
        when(maintenanceProcedureDao.update(maintenanceProcedure)).thenAnswer(AdditionalAnswers.returnsFirstArg());
        return maintenanceProcedureManager.finalizeMaintenanceProcedureDraft(maintenanceProcedure.getId());
    }

    @Test
    public void whenFinalizingMaintenanceProcedureDraft_shouldSetIsDraftToFalse() {
        maintenanceProcedure.isDraft = true;
        MaintenanceProcedure finalizedMaintenanceProcedure = whenFinalizingValidMaintenanceProcedureThenReturnProcedure();
        assertFalse(finalizedMaintenanceProcedure.isDraft);
    }

    @Test
    public void whenFinalizingMaintenanceProcedureDraft_shouldUpdateIsActiveToTrue() {
        maintenanceProcedure.isActive = false;
        MaintenanceProcedure finalizedMaintenanceProcedure = whenFinalizingValidMaintenanceProcedureThenReturnProcedure();
        assertTrue(finalizedMaintenanceProcedure.isActive);
    }

    @Test
    public void whenFinalizingMaintenanceProcedureDraft_shouldSoftDeleteLastFinalizedProcedure() {
        MaintenanceProcedure lastFinalizedProcedure = new MaintenanceProcedure();
        lastFinalizedProcedure.versionNumber = 3;
        when(maintenanceProcedureDao.findLastFinalizedProcedureByIdentifier(maintenanceProcedure.procedureIdentifier)).thenReturn(lastFinalizedProcedure);
        lastFinalizedProcedure._id = new ObjectId();
        whenFinalizingValidMaintenanceProcedureThenReturnProcedure();
        verify(maintenanceProcedureDao).deleteById(lastFinalizedProcedure.getId());
    }

    @Test
    public void whenInactivatingMaintenanceProcedure_shouldInactivate() {
        maintenanceProcedure.isActive = true;
        String userOrgNodeId = maintenanceProcedure.managedByNodeRef.getId();

        when(maintenanceProcedureDao.findById(maintenanceProcedure.getId())).thenReturn(maintenanceProcedure);
        when(maintenanceProcedureDao.inactivateMaintenanceProcedure(maintenanceProcedure.getId())).thenReturn(maintenanceProcedure);

        MaintenanceProcedure inactivatedProcedure =
                maintenanceProcedureManager.inactivateMaintenanceProcedure(maintenanceProcedure.getId(), userOrgNodeId);

        assertEquals(maintenanceProcedure, inactivatedProcedure);
        verify(maintenanceProcedureDao, times(1)).findById(maintenanceProcedure.getId());
        verify(maintenanceProcedureValidator, times(1)).validateInactivateMaintenanceProcedure(maintenanceProcedure, userOrgNodeId);
        verify(maintenanceProcedureDao, times(1)).inactivateMaintenanceProcedure(maintenanceProcedure.getId());
    }

    @Test(expected = ValidationException.class)
    public void whenInactivating_shouldThrowExceptionIfInvalid() {
        String userOrgNodeId = maintenanceProcedure.managedByNodeRef.getId();
        when(maintenanceProcedureDao.findById(maintenanceProcedure.getId())).thenReturn(maintenanceProcedure);
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateInactivateMaintenanceProcedure(maintenanceProcedure, userOrgNodeId);
        maintenanceProcedureManager.inactivateMaintenanceProcedure(maintenanceProcedure.getId(), userOrgNodeId);
    }

    @Test
    public void whenCreatingDraftFromId_shouldReturnCreatedDraft() {
        when(maintenanceProcedureDao.findById(maintenanceProcedure.getId())).thenReturn(maintenanceProcedure);
        when(maintenanceProcedureDao.insert(any())).thenAnswer(AdditionalAnswers.returnsFirstArg());
        MaintenanceProcedure draft = maintenanceProcedureManager.createDraftFromId(maintenanceProcedure.getId());
        assertEquals(maintenanceProcedure.procedureIdentifier, draft.procedureIdentifier);
        assertTrue(maintenanceProcedure.isDraft);
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingDraftFromId_shouldThrowExceptionIfInvalid() {
        when(maintenanceProcedureDao.findById(maintenanceProcedure.getId())).thenReturn(maintenanceProcedure);
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateCreateDraftFromProcedure(maintenanceProcedure, currentUser.currentOrgId);
        maintenanceProcedureManager.createDraftFromId(maintenanceProcedure.getId());
    }

    @Test
    public void shouldReturnMaintenanceProcedureWithClonedFieldsNotSetWhenCloningAgencyMaintenanceProcedure() {
        String expectedProcedureIdentifier = "test";
        Integer expectedVersionNumber = 1;
        maintenanceProcedure.maintenancePlanRefs = new ArrayList<>();
        maintenanceProcedure.catalogedParts = new ArrayList<>();
        maintenanceProcedure.genericParts = new ArrayList<>();
        maintenanceProcedure.testEquipmentSpecialTools = new ArrayList<>();
        maintenanceProcedure.miscellaneousSupplies = new ArrayList<>();
        maintenanceProcedure.versionNumber = expectedVersionNumber;
        maintenanceProcedure.derivedFromProcedureSummary.procedureIdentifier = maintenanceProcedure.procedureIdentifier;
        maintenanceProcedure.derivedFromProcedureSummary.versionNumber = expectedVersionNumber;
        maintenanceProcedure.derivedFromProcedureSummary.id = maintenanceProcedure.getId();
        maintenanceProcedure.procedureIdentifier = expectedProcedureIdentifier;
        maintenanceProcedure._id = null;

        whenFindByIdReturnMaintenanceProcedure(maintenanceProcedure.getId());
        whenDaoInsertThenReturnMaintenanceProcedure(maintenanceProcedure);
        CloneMaintenanceProcedure cloneMaintenanceProcedure = new CloneMaintenanceProcedure();
        cloneMaintenanceProcedure.userLevel = 1000;
        cloneMaintenanceProcedure.id = maintenanceProcedure.getId();
        cloneMaintenanceProcedure.isProcedureAgencyLevel = true;
        MaintenanceProcedure actual = maintenanceProcedureManager.clone(cloneMaintenanceProcedure);

        assertSame(maintenanceProcedure.maintenancePlanRefs, actual.maintenancePlanRefs);
        assertSame(maintenanceProcedure.catalogedParts, actual.catalogedParts);
        assertEquals(maintenanceProcedure.genericParts, actual.genericParts);
        assertEquals(maintenanceProcedure.testEquipmentSpecialTools, actual.testEquipmentSpecialTools);
        assertEquals(maintenanceProcedure.miscellaneousSupplies, actual.miscellaneousSupplies);
        assertSame(expectedProcedureIdentifier, actual.derivedFromProcedureSummary.procedureIdentifier);
        assertSame(expectedVersionNumber, actual.derivedFromProcedureSummary.versionNumber);
    }

    public void whenFindByIdReturnMaintenanceProcedure(String id) {
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
    }

    @Test
    public void whenCreatingDraftFromId_shouldIncrementTheVersionNumber() {
        int versionNumber = 1;
        maintenanceProcedure.versionNumber = versionNumber;
        when(maintenanceProcedureDao.findById(maintenanceProcedure.getId())).thenReturn(maintenanceProcedure);
        when(maintenanceProcedureDao.insert(any())).thenAnswer(AdditionalAnswers.returnsFirstArg());
        MaintenanceProcedure draft = maintenanceProcedureManager.createDraftFromId(maintenanceProcedure.getId());
        assertEquals((Integer) (versionNumber + 1), draft.versionNumber);
    }

    @Test
    public void whenSearchingForMaintenanceProcedures_shouldSearchUsingAncestryWhenAgencyLevel() {
        SearchInput searchInput = new SearchInput();
        String ancestry = "test";
        maintenanceProcedureManager.getMaintenanceProcedureSearchResults(searchInput, ancestry, 100);
        verify(searchHelper).includeAncestrySearchCriteria(currentUser.currentOrgId, searchInput);
    }

    @Test
    public void whenGetMedicalEquipmentMaintenanceProcedureSummaries_shouldReturnSummaries() {
        String nodeId = "nodeId";
        MedicalEquipmentMaintenanceProcedureSummary summary1 = new MedicalEquipmentMaintenanceProcedureSummary();
        summary1.id = "id1";
        summary1.procedureTitle = "procedure1";
        summary1.versionNumber = 1;
        List<MedicalEquipmentMaintenanceProcedureSummary> expectedSummaries = List.of(summary1);

        when(maintenanceProcedureDao.getMedicalEquipmentMaintenanceProcedureSummaries(nodeId)).thenReturn(expectedSummaries);
        List<MedicalEquipmentMaintenanceProcedureSummary> returnedSummaries = maintenanceProcedureManager.getMedicalEquipmentMaintenanceProcedureSummaries(nodeId);
        assertEquals(expectedSummaries, returnedSummaries);
    }

    @Test
    public void whenSearchingForMaintenanceProcedures_shouldReturnListOfMaintenanceProcedures() {
        SearchInput searchInput = whenParseMaintenanceProcedureSearchResultsThenSetTotalToOne();
        String ancestry = "test";
        SearchResult<MaintenanceProcedure> actual = maintenanceProcedureManager.getMaintenanceProcedureSearchResults(searchInput, ancestry, 10);
        assertEquals(Long.valueOf(1L), actual.total);
    }

    private SearchInput whenParseMaintenanceProcedureSearchResultsThenSetTotalToOne() {
        SearchInput searchInput = new SearchInput();

        String maintenanceProcedureSearchCriteriaFields = whenGetConfigPropertyThenReturnConfigurationValue("maintenanceProcedureSearchCriteriaFields");
        String maintenanceProcedureSearchFacetCategories = whenGetConfigPropertyThenReturnConfigurationValue("maintenanceProcedureSearchFacetCategories");
        String maintenanceProcedureSearchTextFields = whenGetConfigPropertyThenReturnConfigurationValue("maintenanceProcedureSearchTextFields");
        String maintenanceProcedureSearchProjectFields = whenGetConfigPropertyThenReturnConfigurationValue("maintenanceProcedureSearchProjectFields");
        String maintenanceProcedureSearchSortFields = whenGetConfigPropertyThenReturnConfigurationValue("maintenanceProcedureSearchSortFields");
        String maintenanceProcedureSearchResultLimit = whenGetConfigPropertyThenReturnConfigurationValue("maintenanceProcedureSearchResultLimit");

        Map<String, SearchCategory> criteriaMap = whenGetSearchCategoryMapForConfigurationValueThenReturnUniqueValue(maintenanceProcedureSearchCriteriaFields);
        Map<String, SearchCategory> facetCategoryMap = whenGetSearchCategoryMapForConfigurationValueThenReturnUniqueValue(maintenanceProcedureSearchFacetCategories);
        List<String> textSearchFields = whenGetSearchConfigValueThenReturnUniqueValue(maintenanceProcedureSearchTextFields);
        List<String> projection = whenGetSearchConfigValueThenReturnUniqueValue(maintenanceProcedureSearchProjectFields);
        List<String> sort = whenGetSearchConfigValueThenReturnUniqueValue(maintenanceProcedureSearchSortFields);
        int limit = whenGetSearchResultLimitThenReturnUniqueValue(maintenanceProcedureSearchResultLimit);
        List<Document> returnDocuments = new ArrayList<>();

        doReturn(returnDocuments).when(maintenanceProcedureDao).aggregateSearch(same(searchInput), same(textSearchFields), same(criteriaMap),
                same(facetCategoryMap), same(projection), eq(limit), same(sort));

        doAnswer((var) -> {
            SearchResult<MaintenanceProcedure> searchResult = var.getArgument(3);
            searchResult.total = 1L;

            return null;
        }).when(searchHelper).parseSearchResult(same(returnDocuments), same(facetCategoryMap), same(MaintenanceProcedure.class), any());

        return searchInput;
    }

    private String whenGetConfigPropertyThenReturnConfigurationValue(String property) {
        Configuration configuration = new Configuration();
        configuration.property = property;
        configuration.value = property + "value";
        when(maintenanceConfigurationDao.getConfigProperty(property)).thenReturn(configuration);
        return configuration.value;
    }

    private Map<String, SearchCategory> whenGetSearchCategoryMapForConfigurationValueThenReturnUniqueValue(String configurationValue) {
        Map<String, SearchCategory> searchCategoryMap = new HashMap<>();
        SearchCategory searchCategory = new SearchCategory();
        searchCategoryMap.put("managedByNodeBson", searchCategory);
        when(searchHelper.getSearchCategoryMap(configurationValue)).thenReturn(searchCategoryMap);
        return searchCategoryMap;
    }

    private List<String> whenGetSearchConfigValueThenReturnUniqueValue(String configurationValue) {
        List<String> configValue = new ArrayList<>();
        when(searchHelper.getSearchConfigValue(configurationValue)).thenReturn(configValue);
        return configValue;
    }

    private int whenGetSearchResultLimitThenReturnUniqueValue(String configurationValue) {
        int limit = 1000;
        when(searchHelper.getSearchResultLimit(configurationValue)).thenReturn(limit);
        return limit;
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingGeneralInformation_shouldThrowExceptionWhenInvalid() {
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateGeneralInformation(maintenanceProcedure);
        maintenanceProcedureManager.updateGeneralInformation(maintenanceProcedure);
    }

    @Test
    public void whenUpdatingGeneralInformation_shouldReturnMaintenanceProcedureAfterSuccessful() {
        MaintenanceProcedure expected = new MaintenanceProcedure();
        expected._id = maintenanceProcedure._id;
        expected.inspectionHoursRequired = 1.1f;
        expected.preventativeMaintenanceHoursRequired = 1.2f;
        expected.calibrationHoursRequired = 1.3f;
        expected.scheduledPartsReplacementHoursRequired = 1.4f;
        expected.scope = "testScope";
        expected.precautions = "testPrecautions";
        expected.specialTraining = "testSpecialTraining";
        doNothing().when(maintenanceProcedureValidator).validateGeneralInformation(expected);
        when(maintenanceProcedureDao.update(maintenanceProcedure)).thenAnswer(AdditionalAnswers.returnsFirstArg());
        when(maintenanceProcedureDao.findById(maintenanceProcedure.getId())).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actual = maintenanceProcedureManager.updateGeneralInformation(expected);

        assertEquals(expected.inspectionHoursRequired, actual.inspectionHoursRequired, 0);
        assertEquals(expected.preventativeMaintenanceHoursRequired, actual.preventativeMaintenanceHoursRequired, 0);
        assertEquals(expected.calibrationHoursRequired, actual.calibrationHoursRequired, 0);
        assertEquals(expected.scheduledPartsReplacementHoursRequired, actual.scheduledPartsReplacementHoursRequired, 0);
        assertEquals(expected.scope, actual.scope);
        assertEquals(expected.precautions, actual.precautions);
        assertEquals(expected.specialTraining, actual.specialTraining);
        assertEquals(currentUser.fullName, actual.author);
    }

    @Test
    public void whenUpdatingHeaderInformation_shouldReturnProcedure() {
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        when(maintenanceProcedureDao.update(maintenanceProcedure)).thenAnswer(AdditionalAnswers.returnsFirstArg());
        MaintenanceProcedure updatedProcedure = maintenanceProcedureManager.saveMaintenanceProcedureHeaderInformation(maintenanceProcedure);
        assertSame(maintenanceProcedure, updatedProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingHeaderInformation_shouldThrowExceptionWhenInvalid() {
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateMaintenanceProcedureDraft(maintenanceProcedure);
        maintenanceProcedureManager.saveMaintenanceProcedureHeaderInformation(maintenanceProcedure);
    }

    @Test
    public void whenDeletingProcedure_shouldHardDeleteIfProcedureIsDraft() {
        String id = maintenanceProcedure.getId();
        maintenanceProcedure.isDraft = true;

        doNothing().when(maintenanceProcedureDao).delete(maintenanceProcedure, true);
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);

        MaintenanceProcedure deletedProcedure = maintenanceProcedureManager.deleteById(id);

        assertSame(maintenanceProcedure, deletedProcedure);
        verify(maintenanceProcedureDao, times(1)).delete(maintenanceProcedure, true);
        verify(maintenanceProcedureDao, times(0)).deleteById(id);
    }

    @Test
    public void whenDeletingProcedure_shouldSoftDeleteIfProcedureIsFinal() {
        String id = maintenanceProcedure.getId();
        maintenanceProcedure.isDraft = false;

        doNothing().when(maintenanceProcedureDao).deleteById(id);
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);

        MaintenanceProcedure deletedProcedure = maintenanceProcedureManager.deleteById(id);

        assertSame(maintenanceProcedure, deletedProcedure);
        verify(maintenanceProcedureDao, times(1)).deleteById(id);
        verify(maintenanceProcedureDao, times(0)).delete(maintenanceProcedure, true);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingProcedure_shouldThrowExceptionWhenInvalid() {
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateDelete(maintenanceProcedure);
        maintenanceProcedureManager.deleteById(id);
    }

    @Test
    public void whenGettingGenericParts_shouldReturnGenericPartsByNode() {
        List<GenericPart> expected = new ArrayList<>();
        when(genericPartDao.getGenericPartsByNode(currentUser.currentOrgId)).thenReturn(expected);
        List<GenericPart> actual = maintenanceProcedureManager.getGenericParts();
        assertSame(expected, actual);
    }

    @Test
    public void whenAddingGenericPart_shouldReturnGenericPart() {
        GenericPart expected = new GenericPart();
        GenericPart newPart = new GenericPart();
        when(genericPartDao.insert(newPart)).thenReturn(expected);
        GenericPart actual = maintenanceProcedureManager.addGenericPart(newPart);
        assertSame(expected, actual);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingGenericPart_shouldThrowExceptionWhenInvalid() {
        GenericPart genericPart = new GenericPart();
        doThrow(new ValidationException("Test")).when(genericPartValidator).validateUpdate(genericPart);
        maintenanceProcedureManager.addGenericPart(genericPart);
    }

    @Test
    public void whenUpdatingGenericPart_shouldReturnGenericPart() {
        GenericPart expected = new GenericPart();
        GenericPart updatedPart = new GenericPart();
        when(genericPartDao.update(updatedPart)).thenReturn(expected);
        GenericPart actual = maintenanceProcedureManager.updateGenericPart(updatedPart);
        assertSame(expected, actual);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingGenericPart_shouldThrowExceptionWhenInvalid() {
        GenericPart genericPart = new GenericPart();
        doThrow(new ValidationException("Test")).when(genericPartValidator).validateUpdate(genericPart);
        maintenanceProcedureManager.updateGenericPart(genericPart);
    }

    @Test
    public void whenDeletingGenericPart_shouldReturnTrue() {
        String id = "testId";
        doNothing().when(genericPartDao).deleteById(id);
        boolean actual = maintenanceProcedureManager.deleteGenericPart(id);
        assertTrue(actual);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingGenericPart_shouldThrowExceptionWhenInvalid() {
        String id = "testId";
        doThrow(new ValidationException("Test")).when(genericPartValidator).validateDelete(id);
        maintenanceProcedureManager.deleteGenericPart(id);
    }

    @Test
    public void whenAddingProcedureGenericPart_shouldReturnGenericPart() {
        MaintenanceProcedureGenericPart expected = new MaintenanceProcedureGenericPart();
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.addMaintenanceProcedureGenericPart(id, expected)).thenReturn(maintenanceProcedure);
        MaintenanceProcedure updatedMaintenanceProcedure = maintenanceProcedureManager.addMaintenanceProcedureGenericPart(id, expected);
        assertSame(maintenanceProcedure, updatedMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingProcedureGenericPart_shouldThrowException() {
        MaintenanceProcedureGenericPart genericPart = new MaintenanceProcedureGenericPart();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateAddGenericPart(id, genericPart);
        maintenanceProcedureManager.addMaintenanceProcedureGenericPart(id, genericPart);
    }

    @Test
    public void whenUpdatingProcedureGenericPart_shouldReturnGenericPart() {
        MaintenanceProcedureGenericPart expected = new MaintenanceProcedureGenericPart();
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.updateMaintenanceProcedureGenericPart(id, expected)).thenReturn(maintenanceProcedure);
        MaintenanceProcedure updatedMaintenanceProcedure = maintenanceProcedureManager.updateMaintenanceProcedureGenericPart(id, expected);
        assertSame(maintenanceProcedure, updatedMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingProcedureGenericPart_shouldThrowExceptionWhenGenericPartIsInvalid() {
        MaintenanceProcedureGenericPart genericPart = new MaintenanceProcedureGenericPart();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateUpdateGenericPart(id, genericPart);
        maintenanceProcedureManager.updateMaintenanceProcedureGenericPart(id, genericPart);
    }

    @Test
    public void whenDeletingMaintenanceProcedureGenericPart_shouldBeSuccessful() {
        MaintenanceProcedureGenericPart genericPart = new MaintenanceProcedureGenericPart();
        String id = maintenanceProcedure.getId();
        doNothing().when(maintenanceProcedureValidator).validateDeleteGenericPart(id, genericPart);
        maintenanceProcedureManager.deleteMaintenanceProcedureGenericPart(id, genericPart);
        assertTrue(true);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingMaintenanceProcedureGenericPart_shouldThrowExceptionWhenInvalid() {
        MaintenanceProcedureGenericPart genericPart = new MaintenanceProcedureGenericPart();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateDeleteGenericPart(id, genericPart);
        maintenanceProcedureManager.deleteMaintenanceProcedureGenericPart(id, genericPart);
    }

    @Test
    public void whenCreatingTestEquipmentSpecialTool_shouldReturnCreatedRecord() {
        when(testEquipmentSpecialToolDao.insert(testEquipmentSpecialTool)).thenAnswer(AdditionalAnswers.returnsFirstArg());
        TestEquipmentSpecialTool createdRecord = maintenanceProcedureManager.createTestEquipmentSpecialTool(testEquipmentSpecialTool);
        assertSame(testEquipmentSpecialTool, createdRecord);
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingTestEquipmentSpecialTool_shouldThrowExceptionWhenInvalid() {
        doThrow(new ValidationException("Test")).when(testEquipmentSpecialToolValidator).validateAdd(testEquipmentSpecialTool);
        maintenanceProcedureManager.createTestEquipmentSpecialTool(testEquipmentSpecialTool);
    }

    @Test
    public void whenUpdatingTestEquipmentSpecialTool_shouldUpdateDescription() {
        String id = testEquipmentSpecialTool.getId();
        when(testEquipmentSpecialToolDao.findById(id)).thenReturn(testEquipmentSpecialTool);
        when(maintenanceProcedureManager.updateTestEquipmentSpecialTool(testEquipmentSpecialTool)).thenAnswer(AdditionalAnswers.returnsFirstArg());
        TestEquipmentSpecialTool testEquipmentSpecialTool1 = maintenanceProcedureManager.updateTestEquipmentSpecialTool(testEquipmentSpecialTool);
        assertSame(testEquipmentSpecialTool, testEquipmentSpecialTool1);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingTestEquipmentSpecialTool_shouldThrowExceptionWhenInvalid() {
        doThrow(new ValidationException("Test")).when(testEquipmentSpecialToolValidator).validateUpdate(currentUser.currentOrgId, testEquipmentSpecialTool);
        maintenanceProcedureManager.updateTestEquipmentSpecialTool(testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingTestEquipmentSpecialTool_shouldThrowExceptionWhenInvalid() {
        String id = testEquipmentSpecialTool.getId();
        when(testEquipmentSpecialToolDao.findById(id)).thenReturn(testEquipmentSpecialTool);
        doThrow(new ValidationException("Test")).when(testEquipmentSpecialToolValidator).validateDelete(currentUser.currentOrgId, testEquipmentSpecialTool);
        maintenanceProcedureManager.deleteTestEquipmentSpecialToolById(id);
    }

    @Test
    public void whenGettingMiscellaneousSupplies_shouldReturnMiscellaneousSuppliesByNode() {
        List<MiscellaneousSupply> expected = new ArrayList<>();
        when(miscellaneousSupplyDao.getMiscellaneousSuppliesByNode(currentUser.currentOrgId)).thenReturn(expected);
        List<MiscellaneousSupply> actual = maintenanceProcedureManager.getMiscellaneousSupplies();
        assertSame(expected, actual);
    }

    @Test
    public void whenAddingMiscellaneousSupply_shouldReturnMiscellaneousSupply() {
        MiscellaneousSupply expected = new MiscellaneousSupply();
        MiscellaneousSupply newSupply = new MiscellaneousSupply();
        when(miscellaneousSupplyDao.insert(newSupply)).thenReturn(expected);
        MiscellaneousSupply actual = maintenanceProcedureManager.addMiscellaneousSupply(newSupply);
        assertSame(expected, actual);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingMiscellaneousSupply_shouldThrowExceptionWhenInvalid() {
        MiscellaneousSupply supply = new MiscellaneousSupply();
        doThrow(new ValidationException("Test")).when(miscellaneousSupplyValidator).validateUpdate(supply);
        maintenanceProcedureManager.addMiscellaneousSupply(supply);
    }

    @Test
    public void whenUpdatingMiscellaneousSupply_shouldReturnMiscellaneousSupply() {
        MiscellaneousSupply expected = new MiscellaneousSupply();
        MiscellaneousSupply updatedSupply = new MiscellaneousSupply();
        when(miscellaneousSupplyDao.update(updatedSupply)).thenReturn(expected);
        MiscellaneousSupply actual = maintenanceProcedureManager.updateMiscellaneousSupply(updatedSupply);
        assertSame(expected, actual);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingMiscellaneousSupply_shouldThrowExceptionWhenInvalid() {
        MiscellaneousSupply miscellaneousSupply = new MiscellaneousSupply();
        doThrow(new ValidationException("Test")).when(miscellaneousSupplyValidator).validateUpdate(miscellaneousSupply);
        maintenanceProcedureManager.updateMiscellaneousSupply(miscellaneousSupply);
    }

    @Test
    public void whenDeletingMiscellaneousSupply_shouldReturnTrue() {
        String id = "testId";
        doNothing().when(miscellaneousSupplyDao).deleteById(id);
        boolean actual = maintenanceProcedureManager.deleteMiscellaneousSupply(id);
        assertTrue(actual);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingMiscellaneousSupply_shouldThrowExceptionWhenInvalid() {
        String id = "testId";
        doThrow(new ValidationException("Test")).when(miscellaneousSupplyValidator).validateDelete(id);
        maintenanceProcedureManager.deleteMiscellaneousSupply(id);
    }

    @Test
    public void shouldReturnSpecialCharacters() {
        List<SpecialCharacter> specialCharacters = new ArrayList<>();
        SpecialCharacter specialCharacter = new SpecialCharacter();
        specialCharacter._id = new ObjectId();
        specialCharacters.add(specialCharacter);
        when(specialCharacterDao.findAll()).thenReturn(specialCharacters);
        List<SpecialCharacter> actual = maintenanceProcedureManager.getSpecialCharacters();
        assertEquals(specialCharacter.getId(), actual.get(0).getId());
    }

    @Test
    public void whenAddingPreventiveMaintenanceTask_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.addPreventiveMaintenanceTask(anyString(), any(Task.class))).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actualMaintenanceProcedure = maintenanceProcedureManager.addPreventiveMaintenanceTask(this.maintenanceProcedure.getId(), new Task());
        assertSame(maintenanceProcedure, actualMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingPreventiveMaintenanceTask_shouldThrowException() {
        String id = "testId";
        Task task = new Task();
        doThrow(new ValidationException("invalid")).when(maintenanceProcedureValidator).validateAddTask(id, task);
        maintenanceProcedureManager.addPreventiveMaintenanceTask(id, task);
    }

    @Test
    public void whenUpdatingPreventiveMaintenanceTask_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.updatePreventiveMaintenanceTask(anyString(), any(Task.class))).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actualMaintenanceProcedure = maintenanceProcedureManager.updatePreventiveMaintenanceTask(this.maintenanceProcedure.getId(), new Task());
        assertSame(maintenanceProcedure, actualMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingPreventiveMaintenanceTask_shouldThrowExceptionIfInvalid() {
        String id = "testId";
        Task task = new Task();
        doThrow(new ValidationException("invalid")).when(maintenanceProcedureValidator).validateUpdateTask(id, task);
        maintenanceProcedureManager.updatePreventiveMaintenanceTask(id, task);
    }

    @Test
    public void whenDeletingPreventiveMaintenanceTask_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.deletePreventiveMaintenanceTask(anyString(), any(Task.class))).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actualMaintenanceProcedure = maintenanceProcedureManager.deletePreventiveMaintenanceTask(this.maintenanceProcedure.getId(), new Task());
        assertSame(maintenanceProcedure, actualMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingPreventiveMaintenanceTask_shouldThrowExceptionWhenInvalid() {
        String id = "testId";
        Task task = new Task();
        doThrow(new ValidationException("invalid")).when(maintenanceProcedureValidator).validateDeleteTask(id);
        maintenanceProcedureManager.deletePreventiveMaintenanceTask(id, task);
    }

    @Test
    public void whenAddingAcceptanceInspectionTask_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.addAcceptanceInspectionTask(anyString(), any(Task.class))).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actualMaintenanceProcedure = maintenanceProcedureManager.addAcceptanceInspectionTask(this.maintenanceProcedure.getId(), new Task());
        assertSame(maintenanceProcedure, actualMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingAcceptanceInspectionTask_shouldThrowExceptionWhenInvalid() {
        String id = "testId";
        Task task = new Task();
        doThrow(new ValidationException("invalid")).when(maintenanceProcedureValidator).validateAddTask(id, task);
        maintenanceProcedureManager.addAcceptanceInspectionTask(id, task);
    }

    @Test
    public void whenUpdatingAcceptanceInspectionTask_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.updateAcceptanceInspectionTask(anyString(), any(Task.class))).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actualMaintenanceProcedure = maintenanceProcedureManager.updateAcceptanceInspectionTask(this.maintenanceProcedure.getId(), new Task());
        assertSame(maintenanceProcedure, actualMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingAcceptanceInspectionTask_shouldThrowExceptionWhenInvalid() {
        String id = "testId";
        Task task = new Task();
        doThrow(new ValidationException("invalid")).when(maintenanceProcedureValidator).validateUpdateTask(id, task);
        maintenanceProcedureManager.updateAcceptanceInspectionTask(id, task);
    }

    @Test
    public void whenDeletingAcceptanceInspectionTask_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.deleteAcceptanceInspectionTask(anyString(), any(Task.class))).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actualMaintenanceProcedure = maintenanceProcedureManager.deleteAcceptanceInspectionTask(this.maintenanceProcedure.getId(), new Task());
        assertSame(maintenanceProcedure, actualMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingAcceptanceInspectionTask_shouldThrowExceptionWhenInvalid() {
        String id = "testId";
        Task task = new Task();
        doThrow(new ValidationException("invalid")).when(maintenanceProcedureValidator).validateDeleteTask(id);
        maintenanceProcedureManager.deleteAcceptanceInspectionTask(id, task);
    }

    @Test
    public void whenAddingAcceptanceCalibrationTask_shouldReturnAcceptanceCalibrationTask() {
        CalibrationTask expected = new CalibrationTask();
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.addAcceptanceCalibrationTask(id, expected)).thenReturn(maintenanceProcedure);
        MaintenanceProcedure updatedMaintenanceProcedure = maintenanceProcedureManager.addAcceptanceCalibrationTask(id, expected);
        assertSame(maintenanceProcedure, updatedMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingAcceptanceCalibrationTask_shouldThrowException() {
        CalibrationTask calibrationTask = new CalibrationTask();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateAddCalibrationTask(id, calibrationTask);
        maintenanceProcedureManager.addAcceptanceCalibrationTask(id, calibrationTask);
    }

    @Test
    public void whenUpdatingAcceptanceCalibrationTask_shouldReturnAcceptanceCalibrationTask() {
        CalibrationTask expected = new CalibrationTask();
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.updateAcceptanceCalibrationTask(id, expected)).thenReturn(maintenanceProcedure);
        MaintenanceProcedure updatedMaintenanceProcedure = maintenanceProcedureManager.updateAcceptanceCalibrationTask(id, expected);
        assertSame(maintenanceProcedure, updatedMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingAcceptanceCalibrationTask_shouldThrowExceptionWhenAcceptanceCalibrationTaskIsInvalid() {
        CalibrationTask calibrationTask = new CalibrationTask();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateUpdateCalibrationTask(id, calibrationTask);
        maintenanceProcedureManager.updateAcceptanceCalibrationTask(id, calibrationTask);
    }

    @Test
    public void whenDeletingAcceptanceCalibrationTask_shouldBeSuccessful() {
        CalibrationTask calibrationTask = new CalibrationTask();
        String id = maintenanceProcedure.getId();
        maintenanceProcedureManager.deleteAcceptanceCalibrationTask(id, calibrationTask);
        assertTrue(true);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingAcceptanceCalibrationTask_shouldThrowExceptionWhenInvalid() {
        CalibrationTask calibrationTask = new CalibrationTask();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateDeleteCalibrationTask(id, calibrationTask);
        maintenanceProcedureManager.deleteAcceptanceCalibrationTask(id, calibrationTask);
    }

    @Test
    public void whenAddingProcedureCalibrationTask_shouldReturnCalibrationTask() {
        CalibrationTask expected = new CalibrationTask();
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.addCalibrationTask(id, expected)).thenReturn(maintenanceProcedure);
        MaintenanceProcedure updatedMaintenanceProcedure = maintenanceProcedureManager.addCalibrationTask(id, expected);
        assertSame(maintenanceProcedure, updatedMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingProcedureCalibrationTask_shouldThrowException() {
        CalibrationTask calibrationTask = new CalibrationTask();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateAddCalibrationTask(id, calibrationTask);
        maintenanceProcedureManager.addCalibrationTask(id, calibrationTask);
    }

    @Test
    public void whenUpdatingProcedureCalibrationTask_shouldReturnCalibrationTask() {
        CalibrationTask expected = new CalibrationTask();
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.updateCalibrationTask(id, expected)).thenReturn(maintenanceProcedure);
        MaintenanceProcedure updatedMaintenanceProcedure = maintenanceProcedureManager.updateCalibrationTask(id, expected);
        assertSame(maintenanceProcedure, updatedMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingProcedureCalibrationTask_shouldThrowExceptionWhenCalibrationTaskIsInvalid() {
        CalibrationTask calibrationTask = new CalibrationTask();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateUpdateCalibrationTask(id, calibrationTask);
        maintenanceProcedureManager.updateCalibrationTask(id, calibrationTask);
    }

    @Test
    public void whenDeletingMaintenanceProcedureCalibrationTask_shouldBeSuccessful() {
        CalibrationTask calibrationTask = new CalibrationTask();
        String id = maintenanceProcedure.getId();
        maintenanceProcedureManager.deleteCalibrationTask(id, calibrationTask);
        assertTrue(true);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingMaintenanceProcedureCalibrationTask_shouldThrowExceptionWhenInvalid() {
        CalibrationTask calibrationTask = new CalibrationTask();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateDeleteCalibrationTask(id, calibrationTask);
        maintenanceProcedureManager.deleteCalibrationTask(id, calibrationTask);
    }

    @Test
    public void whenAddingProcedureTestEquipmentSpecialTool_shouldReturnTestEquipmentSpecialTool() {
        MaintenanceProcedureTestEquipmentSpecialTool expected = new MaintenanceProcedureTestEquipmentSpecialTool();
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.addMaintenanceProcedureTestEquipmentSpecialTool(id, expected)).thenReturn(maintenanceProcedure);
        MaintenanceProcedure updatedMaintenanceProcedure = maintenanceProcedureManager.addMaintenanceProcedureTestEquipmentSpecialTool(id, expected);
        assertSame(maintenanceProcedure, updatedMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingProcedureTestEquipmentSpecialTool_shouldThrowException() {
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = new MaintenanceProcedureTestEquipmentSpecialTool();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateAddTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
        maintenanceProcedureManager.addMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test
    public void whenUpdatingProcedureTestEquipmentSpecialTool_shouldReturnTestEquipmentSpecialTool() {
        MaintenanceProcedureTestEquipmentSpecialTool expected = new MaintenanceProcedureTestEquipmentSpecialTool();
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.updateMaintenanceProcedureTestEquipmentSpecialTool(id, expected)).thenReturn(maintenanceProcedure);
        MaintenanceProcedure updatedMaintenanceProcedure = maintenanceProcedureManager.updateMaintenanceProcedureTestEquipmentSpecialTool(id, expected);
        assertSame(maintenanceProcedure, updatedMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingProcedureTestEquipmentSpecialTool_shouldThrowExceptionWhenTestEquipmentSpecialToolIsInvalid() {
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = new MaintenanceProcedureTestEquipmentSpecialTool();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateUpdateTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
        maintenanceProcedureManager.updateMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test
    public void whenDeletingMaintenanceProcedureTestEquipmentSpecialTool_shouldBeSuccessful() {
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = new MaintenanceProcedureTestEquipmentSpecialTool();
        String id = maintenanceProcedure.getId();
        maintenanceProcedureManager.deleteMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
        assertTrue(true);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingMaintenanceProcedureTestEquipmentSpecialTool_shouldThrowExceptionWhenInvalid() {
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = new MaintenanceProcedureTestEquipmentSpecialTool();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateDeleteTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
        maintenanceProcedureManager.deleteMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingProcedureTestEquipmentSpecialTool_shouldThrowExceptionWhenInvalid() {
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = new MaintenanceProcedureTestEquipmentSpecialTool();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("test")).when(maintenanceProcedureValidator).validateAddTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
        maintenanceProcedureManager.createMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test
    public void whenCreatingProcedureTestEquipmentSpecialTool_shouldCreateTestEquipmentSpecialToolWithFields() {
        String id = maintenanceProcedure.getId();
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = new MaintenanceProcedureTestEquipmentSpecialTool();
        testEquipmentSpecialTool.testEquipmentSpecialToolRef = new TestEquipmentSpecialToolRef();
        testEquipmentSpecialTool.testEquipmentSpecialToolRef.description = "testDescription";
        testEquipmentSpecialTool.testEquipmentSpecialToolRef.managedByNodeRef = new OrganizationRef();

        when(maintenanceProcedureDao.addMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool)).thenAnswer((parameters) -> {
            maintenanceProcedure.testEquipmentSpecialTools = new ArrayList<>();
            maintenanceProcedure.testEquipmentSpecialTools.add(parameters.getArgument(1));
            return maintenanceProcedure;
        });

        when(testEquipmentSpecialToolDao.insert(any())).thenAnswer(AdditionalAnswers.returnsFirstArg());
        MaintenanceProcedure actual = maintenanceProcedureManager.createMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
        assertEquals(testEquipmentSpecialTool.testEquipmentSpecialToolRef.description, actual.testEquipmentSpecialTools.get(0).testEquipmentSpecialToolRef.description);
        assertSame(testEquipmentSpecialTool.testEquipmentSpecialToolRef.managedByNodeRef, actual.testEquipmentSpecialTools.get(0).testEquipmentSpecialToolRef.managedByNodeRef);
    }

    @Test
    public void whenAddingProcedureCatalogPart_shouldReturnCatalogPart() {
        MaintenanceProcedureCatalogedPart expected = new MaintenanceProcedureCatalogedPart();
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.addMaintenanceProcedureCatalogPart(id, expected)).thenReturn(maintenanceProcedure);
        MaintenanceProcedure updatedMaintenanceProcedure = maintenanceProcedureManager.addMaintenanceProcedureCatalogPart(id, expected);
        assertSame(maintenanceProcedure, updatedMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingProcedureCatalogPart_shouldThrowException() {
        MaintenanceProcedureCatalogedPart mpCatalogPart = new MaintenanceProcedureCatalogedPart();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateAddCatalogPart(id, mpCatalogPart);
        maintenanceProcedureManager.addMaintenanceProcedureCatalogPart(id, mpCatalogPart);
    }

    @Test
    public void whenUpdatingProcedureCatalogPart_shouldReturnCatalogPart() {
        MaintenanceProcedureCatalogedPart expected = new MaintenanceProcedureCatalogedPart();
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.updateMaintenanceProcedureCatalogPart(id, expected)).thenReturn(maintenanceProcedure);
        MaintenanceProcedure updatedMaintenanceProcedure = maintenanceProcedureManager.updateMaintenanceProcedureCatalogPart(id, expected);
        assertSame(maintenanceProcedure, updatedMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingProcedureCatalogPart_shouldThrowExceptionWhenCatalogPartIsInvalid() {
        MaintenanceProcedureCatalogedPart mpCatalogPart = new MaintenanceProcedureCatalogedPart();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateUpdateCatalogPart(id, mpCatalogPart);
        maintenanceProcedureManager.updateMaintenanceProcedureCatalogPart(id, mpCatalogPart);
    }

    @Test
    public void whenDeletingMaintenanceProcedureCatalogPart_shouldBeSuccessful() {
        MaintenanceProcedureCatalogedPart mpCatalogPart = new MaintenanceProcedureCatalogedPart();
        String id = maintenanceProcedure.getId();
        doNothing().when(maintenanceProcedureValidator).validateDeleteCatalogPart(id, mpCatalogPart);
        maintenanceProcedureManager.deleteMaintenanceProcedureCatalogPart(id, mpCatalogPart);
        assertTrue(true);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingMaintenanceProcedureCatalogPart_shouldThrowExceptionWhenInvalid() {
        MaintenanceProcedureCatalogedPart mpCatalogPart = new MaintenanceProcedureCatalogedPart();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateDeleteCatalogPart(id, mpCatalogPart);
        maintenanceProcedureManager.deleteMaintenanceProcedureCatalogPart(id, mpCatalogPart);
    }

    @Test
    public void whenAddingValidInspectionTask_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.addInspectionTask(anyString(), any(Task.class))).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actualMaintenanceProcedure = maintenanceProcedureManager.addInspectionTask(this.maintenanceProcedure.getId(), new Task());
        assertSame(maintenanceProcedure, actualMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingInvalidInspectionTask_shouldThrowException() {
        String id = "testId";
        Task task = new Task();
        doThrow(new ValidationException("invalid")).when(maintenanceProcedureValidator).validateAddTask(id, task);
        maintenanceProcedureManager.addInspectionTask(id, task);
    }

    @Test
    public void whenUpdatingValidInspectionTask_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.updateInspectionTask(anyString(), any(Task.class))).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actualMaintenanceProcedure = maintenanceProcedureManager.updateInspectionTask(this.maintenanceProcedure.getId(), new Task());
        assertSame(maintenanceProcedure, actualMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingInvalidInspectionTask_shouldThrowException() {
        String id = "testId";
        Task task = new Task();
        doThrow(new ValidationException("invalid")).when(maintenanceProcedureValidator).validateUpdateTask(id, task);
        maintenanceProcedureManager.updateInspectionTask(id, task);
    }

    @Test
    public void whenDeletingInspectionTask_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.deleteInspectionTask(anyString(), any(Task.class))).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actualMaintenanceProcedure = maintenanceProcedureManager.deleteInspectionTask(this.maintenanceProcedure.getId(), new Task());
        assertSame(maintenanceProcedure, actualMaintenanceProcedure);
    }

    @Test
    public void whenAddingProcedureMiscellaneousSupply_shouldReturnMiscellaneousSupply() {
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = new MaintenanceProcedureMiscellaneousSupply();
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.addMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply)).thenReturn(maintenanceProcedure);
        MaintenanceProcedure updatedMaintenanceProcedure = maintenanceProcedureManager.addMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
        assertSame(maintenanceProcedure, updatedMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingProcedureMiscellaneousSupply_shouldThrowException() {
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = new MaintenanceProcedureMiscellaneousSupply();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateAddMiscellaneousSupply(id, miscellaneousSupply);
        maintenanceProcedureManager.addMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test
    public void whenUpdatingProcedureMiscellaneousSupply_shouldReturnMiscellaneousSupply() {
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = new MaintenanceProcedureMiscellaneousSupply();
        String id = maintenanceProcedure.getId();
        when(maintenanceProcedureDao.updateMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply)).thenReturn(maintenanceProcedure);
        MaintenanceProcedure updatedMaintenanceProcedure = maintenanceProcedureManager.updateMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
        assertSame(maintenanceProcedure, updatedMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingProcedureMiscellaneousSupply_shouldThrowExceptionWhenMiscellaneousSupplyIsInvalid() {
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = new MaintenanceProcedureMiscellaneousSupply();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateUpdateMiscellaneousSupply(id, miscellaneousSupply);
        maintenanceProcedureManager.updateMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test
    public void whenDeletingProcedureMiscellaneousSupply_shouldBeSuccessful() {
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = new MaintenanceProcedureMiscellaneousSupply();
        String id = maintenanceProcedure.getId();
        maintenanceProcedureManager.deleteMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
        assertTrue(true);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingProcedureMiscellaneousSupply_shouldThrowExceptionWhenInvalid() {
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = new MaintenanceProcedureMiscellaneousSupply();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("Test")).when(maintenanceProcedureValidator).validateDeleteMiscellaneousSupply(id, miscellaneousSupply);
        maintenanceProcedureManager.deleteMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingProcedureMiscellaneousSupply_shouldThrowExceptionWhenInvalid() {
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = new MaintenanceProcedureMiscellaneousSupply();
        String id = maintenanceProcedure.getId();
        doThrow(new ValidationException("test")).when(maintenanceProcedureValidator).validateAddMiscellaneousSupply(id, miscellaneousSupply);
        maintenanceProcedureManager.createMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test
    public void whenCreatingProcedureMiscellaneousSupply_shouldCreateMiscellaneousSupplyWithFields() {
        String id = maintenanceProcedure.getId();
        MaintenanceProcedureMiscellaneousSupply expected = new MaintenanceProcedureMiscellaneousSupply();
        expected.miscellaneousSupplyRef = new MiscellaneousSupplyRef();
        expected.miscellaneousSupplyRef.description = "testDescription";
        expected.miscellaneousSupplyRef.managedByNodeRef = new OrganizationRef();

        when(maintenanceProcedureDao.addMaintenanceProcedureMiscellaneousSupply(id, expected)).thenAnswer((parameters) -> {
            maintenanceProcedure.miscellaneousSupplies = new ArrayList<>();
            maintenanceProcedure.miscellaneousSupplies.add(parameters.getArgument(1));
            return maintenanceProcedure;
        });

        when(miscellaneousSupplyDao.insert(any())).thenAnswer(AdditionalAnswers.returnsFirstArg());
        MaintenanceProcedure actual = maintenanceProcedureManager.createMaintenanceProcedureMiscellaneousSupply(id, expected);
        assertEquals(expected.miscellaneousSupplyRef.description, actual.miscellaneousSupplies.get(0).miscellaneousSupplyRef.description);
        assertSame(expected.miscellaneousSupplyRef.managedByNodeRef, actual.miscellaneousSupplies.get(0).miscellaneousSupplyRef.managedByNodeRef);
    }

    @Test
    public void whenAddingValidScheduledPartsReplacementTask_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.addScheduledPartsReplacementTask(anyString(), any(Task.class))).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actualMaintenanceProcedure = maintenanceProcedureManager.addScheduledPartsReplacementTask(this.maintenanceProcedure.getId(), new Task());
        assertSame(maintenanceProcedure, actualMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingInvalidScheduledPartsReplacementTask_shouldThrowException() {
        String id = "testId";
        Task task = new Task();
        doThrow(new ValidationException("invalid")).when(maintenanceProcedureValidator).validateAddTask(id, task);
        maintenanceProcedureManager.addScheduledPartsReplacementTask(id, task);
    }

    @Test
    public void whenUpdatingValidScheduledPartsReplacementTask_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.updateScheduledPartsReplacementTask(anyString(), any(Task.class))).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actualMaintenanceProcedure = maintenanceProcedureManager.updateScheduledPartsReplacementTask(this.maintenanceProcedure.getId(), new Task());
        assertSame(maintenanceProcedure, actualMaintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingInvalidScheduledPartsReplacementTask_shouldThrowExceptionIfInvalid() {
        String id = "testId";
        Task task = new Task();
        doThrow(new ValidationException("invalid")).when(maintenanceProcedureValidator).validateUpdateTask(id, task);
        maintenanceProcedureManager.updateScheduledPartsReplacementTask(id, task);
    }

    @Test
    public void whenDeletingScheduledPartsReplacementTask_shouldReturnMaintenanceProcedure() {
        when(maintenanceProcedureDao.deleteScheduledPartsReplacementTask(anyString(), any(Task.class))).thenReturn(maintenanceProcedure);
        MaintenanceProcedure actualMaintenanceProcedure = maintenanceProcedureManager.deleteScheduledPartsReplacementTask(this.maintenanceProcedure.getId(), new Task());
        assertSame(maintenanceProcedure, actualMaintenanceProcedure);
    }

    @Test
    public void whenAssociatingMaintenancePlanAlreadyAssociated_shouldNotChange() {
        MaintenancePlanRef maintenancePlanRef = new MaintenancePlanRef();
        maintenancePlanRef.id = "maintenancePlanRefId";
        maintenanceProcedure.maintenancePlanRefs = List.of(maintenancePlanRef);

        when(maintenanceProcedureDao.findById(maintenanceProcedure.getId())).thenReturn(maintenanceProcedure);
        doNothing().when(logger).info(anyString());

        MaintenanceProcedure actualUpdatedMaintenanceProcedure
                = maintenanceProcedureManager.associateMaintenancePlan(maintenanceProcedure.getId(), maintenancePlanRef);
        assertEquals(maintenanceProcedure.maintenancePlanRefs.get(0).id,
                actualUpdatedMaintenanceProcedure.maintenancePlanRefs.get(0).id);
    }

    @Test
    public void whenUnassociatingMaintenancePlanAlreadyUnasociated_shouldNotChange() {
        MaintenancePlanRef maintenancePlanRef = new MaintenancePlanRef();
        maintenancePlanRef.id = "maintenancePlanRefId_NotAssociated";

        maintenanceProcedure.maintenancePlanRefs = new ArrayList<>();

        when(maintenanceProcedureDao.findById(maintenanceProcedure.getId())).thenReturn(maintenanceProcedure);
        doNothing().when(logger).info(anyString());

        MaintenanceProcedure actualUpdatedMaintenanceProcedure
                = maintenanceProcedureManager.unassociateMaintenancePlan(maintenanceProcedure.getId(), maintenancePlanRef);
        assertTrue(ListUtil.isEmpty(actualUpdatedMaintenanceProcedure.maintenancePlanRefs));
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingInvalidScheduledPartsReplacementTask_shouldThrowExceptionIfInvalid() {
        String id = "testId";
        Task task = new Task();
        doThrow(new ValidationException("invalid")).when(maintenanceProcedureValidator).validateDeleteTask(id);
        maintenanceProcedureManager.deleteScheduledPartsReplacementTask(id, task);
    }

    @Test
    public void whenPromotingSiteMaintenanceProcedure_shouldReturnCreatedProcedure() {
        when(maintenanceProcedureDao.findById(anyString())).thenReturn(maintenanceProcedure);
        when(maintenanceProcedureDao.insert(any(MaintenanceProcedure.class))).thenAnswer(AdditionalAnswers.returnsFirstArg());
        maintenanceProcedure.versionNumber = 3;
        CloneMaintenanceProcedure cloneMaintenanceProcedure = new CloneMaintenanceProcedure();
        cloneMaintenanceProcedure.id = maintenanceProcedure.getId();
        cloneMaintenanceProcedure.currentUserNodeRef = currentUser.organizationRef;
        cloneMaintenanceProcedure.userLevel = 100;
        MaintenanceProcedure procedureToAgencyLevel = maintenanceProcedureManager.clone(cloneMaintenanceProcedure);
        assertNotNull(procedureToAgencyLevel);
        assertEquals(1, procedureToAgencyLevel.versionNumber.intValue());
        assertTrue(procedureToAgencyLevel.catalogedParts.isEmpty());
        assertTrue(procedureToAgencyLevel.genericParts.isEmpty());
        assertTrue(procedureToAgencyLevel.toolsAndMaterials.isEmpty());
        assertTrue(procedureToAgencyLevel.miscellaneousSupplies.isEmpty());
        assertTrue(procedureToAgencyLevel.maintenancePlanRefs.isEmpty());
        assertEquals(maintenanceProcedure.getId(), procedureToAgencyLevel.derivedFromProcedureSummary.id);
        assertEquals(currentUser.currentOrgId, procedureToAgencyLevel.managedByNodeRef.id);
    }

    @Test(expected = ValidationException.class)
    public void whenPromotingSiteMaintenanceProcedureInDraft_shouldThrowException() {
        doThrow(ValidationException.class).when(maintenanceProcedureValidator).validateAbleToPromote(any(MaintenanceProcedure.class), anyString());
        when(maintenanceProcedureDao.findById(anyString())).thenReturn(maintenanceProcedure);
        CloneMaintenanceProcedure cloneMaintenanceProcedure = new CloneMaintenanceProcedure();
        cloneMaintenanceProcedure.id = maintenanceProcedure.getId();
        cloneMaintenanceProcedure.currentUserNodeRef = currentUser.organizationRef;
        cloneMaintenanceProcedure.userLevel = 100;
        maintenanceProcedureManager.clone(cloneMaintenanceProcedure);
    }

    @Test
    public void whenGetSiteMaintenanceProcedureForSite_shouldReturnSiteOrAbove() {
        SearchCriterion taskTypeFilter = new SearchCriterion();
        taskTypeFilter.propName = "taskTypeFilter";
        taskTypeFilter.propValues = new Object[1];
        taskTypeFilter.propValues[0] = "other";
        SearchInput searchInput = new SearchInput();
        searchInput.searchCriteria = new ArrayList<>();
        searchInput.searchCriteria.add(taskTypeFilter);
        String currentNodeAncestry = "test";
        Integer level = 1000;

        Map<String, SearchCategory> criteriaMap = new HashMap<>();
        criteriaMap.put("tasksExist", new SearchCategory());
        criteriaMap.put("managedByNodeBson", new SearchCategory());
        when(searchHelper.getSearchCategoryMap(any())).thenReturn(criteriaMap);
        maintenanceProcedureManager.getSiteMaintenanceProcedures(searchInput, currentNodeAncestry, level);
        verify(maintenanceProcedureManager).includeCurrentAndHigherLevelProcedures(searchInput, criteriaMap, currentNodeAncestry);
    }

    @Test
    public void whenGetMaxUploadSize_thenReturnConfiguredValue() {
        Integer expected = 1000;
        Configuration configuration = new Configuration();
        configuration.value = expected.toString();
        when(maintenanceConfigurationDao.getConfigProperty("maximumFileUploadSize")).thenReturn(configuration);
        Integer actual = maintenanceProcedureManager.getMaxUploadSize();
        assertEquals(expected, actual);
    }

    @Test
    public void whenGetSiteMaintenanceProcedureForAgency_shouldReturnAgencyOrBelow() {
        SearchCriterion taskTypeFilter = new SearchCriterion();
        taskTypeFilter.propName = "taskTypeFilter";
        taskTypeFilter.propValues = new Object[1];
        taskTypeFilter.propValues[0] = "other";
        SearchInput searchInput = new SearchInput();
        searchInput.searchCriteria = new ArrayList<>();
        searchInput.searchCriteria.add(taskTypeFilter);
        String currentNodeAncestry = "test";
        Integer level = 100;

        Map<String, SearchCategory> criteriaMap = new HashMap<>();
        criteriaMap.put("tasksExist", new SearchCategory());
        when(searchHelper.getSearchCategoryMap(any())).thenReturn(criteriaMap);
        maintenanceProcedureManager.getSiteMaintenanceProcedures(searchInput, currentNodeAncestry, level);
        verify(searchHelper).includeAncestrySearchCriteria(currentUser.currentOrgId, searchInput);
    }

    @Test
    public void whenAddingAttachment_shouldReturnAttachmentsWhenNewAttachmentIsSuccessfullyAdded() {
        Attachment attachment = new Attachment();
        List<Attachment> expected = new ArrayList<>();

        whenFindByIdReturnMaintenanceProcedure(maintenanceProcedure.getId());
        doNothing().when(maintenanceProcedureValidator).validateAttachment(maintenanceProcedure.getId(), attachment);
        when(maintenanceProcedureDao.addAttachment(maintenanceProcedure.getId(), attachment))
                .thenReturn(expected);

        List<Attachment> actual = maintenanceProcedureManager.addAttachment(maintenanceProcedure.getId(), attachment);
        assertSame(expected, actual);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingAttachment_shouldThrowExceptionWhenInvalid() {
        Attachment attachment = new Attachment();
        whenFindByIdReturnMaintenanceProcedure(maintenanceProcedure.getId());
        doThrow(new ValidationException("test")).when(maintenanceProcedureValidator).validateAttachment(maintenanceProcedure.getId(), attachment);
        maintenanceProcedureManager.addAttachment(maintenanceProcedure.getId(), attachment);
    }

    @Test
    public void whenSavingAttachment_shouldReturnAttachmentsWhenExistingAttachmentSuccessfullyUpdated() {
        Attachment attachment = new Attachment();
        List<Attachment> expected = new ArrayList<>();

        whenFindByIdReturnMaintenanceProcedure(maintenanceProcedure.getId());
        doNothing().when(maintenanceProcedureValidator).validateAttachment(maintenanceProcedure.getId(), attachment);
        when(maintenanceProcedureDao.saveAttachment(maintenanceProcedure.getId(), attachment))
                .thenReturn(expected);

        List<Attachment> actual = maintenanceProcedureManager.saveAttachment(maintenanceProcedure.getId(), attachment);
        assertSame(expected, actual);
    }

    @Test(expected = ValidationException.class)
    public void whenSavingAttachment_shouldThrowExceptionWhenInvalid() {
        Attachment attachment = new Attachment();
        whenFindByIdReturnMaintenanceProcedure(maintenanceProcedure.getId());
        doThrow(new ValidationException("test")).when(maintenanceProcedureValidator).validateAttachment(maintenanceProcedure.getId(), attachment);
        maintenanceProcedureManager.saveAttachment(maintenanceProcedure.getId(), attachment);
    }

    @Test
    public void shouldUpdateNomenclatureWhenDataReferenceIsUpdated() {
        NomenclatureRef nomenclatureRef = new NomenclatureRef();
        setupMockDataReferenceUpdate();
        when(jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), NomenclatureRef.class)).thenReturn(nomenclatureRef);
        when(maintenanceProcedureDao.updateNomenclature(nomenclatureRef)).thenReturn(1);
        maintenanceProcedureManager.processDataReferenceUpdate(dataReferenceUpdate);
        verify(maintenanceProcedureDao).updateNomenclature(nomenclatureRef);
    }

    private void setupMockDataReferenceUpdate() {
        when(dataReferenceUpdate.getRefObjectName()).thenReturn("NomenclatureRef");
    }

    @Test
    public void whenRemovingAttachment_shouldReturnListOfRemainingAttachments() {
        List<Attachment> expected = new ArrayList<>();
        String fileId = "testFileId";
        when(maintenanceProcedureDao.removeAttachment(maintenanceProcedure.getId(), fileId)).thenReturn(expected);
        List<Attachment> actual = maintenanceProcedureManager.removeAttachment(maintenanceProcedure.getId(), fileId);
        assertSame(expected, actual);
    }
}