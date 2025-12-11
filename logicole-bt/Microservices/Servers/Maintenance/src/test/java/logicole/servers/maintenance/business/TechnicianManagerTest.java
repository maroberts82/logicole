package logicole.servers.maintenance.business;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.technician.JobClass;
import logicole.common.datamodels.maintenance.technician.JobClassRef;
import logicole.common.datamodels.maintenance.technician.MasterTrainingRecord;
import logicole.common.datamodels.maintenance.technician.Technician;
import logicole.common.datamodels.maintenance.technician.TechnicianCreationWrapper;
import logicole.common.datamodels.maintenance.technician.TechnicianNode;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.EPhoneNumberType;
import logicole.common.datamodels.user.PhoneNumber;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.maintenance.business.validator.MasterTrainingRecordValidator;
import logicole.servers.maintenance.business.validator.TechnicianValidator;
import logicole.servers.maintenance.dao.JobClassDao;
import logicole.servers.maintenance.dao.MaintenanceConfigurationDao;
import logicole.servers.maintenance.dao.MasterTrainingRecordDao;
import logicole.servers.maintenance.dao.TechnicianDao;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TechnicianManagerTest {

    @Spy
    @InjectMocks
    private TechnicianManager technicianManager;
    @Mock
    private JobClassDao jobClassDao;
    @Mock
    private TechnicianDao technicianDao;
    @Mock
    private MasterTrainingRecordDao masterTrainingRecordDao;
    @Mock
    private MasterTrainingRecordValidator masterTrainingRecordValidator;
    @Mock
    private TechnicianValidator technicianValidator;
    @Mock
    private SearchHelper searchHelper;
    @Mock
    private MaintenanceConfigurationDao maintenanceConfigurationDao;
    @Mock
    public CurrentUserBtRef currentUser;
    @Mock
    public DataReferenceUpdate dataReferenceUpdate;
    @Mock
    public JSONUtil jsonUtil;
    @Mock
    public ILogger logger;

    private TechnicianCreationWrapper technicianCreationWrapper;
    private Technician technician;
    private OrganizationRef currentNodeRef;
    private List<UserProfile> technicianUserProfiles;

    @Before
    public void setUp() {
        technician = new Technician();
        technician._id = new ObjectId();

        currentNodeRef = new OrganizationRef();
        currentNodeRef.id = new ObjectId().toString();

        setTechnicianNodes();
        generateUserProfiles();
        populateTechnicianCreationWrapper();

        currentUser.currentOrgId = "currentOrgId";
        currentUser.id = "currentUserId";
        currentUser.fullName = "Full Name";

        doReturn(currentUser).when(technicianManager).getCurrentUser();
    }

    private void setTechnicianNodes() {
        TechnicianNode technicianNode = new TechnicianNode();
        technicianNode.arrivalDate = new Date(new Date().getTime() - 10000L); // 10 seconds ago
        technicianNode.isPrimary = true;
        technicianNode.isActive = true;
        technician.technicianNodes = List.of(technicianNode);
    }

    private void generateUserProfiles() {
        UserProfile userProfile = new UserProfile();
        userProfile.setId(new ObjectId().toString());
        userProfile.pkiDn = "CN=PETTIGREW.PETER.A.9999999999,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";
        technicianUserProfiles = List.of(userProfile);
    }

    private void populateTechnicianCreationWrapper() {
        technicianCreationWrapper = new TechnicianCreationWrapper(technician, currentNodeRef, technicianUserProfiles);
    }

    @Test
    public void shouldReturnTechnicianWhenUsingId() {
        when(technicianDao.findById(technician.getId())).thenReturn(technician);
        Technician actual = technicianManager.findById(technician.getId());
        assertSame(technician, actual);
    }

    @Test
    public void shouldReturnUpdatedTechnicianWhenSuccessfullyUpdated() {
        when(technicianDao.update(technician)).thenReturn(technician);
        when(technicianDao.findById(any())).thenReturn(technician);
        when(technicianManager.getCurrentUser()).thenReturn(currentUser);
        when(technicianValidator.getPrimaryNode(any())).thenReturn(technician.technicianNodes.get(0));
        doNothing().when(technicianValidator).validateTechnicianUpdate(technician);
        doNothing().when(technicianValidator).validateScopeForUpdateOrDelete(any(Technician.class), anyString());

        Technician actual = technicianManager.updateTechnician(technician);
        assertSame(technician, actual);
    }

    @Test
    public void shouldOnlyUseWorkPhoneNumberWhenCreatingTechnician() {
        final String BOGUS_PHONE_VALUE = "999-B";
        final String CELL_PHONE_VALUE = "999-C";
        final String HOME_PHONE_VALUE = "999-H";
        final String WORK_PHONE_VALUE = "999-W";

        PhoneNumber bogusPhoneWithNoType = new PhoneNumber();
        bogusPhoneWithNoType.value = BOGUS_PHONE_VALUE;

        PhoneNumber cellPhone = new PhoneNumber();
        cellPhone.phoneNumberType = EPhoneNumberType.MOBILE;
        cellPhone.value = CELL_PHONE_VALUE;

        PhoneNumber homePhone = new PhoneNumber();
        homePhone.phoneNumberType = EPhoneNumberType.HOME;
        homePhone.value = HOME_PHONE_VALUE;

        PhoneNumber workPhone = new PhoneNumber();
        workPhone.phoneNumberType = EPhoneNumberType.WORK;
        workPhone.value = WORK_PHONE_VALUE;

        UserProfile profile = technicianUserProfiles.get(0);
        profile.phoneNumbers = List.of(bogusPhoneWithNoType, cellPhone, homePhone, workPhone);

        when(technicianDao.insert(any())).thenReturn(technician);
        technician = technicianManager.createTechnician(technicianCreationWrapper);
        assertEquals(technician.workPhoneNumber, WORK_PHONE_VALUE);
    }

    @Test
    public void shouldNotCreatePhoneNumberIfNoWorkPhoneFound() {
        final String BOGUS_PHONE_VALUE = "999-B";
        final String CELL_PHONE_VALUE = "999-C";
        final String HOME_PHONE_VALUE = "999-H";

        PhoneNumber bogusPhoneWithNoType = new PhoneNumber();
        bogusPhoneWithNoType.value = BOGUS_PHONE_VALUE;

        PhoneNumber cellPhone = new PhoneNumber();
        cellPhone.phoneNumberType = EPhoneNumberType.MOBILE;
        cellPhone.value = CELL_PHONE_VALUE;

        PhoneNumber homePhone = new PhoneNumber();
        homePhone.phoneNumberType = EPhoneNumberType.HOME;
        homePhone.value = HOME_PHONE_VALUE;

        UserProfile profile = technicianUserProfiles.get(0);
        profile.phoneNumbers = List.of(bogusPhoneWithNoType, cellPhone, homePhone);

        when(technicianDao.insert(any())).thenReturn(technician);
        technician = technicianManager.createTechnician(technicianCreationWrapper);
        assertNull(technician.workPhoneNumber);
    }

    @Test
    public void shouldNotCreatePhoneNumberIfPhonesIsEmpty() {
        UserProfile profile = technicianUserProfiles.get(0);
        profile.phoneNumbers = new ArrayList<>();

        when(technicianDao.insert(any())).thenReturn(technician);
        technician = technicianManager.createTechnician(technicianCreationWrapper);
        assertNull(technician.workPhoneNumber);
    }

    @Test
    public void shouldNotCreatePhoneNumberIfPhonesIsNull() {
        UserProfile profile = technicianUserProfiles.get(0);
        profile.phoneNumbers = null;

        when(technicianDao.insert(any())).thenReturn(technician);
        technician = technicianManager.createTechnician(technicianCreationWrapper);
        assertNull(technician.workPhoneNumber);
    }

    @Test
    public void shouldPopulateMultipleUserProfileRefsCorrectly() {
        // Add 2 new UserProfiles to TechnicianCreationWrapper
        UserProfile technicianUserProfile2 = new UserProfile();
        technicianUserProfile2.setId(new ObjectId().toString());

        UserProfile technicianUserProfile3 = new UserProfile();
        technicianUserProfile3.setId(new ObjectId().toString());

        technicianCreationWrapper.userProfiles =
                List.of(technicianCreationWrapper.userProfiles.get(0), technicianUserProfile2, technicianUserProfile3);

        // Create Technician, verify it correctly gets the multiple userProfileRefs
        whenDaoInsertThenReturnTechnician(technician);
        Technician createdTechnician = technicianManager.createTechnician(technicianCreationWrapper);

        // Verify size of userProfileRefs
        assertEquals(3, createdTechnician.userProfileRefs.size());

        // Verify equivalence
        List<String> expectedUserProfileIds = technicianCreationWrapper.userProfiles.stream().
                map(UserProfile::getId).sorted(Comparator.naturalOrder()).collect(Collectors.toList());

        List<String> userProfileRefIds = createdTechnician.userProfileRefs.stream().
                map(UserProfileRef::getId).sorted(Comparator.naturalOrder()).collect(Collectors.toList());

        assertEquals(expectedUserProfileIds, userProfileRefIds);
    }

    @Test
    public void shouldReturnJobClassRefs() {
        List<JobClass> jobClasses = new ArrayList<>();
        JobClass expected = new JobClass();
        expected._id = new ObjectId();
        jobClasses.add(expected);
        when(jobClassDao.findAll()).thenReturn(jobClasses);
        List<JobClassRef> actual = technicianManager.getJobClassRefs();
        assertEquals(expected.getId(), actual.get(0).id);
    }

    @Test
    public void shouldCreateTechnicianReturnsTechnician() {
        whenDaoInsertThenReturnTechnician(technician);
        Technician actual = technicianManager.createTechnician(technicianCreationWrapper);
        assertEquals(technician, actual);
    }

    private void whenDaoInsertThenReturnTechnician(Technician technician) {
        when(technicianDao.insert(technician)).thenReturn(technician);
    }

    @Test(expected = ValidationException.class)
    public void shouldCreateTechnicianFailsValidation() {
        doThrow(new ValidationException("test exception")).when(technicianValidator).validateTechnicianCreate(any());
        technicianManager.createTechnician(technicianCreationWrapper);
    }

    @Test
    public void shouldIncludeAncestryWhenSearchingForTechnicians() {
        SearchInput searchInput = new SearchInput();
        technicianManager.getTechnicianSearchResults(searchInput);
        verify(searchHelper).includeAncestrySearchCriteria(currentUser.currentOrgId, searchInput);
    }

    @Test
    public void shouldReturnListOfTechniciansWhenSearchingForTechnicians() {
        SearchInput searchInput = whenParseTechnicianSearchResultsThenSetTotalToOne();
        SearchResult<Technician> actual = technicianManager.getTechnicianSearchResults(searchInput);
        assertEquals(Long.valueOf(1L), actual.total);
    }

    @Test
    public void shouldReturnTechnicianWithNewNote() {
        Note note = new Note();
        note.noteId = "note1";
        note.noteText = "Note Text";
        technician.notes.add(note);
        when(technicianDao.addNote(any(), any())).thenReturn(technician);
        Technician technicianWithNote = technicianManager.addNote(technician.getId(), note);
        assertSame(note, technicianWithNote.notes.get(0));
    }

    @Test
    public void shouldReturnTechnicianWithUpdatedNote() {
        Note note = new Note();
        note.noteId = "note1";
        note.noteText = "Note Text Updated";
        technician.notes.add(note);
        when(technicianDao.saveNote(any(), any())).thenReturn(technician);
        Technician technicianWithNote = technicianManager.saveNote(technician.getId(), note);
        assertSame(note, technicianWithNote.notes.get(0));
    }

    @Test
    public void shouldReturnTechnicianWithDeletedNote() {
        when(technicianDao.removeNote(any(), any())).thenReturn(technician);
        Technician technicianWithNote = technicianManager.removeNote(technician.getId(), new Note());
        assertEquals(0, technicianWithNote.notes.size());
    }

    private SearchInput whenParseTechnicianSearchResultsThenSetTotalToOne() {
        SearchInput searchInput = new SearchInput();

        String technicianSearchCriteriaFields = whenGetConfigPropertyThenReturnConfigurationValue("technicianSearchCriteriaFields");
        String technicianSearchFacetCategories = whenGetConfigPropertyThenReturnConfigurationValue("technicianSearchFacetCategories");
        String technicianSearchTextFields = whenGetConfigPropertyThenReturnConfigurationValue("technicianSearchTextFields");
        String technicianSearchProjectFields = whenGetConfigPropertyThenReturnConfigurationValue("technicianSearchProjectFields");
        String technicianSearchSortFields = whenGetConfigPropertyThenReturnConfigurationValue("technicianSearchSortFields");
        String technicianSearchResultLimit = whenGetConfigPropertyThenReturnConfigurationValue("technicianSearchResultLimit");

        Map<String, SearchCategory> criteriaMap = whenGetSearchCategoryMapForConfigurationValueThenReturnUniqueValue(technicianSearchCriteriaFields);
        Map<String, SearchCategory> facetCategoryMap = whenGetSearchCategoryMapForConfigurationValueThenReturnUniqueValue(technicianSearchFacetCategories);
        List<String> textSearchFields = whenGetSearchConfigValueThenReturnUniqueValue(technicianSearchTextFields);
        List<String> projection = whenGetSearchConfigValueThenReturnUniqueValue(technicianSearchProjectFields);
        List<String> sort = whenGetSearchConfigValueThenReturnUniqueValue(technicianSearchSortFields);
        int limit = whenGetSearchResultLimitThenReturnUniqueValue(technicianSearchResultLimit);
        List<Document> returnDocuments = new ArrayList<>();

        doReturn(returnDocuments).when(technicianDao).aggregateSearch(same(searchInput), same(textSearchFields), same(criteriaMap),
                same(facetCategoryMap), same(projection), eq(limit), same(sort));

        doAnswer((var) -> {
            SearchResult<Technician> searchResult = var.getArgument(3);
            searchResult.total = 1L;

            return null;
        }).when(searchHelper).parseSearchResult(same(returnDocuments), same(facetCategoryMap), same(Technician.class), any());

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
    public void shouldUpdateUserProfileRefWhenDataReferenceIsUpdated() {
        UserProfileRef userProfileRef = new UserProfileRef();
        setupMockDataReferenceUpdate("UserProfileRef", false);
        when(jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), UserProfileRef.class)).thenReturn(userProfileRef);
        when(technicianDao.updateUserProfileRef(userProfileRef)).thenReturn(1);
        technicianManager.processDataReferenceUpdate(dataReferenceUpdate);
        verify(technicianDao).updateUserProfileRef(userProfileRef);
    }

    @Test(expected = ApplicationException.class)
    public void shouldThrowExceptionWhenUserProfileRefIsToBeDeleted() {
        String refObjectName = "UserProfileRef";
        setupMockDataReferenceUpdate(refObjectName, true);
        technicianManager.processDataReferenceUpdate(dataReferenceUpdate);
    }

    private void setupMockDataReferenceUpdate(String refObjectName, boolean isDelete) {
        when(dataReferenceUpdate.getRefObjectName()).thenReturn(refObjectName);
        when(dataReferenceUpdate.getEntityDeleted()).thenReturn(isDelete);
    }

    @Test
    public void whenGettingMasterTrainingRecords_shouldReturnMasterTrainingRecordsByNode() {
        List<MasterTrainingRecord> expected = new ArrayList<>();
        when(masterTrainingRecordDao.getMasterTrainingRecords(currentUser.currentOrgId)).thenReturn(expected);
        List<MasterTrainingRecord> actual = technicianManager.getMasterTrainingRecords();
        assertSame(expected, actual);
    }


    @Test
    public void whenUpdatingGMasterTrainingRecord_shouldMasterTrainingRecord() {
        MasterTrainingRecord expected = new MasterTrainingRecord();
        MasterTrainingRecord updatedMasterTrainingRecord = new MasterTrainingRecord();
        when(masterTrainingRecordDao.update(updatedMasterTrainingRecord)).thenReturn(expected);
        MasterTrainingRecord actual = technicianManager.updateMasterTrainingRecord(updatedMasterTrainingRecord);
        assertSame(expected, actual);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingMasterTrainingRecord_shouldThrowExceptionWhenInvalid() {
        MasterTrainingRecord masterTrainingRecord = new MasterTrainingRecord();
        doThrow(new ValidationException("Test")).when(masterTrainingRecordValidator).validateUpdate(currentUser.currentOrgId, masterTrainingRecord);
        technicianManager.updateMasterTrainingRecord(masterTrainingRecord);
    }

    @Test
    public void whenDeletingMasterTrainingRecord_shouldReturnTrue() {
        String id = "testId";
        doNothing().when(masterTrainingRecordDao).deleteById(id);
        boolean actual = technicianManager.deleteMasterTrainingRecordById(id);
        assertTrue(actual);
    }

    @Test
    public void shouldUpdateJobClassRefWhenDataReferenceIsUpdated() {
        JobClassRef jobClassRef = new JobClassRef();
        setupMockDataReferenceUpdate("JobClassRef", false);
        when(jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), JobClassRef.class)).thenReturn(jobClassRef);
        when(technicianDao.updateJobClassRef(jobClassRef)).thenReturn(1);
        technicianManager.processDataReferenceUpdate(dataReferenceUpdate);
        verify(technicianDao).updateJobClassRef(jobClassRef);
    }

    @Test(expected = ApplicationException.class)
    public void shouldThrowExceptionWhenJobClassRefIsToBeDeleted() {
        setupMockDataReferenceUpdate("JobClassRef", true);
        technicianManager.processDataReferenceUpdate(dataReferenceUpdate);
    }

    @Test(expected = ApplicationException.class)
    public void shouldThrowExceptionWhenNodeRefIsToBeDeleted() {
        setupMockDataReferenceUpdate("OrganizationRef", true);
        technicianManager.processDataReferenceUpdate(dataReferenceUpdate);
    }
}