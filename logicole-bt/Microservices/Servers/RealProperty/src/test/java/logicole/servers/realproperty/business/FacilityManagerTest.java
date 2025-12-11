package logicole.servers.realproperty.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.RealPropertyConfig;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityAcquisition;
import logicole.common.datamodels.realproperty.facility.FacilityAdditional;
import logicole.common.datamodels.realproperty.facility.FacilityAddress;
import logicole.common.datamodels.realproperty.facility.FacilityAllocation;
import logicole.common.datamodels.realproperty.facility.FacilityClassification;
import logicole.common.datamodels.realproperty.facility.FacilityConfiguration;
import logicole.common.datamodels.realproperty.facility.FacilityEmailWrapper;
import logicole.common.datamodels.realproperty.facility.FacilityFunction;
import logicole.common.datamodels.realproperty.facility.FacilityFunding;
import logicole.common.datamodels.realproperty.facility.FacilityGeoLocation;
import logicole.common.datamodels.realproperty.facility.FacilityHeader;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;
import logicole.common.datamodels.realproperty.facility.FacilityOccupancy;
import logicole.common.datamodels.realproperty.facility.FacilityPermit;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.facility.FacilityReview;
import logicole.common.datamodels.realproperty.facility.FacilityStructural;
import logicole.common.datamodels.realproperty.facility.FacilitySummary;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCodeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaOperationalStatusRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.FileUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.realproperty.dao.RealPropertyConfigDao;
import logicole.servers.realproperty.dao.facility.FacilityAllocationDao;
import logicole.servers.realproperty.dao.facility.FacilityConfigurationDao;
import logicole.servers.realproperty.dao.facility.FacilityDao;
import logicole.servers.realproperty.dao.facility.FacilityFunctionDao;
import logicole.servers.realproperty.dao.facility.FacilityMeasurementDao;
import logicole.servers.realproperty.dao.facility.FacilityOccupancyDao;
import logicole.servers.realproperty.dao.facility.FacilityPermitDao;
import logicole.servers.realproperty.dao.facility.FacilityReviewDao;
import logicole.servers.realproperty.dao.lookupdata.facility.CategoryCodeDao;
import org.bson.types.ObjectId;
import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FacilityManagerTest {

    private static final String FACILITY_ID = ObjectId.get().toHexString();
    private static final String FACILITY_REVIEW_ID = ObjectId.get().toHexString();
    private static final String FACILITY_FUNCTION_ID = ObjectId.get().toHexString();
    private static final String FACILITY_CONFIGURATION_ID = ObjectId.get().toHexString();
    private static final String FACILITY_ALLOCATION_ID = ObjectId.get().toHexString();
    private static final String ORGANIZATION_ID = ObjectId.get().toHexString();
    private static final String SITE_UID = "siteUid";
    private static final String SITE_DODAAC = "W33DME";
    private static final Integer PERMIT_EXPIRED_DAYS = 30;
    private static final Integer PERMIT_3_MONTHS_EXPIRING_DAYS = 90;
    private static final Integer HISTORIC_EVAL_REQ_YEARS = 45;
    private static final Integer INVENTORY_DUE_YEARS = 5;

    private static String currentUserPkiDn = "currentUserPkiDn";
    private static String currentUserId = "59723d10c657cd24542a5b5b";
    private static String currentUserCurrentOrgId = "currentOrgId";
    private static String currentUserFullName = "Test, User";

    @InjectMocks
    @Spy
    private FacilityManager facilityManager;
    @Mock
    private FacilityDao facilityDao;
    @Mock
    private FacilityAllocationDao facilityAllocationDao;
    @Mock
    private FacilityAllocation facilityAllocation;
    @Mock
    private FacilityOccupancyDao facilityOccupancyDao;
    @Mock
    private FacilityPermitDao facilityPermitDao;
    @Mock
    private FacilityMeasurementDao facilityMeasurementDao;
    @Mock
    private CategoryCodeDao categoryCodeDao;
    @Mock
    private CategoryCode categoryCode;
    @Mock
    private CategoryCodeRef categoryCodeRef;
    @Mock
    private Facility facility;
    @Mock
    private FacilitySummary facilitySummary;
    @Mock
    private StringUtil stringUtil;
    @Mock
    private FacilityConfigurationDao facilityConfigurationDao;
    @Mock
    private FacilityReviewDao facilityReviewDao;
    @Mock
    private FacilityReview facilityReview;
    @Mock
    private FacilityFunctionDao facilityFunctionDao;
    @Mock
    private FacilityFunction facilityFunction;
    @Mock
    private FacilityConfiguration facilityConfiguration;
    @Mock
    private DateUtil dateUtil;
    @Mock
    private FileUtil fileUtil;
    @Mock
    private RequestData requestData;
    @Mock
    private MicroserviceRequestUtil microserviceRequestUtil;
    @Mock
    private InstallationManager installationManager;
    @Mock
    private RealPropertyConfigDao realPropertyConfigDao;
    @Mock
    private SearchHelper searchHelper;

    private List<FacilityFunction> facilityFunctionList = new ArrayList<>();
    private List<Facility> facilityList = new ArrayList<>();
    private List<FacilitySummary> facilitySummariesList = new ArrayList<>();
    private List<FacilityReview> facilityReviewList = new ArrayList<>();
    private List<FacilityConfiguration> facilityConfigurationList = new ArrayList<>();
    private List<FacilityPermit> facilityPermitList = new ArrayList<>();

    @Before
    public void setUp() throws Exception {
        facility = new Facility();
        facilitySummary = new FacilitySummary();
        facility.setId(ObjectId.get().toHexString());
        facilityList.add(facility);
        facilitySummariesList.add(facilitySummary);

        Note note1 = new Note();
        note1.noteId = ObjectId.get().toHexString();
        Note note2 = new Note();
        note2.noteId = ObjectId.get().toHexString();
        facility.notes.add(note1);
        facility.notes.add(note2);
        Note note3 = new Note();
        note3.noteId = "3";
        facility.notes.add(note3);

        facilityReview = new FacilityReview();
        facilityReview.setId(FACILITY_REVIEW_ID);
        facilityReview.facilityRef = new FacilityRef();
        facilityReview.facilityRef.id = FACILITY_ID;
        facilityReviewList.add(facilityReview);

        facilityFunction = new FacilityFunction();
        facilityFunction.setId(FACILITY_FUNCTION_ID);
        facilityFunction.facilityRef = new FacilityRef();
        facilityFunction.facilityRef.id = FACILITY_ID;
        facilityFunctionList.add(facilityFunction);

        facilityConfiguration = new FacilityConfiguration();
        facilityConfiguration.setId(FACILITY_CONFIGURATION_ID);
        facilityConfiguration.facilityRef = new FacilityRef();
        facilityConfiguration.facilityRef.id = FACILITY_ID;
        facilityConfiguration.facilityRef.siteDodaac = "siteDodaac";
        facilityConfiguration.dmlssConfigSerial = 1;
        facilityConfigurationList.add(facilityConfiguration);

        facilityAllocation = new FacilityAllocation();
        facilityAllocation.setId(FACILITY_ALLOCATION_ID);
        facilityAllocation.facilityRef = new FacilityRef();
        facilityAllocation.facilityRef.id = FACILITY_ID;
    }

    @After
    public void tearDown() throws Exception {

    }

    @Test
    public void getFacilityByIdTest() {
        when(facilityDao.findById(any(String.class))).thenReturn(facility);
        Facility fac = facilityManager.getFacilityById("1");
        assertEquals(fac.getId(), facility.getId());
    }

    @Ignore
    @Test
    public void getFacilitiesBySiteUidTest() {
        String rpsuid = "1";
        getCurrentUserForFacility();
        when(facilityDao.findByRpsuid(rpsuid, currentUserCurrentOrgId, true)).thenReturn(facilityList);
        List<FacilitySummary> facilities = facilityManager.getFacilitiesBySiteUid(rpsuid, true);
        assertEquals(facilities.get(0).getId(), facilityList.get(0).getId());
    }

    @Test
    public void getActiveFacilitiesBySiteUidTest() {
        String rpsuid = "1";
        when(facilityDao.findActiveFacilityByRpsuid(rpsuid)).thenReturn(facilityList);
        List<Facility> facilities = facilityManager.getActiveFacilitiesBySiteUid(rpsuid);
        assertEquals(facilities.get(0).getId(), facilityList.get(0).getId());
    }

    @Test
    public void setFacilityActiveInactiveTest() {
        when(facilityDao.findById(FACILITY_ID)).thenReturn(facility);
        when(facilityDao.update(facility)).thenReturn(facility);
        Facility resultA = facilityManager.setFacilityActive(FACILITY_ID);
        Facility resultI = facilityManager.setFacilityInactive(FACILITY_ID);
        verify(facilityDao, times(2)).findById(FACILITY_ID);
        verify(facilityDao, times(2)).update(facility);
    }

    @Test
    public void updateFacilityTest() {
        Facility facility = new Facility();

        facilityManager.updateFacility(facility);

        verify(facilityDao).update(facility);
    }

    @Test
    public void createFacilityTest() throws ApplicationException {
        Facility facility = new Facility();
        facility.dmlssFacilitySerial = 1;
        facility.siteDodaac = "siteDodaac";
        facility.categoryCodeId = "1";

        Site site = new Site();

        when(facilityDao.getdmlssFacility("siteDodaac")).thenReturn(facility);
        when(installationManager.getSiteByUid(SITE_UID)).thenReturn(site);
        when(categoryCodeDao.findById("1")).thenReturn(categoryCode);
        when(categoryCode.getRef()).thenReturn(categoryCodeRef);

        facilityManager.createFacility(SITE_UID, facility);

        verify(facilityDao, times(1)).insert(facility);
    }

    @Test
    public void updateFacilityAddressTest() {
        FacilityAddress facilityAddress = new FacilityAddress();
        facilityAddress.facilityId = "1";

        when(facilityDao.findById("1")).thenReturn(facility);

        facilityManager.updateFacilityAddress(facilityAddress);

        verify(facilityDao).update(facility);
    }

    @Test
    public void updateFacilityGeoLocationTest() {
        FacilityGeoLocation facilityGeoLocation = new FacilityGeoLocation();
        facilityGeoLocation.facilityId = "1";

        when(facilityDao.findById("1")).thenReturn(facility);

        facilityManager.updateFacilityGeoLocation(facilityGeoLocation);

        verify(facilityDao).update(facility);
    }

    @Test
    public void getFacilityAllocationByFacilityIdTest() {
        String id = "id";
        when(facilityAllocationDao.getFacilityAllocationByFacilityId(id)).thenReturn(null);

        facilityManager.getFacilityAllocationByFacilityId(id);

        verify(facilityAllocationDao).getFacilityAllocationByFacilityId(id);
    }

    @Test
    public void addFacilityAllocationTest() throws ApplicationException {
        FacilityAllocation allocation = new FacilityAllocation();
        allocation.dmlssAllocSerial = 1;
        allocation.facilityRef = new FacilityRef();
        allocation.facilityRef.siteDodaac = SITE_DODAAC;
        allocation.sizeQty = 3.2;

        when(facilityAllocationDao.getdmlssAllocation(SITE_DODAAC)).thenReturn(allocation);
        when(facilityAllocationDao.insert(allocation)).thenReturn(allocation);

        facilityManager.addFacilityAllocation(allocation);

        verify(facilityAllocationDao).insert(allocation);
    }

    @Test
    public void updateFacilityAllocationTest() throws ApplicationException {
        FacilityAllocation allocation = new FacilityAllocation();
        allocation.sizeQty = 3.2;

        facilityManager.updateFacilityAllocation(allocation);

        verify(facilityAllocationDao).update(allocation);
    }

    @Test
    public void deleteFacilityAllocationTest() {
        String id = "id";
        FacilityAllocation allocation = new FacilityAllocation();
        when(facilityAllocationDao.findById(id)).thenReturn(allocation);
        facilityManager.deleteFacilityAllocation(id);
        verify(facilityAllocationDao).delete(allocation);
    }

    @Test
    public void getFacilityFunctionTest() {
        when(facilityFunctionDao.findByFacilityId(FACILITY_ID)).thenReturn(facilityFunctionList);
        List<FacilityFunction> functions = facilityManager.getFacilityFunctionByFacilityId(FACILITY_ID);
        verify(facilityFunctionDao).findByFacilityId(FACILITY_ID);
    }

    @Test
    public void addFacilityFunctionTest() throws ApplicationException {
        FacilityFunction function = new FacilityFunction();
        function.functionalGrossAreaValue = 0d;
        facilityManager.addFacilityFunction(function);
        verify(facilityFunctionDao).insert(function);
    }

    @Test
    public void updateFacilityFunctionTest() throws ApplicationException {
        FacilityFunction function = new FacilityFunction();
        function.functionalGrossAreaValue = 0d;
        facilityManager.updateFacilityFunction(function);
        verify(facilityFunctionDao).update(function);
    }

    @Test
    public void deleteFacilityFunctionTest() {
        FacilityFunction function = new FacilityFunction();
        when(facilityFunctionDao.findById(FACILITY_FUNCTION_ID)).thenReturn(function);
        facilityManager.deleteFacilityFunction(FACILITY_FUNCTION_ID);
        verify(facilityFunctionDao).delete(function);
    }

    @Test
    public void getFacilityConfigurationByFacilityIdTest() {
        when(facilityConfigurationDao.findByFacilityId(FACILITY_ID)).thenReturn(facilityConfigurationList);
        List<FacilityConfiguration> configurations = facilityManager.getFacilityConfigurationByFacilityId(FACILITY_ID);
        verify(facilityConfigurationDao).findByFacilityId(FACILITY_ID);
    }

    @Test
    public void addFacilityConfigurationTest() throws ApplicationException {
        FacilityConfiguration configuration = new FacilityConfiguration();
        configuration.dmlssConfigSerial = 1;
        configuration.designSizeQty = 3.2;
        configuration.facilityRef = new FacilityRef();
        configuration.facilityRef.siteDodaac = SITE_DODAAC;

        when(facilityConfigurationDao.getdmlssConfiguration(SITE_DODAAC)).thenReturn(configuration);
        when(facilityConfigurationDao.insert(configuration)).thenReturn(configuration);

        facilityManager.addFacilityConfiguration(configuration);
        verify(facilityConfigurationDao).insert(configuration);
    }

    @Test
    public void updateFacilityConfigurationTest() throws ApplicationException {
        FacilityConfiguration configuration = new FacilityConfiguration();
        configuration.designSizeQty = 3.2;
        facilityManager.updateFacilityConfiguration(configuration);
        verify(facilityConfigurationDao).update(configuration);
    }

    @Test
    public void deleteFacilityConfigurationTest() {
        FacilityConfiguration configuration = new FacilityConfiguration();
        when(facilityConfigurationDao.findById(FACILITY_CONFIGURATION_ID)).thenReturn(configuration);
        facilityManager.deleteFacilityConfiguration(FACILITY_CONFIGURATION_ID);
        verify(facilityConfigurationDao).delete(configuration);
    }

    @Test
    public void getFacilityMeasurementByFacilityIdTest() {
        String id = "id";
        when(facilityMeasurementDao.findByFacilityId(id)).thenReturn(null);

        facilityManager.getFacilityMeasurementByFacilityId(id);

        verify(facilityMeasurementDao).findByFacilityId(id);
    }

    @Test
    public void createFacilityMeasurementTest() throws ValidationException {
        FacilityMeasurement measurement = new FacilityMeasurement();
        measurement.value = 0d;
        facilityManager.addFacilityMeasurement(measurement);
        verify(facilityMeasurementDao).insert(measurement);
    }

    @Test
    public void updateFacilityMeasurementTest() throws ValidationException {
        FacilityMeasurement measurement = new FacilityMeasurement();
        measurement.value = 0d;
        facilityManager.updateFacilityMeasurement(measurement);
        verify(facilityMeasurementDao).update(measurement);
    }

    @Test
    public void deleteFacilityMeasurementTest() {
        String id = "id";
        FacilityMeasurement measurement = new FacilityMeasurement();

        when(facilityMeasurementDao.findById(id)).thenReturn(measurement);

        facilityManager.deleteFacilityMeasurement(id);

        verify(facilityMeasurementDao).delete(measurement);
    }

    @Test
    public void getFacilityNotesTest() {
        String id = "id";
        when(facilityDao.findById(id)).thenReturn(facility);

        List<Note> notes = facilityManager.getFacilityNotes(id);

        assertEquals(notes.size(), 3);
    }

    @Test
    public void addFacilityNoteTest() {
        String id = "id";
        Note note = new Note();
        note.noteText = "notes1";

        when(facilityDao.findById(id)).thenReturn(facility);
        when(facilityDao.update(facility)).thenReturn(facility);
        doNothing().when(facilityManager).addOrUpdateFacilityNote(any(), any());

        facilityManager.saveFacilityNote(id, note);

        verify(facilityDao).findById(id);
        verify(facilityManager).addOrUpdateFacilityNote(any(), any());
        verify(facilityDao).update(facility);
    }

    @Test
    public void addFacilityNotesTest() {
        String id = "id";
        List<Note> notes = new ArrayList<>();
        Note noteThatExists = new Note();
        noteThatExists.noteId = "1";
        noteThatExists.noteText = "1";
        notes.add(noteThatExists);
        Note newNote = new Note();
        newNote.noteId = "2";
        notes.add(newNote);
        Note newNote3 = new Note();
        newNote3.noteId = "3";
        notes.add(newNote3);

        when(facilityDao.findById(id)).thenReturn(facility);
//        when(stringUtil.getUUID()).thenReturn("");
        when(facilityDao.update(facility)).thenReturn(facility);

        Facility fac = facilityManager.saveFacilityNotes(id, notes);

        verify(facilityDao).update(facility);
    }

    @Test
    public void deleteFacilityNoteTest() {
        String id = ObjectId.get().toHexString();

        when(facilityDao.findById(id)).thenReturn(facility);
        when(facilityDao.update(facility)).thenReturn(facility);

        Facility fac = facilityManager.deleteFacilityNote(id, "1");

        verify(facilityDao).update(facility);
    }

    @Test
    public void deleteFacilityNotesTest() {
        String id = ObjectId.get().toHexString();
        List<String> noteIds = new ArrayList<>();
        noteIds.add("1");
        noteIds.add("3");

        when(facilityDao.findById(id)).thenReturn(facility);
        when(facilityDao.update(facility)).thenReturn(facility);

        Facility fac = facilityManager.deleteFacilityNotes(id, noteIds);

        verify(facilityDao).update(facility);
    }

    @Test
    public void getFacilityReviewTest() {
        when(facilityReviewDao.findByFacilityId(FACILITY_ID)).thenReturn(facilityReviewList);
        List<FacilityReview> reviews = facilityManager.getFacilityReviewByFacilityId(FACILITY_ID);
        verify(facilityReviewDao).findByFacilityId(FACILITY_ID);
    }

    @Test
    public void addFacilityReviewTest() {
        when(facilityReviewDao.insert(facilityReview)).thenReturn(facilityReview);
        FacilityReview review = facilityManager.addFacilityReview(facilityReview);
        verify(facilityReviewDao).insert(facilityReview);
    }

    @Test
    public void updateFacilityReviewTest() {
        when(facilityReviewDao.save(facilityReview)).thenReturn(facilityReview);
        FacilityReview review = facilityManager.updateFacilityReview(facilityReview);
        verify(facilityReviewDao).save(facilityReview);
    }

    @Test
    public void removeFacilityReviewTest() {
        FacilityReview review = new FacilityReview();

        when(facilityReviewDao.findById(FACILITY_REVIEW_ID)).thenReturn(review);

        facilityManager.deleteFacilityReview(FACILITY_REVIEW_ID);

        verify(facilityReviewDao).delete(review);
    }

    @Test
    public void getFacilityOccupancyByFacilityIdTest() {
        String id = "id";
        when(facilityOccupancyDao.findByFacilityId(id)).thenReturn(null);

        facilityManager.getFacilityOccupancyByFacilityId(id);

        verify(facilityOccupancyDao).findByFacilityId(id);
    }

    @Test
    public void createFacilityOccupancyTest() {
        FacilityOccupancy occupancy = new FacilityOccupancy();
        occupancy.facilityRef = new FacilityRef();
        occupancy.dmlssOccupancySerial = 1;
        occupancy.facilityRef.siteDodaac = SITE_DODAAC;

        when(facilityOccupancyDao.getdmlssOccupancy(SITE_DODAAC)).thenReturn(occupancy);
        when(facilityOccupancyDao.insert(occupancy)).thenReturn(occupancy);

        facilityManager.addFacilityOccupancy(occupancy);

        verify(facilityOccupancyDao).insert(occupancy);
    }

    @Test
    public void updateFacilityOccupancyTest() {
        FacilityOccupancy occupancy = new FacilityOccupancy();

        facilityManager.updateFacilityOccupancy(occupancy);

        verify(facilityOccupancyDao).update(occupancy);
    }

    @Test
    public void deleteFacilityOccupancyTest() {
        String id = "id";
        FacilityOccupancy occupancy = new FacilityOccupancy();

        when(facilityOccupancyDao.findById(id)).thenReturn(occupancy);

        facilityManager.deleteFacilityOccupancy(id);

        verify(facilityOccupancyDao).delete(occupancy);
    }

    @Test
    public  void getFacilityPermitByFacilityIdTest() {
        String id = "id";
        when(facilityPermitDao.findByFacilityId(id)).thenReturn(null);

        facilityManager.getFacilityPermitByFacilityId(id);

        verify(facilityPermitDao).findByFacilityId(id);
    }

    @Test
    public void createFacilityPermitsTest() {
        FacilityPermit facilityPermit = new FacilityPermit();

        facilityManager.addFacilityPermit(facilityPermit);

        verify(facilityPermitDao).insert(facilityPermit);
    }

    @Test
    public void updateFacilityPermitsTest() {
        FacilityPermit facilityPermit = new FacilityPermit();

        facilityManager.updateFacilityPermit(facilityPermit);

        verify(facilityPermitDao).save(facilityPermit);
    }

    @Test
    public void deleteFacilityPermitsTest() {
        String id = "id";
        FacilityPermit facilityPermit = new FacilityPermit();
        when(facilityPermitDao.findById(id)).thenReturn(facilityPermit);
        facilityManager.deleteFacilityPermit(id);
        verify(facilityPermitDao).delete(facilityPermit);
    }

    @Test
    public void setFacilityInactiveTest() {
        String id = "id";
        Facility facility = new Facility();
        facility.siteRef = new SiteRef();
        Facility response = new Facility();

        when(facilityDao.findById(id)).thenReturn(facility);
        when(facilityDao.update(facility)).thenReturn(facility);

        response = facilityManager.setFacilityInactive(id);

        verify(facilityDao).findById(id);
        verify(facilityDao).update(any(Facility.class));

        assertNotNull(response);
        assertFalse(facility.isFacilityActive);
    }

    @Test
    public void updateFacilityAcquisitionTest() {
        FacilityAcquisition facilityAcquisition = new FacilityAcquisition();
        facilityAcquisition.facilityId = "1";

        when(facilityDao.findById("1")).thenReturn(facility);

        facilityManager.updateFacilityAcquisition(facilityAcquisition);

        verify(facilityDao).update(facility);
    }

    @Test
    public void updateFacilityAcquisitionNoFacilityTest() {
        FacilityAcquisition facilityAcquisition = new FacilityAcquisition();
        facilityAcquisition.facilityId = "1";

        when(facilityDao.findById("1")).thenReturn(null);

        facilityManager.updateFacilityAcquisition(facilityAcquisition);

        verify(facilityDao, times(0)).update(facility);
    }

    @Test
    public void updateFacilityFundingTest() {
        FacilityFunding facilityFunding = new FacilityFunding();
        facilityFunding.facilityId = "1";

        when(facilityDao.findById("1")).thenReturn(facility);

        facilityManager.updateFacilityFunding(facilityFunding);

        verify(facilityDao).update(facility);
    }

    @Test
    public void updateFacilityFundingNoFacilityTest() {
        FacilityFunding facilityFunding = new FacilityFunding();
        facilityFunding.facilityId = "1";

        when(facilityDao.findById("1")).thenReturn(null);

        facilityManager.updateFacilityFunding(facilityFunding);

        verify(facilityDao, times(0)).update(facility);
    }

    @Test
    public void updateFacilityAdditionalTest() {
        FacilityAdditional facilityAdditional = new FacilityAdditional();
        facilityAdditional.facilityId = "1";

        when(facilityDao.findById("1")).thenReturn(facility);

        facilityManager.updateFacilityAdditional(facilityAdditional);

        verify(facilityDao).update(facility);
    }

    @Test
    public void updateFacilityStructuralTest() throws ValidationException {
        FacilityStructural facilityStructural = new FacilityStructural();
        facilityStructural.facilityId = "1";
        facilityStructural.floorsAboveGroundQty = 1;
        facilityStructural.floorsBelowGroundQty = 1;

        when(facilityDao.findById("1")).thenReturn(facility);

        facilityManager.updateFacilityStructural(facilityStructural);

        verify(facilityDao).update(facility);
    }

    @Test
    public void updateFacilityClassificationTest() {
        FacilityClassification facilityClassification = new FacilityClassification();
        facilityClassification.facilityId = "1";
        facilityClassification.categoryCodeId = "1";

        when(facilityDao.findById("1")).thenReturn(facility);
        when(categoryCodeDao.findById("1")).thenReturn(categoryCode);
        when(categoryCode.getRef()).thenReturn(categoryCodeRef);

        facilityManager.updateFacilityClassification(facilityClassification);

        verify(facilityDao).update(facility);
    }

    @Test
    public void getFacilityEmailNotificationTest() throws ApplicationException, IOException {
        getCurrentUserForFacility();
        runNotificationTest(ENotificationType.FACILITY_CREATE);
        runNotificationTest(ENotificationType.FACILITY_SET_INACTIVE);
        runNotificationTest(ENotificationType.FACILITY_SET_ACTIVE);
        runNotificationTest(ENotificationType.FACILITY_STATUS_CHANGE);
    }

    @Test
    public void getFacilityEmailNotificationUsingCurrentUserTest() throws ApplicationException, IOException {
        getCurrentUserForFacility();
        runNotificationTest(ENotificationType.FACILITY_CREATE);
        runNotificationTest(ENotificationType.FACILITY_SET_INACTIVE);
        runNotificationTest(ENotificationType.FACILITY_SET_ACTIVE);
        runNotificationTest(ENotificationType.FACILITY_STATUS_CHANGE);
    }

    private void runNotificationTest(ENotificationType type) throws IOException, ApplicationException {

        facility = new Facility();
        facility.name = "name, name2";
        facility.facilityNumber = "1";
        facility.siteRef = new SiteRef();
        facility.siteRef.name = "site";

        facility.acquisitionDate = new Date();
        facility.rpaOperationalStatusRef = new RpaOperationalStatusRef();
        facility.rpaOperationalStatusRef.title = "title";

        Site site = installationManager.getSiteById("1");
        String installName = "name";

        FacilityEmailWrapper facilityEmailWrapper = new FacilityEmailWrapper();
        facilityEmailWrapper.notificationType = type;
        facilityEmailWrapper.facility = facility;
        facilityEmailWrapper.name = "name";
        facilityEmailWrapper.emails.add("name@mail.mil");

        FileUtil fileUtil2 = new FileUtil();
        String body = fileUtil2.getClasspathFileString(type.fileName);

        when(fileUtil.getClasspathFileString(anyString())).thenReturn(body);
        EmailMessage message = facilityManager.getEmailNotification(installName, facilityEmailWrapper);

        assertFalse(message.body.contains("@"));

    }

    @Test
    public void isFacilityRpuidUniqueTest() {
        List<String> rpuids = new ArrayList<>();
        rpuids.add("rpuid");
        when(facilityDao.getDistinct("facilityRpuid")).thenReturn(rpuids);
        boolean isUniqueFound = facilityManager.isFacilityRpuidUnique("rpuid");
        boolean isUniqueNotFound = facilityManager.isFacilityRpuidUnique("rpuid1");
        assertEquals(isUniqueFound, false);
        assertEquals(isUniqueNotFound, true);
    }

    @Test
    public void updateFacilityHeaderTest() throws ApplicationException {
        String uid = "1";
        String originalNumber = "1";
        FacilityHeader facilityHeader = new FacilityHeader();
        facilityHeader.facilityId = FACILITY_ID;
        facilityHeader.facilityRpuid = uid;
        facilityHeader.isFacilityActive = true;
        facilityHeader.name = "name";
        facilityHeader.facilityNumber = "1";
        facilityHeader.siteRef = new SiteRef();
        facilityHeader.siteRef.rpsuid = uid;
        facilityHeader.managedByNodeRef = new OrganizationRef();
        facilityHeader.managedByNodeRef.id = ORGANIZATION_ID;
        facility.facilityRpuid = uid;
        facility.siteRef = new SiteRef();
        facility.siteRef.id = "2";
        Site site = new Site();
        site.rpsuid = uid;
        site.name = "name";
        site.setId(ObjectId.get().toHexString());

        when(facilityDao.findById(FACILITY_ID)).thenReturn(facility);
        when(installationManager.getSiteByUid(uid)).thenReturn(site);
        when(facilityDao.update(facility)).thenReturn(facility);

        facilityManager.updateFacilityHeader(facilityHeader);

        verify(facilityDao).update(facility);
    }

    @Test(expected = ApplicationException.class)
    public void updateFacilityHeaderEmptyRpuidTest() throws ApplicationException {
        String uid = "1";
        FacilityHeader facilityHeader = new FacilityHeader();
        facilityHeader.facilityId = FACILITY_ID;
        facilityHeader.facilityRpuid = uid;
        facilityHeader.isFacilityActive = true;
        facilityHeader.name = "name";
        facilityHeader.facilityNumber = "1";
        facilityHeader.siteRef = new SiteRef();
        facilityHeader.siteRef.rpsuid = uid;
        facility.facilityRpuid = null;
        Site site = new Site();
        site.rpsuid = uid;
        site.name = "name";
        site.setId(ObjectId.get().toHexString());
        Facility duplicate = new Facility();

        when(facilityDao.findById(FACILITY_ID)).thenReturn(facility);
        when(facilityDao.findByUID("1")).thenReturn(duplicate);
//        when(installationManager.getSiteByUid(uid)).thenReturn(site);
//        when(facilityDao.update(facility)).thenReturn(facility);

        facilityManager.updateFacilityHeader(facilityHeader);

        verify(facilityDao).update(facility);
    }

    @Test(expected = ApplicationException.class)
    public void updateFacilityHeaderDuplicateTest() throws ApplicationException {
        String uid = "1";
        FacilityHeader facilityHeader = new FacilityHeader();
        facilityHeader.facilityId = FACILITY_ID;
        facilityHeader.facilityRpuid = uid;
        facility.facilityRpuid = "2";

        when(facilityDao.findById(FACILITY_ID)).thenReturn(facility);
        when(facilityDao.findByUID(uid)).thenReturn(new Facility());

        facilityManager.updateFacilityHeader(facilityHeader);
    }

    @Test
    public void getMaxUploadSizeTest() {
        RealPropertyConfig config = new RealPropertyConfig();
        config.value = "33";
        when(realPropertyConfigDao.getMaxUploadSize()).thenReturn(config);
        Integer maxUploadSize = facilityManager.getMaxUploadSize();
        assertEquals((long)maxUploadSize, 33);
    }

    @Test
    public void saveAttachmentFoundTest() {
        Attachment attachmentToSave = new Attachment();
        attachmentToSave.fileRef = new FileRef();
        attachmentToSave.fileRef.fileId = "1";
        facility.attachments = new ArrayList<>();
        Attachment attachment =  new Attachment();
        attachment.fileRef = new FileRef();
        attachment.fileRef.fileId = "1";
        facility.attachments.add(attachment);

        when(facilityDao.findById(FACILITY_ID)).thenReturn(facility);
//        when(facilityDao.update(facility)).thenReturn(facility);
        Attachment returnedAttachment = facilityManager.saveAttachment(FACILITY_ID, attachmentToSave);
    }

    @Test
    public void saveAttachmentNotFoundTest() {
        Attachment attachmentToSave = new Attachment();
        attachmentToSave.fileRef = new FileRef();
        attachmentToSave.fileRef.fileId = "2";
        facility.attachments = new ArrayList<>();
        Attachment attachment =  new Attachment();
        attachment.fileRef = new FileRef();
        attachment.fileRef.fileId = "1";
        facility.attachments.add(attachment);

        when(facilityDao.findById(FACILITY_ID)).thenReturn(facility);
//        when(facilityDao.update(facility)).thenReturn(facility);
        Attachment returnedAttachment = facilityManager.saveAttachment(FACILITY_ID, attachmentToSave);
    }

    @Test
    public void removeAttachmentTest() {
        facility.attachments = new ArrayList<>();
        Attachment attachment =  new Attachment();
        attachment.fileRef = new FileRef();
        attachment.fileRef.fileId = "1";
        facility.attachments.add(attachment);

        when(facilityDao.findById(FACILITY_ID)).thenReturn(facility);
        when(facilityDao.update(facility)).thenReturn(facility);
        boolean found = facilityManager.removeAttachment(FACILITY_ID, "1");
        assertEquals(found, true);
    }

    @Test
    public void activeFacilityCountBySiteIdTest() {
        String siteId = "siteId";
        when(facilityDao.activeFacilityCountBySiteId(siteId)).thenReturn(3);
        Integer count = facilityManager.activeFacilityCountBySiteId("siteId");
        assertEquals((long)count, 3);
    }

    @Test
    public void saveAssetReviewsTest() {
        List<FacilityReview> reviews = new ArrayList<>();
        reviews.add(facilityReview);
        when(facilityReviewDao.save(facilityReview)).thenReturn(facilityReview);
        List<FacilityReview> reviewsReturned = facilityManager.saveAssetReviews(reviews);
        verify(facilityReviewDao).save(facilityReview);
    }

    @Test
    public void savePermitsTest() {
        List<FacilityPermit> permits = new ArrayList<>();
        FacilityPermit permit = new FacilityPermit();
        permits.add(permit);
        List<FacilityPermit> returnPermits = facilityManager.savePermits(permits);
    }

    private void getCurrentUserForFacility() {
        String pkiDn = currentUserPkiDn;
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = currentUserFullName;
        currentUserBtRef.id = currentUserId;
        currentUserBtRef.pkiDn = pkiDn;
        currentUserBtRef.currentOrgId = currentUserCurrentOrgId;
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

    }
}

