package logicole.servers.maintenance.business;

import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.plan.EMaintenanceIntervalType;
import logicole.common.datamodels.maintenance.plan.EMaintenanceResponsibility;
import logicole.common.datamodels.maintenance.plan.MaintenanceInterval;
import logicole.common.datamodels.maintenance.plan.MaintenancePlan;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanUpdateWrapper;
import logicole.common.datamodels.maintenance.procedure.MedicalEquipmentMaintenanceProcedureSummary;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.maintenance.business.validator.MaintenancePlanValidator;
import logicole.servers.maintenance.dao.MaintenanceConfigurationDao;
import logicole.servers.maintenance.dao.MaintenancePlanDao;
import org.bson.Document;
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
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MaintenancePlanManagerTest {

    @Spy
    @InjectMocks
    private MaintenancePlanManager maintenancePlanManager;
    @Mock
    private MaintenancePlanDao maintenancePlanDao;
    @Mock
    private MaintenancePlanValidator maintenancePlanValidator;
    @Mock
    private SearchHelper searchHelper;
    @Mock
    private MaintenanceConfigurationDao maintenanceConfigurationDao;

    private MaintenancePlan maintenancePlan;
    @Mock
    public CurrentUserBtRef currentUser;
    @Mock
    public ILogger logger;
    @Mock
    public JSONUtil jsonUtil;
    @Mock
    public DataReferenceUpdate dataReferenceUpdate;

    private static final String CURRENT_USER_NODE_ID = "currentUserNodeId";

    @Before
    public void setUp() {
        maintenancePlan = new MaintenancePlan();
        maintenancePlan.managedByNodeRef = new OrganizationRef();
        maintenancePlan.managedByNodeRef.id = CURRENT_USER_NODE_ID;

        currentUser.currentOrgId = CURRENT_USER_NODE_ID;
        currentUser.id = "currentUserId";
        currentUser.fullName = "Full Name";
        doReturn(currentUser).when(maintenancePlanManager).getCurrentUser();
    }

    @Test
    public void shouldCreateMaintenancePlanReturnsMaintenancePlan() {
        whenDaoInsertThenReturnPlan(maintenancePlan);
        MaintenancePlan actual = maintenancePlanManager.createMaintenancePlan(maintenancePlan);
        assertEquals(maintenancePlan, actual);
    }

    private void whenDaoInsertThenReturnPlan(MaintenancePlan maintenancePlan) {
        when(maintenancePlanDao.insert(maintenancePlan)).thenReturn(maintenancePlan);
    }

    private MaintenancePlanUpdateWrapper createUpdateWrapper() {
        return createUpdateWrapper(new MaintenancePlan());
    }

    private MaintenancePlanUpdateWrapper createUpdateWrapper(MaintenancePlan maintenancePlan) {
        MaintenancePlanUpdateWrapper wrapper = new MaintenancePlanUpdateWrapper();
        wrapper.maintenancePlan = maintenancePlan;
        return wrapper;
    }

    @Test
    public void shouldCreateMaintenancePlanSettingCreatedByAndRevisedByToCurrentUser() {
        whenDaoInsertThenReturnPlan(maintenancePlan);
        MaintenancePlan actual = maintenancePlanManager.createMaintenancePlan(maintenancePlan);
        assertEquals(currentUser.id, actual.createdByUserProfileRef.id);
        assertEquals(currentUser.fullName, actual.createdByUserProfileRef.fullName);
        assertEquals(currentUser.id, actual.revisedByUserProfileRef.id);
        assertEquals(currentUser.fullName, actual.revisedByUserProfileRef.fullName);
    }

    @Test(expected = ValidationException.class)
    public void shouldCreateMaintenancePlanFailsValidation() {
        doThrow(new ValidationException("test exception")).when(maintenancePlanValidator).validate(any());
        maintenancePlanManager.createMaintenancePlan(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void shouldCreateMaintenancePlanFailsValidationWhenDuplicateFound() {
        doThrow(new ValidationException("Maintenance Plan already exists")).when(maintenancePlanValidator).validateMaintenancePlanNotDuplicate(any());
        maintenancePlanManager.createMaintenancePlan(maintenancePlan);
    }

    @Test
    public void shouldReturnMaintenancePlanWithClonedFieldsSetWhenCloningSiteMaintenancePlan() {
        maintenancePlan.nomenclatureRef = new NomenclatureRef();
        maintenancePlan.assetRef = new AssetRef();
        maintenancePlan.managedByNodeRef = new OrganizationRef();
        maintenancePlan.itemRef = new ItemRef();
        maintenancePlan.createdByUserProfileRef = new UserProfileRef();
        maintenancePlan.localProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();
        maintenancePlan.localProcedureSummary.id = "newSummaryId";
        maintenancePlan.localProcedureSummary.managedByNodeId = CURRENT_USER_NODE_ID;

        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        MaintenancePlan actual = maintenancePlanManager.cloneMaintenancePlan(maintenancePlan.getId(), 400);

        assertNull(actual.getId());
        assertSame(maintenancePlan.nomenclatureRef, actual.nomenclatureRef);
        assertSame(maintenancePlan.assetRef, actual.assetRef);
        assertEquals(maintenancePlan.maintenanceResponsibility, actual.maintenanceResponsibility);
        assertEquals(maintenancePlan.procedureSummary, actual.procedureSummary);
        assertSame(maintenancePlan.localProcedureSummaries, actual.localProcedureSummaries);
        assertSame(maintenancePlan.maintenanceIntervals, actual.maintenanceIntervals);
        assertSame(maintenancePlan.itemRef, actual.itemRef);
    }

    @Test
    public void shouldSearchForMaintenancePlansUsingAncestryWhenAgencyLevel() {
        SearchInput searchInput = new SearchInput();
        String ancestry = "test";
        maintenancePlanManager.getMaintenancePlanSearchResults(searchInput, ancestry, 100);
        verify(searchHelper).includeAncestrySearchCriteria(currentUser.currentOrgId, searchInput);
    }

    @Test
    public void shouldSearchForMaintenancePlansUsingHigherOrgWhenNotAgencyLevel() {
        SearchInput searchInput = new SearchInput();
        String ancestry = "test";
        maintenancePlanManager.getMaintenancePlanSearchResults(searchInput, ancestry, 10);
        verify(searchHelper).includeHigherOrgsSearchCriteria(searchInput, currentUser.currentOrgId, ancestry);
    }

    @Test
    public void shouldSearchForMaintenancePlansThenReturnSearchResults() {
        SearchInput searchInput = whenParseMaintenancePlanSearchResultsThenSetTotalTo(1L);
        String ancestry = "test";
        SearchResult<MaintenancePlan> actual = maintenancePlanManager.getMaintenancePlanSearchResults(searchInput, ancestry, 100);
        assertEquals(Long.valueOf(1L), actual.total);
    }

    @Test
    public void shouldUpdateNomenclatureRefsWhenDataReferenceIsUpdated() {
        NomenclatureRef nomenclatureRef = new NomenclatureRef();
        setupMockDataReferenceUpdate("NomenclatureRef", false);
        when(jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), NomenclatureRef.class)).thenReturn(nomenclatureRef);
        when(maintenancePlanDao.updateNomenclatureRef(nomenclatureRef)).thenReturn(1);
        maintenancePlanManager.processDataReferenceUpdate(dataReferenceUpdate);
        verify(maintenancePlanDao).updateNomenclatureRef(nomenclatureRef);
    }

    private void setupMockDataReferenceUpdate(String refObjectName, boolean isDelete) {
        when(dataReferenceUpdate.getRefObjectName()).thenReturn(refObjectName);
        when(dataReferenceUpdate.getEntityDeleted()).thenReturn(isDelete);
    }

    @Test(expected = ApplicationException.class)
    public void shouldThrowExceptionWhenNomenclatureRefIsToBeDeleted() {
        setupMockDataReferenceUpdate("NomenclatureRef", true);
        maintenancePlanManager.processDataReferenceUpdate(dataReferenceUpdate);
    }

    @Test
    public void shouldUpdateAssetRefsWhenDataReferenceIsUpdated() {
        AssetRef assetRef = new AssetRef();
        setupMockDataReferenceUpdate("AssetRef", false);
        when(jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), AssetRef.class)).thenReturn(assetRef);
        when(maintenancePlanDao.updateAssetRef(assetRef)).thenReturn(1);
        maintenancePlanManager.processDataReferenceUpdate(dataReferenceUpdate);
        verify(maintenancePlanDao).updateAssetRef(assetRef);
    }

    @Test
    public void shouldDeleteAssetRefsWhenAssetRefIsToBeDeleted() {
        AssetRef assetRef = new AssetRef();
        setupMockDataReferenceUpdate("AssetRef", true);
        when(jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), AssetRef.class)).thenReturn(assetRef);
        maintenancePlanManager.processDataReferenceUpdate(dataReferenceUpdate);
        verify(maintenancePlanDao).deleteAssetRef(assetRef);
    }

    @Test
    public void shouldUpdateManagedByOrgRefWhenDataReferenceIsUpdated() {
        OrganizationRef organizationRef = new OrganizationRef();
        setupMockDataReferenceUpdate("OrganizationRef", false);
        when(jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class)).thenReturn(organizationRef);
        when(maintenancePlanDao.updateManagedByOrgRef(organizationRef)).thenReturn(1);
        maintenancePlanManager.processDataReferenceUpdate(dataReferenceUpdate);
        verify(maintenancePlanDao).updateManagedByOrgRef(organizationRef);
    }

    @Test(expected = ApplicationException.class)
    public void shouldThrowExceptionWhenManagedByOrgRefIsToBeDeleted() {
        setupMockDataReferenceUpdate("OrganizationRef", true);
        maintenancePlanManager.processDataReferenceUpdate(dataReferenceUpdate);
    }

    @Test
    public void shouldUpdateItemRefWhenDataReferenceIsUpdated() {
        ItemRef itemRef = new ItemRef();
        setupMockDataReferenceUpdate("ItemRef", false);
        when(jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), ItemRef.class)).thenReturn(itemRef);
        when(maintenancePlanDao.updateItemRef(itemRef)).thenReturn(1);
        maintenancePlanManager.processDataReferenceUpdate(dataReferenceUpdate);
        verify(maintenancePlanDao).updateItemRef(itemRef);
    }

    @Test(expected = ApplicationException.class)
    public void shouldThrowExceptionWhenItemRefIsToBeDeleted() {
        setupMockDataReferenceUpdate("ItemRef", true);
        maintenancePlanManager.processDataReferenceUpdate(dataReferenceUpdate);
    }

    @Test
    public void shouldUpdateUserProfileRefWhenDataReferenceIsUpdated() {
        UserProfileRef userProfileRef = new UserProfileRef();
        setupMockDataReferenceUpdate("UserProfileRef", false);
        when(jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), UserProfileRef.class)).thenReturn(userProfileRef);
        when(maintenancePlanDao.updateCreatedByUserProfileRef(userProfileRef)).thenReturn(1);
        when(maintenancePlanDao.updateRevisedByUserProfileRef(userProfileRef)).thenReturn(1);
        maintenancePlanManager.processDataReferenceUpdate(dataReferenceUpdate);
        verify(maintenancePlanDao).updateCreatedByUserProfileRef(userProfileRef);
        verify(maintenancePlanDao).updateRevisedByUserProfileRef(userProfileRef);
    }

    @Test(expected = ApplicationException.class)
    public void shouldThrowExceptionWhenUserProfileRefIsToBeDeleted() {
        setupMockDataReferenceUpdate("UserProfileRef", true);
        maintenancePlanManager.processDataReferenceUpdate(dataReferenceUpdate);
    }

    private SearchInput whenParseMaintenancePlanSearchResultsThenSetTotalTo(long total) {
        SearchInput searchInput = new SearchInput();

        String maintenancePlanSearchCriteriaFields = whenGetConfigPropertyThenReturnConfigurationValue("maintenancePlanSearchCriteriaFields");
        String maintenancePlanSearchFacetCategories = whenGetConfigPropertyThenReturnConfigurationValue("maintenancePlanSearchFacetCategories");
        String maintenancePlanSearchTextFields = whenGetConfigPropertyThenReturnConfigurationValue("maintenancePlanSearchTextFields");
        String maintenancePlanSearchProjectFields = whenGetConfigPropertyThenReturnConfigurationValue("maintenancePlanSearchProjectFields");
        String maintenancePlanSearchSortFields = whenGetConfigPropertyThenReturnConfigurationValue("maintenancePlanSearchSortFields");
        String maintenancePlanSearchResultLimit = whenGetConfigPropertyThenReturnConfigurationValue("maintenancePlanSearchResultLimit");

        Map<String, SearchCategory> criteriaMap = whenGetSearchCategoryMapForConfigurationValueThenReturnUniqueValue(maintenancePlanSearchCriteriaFields);
        Map<String, SearchCategory> facetCategoryMap = whenGetSearchCategoryMapForConfigurationValueThenReturnUniqueValue(maintenancePlanSearchFacetCategories);
        List<String> textSearchFields = whenGetSearchConfigValueThenReturnUniqueValue(maintenancePlanSearchTextFields);
        List<String> projection = whenGetSearchConfigValueThenReturnUniqueValue(maintenancePlanSearchProjectFields);
        List<String> sort = whenGetSearchConfigValueThenReturnUniqueValue(maintenancePlanSearchSortFields);
        int limit = whenGetSearchResultLimitThenReturnUniqueValue(maintenancePlanSearchResultLimit);
        List<Document> returnDocuments = new ArrayList<>();

        doReturn(returnDocuments).when(maintenancePlanDao).aggregateSearch(same(searchInput), same(textSearchFields), same(criteriaMap),
                same(facetCategoryMap), same(projection), eq(limit), same(sort));

        doAnswer((var) -> {
            SearchResult<MaintenancePlan> searchResult = var.getArgument(3);
            searchResult.total = total;

            return null;
        }).when(searchHelper).parseSearchResult(same(returnDocuments), same(facetCategoryMap), same(MaintenancePlan.class), any());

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

    @Test
    public void whenFindById_shouldReturnMaintenancePlan() {
        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        MaintenancePlan maintenancePlanFound = maintenancePlanManager.findById(maintenancePlan.getId());
        assertSame(maintenancePlan, maintenancePlanFound);
    }

    public void whenFindByIdReturnMaintenancePlan(String id) {
        when(maintenancePlanDao.findById(id)).thenReturn(maintenancePlan);
    }

    @Test
    public void whenFindById_shouldPopulateTheUsersSiteProcedure() {
        MedicalEquipmentMaintenanceProcedureSummary userSiteProcedure = new MedicalEquipmentMaintenanceProcedureSummary();
        userSiteProcedure.managedByNodeId = CURRENT_USER_NODE_ID;
        MedicalEquipmentMaintenanceProcedureSummary otherSiteProcedure = new MedicalEquipmentMaintenanceProcedureSummary();
        otherSiteProcedure.managedByNodeId = "otherUserNodeId";
        maintenancePlan.localProcedureSummaries = new ArrayList<>();
        maintenancePlan.localProcedureSummaries.add(userSiteProcedure);
        maintenancePlan.localProcedureSummaries.add(otherSiteProcedure);

        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        MaintenancePlan maintenancePlanFound = maintenancePlanManager.findById(maintenancePlan.getId());
        assertSame(userSiteProcedure, maintenancePlanFound.localProcedureSummary);
    }

    @Test
    public void shouldReturnDefaultMaintenanceIntervals() {
        List<MaintenanceInterval> actual = maintenancePlanManager.getMaintenanceIntervals();
        MaintenanceInterval inspection = createDefaultMaintenanceInterval(EMaintenanceIntervalType.INSPECTION);
        MaintenanceInterval preventativeMaintenance = createDefaultMaintenanceInterval(EMaintenanceIntervalType.PREVENTATIVE_MAINTENANCE);
        MaintenanceInterval calibration = createDefaultMaintenanceInterval(EMaintenanceIntervalType.CALIBRATION);
        MaintenanceInterval scheduledPartsReplacement = createDefaultMaintenanceInterval(EMaintenanceIntervalType.SCHEDULED_PARTS_REPLACEMENT);


        assertThatMaintenanceIntervalEquals(inspection, actual.get(0));
        assertThatMaintenanceIntervalEquals(preventativeMaintenance, actual.get(1));
        assertThatMaintenanceIntervalEquals(calibration, actual.get(2));
        assertThatMaintenanceIntervalEquals(scheduledPartsReplacement, actual.get(3));
    }

    private MaintenanceInterval createDefaultMaintenanceInterval(EMaintenanceIntervalType intervalType) {
        MaintenanceInterval maintenanceInterval = new MaintenanceInterval();
        maintenanceInterval.intervalType = intervalType;
        return maintenanceInterval;
    }

    private void assertThatMaintenanceIntervalEquals(MaintenanceInterval expected, MaintenanceInterval actual) {
        assertEquals(expected.intervalType, actual.intervalType);
        assertEquals(expected.inUseMonths, actual.inUseMonths);
        assertEquals(expected.mobilityMonths, actual.mobilityMonths);
        assertEquals(expected.storedMonths, actual.storedMonths);
    }

    @Test
    public void whenUpdatingMaintenancePlanDetail_shouldReturnMaintenancePlan() {
        MaintenancePlanUpdateWrapper updateWrapper = createUpdateWrapper(maintenancePlan);
        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        MaintenancePlanUpdateWrapper actual = maintenancePlanManager.updateMaintenancePlanDetail(maintenancePlan);
        assertSame(updateWrapper.maintenancePlan, actual.maintenancePlan);
    }

    @Test
    public void whenUpdatingMaintenancePlanDetail_shouldUpdateMaintenanceResponsibility() {
        MaintenancePlanUpdateWrapper expectedUpdate = createUpdateWrapper();
        expectedUpdate.maintenancePlan._id = maintenancePlan._id;
        expectedUpdate.maintenancePlan.maintenanceResponsibility = EMaintenanceResponsibility.CALIBRATION_LAB;

        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        MaintenancePlanUpdateWrapper actualUpdate = maintenancePlanManager.updateMaintenancePlanDetail(expectedUpdate.maintenancePlan);
        assertEquals(expectedUpdate.maintenancePlan.maintenanceResponsibility, actualUpdate.maintenancePlan.maintenanceResponsibility);
    }

    @Test
    public void whenUpdatingMaintenancePlanDetail_shouldUpdateProcedureNumberWhenMaintenanceProcedureIsUpdated() {
        MaintenancePlanUpdateWrapper expectedUpdate = createUpdateWrapper();
        expectedUpdate.maintenancePlan._id = maintenancePlan._id;
        expectedUpdate.maintenancePlan.procedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();

        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        MaintenancePlanUpdateWrapper actualUpdate = maintenancePlanManager.updateMaintenancePlanDetail(expectedUpdate.maintenancePlan);
        assertEquals(expectedUpdate.maintenancePlan.procedureSummary, actualUpdate.maintenancePlan.procedureSummary);
    }

    @Test
    public void whenUpdatingMaintenancePlanDetail_shouldUpdateLocalProcedureSummaryWhenMaintenanceProcedureIsUpdatedFromNull() {
        MaintenancePlanUpdateWrapper expectedUpdate = createUpdateWrapper();
        expectedUpdate.maintenancePlan._id = maintenancePlan._id;
        expectedUpdate.maintenancePlan.localProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();
        expectedUpdate.maintenancePlan.localProcedureSummary.id = "newSummaryId";
        expectedUpdate.maintenancePlan.localProcedureSummary.managedByNodeId = CURRENT_USER_NODE_ID;

        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        MaintenancePlanUpdateWrapper actualUpdate = maintenancePlanManager.updateMaintenancePlanDetail(expectedUpdate.maintenancePlan);
        assertEquals(expectedUpdate.maintenancePlan.localProcedureSummary.id, actualUpdate.maintenancePlan.localProcedureSummaries.get(0).id);
        assertTrue(actualUpdate.isLocalProcedureChanged);
        assertNull(actualUpdate.oldLocalProcedure);
    }

    @Test
    public void whenUpdatingMaintenancePlanDetail_shouldUpdateLocalProcedureSummaryWhenMaintenanceProcedureIsUpdatedFromOther() {
        String maintenancePlanId = "61dc60ee5f7392ab3bcc6415";

        MedicalEquipmentMaintenanceProcedureSummary oldLocalProcedure = new MedicalEquipmentMaintenanceProcedureSummary();
        oldLocalProcedure.id = "61dc60f5ce32c9c563f57bb1";
        oldLocalProcedure.managedByNodeId = CURRENT_USER_NODE_ID;

        MaintenancePlan maintenancePlanPreUpdate = new MaintenancePlan();
        maintenancePlanPreUpdate.setId(maintenancePlanId);
        maintenancePlanPreUpdate.localProcedureSummaries = new ArrayList<>();
        maintenancePlanPreUpdate.localProcedureSummaries.add(oldLocalProcedure);

        MedicalEquipmentMaintenanceProcedureSummary newLocalProcedure = new MedicalEquipmentMaintenanceProcedureSummary();
        newLocalProcedure.id = "61dc60fde60c7541d427bfb6";
        newLocalProcedure.managedByNodeId = CURRENT_USER_NODE_ID;

        MaintenancePlan maintenancePlanUpdated = new MaintenancePlan();
        maintenancePlanUpdated.setId(maintenancePlanId);
        maintenancePlanUpdated.localProcedureSummary = newLocalProcedure;

        MaintenancePlanUpdateWrapper expectedUpdateWrapper = createUpdateWrapper(maintenancePlanUpdated);
        expectedUpdateWrapper.oldLocalProcedure = oldLocalProcedure;
        expectedUpdateWrapper.isLocalProcedureChanged = true;

        when(maintenancePlanDao.findById(maintenancePlanId)).thenReturn(maintenancePlanPreUpdate);
        whenUpdateThenReturnMaintenancePlan(maintenancePlanPreUpdate);

        MaintenancePlanUpdateWrapper actualUpdateWrapper = maintenancePlanManager.updateMaintenancePlanDetail(maintenancePlanUpdated);

        assertEquals(expectedUpdateWrapper.maintenancePlan.getId(), actualUpdateWrapper.maintenancePlan.getId());
        assertEquals(expectedUpdateWrapper.maintenancePlan.localProcedureSummary.id, actualUpdateWrapper.maintenancePlan.localProcedureSummaries.get(0).id);
        assertTrue(actualUpdateWrapper.isLocalProcedureChanged);
        assertEquals(oldLocalProcedure.id, actualUpdateWrapper.oldLocalProcedure.id);
    }

    @Test
    public void whenUpdatingMaintenancePlanDetail_shouldUpdateLocalProcedureSummaryWhenMaintenanceProcedureIsUpdatedToNull() {
        String maintenancePlanId = "61dc60ee5f7392ab3bcc6415";

        MedicalEquipmentMaintenanceProcedureSummary oldLocalProcedure = new MedicalEquipmentMaintenanceProcedureSummary();
        oldLocalProcedure.id = "61dc60f5ce32c9c563f57bb1";
        oldLocalProcedure.managedByNodeId = CURRENT_USER_NODE_ID;

        MaintenancePlan maintenancePlanPreUpdate = new MaintenancePlan();
        maintenancePlanPreUpdate.setId(maintenancePlanId);
        maintenancePlanPreUpdate.localProcedureSummaries = new ArrayList<>();
        maintenancePlanPreUpdate.localProcedureSummaries.add(oldLocalProcedure);

        MaintenancePlan maintenancePlanUpdated = new MaintenancePlan();
        maintenancePlanUpdated.setId(maintenancePlanId);
        maintenancePlanUpdated.localProcedureSummary = null;

        MaintenancePlanUpdateWrapper expectedUpdateWrapper = createUpdateWrapper(maintenancePlanUpdated);
        expectedUpdateWrapper.oldLocalProcedure = oldLocalProcedure;
        expectedUpdateWrapper.isLocalProcedureChanged = true;

        when(maintenancePlanDao.findById(maintenancePlanId)).thenReturn(maintenancePlanPreUpdate);
        whenUpdateThenReturnMaintenancePlan(maintenancePlanPreUpdate);

        MaintenancePlanUpdateWrapper actualUpdateWrapper = maintenancePlanManager.updateMaintenancePlanDetail(maintenancePlanUpdated);

        assertEquals(expectedUpdateWrapper.maintenancePlan.getId(), actualUpdateWrapper.maintenancePlan.getId());
        assertNull(expectedUpdateWrapper.maintenancePlan.localProcedureSummary);
        assertTrue(actualUpdateWrapper.isLocalProcedureChanged);
        assertEquals(oldLocalProcedure.id, actualUpdateWrapper.oldLocalProcedure.id);
    }

    @Test
    public void whenUpdatingMaintenancePlanDetail_shouldUpdateMaintenanceIntervals() {
        MaintenancePlanUpdateWrapper expectedUpdate = createUpdateWrapper();
        expectedUpdate.maintenancePlan._id = maintenancePlan._id;
        expectedUpdate.maintenancePlan.maintenanceIntervals = new ArrayList<>();

        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        MaintenancePlanUpdateWrapper actualUpdate = maintenancePlanManager.updateMaintenancePlanDetail(expectedUpdate.maintenancePlan);
        assertEquals(expectedUpdate.maintenancePlan.maintenanceIntervals, actualUpdate.maintenancePlan.maintenanceIntervals);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingMaintenancePlanDetail_shouldThrowExceptionWhenPlanCannotBeEdited() {
        doThrow(new ValidationException("error")).when(maintenancePlanValidator).validateCanBeEdited(maintenancePlan, currentUser);
        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        maintenancePlanManager.updateMaintenancePlanDetail(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingMaintenancePlanDetail_shouldThrowExceptionWhenPlanIsInvalid() {
        MaintenancePlanUpdateWrapper expectedUpdate = createUpdateWrapper();
        expectedUpdate.maintenancePlan._id = maintenancePlan._id;
        expectedUpdate.maintenancePlan.maintenanceIntervals = new ArrayList<>();

        doThrow(new ValidationException("error")).when(maintenancePlanValidator).validate(expectedUpdate.maintenancePlan);
        maintenancePlanManager.updateMaintenancePlanDetail(expectedUpdate.maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingMaintenancePlanDetail_shouldThrowExceptionWhenInvalidProcedures() {
        String ancestry = "testAncestry";
        doThrow(new ValidationException("error")).when(maintenancePlanValidator).validateProcedures(maintenancePlan, currentUser, ancestry);
        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        maintenancePlanManager.updateSiteProcedureForAgencyPlan(maintenancePlan, ancestry);
    }

    @Test
    public void whenUpdatingAgencyMaintenancePlanDetail_shouldAddSiteProcedure() {
        MaintenancePlan updatedPlan = new MaintenancePlan();
        updatedPlan._id = maintenancePlan._id;
        updatedPlan.localProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();
        updatedPlan.localProcedureSummary.id = "testId";
        updatedPlan.localProcedureSummary.managedByNodeId = CURRENT_USER_NODE_ID;
        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        when(maintenancePlanDao.update(maintenancePlan)).thenAnswer(AdditionalAnswers.returnsFirstArg());
        MaintenancePlanUpdateWrapper maintenancePlanUpdate = maintenancePlanManager.updateMaintenancePlanDetail(updatedPlan);
        assertSame(maintenancePlan.localProcedureSummary, maintenancePlanUpdate.maintenancePlan.localProcedureSummaries.get(0));
    }

    @Test
    public void whenUpdatingAgencyMaintenancePlanDetail_shouldReplaceSiteProcedureWhenAlreadyExists() {
        MedicalEquipmentMaintenanceProcedureSummary test = new MedicalEquipmentMaintenanceProcedureSummary();
        test.id = "otherId";
        test.managedByNodeId = CURRENT_USER_NODE_ID;
        maintenancePlan.localProcedureSummaries = new ArrayList<>();
        maintenancePlan.localProcedureSummaries.add(test);
        maintenancePlan.localProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();
        maintenancePlan.localProcedureSummary.id = "testId";
        maintenancePlan.localProcedureSummary.managedByNodeId = CURRENT_USER_NODE_ID;
        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        when(maintenancePlanDao.update(maintenancePlan)).thenAnswer(AdditionalAnswers.returnsFirstArg());
        MaintenancePlanUpdateWrapper maintenancePlanUpdate = maintenancePlanManager.updateMaintenancePlanDetail(maintenancePlan);
        assertSame(maintenancePlan.localProcedureSummary, maintenancePlanUpdate.maintenancePlan.localProcedureSummaries.get(0));
    }

    @Test
    public void whenUpdatingAgencyMaintenancePlanDetail_shouldRemoveSiteProcedureWhenBlankAndAlreadyExists() {
        MaintenancePlan updates = new MaintenancePlan();
        updates._id = maintenancePlan._id;
        MedicalEquipmentMaintenanceProcedureSummary test = new MedicalEquipmentMaintenanceProcedureSummary();
        test.id = "otherId";
        test.managedByNodeId = CURRENT_USER_NODE_ID;
        maintenancePlan.localProcedureSummaries = new ArrayList<>();
        maintenancePlan.localProcedureSummaries.add(test);
        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        updates.localProcedureSummary = null;
        when(maintenancePlanDao.update(maintenancePlan)).thenAnswer(AdditionalAnswers.returnsFirstArg());
        MaintenancePlanUpdateWrapper maintenancePlanUpdate = maintenancePlanManager.updateMaintenancePlanDetail(updates);
        assertEquals(0, maintenancePlanUpdate.maintenancePlan.localProcedureSummaries.size());
    }

    @Test
    public void whenUpdatingMaintenancePlanDetail_shouldUpdateTheRevisionBy() {
        MaintenancePlanUpdateWrapper expectedUpdate = createUpdateWrapper();
        expectedUpdate.maintenancePlan._id = maintenancePlan._id;

        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        MaintenancePlanUpdateWrapper actualUpdate = maintenancePlanManager.updateMaintenancePlanDetail(expectedUpdate.maintenancePlan);
        assertEquals(currentUser.id, actualUpdate.maintenancePlan.revisedByUserProfileRef.id);
        assertEquals(currentUser.fullName, actualUpdate.maintenancePlan.revisedByUserProfileRef.fullName);
    }

    @Test
    public void whenUpdatingMaintenancePlanDetail_shouldNotUpdateOtherFields() {
        MaintenancePlanUpdateWrapper expectedUpdate = createUpdateWrapper();
        expectedUpdate.maintenancePlan._id = maintenancePlan._id;
        expectedUpdate.maintenancePlan.nomenclatureRef = new NomenclatureRef();
        expectedUpdate.maintenancePlan.assetRef = new AssetRef();
        expectedUpdate.maintenancePlan.managedByNodeRef = new OrganizationRef();
        expectedUpdate.maintenancePlan.itemRef = new ItemRef();
        expectedUpdate.maintenancePlan.createdByUserProfileRef = new UserProfileRef();

        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        MaintenancePlanUpdateWrapper actualUpdate = maintenancePlanManager.updateMaintenancePlanDetail(expectedUpdate.maintenancePlan);

        assertNotSame(expectedUpdate.maintenancePlan.nomenclatureRef, actualUpdate.maintenancePlan.nomenclatureRef);
        assertNotSame(expectedUpdate.maintenancePlan.assetRef, actualUpdate.maintenancePlan.assetRef);
        assertNotSame(expectedUpdate.maintenancePlan.managedByNodeRef, actualUpdate.maintenancePlan.managedByNodeRef);
        assertNotSame(expectedUpdate.maintenancePlan.itemRef, actualUpdate.maintenancePlan.itemRef);
        assertNotSame(expectedUpdate.maintenancePlan.createdByUserProfileRef, actualUpdate.maintenancePlan.createdByUserProfileRef);
    }

    @Test
    public void whenUpdatingAgencyPlanWithSiteProcedure_shouldReturnMaintenancePlan() {
        MaintenancePlanUpdateWrapper updateWrapper = createUpdateWrapper(maintenancePlan);
        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        MaintenancePlanUpdateWrapper actualUpdate = maintenancePlanManager.updateSiteProcedureForAgencyPlan(maintenancePlan, CURRENT_USER_NODE_ID);
        assertSame(updateWrapper.maintenancePlan, actualUpdate.maintenancePlan);
    }

    public void whenUpdateThenReturnMaintenancePlan(MaintenancePlan maintenancePlan) {
        when(maintenancePlanDao.update(maintenancePlan)).thenAnswer(AdditionalAnswers.returnsFirstArg());
    }

    @Test
    public void whenUpdatingAgencyPlanWithSiteProcedure_shouldUpdateLocalProcedureSummaryWhenMaintenanceProcedureIsUpdatedFromNull() {
        MaintenancePlanUpdateWrapper expectedUpdate = createUpdateWrapper();
        expectedUpdate.maintenancePlan._id = maintenancePlan._id;
        expectedUpdate.maintenancePlan.localProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();
        expectedUpdate.maintenancePlan.localProcedureSummary.id = "newSummaryId";
        expectedUpdate.maintenancePlan.localProcedureSummary.managedByNodeId = CURRENT_USER_NODE_ID;

        MaintenancePlan updatedPlan = new MaintenancePlan();
        updatedPlan._id = maintenancePlan._id;
        updatedPlan.localProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();
        updatedPlan.localProcedureSummary.id = "newSummaryId";
        updatedPlan.localProcedureSummary.managedByNodeId = CURRENT_USER_NODE_ID;

        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        MaintenancePlanUpdateWrapper actualUpdate = maintenancePlanManager.updateSiteProcedureForAgencyPlan(updatedPlan, CURRENT_USER_NODE_ID);
        assertEquals(expectedUpdate.maintenancePlan.localProcedureSummary.id, actualUpdate.maintenancePlan.localProcedureSummaries.get(0).id);
        assertTrue(actualUpdate.isLocalProcedureChanged);
        assertNull(actualUpdate.oldLocalProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingAgencyPlanWithSiteProcedure_shouldThrowExceptionWhenInvalidProcedures() {
        String ancestry = "testAncestry";
        doThrow(new ValidationException("error")).when(maintenancePlanValidator).validateProcedures(maintenancePlan, currentUser, ancestry);
        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        maintenancePlanManager.updateSiteProcedureForAgencyPlan(maintenancePlan, "testAncestry");
    }

    @Test
    public void whenUpdatingAgencyPlanWithSiteProcedure_shouldAddSiteProcedure() {
        MaintenancePlan updatedPlan = new MaintenancePlan();
        updatedPlan._id = maintenancePlan._id;
        updatedPlan.localProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();
        updatedPlan.localProcedureSummary.id = "testId";
        updatedPlan.localProcedureSummary.managedByNodeId = CURRENT_USER_NODE_ID;
        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        when(maintenancePlanDao.update(maintenancePlan)).thenAnswer(AdditionalAnswers.returnsFirstArg());
        MaintenancePlanUpdateWrapper maintenancePlanUpdate = maintenancePlanManager.updateSiteProcedureForAgencyPlan(updatedPlan, CURRENT_USER_NODE_ID);
        assertSame(maintenancePlan.localProcedureSummary, maintenancePlanUpdate.maintenancePlan.localProcedureSummaries.get(0));
    }

    @Test
    public void whenUpdatingAgencyPlanWithSiteProcedure_shouldReplaceSiteProcedureWhenAlreadyExists() {
        MedicalEquipmentMaintenanceProcedureSummary test = new MedicalEquipmentMaintenanceProcedureSummary();
        test.id = "otherId";
        test.managedByNodeId = CURRENT_USER_NODE_ID;
        maintenancePlan.localProcedureSummaries = new ArrayList<>();
        maintenancePlan.localProcedureSummaries.add(test);
        maintenancePlan.localProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();
        maintenancePlan.localProcedureSummary.id = "testId";
        maintenancePlan.localProcedureSummary.managedByNodeId = CURRENT_USER_NODE_ID;
        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        when(maintenancePlanDao.update(maintenancePlan)).thenAnswer(AdditionalAnswers.returnsFirstArg());
        MaintenancePlanUpdateWrapper maintenancePlanUpdate = maintenancePlanManager.updateSiteProcedureForAgencyPlan(maintenancePlan, CURRENT_USER_NODE_ID);
        assertSame(maintenancePlan.localProcedureSummary, maintenancePlanUpdate.maintenancePlan.localProcedureSummaries.get(0));
    }

    @Test
    public void whenUpdatingAgencyPlanWithSiteProcedure_shouldRemoveSiteProcedureWhenBlankAndAlreadyExists() {
        MaintenancePlan updates = new MaintenancePlan();
        updates._id = maintenancePlan._id;
        MedicalEquipmentMaintenanceProcedureSummary test = new MedicalEquipmentMaintenanceProcedureSummary();
        test.id = "otherId";
        test.managedByNodeId = CURRENT_USER_NODE_ID;
        maintenancePlan.localProcedureSummaries = new ArrayList<>();
        maintenancePlan.localProcedureSummaries.add(test);
        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        updates.localProcedureSummary = null;
        when(maintenancePlanDao.update(maintenancePlan)).thenAnswer(AdditionalAnswers.returnsFirstArg());
        MaintenancePlanUpdateWrapper maintenancePlanUpdate = maintenancePlanManager.updateSiteProcedureForAgencyPlan(updates, CURRENT_USER_NODE_ID);
        assertEquals(0, maintenancePlanUpdate.maintenancePlan.localProcedureSummaries.size());
    }

    @Test
    public void whenUpdatingAgencyPlanWithSiteProcedure_shouldNotUpdateOtherFields() {
        MaintenancePlanUpdateWrapper expectedUpdate = createUpdateWrapper();
        expectedUpdate.maintenancePlan._id = maintenancePlan._id;
        expectedUpdate.maintenancePlan.nomenclatureRef = new NomenclatureRef();
        expectedUpdate.maintenancePlan.assetRef = new AssetRef();
        expectedUpdate.maintenancePlan.managedByNodeRef = new OrganizationRef();
        expectedUpdate.maintenancePlan.itemRef = new ItemRef();
        expectedUpdate.maintenancePlan.createdByUserProfileRef = new UserProfileRef();

        whenFindByIdReturnMaintenancePlan(maintenancePlan.getId());
        whenUpdateThenReturnMaintenancePlan(maintenancePlan);
        MaintenancePlanUpdateWrapper actualUpdate = maintenancePlanManager.updateSiteProcedureForAgencyPlan(maintenancePlan, CURRENT_USER_NODE_ID);

        assertNotSame(expectedUpdate.maintenancePlan.nomenclatureRef, actualUpdate.maintenancePlan.nomenclatureRef);
        assertNotSame(expectedUpdate.maintenancePlan.assetRef, actualUpdate.maintenancePlan.assetRef);
        assertNotSame(expectedUpdate.maintenancePlan.managedByNodeRef, actualUpdate.maintenancePlan.managedByNodeRef);
        assertNotSame(expectedUpdate.maintenancePlan.itemRef, actualUpdate.maintenancePlan.itemRef);
        assertNotSame(expectedUpdate.maintenancePlan.createdByUserProfileRef, actualUpdate.maintenancePlan.createdByUserProfileRef);
    }

    @Test(expected = ValidationException.class)
    public void shouldNotAllowForInvalidMaintenanceIntervalsWhenMaintenanceProcedureIsCreated() {
        MaintenancePlan created = new MaintenancePlan();
        created._id = maintenancePlan._id;
        created.maintenanceIntervals = new ArrayList<>();

        doThrow(new ValidationException("error")).when(maintenancePlanValidator).validate(created);
        maintenancePlanManager.createMaintenancePlan(created);
    }

    @Test
    public void shouldDeleteMaintenancePlanWhenProvided() {
        maintenancePlanManager.deleteById(maintenancePlan.getId());
        verify(maintenancePlanDao).deleteById(maintenancePlan.getId());
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenDeleteIsInvalid() {
        when(maintenancePlanDao.findById(maintenancePlan.getId())).thenReturn(maintenancePlan);
        doThrow(new ValidationException("test")).when(maintenancePlanValidator).validateCanBeDeleted(maintenancePlan, currentUser);
        maintenancePlanManager.deleteById(maintenancePlan.getId());
    }
}