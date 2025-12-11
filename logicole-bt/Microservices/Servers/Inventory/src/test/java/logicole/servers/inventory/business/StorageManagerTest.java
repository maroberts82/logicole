package logicole.servers.inventory.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.inventory.InventorySystem;
import logicole.common.datamodels.inventory.StorageLocation;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.inventory.dao.InventorySystemDao;
import logicole.servers.inventory.dao.StorageLocationDao;
import logicole.servers.inventory.util.InventoryNoteUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
public class StorageManagerTest {

    @Mock
    private StorageLocationDao storageLocationDao;
    @Mock
    private InventorySystemDao inventorySystemDao;
//    @Mock
//    private StorageAreaDao storageLocationDao;
    @Mock
    private RecordManager recordManager;
    @Mock
    private InventoryNoteUtil inventoryNoteUtil;

    private StringUtil stringUtil;
    private CurrentUserBtRef genericCurrentUserBtRef;

    // Generic audit columns that can be used to compare against during tests
    private Date genericCreatedDate;
    private String genericCreatedBy;
    private Date genericUpdatedDate;
    private String genericUpdatedBy;

    @Spy
    @InjectMocks
    private StorageManager spy = new StorageManager() {
        // Use genericCurrentUserBtRef to prevent NullPointerException
        @Override
        public CurrentUserBtRef getCurrentUser() {
            return genericCurrentUserBtRef;
        }
    };

    @Before
    public void setup() {
        initializeGenericCurrentUserBtRef();
        initializeGenericAuditFields();
        attachStringUtilToMockNoteUtil();
    }

    @After
    public void after() {
    }

    private void attachStringUtilToMockNoteUtil() {
        stringUtil = new StringUtil();
        doCallRealMethod().when(inventoryNoteUtil).setStringUtil(stringUtil);
        inventoryNoteUtil.setStringUtil(stringUtil);
    }

    private void initializeGenericCurrentUserBtRef() {
        // Initialize CurrentUserBtRef object to be used in the tests
        genericCurrentUserBtRef = new CurrentUserBtRef();
        // Note this is different than the genericCreatedBy and genericUpdatedBy
        genericCurrentUserBtRef.fullName = "John Doe";
        genericCurrentUserBtRef.pkiDn = "PkiDn";
        genericCurrentUserBtRef.currentOrgId = "W33DME";
        genericCurrentUserBtRef.orgTypeId = "58efd84a44c0a5e103d6f55a";
    }

    private void initializeGenericAuditFields() {
        // Initialize generic audit fields that can be utilized in the tests
        genericCreatedDate = new Date(new Date().getTime() - (60 * 60 * 1000));  // 60 minutes ago
        genericCreatedBy = "Janet Doe";
        genericUpdatedDate = new Date(new Date().getTime() - (30 * 60 * 1000));  // 30 minutes ago
        genericUpdatedBy = "Janet Doe";
    }

    void setLocationStartingValuesForAuditFields(StorageLocation location) {
        // Helper method to set relevant default values for audit fields, call at beginning of relevant tests
//        location.createdDate = genericCreatedDate;
//        location.createdBy = genericCreatedBy;
//        location.updatedDate = genericUpdatedDate;
//        location.updatedBy = genericUpdatedBy;
    }

    void setStorageAreaStartingValuesForAuditFields(StorageLocation storageArea) {
        // Helper method to set relevant default values for audit fields, call at beginning of relevant tests
//        storageArea.createdDate = genericCreatedDate;
//        storageArea.createdBy = genericCreatedBy;
//        storageArea.updatedDate = genericUpdatedDate;
//        storageArea.updatedBy = genericUpdatedBy;
    }

    void assertLocationAuditFieldsCorrectAfterUpdate(StorageLocation location) {
        // verifies audit fields look as expected after an update (assuming the generic fields were set at beginning of test)
//        assertEquals(location.createdDate, genericCreatedDate);
//        assertEquals(location.createdBy, genericCreatedBy);
//        assertNotEquals(location.updatedDate, genericUpdatedDate);
//        assertNotEquals(location.updatedBy, genericUpdatedBy);
    }

    void assertLocationAuditFieldsWereNotUpdated(StorageLocation location) {
        // verifies audit fields look as expected when an update did NOT occur (assuming the generic fields were set at beginning of test)
//        assertEquals(location.createdDate, genericCreatedDate);
//        assertEquals(location.createdBy, genericCreatedBy);
//        assertEquals(location.updatedDate, genericUpdatedDate);
//        assertEquals(location.updatedBy, genericUpdatedBy);
    }

    void assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation storageArea) {
        // verifies audit fields look as expected after an update (assuming the generic fields were set at beginning of test)
//        assertEquals(storageArea.createdDate, genericCreatedDate);
//        assertEquals(storageArea.createdBy, genericCreatedBy);
//        assertNotEquals(storageArea.updatedDate, genericUpdatedDate);
//        assertNotEquals(storageArea.updatedBy, genericUpdatedBy);
    }

//    @Test
//    public void lockLocationTest1() {
//
//        StorageLocation location = new StorageLocation();
//        location.setId("5bd0bb0273d2c5b3e13d29ef");
//        location.isLocked = false;
//        setLocationStartingValuesForAuditFields(location);
//
//        // Setup mock behavior
//        when(storageLocationDao.findById(location.getId())).thenReturn(location);
//        when(storageLocationDao.update(location)).thenReturn(location);
//        when(recordManager.lockAllStorageRecordsForLocation(location.getId())).thenReturn(0);
//
//        // Run the method
//        spy.lockLocation(location.getId());
//
//        // Make assertions and verify expected behavior
//        assertTrue(location.isLocked);
//        assertLocationAuditFieldsCorrectAfterUpdate(location);
//
//        verify(storageLocationDao, times(1)).findById(location.getId());
//        verify(storageLocationDao, times(1)).update(location);
//        verify(recordManager, times(1)).lockAllStorageRecordsForLocation(location.getId());
//    }
//
//    @Test
//    public void lockLocationTest2() {
//
//        // This time, location is already locked (should still work fine)
//        StorageLocation location = new StorageLocation();
//        location.setId("5bd0bb0273d2c5b3e13d29ef");
//        location.isLocked = true;
//        setLocationStartingValuesForAuditFields(location);
//
//        // Setup mock behavior
//        when(storageLocationDao.findById(location.getId())).thenReturn(location);
//        when(storageLocationDao.update(location)).thenReturn(location);
//        when(recordManager.lockAllStorageRecordsForLocation(location.getId())).thenReturn(0);
//
//        // Run the method
//        spy.lockLocation(location.getId());
//
//        // Make assertions and verify expected behavior
//        assertTrue(location.isLocked);
//        assertLocationAuditFieldsCorrectAfterUpdate(location);
//
//        verify(storageLocationDao, times(1)).findById(location.getId());
//        verify(storageLocationDao, times(1)).update(location);
//        verify(recordManager, times(1)).lockAllStorageRecordsForLocation(location.getId());
//    }
//
//    @Test
//    public void unlockLocationTest1() {
//
//        // This test will unlock a previously locked location
//        StorageLocation location = new StorageLocation();
//        location.setId("5bd0bb0273d2c5b3e13d29ef");
//        location.isLocked = true;
//        setLocationStartingValuesForAuditFields(location);
//
//        // Setup mock behavior
//        when(storageLocationDao.findById(location.getId())).thenReturn(location);
//        when(storageLocationDao.update(location)).thenReturn(location);
//        when(recordManager.unlockAllStorageRecordsForLocation(location.getId())).thenReturn(0);
//
//        // Run the method
//        spy.unlockLocation(location.getId());
//
//        // Make assertions and verify expected behavior
//        assertFalse(location.isLocked);
//        assertLocationAuditFieldsCorrectAfterUpdate(location);
//
//        verify(storageLocationDao, times(1)).findById(location.getId());
//        verify(storageLocationDao, times(1)).update(location);
//        verify(recordManager, times(1)).unlockAllStorageRecordsForLocation(location.getId());
//    }
//
//    @Test
//    public void unlockLocationTest2() {
//
//        // This time, location is already unlocked (should still work fine)
//        StorageLocation location = new StorageLocation();
//        location.setId("5bd0bb0273d2c5b3e13d29ef");
//        location.isLocked = false;
//        setLocationStartingValuesForAuditFields(location);
//
//        // Setup mock behavior
//        when(storageLocationDao.findById(location.getId())).thenReturn(location);
//        when(storageLocationDao.update(location)).thenReturn(location);
//        when(recordManager.unlockAllStorageRecordsForLocation(location.getId())).thenReturn(0);
//
//        // Run the method
//        spy.unlockLocation(location.getId());
//
//        // Make assertions and verify expected behavior
//        assertFalse(location.isLocked);
//        assertLocationAuditFieldsCorrectAfterUpdate(location);
//
//        verify(storageLocationDao, times(1)).findById(location.getId());
//        verify(storageLocationDao, times(1)).update(location);
//        verify(recordManager, times(1)).unlockAllStorageRecordsForLocation(location.getId());
//    }

    @Test
    public void updateStorageAreaLockedStatusTest1() {

        // This test will lock the StorageLocation
        StorageLocation storageArea = new StorageLocation();
        storageArea.setId("5bd0bacd73d2c5b3e13d29ec");
        storageArea.isLocked = false;
        storageArea.countInProgress = false;
        setStorageAreaStartingValuesForAuditFields(storageArea);

        StorageLocation location1 = new StorageLocation();
        location1.setId("5bda0fae3e07be7df42abc23");
        location1.isLocked = false;
        location1.countInProgress = false;
        setLocationStartingValuesForAuditFields(location1);

        StorageLocation location2 = new StorageLocation();
        location2.setId("5bda0fb53e07be7df42abc29");
        location2.isLocked = true; // this location already locked (should still work fine)
        location2.countInProgress = false;
        setLocationStartingValuesForAuditFields(location2);

        List<StorageLocation> locationDOList = new ArrayList<>();
        locationDOList.add(location1);
        locationDOList.add(location2);

        // Setup mock behavior
        when(storageLocationDao.findById(storageArea.getId())).thenReturn(storageArea);
        when(storageLocationDao.update(storageArea)).thenReturn(storageArea);
        when(storageLocationDao.getStorageLocationsByInventorySystemId(storageArea.getId())).thenReturn(locationDOList);
        when(recordManager.lockAllStorageRecordsForLocation(anyString())).thenReturn(0);

        // Run the method
        spy.updateStorageLocationLockedStatus(storageArea.getId(), true);

        // Make assertions
        assertTrue(storageArea.isLocked);
        assertStorageAreaAuditFieldsCorrectAfterUpdate(storageArea);

        assertTrue(location1.isLocked);
        assertLocationAuditFieldsCorrectAfterUpdate(location1);

        assertTrue(location2.isLocked);
        assertLocationAuditFieldsCorrectAfterUpdate(location2);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).update(storageArea);
        verify(storageLocationDao, times(1)).getStorageLocationsByInventorySystemId(storageArea.getId());
        verify(recordManager, times(1)).lockAllStorageRecordsForLocation(location1.getId());
        verify(recordManager, times(1)).lockAllStorageRecordsForLocation(location2.getId());
    }

    @Test
    public void updateStorageAreaLockedStatusTest2() {

        // This test will unlock the StorageLocation
        StorageLocation storageArea = new StorageLocation();
        storageArea.setId("5bd0bacd73d2c5b3e13d29ec");
        storageArea.isLocked = true;
        storageArea.countInProgress = false;
        setStorageAreaStartingValuesForAuditFields(storageArea);

        StorageLocation location1 = new StorageLocation();
        location1.setId("5bda0fae3e07be7df42abc23");
        location1.isLocked = true;
        location1.countInProgress = false;
        setLocationStartingValuesForAuditFields(location1);

        StorageLocation location2 = new StorageLocation();
        location2.setId("5bda0fb53e07be7df42abc29");
        location2.isLocked = false; // this location already unlocked (should still work fine)
        location2.countInProgress = false;
        setLocationStartingValuesForAuditFields(location2);

        List<StorageLocation> locationDOList = new ArrayList<>();
        locationDOList.add(location1);
        locationDOList.add(location2);

        // Setup mock behavior
        when(storageLocationDao.findById(storageArea.getId())).thenReturn(storageArea);
        when(storageLocationDao.update(storageArea)).thenReturn(storageArea);
        when(storageLocationDao.getStorageLocationsByInventorySystemId(storageArea.getId())).thenReturn(locationDOList);
        when(recordManager.unlockAllStorageRecordsForLocation(anyString())).thenReturn(0);

        // Run the method
        spy.updateStorageLocationLockedStatus(storageArea.getId(), false);

        // Make assertions
        assertFalse(storageArea.isLocked);
        assertStorageAreaAuditFieldsCorrectAfterUpdate(storageArea);

        assertFalse(location1.isLocked);
        assertLocationAuditFieldsCorrectAfterUpdate(location1);

        assertFalse(location2.isLocked);
        assertLocationAuditFieldsCorrectAfterUpdate(location2);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).update(storageArea);
        verify(storageLocationDao, times(1)).getStorageLocationsByInventorySystemId(storageArea.getId());
        verify(recordManager, times(1)).unlockAllStorageRecordsForLocation(location1.getId());
        verify(recordManager, times(1)).unlockAllStorageRecordsForLocation(location2.getId());
    }

    @Test
    public void updateStorageAreaLockedStatusTest3() {

        // This test will unlock the StorageLocation, but one StorageLocation will have countInProgress so will not unlock
        StorageLocation storageArea = new StorageLocation();
        storageArea.setId("5bd0bacd73d2c5b3e13d29ec");
        storageArea.isLocked = true;
        storageArea.countInProgress = false;
        setStorageAreaStartingValuesForAuditFields(storageArea);

        StorageLocation location1 = new StorageLocation();
        location1.setId("5bda0fae3e07be7df42abc23");
        location1.isLocked = true;
        location1.countInProgress = false;
        setLocationStartingValuesForAuditFields(location1);

        StorageLocation location2 = new StorageLocation();
        location2.setId("5bda0fb53e07be7df42abc29");
        location2.isLocked = true;
        location2.countInProgress = true;
        setLocationStartingValuesForAuditFields(location2);

        List<StorageLocation> locationDOList = new ArrayList<>();
        locationDOList.add(location1);
        locationDOList.add(location2);

        // Setup mock behavior
        when(storageLocationDao.findById(storageArea.getId())).thenReturn(storageArea);
        when(storageLocationDao.update(storageArea)).thenReturn(storageArea);
        when(storageLocationDao.getStorageLocationsByInventorySystemId(storageArea.getId())).thenReturn(locationDOList);
        when(recordManager.unlockAllStorageRecordsForLocation(anyString())).thenReturn(0);

        // Run the method
        spy.updateStorageLocationLockedStatus(storageArea.getId(), false);

        // Make assertions
        assertFalse(storageArea.isLocked);
        assertStorageAreaAuditFieldsCorrectAfterUpdate(storageArea);

        assertFalse(location1.isLocked);
        assertLocationAuditFieldsCorrectAfterUpdate(location1);

        assertTrue(location2.isLocked); // will still be locked (because countInProgress was true)
        assertLocationAuditFieldsWereNotUpdated(location2);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).update(storageArea);
        verify(storageLocationDao, times(1)).getStorageLocationsByInventorySystemId(storageArea.getId());
        verify(recordManager, times(1)).unlockAllStorageRecordsForLocation(location1.getId());
        verify(recordManager, times(0)).unlockAllStorageRecordsForLocation(location2.getId());
    }

    @Test
    public void lockStorageAreaTest() {

        // This test just verifies correct calling of updateStorageAreaLockedStatus (see tests for that method)
        StorageLocation storageArea = new StorageLocation();
        storageArea.setId("5bd0bacd73d2c5b3e13d29ec");
        // Setup spy behavior
        doReturn(storageArea).when(spy).updateStorageLocationLockedStatus(storageArea.getId(), true);
        // Run the method
        spy.lockStorageLocation(storageArea.getId());
        // Verify expected behavior
        verify(spy, times(1)).updateStorageLocationLockedStatus(storageArea.getId(), true);
    }

    @Test
    public void unlockStorageAreaTest() {

        // This test just verifies correct calling of updateStorageAreaLockedStatus (see tests for that method)
        StorageLocation storageArea = new StorageLocation();
        storageArea.setId("5bd0bacd73d2c5b3e13d29ec");
        // Setup spy behavior
        doReturn(storageArea).when(spy).updateStorageLocationLockedStatus(storageArea.getId(), false);
        // Run the method
        spy.unlockStorageLocation(storageArea.getId());
        // Verify expected behavior
        verify(spy, times(1)).updateStorageLocationLockedStatus(storageArea.getId(), false);
    }

    @Test
    public void updateStorageAreaActiveStatusTest1() {

        // This test sets storageArea.isActive to true
        StorageLocation storageArea = new StorageLocation();
        storageArea.setId("5bd0bacd73d2c5b3e13d29ec");
        storageArea.isActive = false;
        setStorageAreaStartingValuesForAuditFields(storageArea);

        StorageLocation location1 = new StorageLocation();
        location1.setId("5bda0fae3e07be7df42abc23");
        location1.isActive = false;
        setLocationStartingValuesForAuditFields(location1);

        StorageLocation location2 = new StorageLocation();
        location2.setId("5bda0fb53e07be7df42abc29");
        location2.isActive = true;
        setLocationStartingValuesForAuditFields(location2);

        List<StorageLocation> locationDOList = new ArrayList<>();
        locationDOList.add(location1);
        locationDOList.add(location2);

        // Setup mock behavior
        when(storageLocationDao.findById(storageArea.getId())).thenReturn(storageArea);
        when(storageLocationDao.update(storageArea)).thenReturn(storageArea);
        when(storageLocationDao.getStorageLocationsByInventorySystemId(storageArea.getId())).thenReturn(locationDOList);

        // Run the method
        spy.updateStorageLocationActiveStatus(storageArea.getId(), true);

        // Make assertions
        assertTrue(storageArea.isActive);
        assertStorageAreaAuditFieldsCorrectAfterUpdate(storageArea);

        assertTrue(location1.isActive);
        assertLocationAuditFieldsCorrectAfterUpdate(location1);

        assertTrue(location2.isActive);
        assertLocationAuditFieldsCorrectAfterUpdate(location2);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(storageArea.getId());
        verify(storageLocationDao, times(1)).update(storageArea);
        verify(storageLocationDao, times(1)).getStorageLocationsByInventorySystemId(storageArea.getId());
        verify(storageLocationDao, times(1)).update(location1);
        verify(storageLocationDao, times(1)).update(location2);
    }

    @Test
    public void updateStorageAreaActiveStatusTest2() {

        // This test sets storageArea.isActive to false
        StorageLocation storageArea = new StorageLocation();
        storageArea.setId("5bd0bacd73d2c5b3e13d29ec");
        storageArea.isActive = true;
        setStorageAreaStartingValuesForAuditFields(storageArea);

        StorageLocation location1 = new StorageLocation();
        location1.setId("5bda0fae3e07be7df42abc23");
        location1.isActive = true;
        setLocationStartingValuesForAuditFields(location1);

        StorageLocation location2 = new StorageLocation();
        location2.setId("5bda0fb53e07be7df42abc29");
        location2.isActive = false;
        setLocationStartingValuesForAuditFields(location2);

        List<StorageLocation> locationDOList = new ArrayList<>();
        locationDOList.add(location1);
        locationDOList.add(location2);

        // Setup mock behavior
        when(storageLocationDao.findById(storageArea.getId())).thenReturn(storageArea);
        when(storageLocationDao.update(storageArea)).thenReturn(storageArea);
        when(storageLocationDao.getStorageLocationsByInventorySystemId(storageArea.getId())).thenReturn(locationDOList);

        // Run the method
        spy.updateStorageLocationActiveStatus(storageArea.getId(), false);

        // Make assertions
        assertFalse(storageArea.isActive);
        assertStorageAreaAuditFieldsCorrectAfterUpdate(storageArea);

        assertFalse(location1.isActive);
        assertLocationAuditFieldsCorrectAfterUpdate(location1);

        assertFalse(location2.isActive);
        assertLocationAuditFieldsCorrectAfterUpdate(location2);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(storageArea.getId());
        verify(storageLocationDao, times(1)).update(storageArea);
        verify(storageLocationDao, times(1)).getStorageLocationsByInventorySystemId(storageArea.getId());
        verify(storageLocationDao, times(1)).update(location1);
        verify(storageLocationDao, times(1)).update(location2);
    }

    @Test
    public void setStorageAreaActiveTest() {

        // This test just verifies correct calling of updateStorageAreaActiveStatus (see tests for that method)
        StorageLocation storageArea = new StorageLocation();
        storageArea.setId("5bd0bacd73d2c5b3e13d29ec");
        // Setup spy behavior
        doReturn(storageArea).when(spy).updateStorageLocationActiveStatus(storageArea.getId(), true);
        // Run the method
        spy.setStorageLocationActive(storageArea.getId());
        // Verify expected behavior
        verify(spy, times(1)).updateStorageLocationActiveStatus(storageArea.getId(), true);
    }

    @Test
    public void setStorageAreaInactiveTest() {

        // This test just verifies correct calling of updateStorageAreaActiveStatus (see tests for that method)
        StorageLocation storageArea = new StorageLocation();
        storageArea.setId("5bd0bacd73d2c5b3e13d29ec");
        // Setup spy behavior
        doReturn(storageArea).when(spy).updateStorageLocationActiveStatus(storageArea.getId(), false);
        // Run the method
        spy.setStorageLocationInactive(storageArea.getId());
        // Verify expected behavior
        verify(spy, times(1)).updateStorageLocationActiveStatus(storageArea.getId(), false);
    }

    @Test
    public void updateLocationCountInProgressTest1() {

        // This test sets countInProgress to true
        StorageLocation location = new StorageLocation();
        location.setId("5bda0fae3e07be7df42abc23");
        location.countInProgress = false;
        location.isLocked = false;
        setLocationStartingValuesForAuditFields(location);

        // Setup mock behavior
        when(storageLocationDao.findById(location.getId())).thenReturn(location);
        when(storageLocationDao.update(location)).thenReturn(location);

        // Run the method
        spy.updateLocationCountInProgress(location.getId(), true);

        // Make assertions
        assertTrue(location.isLocked);
        assertTrue(location.countInProgress);
        assertLocationAuditFieldsCorrectAfterUpdate(location);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(location.getId());
        verify(storageLocationDao, times(1)).update(location);
    }

    @Test
    public void updateLocationCountInProgressTest2() {

        // This test sets countInProgress to true, where it was false...but isLocked was already true
        StorageLocation location = new StorageLocation();
        location.setId("5bda0fae3e07be7df42abc23");
        location.countInProgress = false;
        location.isLocked = true;
        setLocationStartingValuesForAuditFields(location);

        // Setup mock behavior
        when(storageLocationDao.findById(location.getId())).thenReturn(location);
        when(storageLocationDao.update(location)).thenReturn(location);

        // Run the method
        spy.updateLocationCountInProgress(location.getId(), true);

        // Make assertions
        assertTrue(location.isLocked);
        assertTrue(location.countInProgress);
        assertLocationAuditFieldsCorrectAfterUpdate(location);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(location.getId());
        verify(storageLocationDao, times(1)).update(location);
    }

    @Test
    public void updateLocationCountInProgressTest3() {

        // This test sets countInProgress to true, where it was already true
        StorageLocation location = new StorageLocation();
        location.setId("5bda0fae3e07be7df42abc23");
        location.countInProgress = true;
        location.isLocked = true;
        setLocationStartingValuesForAuditFields(location);

        // Setup mock behavior
        when(storageLocationDao.findById(location.getId())).thenReturn(location);
        when(storageLocationDao.update(location)).thenReturn(location);

        // Run the method
        spy.updateLocationCountInProgress(location.getId(), true);

        // Make assertions
        assertTrue(location.isLocked);
        assertTrue(location.countInProgress);
        assertLocationAuditFieldsCorrectAfterUpdate(location);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(location.getId());
        verify(storageLocationDao, times(1)).update(location);
    }

    @Test
    public void updateLocationCountInProgressTest4() {

        // This test sets countInProgress to false, where it had been true
        StorageLocation location = new StorageLocation();
        location.setId("5bda0fae3e07be7df42abc23");
        location.countInProgress = true;
        location.isLocked = true;
        setLocationStartingValuesForAuditFields(location);

        // Setup mock behavior
        when(storageLocationDao.findById(location.getId())).thenReturn(location);
        when(storageLocationDao.update(location)).thenReturn(location);

        // Run the method
        spy.updateLocationCountInProgress(location.getId(), false);

        // Make assertions
        assertFalse(location.isLocked);
        assertFalse(location.countInProgress);
        assertLocationAuditFieldsCorrectAfterUpdate(location);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(location.getId());
        verify(storageLocationDao, times(1)).update(location);
    }

    @Test
    public void updateLocationCountInProgressTest5() {

        // This test sets countInProgress to false, where it was already false
        StorageLocation location = new StorageLocation();
        location.setId("5bda0fae3e07be7df42abc23");
        location.countInProgress = false;
        location.isLocked = false;
        setLocationStartingValuesForAuditFields(location);

        // Setup mock behavior
        when(storageLocationDao.findById(location.getId())).thenReturn(location);
        when(storageLocationDao.update(location)).thenReturn(location);

        // Run the method
        spy.updateLocationCountInProgress(location.getId(), false);

        // Make assertions
        assertFalse(location.isLocked);
        assertFalse(location.countInProgress);
        assertLocationAuditFieldsCorrectAfterUpdate(location);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(location.getId());
        verify(storageLocationDao, times(1)).update(location);
    }

    @Test
    public void updateLocationCountInProgressTest6() {

        // This test sets countInProgress to false, where it was already false, but isLocked was true
        StorageLocation location = new StorageLocation();
        location.setId("5bda0fae3e07be7df42abc23");
        location.countInProgress = false;
        location.isLocked = true;
        setLocationStartingValuesForAuditFields(location);

        // Setup mock behavior
        when(storageLocationDao.findById(location.getId())).thenReturn(location);
        when(storageLocationDao.update(location)).thenReturn(location);

        // Run the method
        spy.updateLocationCountInProgress(location.getId(), false);

        // Make assertions
        assertFalse(location.isLocked);
        assertFalse(location.countInProgress);
        assertLocationAuditFieldsCorrectAfterUpdate(location);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(location.getId());
        verify(storageLocationDao, times(1)).update(location);
    }


    @Test
    public void updateStorageAreaCountInProgressTest1() {

        // This test sets countInProgress = true
        StorageLocation storageArea = new StorageLocation();
        storageArea.setId("5bd0bacd73d2c5b3e13d29ec");
        storageArea.isActive = true;
        storageArea.isLocked = false;
        storageArea.countInProgress = false;
        setStorageAreaStartingValuesForAuditFields(storageArea);

        StorageLocation location1 = new StorageLocation();
        location1.setId("5bda0fae3e07be7df42abc23");
        location1.isActive = true;
        location1.isLocked = false;
        location1.countInProgress = false;
        setLocationStartingValuesForAuditFields(location1);

        StorageLocation location2 = new StorageLocation();
        location2.setId("5bda0fb53e07be7df42abc29");
        location2.isActive = true;
        location2.isLocked = false;
        location2.countInProgress = false;
        setLocationStartingValuesForAuditFields(location2);

        List<StorageLocation> locationDOList = new ArrayList<>();
        locationDOList.add(location1);
        locationDOList.add(location2);

        // Setup mock behavior
        when(storageLocationDao.findById(storageArea.getId())).thenReturn(storageArea);
        when(storageLocationDao.update(storageArea)).thenReturn(storageArea);
        when(storageLocationDao.getStorageLocationsByInventorySystemId(storageArea.getId())).thenReturn(locationDOList);

        // Run the method
        spy.updateLocationCountInProgress(storageArea.getId(), true);

        // Make assertions
        assertTrue(storageArea.isLocked);
        assertTrue(storageArea.countInProgress);
        assertStorageAreaAuditFieldsCorrectAfterUpdate(storageArea);

        assertTrue(location1.isLocked);
        assertTrue(location1.countInProgress);
        assertLocationAuditFieldsCorrectAfterUpdate(location1);

        assertTrue(location2.isLocked);
        assertTrue(location2.countInProgress);
        assertLocationAuditFieldsCorrectAfterUpdate(location2);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(storageArea.getId());
        verify(storageLocationDao, times(1)).update(storageArea);
        verify(storageLocationDao, times(1)).getStorageLocationsByInventorySystemId(storageArea.getId());
        verify(storageLocationDao, times(1)).update(location1);
        verify(storageLocationDao, times(1)).update(location2);
    }

    @Test
    public void updateStorageAreaCountInProgressTest2() {

        // This test sets countInProgress = false
        StorageLocation storageArea = new StorageLocation();
        storageArea.setId("5bd0bacd73d2c5b3e13d29ec");
        storageArea.isActive = true;
        storageArea.isLocked = false;
        storageArea.countInProgress = false;
        setStorageAreaStartingValuesForAuditFields(storageArea);

        StorageLocation location1 = new StorageLocation();
        location1.setId("5bda0fae3e07be7df42abc23");
        location1.isActive = true;
        location1.isLocked = false;
        location1.countInProgress = false;
        setLocationStartingValuesForAuditFields(location1);

        StorageLocation location2 = new StorageLocation();
        location2.setId("5bda0fb53e07be7df42abc29");
        location2.isActive = true;
        location2.isLocked = false;
        location2.countInProgress = false;
        setLocationStartingValuesForAuditFields(location2);

        List<StorageLocation> locationDOList = new ArrayList<>();
        locationDOList.add(location1);
        locationDOList.add(location2);

        // Setup mock behavior
        when(storageLocationDao.findById(storageArea.getId())).thenReturn(storageArea);
        when(storageLocationDao.update(storageArea)).thenReturn(storageArea);
        when(storageLocationDao.getStorageLocationsByInventorySystemId(storageArea.getId())).thenReturn(locationDOList);

        // Run the method
        spy.updateLocationCountInProgress(storageArea.getId(), false);

        // Make assertions
        assertFalse(storageArea.isLocked);
        assertFalse(storageArea.countInProgress);
        assertStorageAreaAuditFieldsCorrectAfterUpdate(storageArea);

        assertFalse(location1.isLocked);
        assertFalse(location1.countInProgress);
        assertLocationAuditFieldsCorrectAfterUpdate(location1);

        assertFalse(location2.isLocked);
        assertFalse(location2.countInProgress);
        assertLocationAuditFieldsCorrectAfterUpdate(location2);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(storageArea.getId());
        verify(storageLocationDao, times(1)).update(storageArea);
        verify(storageLocationDao, times(1)).getStorageLocationsByInventorySystemId(storageArea.getId());
        verify(storageLocationDao, times(1)).update(location1);
        verify(storageLocationDao, times(1)).update(location2);
    }

    @Test
    public void saveStorageRequirementsTest() {

        // Set id for the storageArea to be updated
        String storageAreaId = "5bd0bacd73d2c5b3e13d29ec";

        // Setup initial StorageLocation (i.e. what would be queried from the DB)
        StorageLocation storageAreaDatabaseMock = new StorageLocation();
        storageAreaDatabaseMock.setId(storageAreaId);
        setStorageAreaStartingValuesForAuditFields(storageAreaDatabaseMock);



        // Create StorageLocation update object to pass to endpoint
        StorageLocation storageAreaUpdateDoc = new StorageLocation();
        storageAreaUpdateDoc.setId(storageAreaId);

        // Setup mock behavior
        when(storageLocationDao.findById(storageAreaId)).thenReturn(storageAreaDatabaseMock);
        when(storageLocationDao.update(storageAreaDatabaseMock)).thenReturn(storageAreaDatabaseMock);

        // Run the method
        spy.saveStorageRequirements(storageAreaUpdateDoc);

        // Make assertions
        assertStorageAreaAuditFieldsCorrectAfterUpdate(storageAreaDatabaseMock);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(storageAreaDatabaseMock.getId());
        verify(storageLocationDao, times(1)).update(storageAreaDatabaseMock);
    }

    @Test
    public void saveLocationRequirementsTest() {

        // Set id for the location to be updated
        String locationId = "5bdb5698ca3602156aab89f1";

        // Setup initial StorageLocation (i.e. what would be queried from the DB)
        StorageLocation locationDatabaseMock = new StorageLocation();
        locationDatabaseMock.setId(locationId);
        setLocationStartingValuesForAuditFields(locationDatabaseMock);

        // Create StorageLocation update object to pass to endpoint
        StorageLocation locationUpdateDoc = new StorageLocation();
        locationUpdateDoc.setId(locationId);

        // Setup mock behavior
        when(storageLocationDao.findById(locationId)).thenReturn(locationDatabaseMock);
        when(storageLocationDao.update(locationDatabaseMock)).thenReturn(locationDatabaseMock);

        // Run the method
       // spy.saveLocationRequirements(locationUpdateDoc);

        // Make assertions
        assertLocationAuditFieldsCorrectAfterUpdate(locationDatabaseMock);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(locationDatabaseMock.getId());
        verify(storageLocationDao, times(1)).update(locationDatabaseMock);
    }

    @Test
    public void saveStorageAreaInfoTest() {

        String storageAreaId = "5bdb5698ca3602156aab8a07";

        StorageLocation storageAreaDBMock = new StorageLocation();
        storageAreaDBMock.setId(storageAreaId);
        storageAreaDBMock.name = "Mock Storage Area";
        storageAreaDBMock.isActive = false;
        storageAreaDBMock.squareFootage = 1000;
        storageAreaDBMock.address = new Address();
        storageAreaDBMock.address.title = "Mock Address";
        storageAreaDBMock.address.line1 = "555 Main St.";
        storageAreaDBMock.address.city = "New York";
        storageAreaDBMock.address.state = "NY";
        setStorageAreaStartingValuesForAuditFields(storageAreaDBMock);

        StorageLocation storageAreaUpdate = new StorageLocation();
        storageAreaUpdate.setId(storageAreaId);
        storageAreaUpdate.name = "Updated Storage Area";
        storageAreaUpdate.isActive = true;
        storageAreaUpdate.squareFootage = 2000;
        storageAreaUpdate.address = new Address();
        storageAreaUpdate.address.title = "New Address";
        storageAreaUpdate.address.line1 = "111 Main St";
        storageAreaUpdate.address.city = "Frederick";
        storageAreaUpdate.address.state = "MD";
        setStorageAreaStartingValuesForAuditFields(storageAreaUpdate);

        // Setup mock behavior
        when(storageLocationDao.findById(storageAreaId)).thenReturn(storageAreaDBMock);
        when(storageLocationDao.update(storageAreaDBMock)).thenReturn(storageAreaDBMock);

        // Run the method
        spy.saveStorageLocation(storageAreaUpdate);

        // Make assertions
        assertEquals(storageAreaDBMock.name, storageAreaUpdate.name);
        assertEquals(storageAreaDBMock.isActive, storageAreaUpdate.isActive);
        assertEquals(storageAreaDBMock.squareFootage, storageAreaUpdate.squareFootage);
        assertEquals(storageAreaDBMock.address, storageAreaUpdate.address);
        assertStorageAreaAuditFieldsCorrectAfterUpdate(storageAreaDBMock);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(storageAreaId);
        verify(storageLocationDao, times(1)).update(storageAreaDBMock);
    }

//    @Test
//    public void saveLocationInfoTest() {
//
//        String inventoryLocationId = "5bdb5698ca3602156aab8a0d";
//
//        StorageLocation locationDBMock = new StorageLocation();
//        locationDBMock.name = "Mock Location";
//        locationDBMock.description = "Mock location description";
//        locationDBMock.isActive = false;
//        locationDBMock.isDefault = false;
//        locationDBMock.storageAreaRef = new StorageLocationRef();
//        locationDBMock.storageAreaRef.id = "5bdb5698ca3602156aab8a11";
//        locationDBMock.storageAreaRef.name = "Mock Storage Area Ref";
//       // locationDBMock.invOwnerRef = new InventoryOwnerRef();
//        // locationDBMock.invOwnerRef.id = "5bdb5698ca3602156aab8a1e";
//      //  locationDBMock.invOwnerRef.name = "Mock Owner Ref";
//        //locationDBMock.invOwnerRef.orgId = "MOCK";
//  //      locationDBMock.invOwnerRef.label = "MOCK";
//        setLocationStartingValuesForAuditFields(locationDBMock);
//
//        StorageLocation locationUpdate = new StorageLocation();
//        locationUpdate.setId(inventoryLocationId);
//        locationUpdate.name = "Update Location";
//        locationUpdate.description = "Update Location description";
//        locationUpdate.isActive = true;
//        locationUpdate.isDefault = true;
////        locationUpdate.storageAreaRef = new StorageLocationRef();
////        locationUpdate.storageAreaRef.id = "5bdb5698ca3602156aab8a06";
////        locationUpdate.storageAreaRef.name = "New Storage Area Ref";
////        locationUpdate.invOwnerRef = new InventoryOwnerRef();
////        locationUpdate.invOwnerRef.id = "5bdb5698ca3602156aab8a0a";
////        locationUpdate.invOwnerRef.name = "New Owner Ref";
////        //locationUpdate.invOwnerRef.orgId = "NEW";
////        locationUpdate.invOwnerRef.label = "NEW";
//        setLocationStartingValuesForAuditFields(locationUpdate);
//
//        // Setup mock behavior
//        when(storageLocationDao.findById(inventoryLocationId)).thenReturn(locationDBMock);
//        when(storageLocationDao.update(locationDBMock)).thenReturn(locationDBMock);
//
//        // Run the method
//        spy.saveLocationInfo(locationUpdate);
//
//        // Make assertions
//        assertEquals(locationDBMock.name, locationUpdate.name);
//        assertEquals(locationDBMock.description, locationUpdate.description);
//        assertEquals(locationDBMock.isActive, locationUpdate.isActive);
//        assertEquals(locationDBMock.isDefault, locationUpdate.isDefault);
//        assertEquals(locationDBMock.storageAreaRef, locationUpdate.storageAreaRef);
////        assertEquals(locationDBMock.invOwnerRef, locationUpdate.invOwnerRef);
//        assertLocationAuditFieldsCorrectAfterUpdate(locationDBMock);
//
//        // Verify expected behavior
//        verify(storageLocationDao, times(1)).findById(inventoryLocationId);
//        verify(storageLocationDao, times(1)).update(locationDBMock);
//    }

    @Test(expected = ApplicationException.class)
    public void createInventoryOwnerAlreadyExistsTest() throws ApplicationException {

        String inventoryOwnerId = "5bdb5698ca3602156aab8a21";

        InventorySystem invOwnerUpdate = new InventorySystem();
        invOwnerUpdate.setId(inventoryOwnerId);

        // Setup mock behavior
        when(inventorySystemDao.findById(inventoryOwnerId)).thenReturn(invOwnerUpdate);

        // Run the method
        spy.createInventorySystem(true, invOwnerUpdate);
    }

    @Test
    public void createInventoryOwnerTest() {

        String inventoryOwnerId = "5bdb5698ca3602156aab8a21";

        InventorySystem invOwnerDBMock = new InventorySystem();
        invOwnerDBMock.setId(null);
        invOwnerDBMock.name = "Mock Owner";
        invOwnerDBMock.description = "Mock Owner Description";
        invOwnerDBMock.nodeRef = new OrganizationRef();
        invOwnerDBMock.nodeRef.id = "5bdb5698ca3602156aab8a22";
        invOwnerDBMock.nodeRef.name = "Mock Org Name";
        invOwnerDBMock.nodeRef.name = "MOCK";
        invOwnerDBMock.pointOfContact = new Contact();
        invOwnerDBMock.pointOfContact.firstName = "Quaker";
        invOwnerDBMock.pointOfContact.lastName = "Oats";

        // Setup mock behavior
        when(inventorySystemDao.save(invOwnerDBMock)).thenReturn(invOwnerDBMock);

        // Run the method
        spy.createInventorySystem(true, invOwnerDBMock);

        // Verify expected behavior
        verify(inventorySystemDao, times(1)).save(invOwnerDBMock);
    }

    @Test
    public void updateInventoryOwnerTest() {

        String inventoryOwnerId = "5bdb5698ca3602156aab8a21";

        InventorySystem invOwnerDBMock = new InventorySystem();
        invOwnerDBMock.setId(inventoryOwnerId);
        invOwnerDBMock.name = "Mock Owner";
        invOwnerDBMock.description = "Mock Owner Description";
        invOwnerDBMock.nodeRef = new OrganizationRef();
        invOwnerDBMock.nodeRef.id = "5bdb5698ca3602156aab8a22";
        invOwnerDBMock.nodeRef.name = "Mock Org Name";
        invOwnerDBMock.nodeRef.name = "MOCK";
        invOwnerDBMock.pointOfContact = new Contact();
        invOwnerDBMock.pointOfContact.firstName = "Quaker";
        invOwnerDBMock.pointOfContact.lastName = "Oats";

        InventorySystem invOwnerUpdate = new InventorySystem();
        invOwnerUpdate.setId(inventoryOwnerId);
        invOwnerUpdate.name = "Updated Owner";
        invOwnerUpdate.description = "Updated Owner Description";
        invOwnerUpdate.nodeRef = new OrganizationRef();
        invOwnerUpdate.nodeRef.id = "5bdb5698ca3602156aab8a23";
        invOwnerUpdate.nodeRef.name = "Updated Org Name";
        invOwnerUpdate.nodeRef.name = "NEW";
        invOwnerUpdate.pointOfContact = new Contact();
        invOwnerUpdate.pointOfContact.firstName = "Cream";
        invOwnerUpdate.pointOfContact.lastName = "Wheat";

        // Setup mock behavior
        when(inventorySystemDao.findById(inventoryOwnerId)).thenReturn(invOwnerDBMock);
        when(inventorySystemDao.update(invOwnerDBMock)).thenReturn(invOwnerDBMock);

        // Run the method
        spy.updateInventorySystem(invOwnerUpdate);

        // Make assertions
        assertEquals(invOwnerDBMock.name, invOwnerUpdate.name);
        assertEquals(invOwnerDBMock.description, invOwnerUpdate.description);
        assertEquals(invOwnerDBMock.nodeRef, invOwnerUpdate.nodeRef);
        assertEquals(invOwnerDBMock.pointOfContact, invOwnerUpdate.pointOfContact);

        // Verify expected behavior
        verify(inventorySystemDao, times(1)).findById(inventoryOwnerId);
        verify(inventorySystemDao, times(1)).update(invOwnerDBMock);
    }

    @Test
    public void createLocationTest() {

        // Unable to test assertions due to nature of the method being tested (can't mock local variable)
        // But can verify correct behavior
        StorageLocation location = new StorageLocation();
        // Setup mock behavior
        when(storageLocationDao.insert(any(StorageLocation.class))).thenReturn(new StorageLocation());
        // Run the method
        spy.createStorageLocation(location);
        // Verify expected behavior
        verify(storageLocationDao, times(1)).insert(any(StorageLocation.class));
    }

    @Test
    public void createStorageAreaTest() {

        // Unable to test assertions due to nature of the method being tested (can't mock local variable)
        // But can verify correct behavior
        StorageLocation storageArea = new StorageLocation();
        // Setup mock behavior
        when(storageLocationDao.insert(any(StorageLocation.class))).thenReturn(new StorageLocation());
        // Run the method
        spy.createStorageLocation(storageArea);
        // Verify expected behavior
        verify(storageLocationDao, times(1)).insert(any(StorageLocation.class));
    }

    @Test
    public void saveStorageAreaNoteTest1() throws ApplicationException {

        // This will test adding a valid Note to StorageLocation that has empty Notes array
        // Set up StorageLocation, StorageLocation, and Note for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Note note = new Note();
        note.noteId = null;
        note.userId = "5bf56b9b10c7d641e6b913df";
        note.firstName = "John";
        note.lastName = "Doe";
        note.noteText = "yada yada";

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);

        doCallRealMethod().when(inventoryNoteUtil).addNewNoteToExistingList(any(), any());
        when(inventoryNoteUtil.noteIsValid(note)).thenCallRealMethod();
        doCallRealMethod().when(inventoryNoteUtil).addOrUpdateNote(any(), any());

        // Run the method
        try {
            spy.saveStorageLocationNote(StorageLocation.getId(), note);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertNotNull(StorageLocation.notes);
        assertEquals(1, StorageLocation.notes.size());
        assertNotNull(StorageLocation.notes.get(0).noteId);
        assertNotNull(StorageLocation.notes.get(0).dateCreated);
        assertNull(StorageLocation.notes.get(0).dateModified);
        assertEquals(StorageLocation.notes.get(0).userId, note.userId);
        assertEquals(StorageLocation.notes.get(0).firstName, note.firstName);
        assertEquals(StorageLocation.notes.get(0).lastName, note.lastName);
        assertEquals(StorageLocation.notes.get(0).noteText, note.noteText);

        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).addNewNoteToExistingList(StorageLocation.notes, note);
        verify(storageLocationDao, times(1)).update(StorageLocation);
    }

    @Test
    public void saveStorageAreaNoteTest2() throws ApplicationException {

        // This will test adding an invalid Note to StorageLocation...should throw ApplicationException
        // Set up StorageLocation, StorageLocation, and Note for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Note note = new Note();
        note.userId = "5bf56b9b10c7d641e6b913df";
        note.firstName = "John";
        note.lastName = "Doe";
        note.noteText = null;

        boolean exceptionWasThrownForBadNote = false;

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        doCallRealMethod().when(inventoryNoteUtil).addNewNoteToExistingList(any(), any());

        // Run the method
        try {
            spy.saveStorageLocationNote(StorageLocation.getId(), note);
        } catch (ApplicationException e) {
            exceptionWasThrownForBadNote = true;
        }

        // Make assertions
        assertTrue(exceptionWasThrownForBadNote);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).noteIsValid(note);
    }

    @Test
    public void saveStorageAreaNoteTest3() throws ApplicationException {

        // This will test updating an existing Note
        // Set up StorageLocation, StorageLocation, and Note for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        String theNoteId = "37bb79ea-d14f-49cd-9577-a96adae3ecf2";
        Note existingNote = new Note();
        existingNote.noteId = theNoteId;
        existingNote.userId = "5bf56b9b10c7d641e6b913df";
        existingNote.firstName = "John";
        existingNote.lastName = "Doe";
        existingNote.noteText = "yada yada";
        existingNote.dateCreated = genericCreatedDate;
        StorageLocation.notes = new ArrayList<>();
        StorageLocation.notes.add(existingNote);

        Note newNote = new Note();
        newNote.noteId = theNoteId;
        newNote.userId = "5bf56b9b10c7d641e6b913e2";
        newNote.firstName = "Phil";
        newNote.lastName = "Smith";
        newNote.noteText = "Batta Bing";
        newNote.section = "Section 1";
        newNote.dateCreated = new Date(); // this should get ignored by update routine

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);

        doCallRealMethod().when(inventoryNoteUtil).addNewNoteToExistingList(any(), any());
        when(inventoryNoteUtil.noteIsValid(newNote)).thenCallRealMethod();
        doCallRealMethod().when(inventoryNoteUtil).addOrUpdateNote(any(), any());

        // Run the method
        try {
            spy.saveStorageLocationNote(StorageLocation.getId(), newNote);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertNotNull(StorageLocation.notes);
        assertEquals(1, StorageLocation.notes.size());

        assertEquals(StorageLocation.notes.get(0).noteId, theNoteId);
        assertEquals(StorageLocation.notes.get(0).userId, newNote.userId);
        assertEquals(StorageLocation.notes.get(0).firstName, newNote.firstName);
        assertEquals(StorageLocation.notes.get(0).lastName, newNote.lastName);
        assertEquals(StorageLocation.notes.get(0).noteText, newNote.noteText);
        assertEquals(StorageLocation.notes.get(0).section, newNote.section);
        assertEquals(StorageLocation.notes.get(0).userId, newNote.userId);
        assertEquals(StorageLocation.notes.get(0).dateCreated, genericCreatedDate); //unchanged
        assertNotNull(StorageLocation.notes.get(0).dateModified);

        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(storageLocationDao, times(1)).update(StorageLocation);

        verify(inventoryNoteUtil, times(1)).addNewNoteToExistingList(StorageLocation.notes, newNote);
        verify(inventoryNoteUtil, times(1)).noteIsValid(newNote);
        verify(inventoryNoteUtil, times(1)).addOrUpdateNote(StorageLocation.notes, newNote);
    }

    @Test
    public void saveStorageAreaNotesTest1() throws ApplicationException {

        // This will test adding ArrayList of 1 valid Note to StorageLocation that has empty notes array
        // Set up StorageLocation, StorageLocation, and Notes for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);
        StorageLocation.notes = new ArrayList<>();

        Note note1 = new Note();
        note1.noteId = "91501249-e3fd-44e6-8aca-18de739c5239";
        note1.userId = "5bf56b9b10c7d641e6b913df";
        note1.firstName = "John";
        note1.lastName = "Doe";
        note1.noteText = "Yada";

        List<Note> notes = new ArrayList<>();
        notes.add(note1);

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);

        doCallRealMethod().when(inventoryNoteUtil).addMultipleNotesToExistingList(any(), any());
        when(inventoryNoteUtil.noteIsValid(any(Note.class))).thenCallRealMethod();
        doCallRealMethod().when(inventoryNoteUtil).validateNotesAndPopulateIdAndDate(notes);

        // Run the method
        try {
            spy.saveStorageLocationNotes(StorageLocation.getId(), notes);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertNotNull(StorageLocation.notes);
        assertEquals(1, StorageLocation.notes.size());

        assertEquals(StorageLocation.notes.get(0).noteId, note1.noteId);
        assertEquals(StorageLocation.notes.get(0).userId, note1.userId);
        assertEquals(StorageLocation.notes.get(0).firstName, note1.firstName);
        assertEquals(StorageLocation.notes.get(0).lastName, note1.lastName);
        assertEquals(StorageLocation.notes.get(0).noteText, note1.noteText);
        assertNotNull(StorageLocation.notes.get(0).dateCreated);
        assertNull(StorageLocation.notes.get(0).dateModified);

        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).addMultipleNotesToExistingList(StorageLocation.notes, notes);
        verify(inventoryNoteUtil, times(1)).noteIsValid(note1);
        verify(inventoryNoteUtil, times(1)).validateNotesAndPopulateIdAndDate(notes);
        verify(inventoryNoteUtil, times(0)).addOrUpdateNote(any(), any());
        verify(storageLocationDao, times(1)).update(StorageLocation);
    }

    @Test
    public void saveStorageAreaNotesTest1_5() throws ApplicationException {

        // This will test adding ArrayList of 1 valid Note to StorageLocation that has no notes array
        // Set up StorageLocation, StorageLocation, and Notes for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);
        StorageLocation.notes = null;

        Note note1 = new Note();
        note1.noteId = "91501249-e3fd-44e6-8aca-18de739c5239";
        note1.userId = "5bf56b9b10c7d641e6b913df";
        note1.firstName = "John";
        note1.lastName = "Doe";
        note1.noteText = "Yada";

        List<Note> notes = new ArrayList<>();
        notes.add(note1);

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);

        doCallRealMethod().when(inventoryNoteUtil).addMultipleNotesToExistingList(any(), any());
        when(inventoryNoteUtil.noteIsValid(any(Note.class))).thenCallRealMethod();
        doCallRealMethod().when(inventoryNoteUtil).validateNotesAndPopulateIdAndDate(notes);

        // Run the method
        try {
            spy.saveStorageLocationNotes(StorageLocation.getId(), notes);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertNotNull(StorageLocation.notes);
        assertEquals(1, StorageLocation.notes.size());

        assertEquals(StorageLocation.notes.get(0).noteId, note1.noteId);
        assertEquals(StorageLocation.notes.get(0).userId, note1.userId);
        assertEquals(StorageLocation.notes.get(0).firstName, note1.firstName);
        assertEquals(StorageLocation.notes.get(0).lastName, note1.lastName);
        assertEquals(StorageLocation.notes.get(0).noteText, note1.noteText);
        assertNotNull(StorageLocation.notes.get(0).dateCreated);
        assertNull(StorageLocation.notes.get(0).dateModified);

        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).addMultipleNotesToExistingList(StorageLocation.notes, notes);
        verify(inventoryNoteUtil, times(1)).noteIsValid(note1);
        verify(inventoryNoteUtil, times(1)).validateNotesAndPopulateIdAndDate(notes);
        verify(inventoryNoteUtil, times(0)).addOrUpdateNote(any(), any());
        verify(storageLocationDao, times(1)).update(StorageLocation);
    }

    @Test
    public void saveStorageAreaNotesTest2() throws ApplicationException {

        // This will test adding ArrayList of 2 valid notes to StorageLocation that has empty notes array
        // Set up StorageLocation, StorageLocation, and Notes for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);
        StorageLocation.notes = null;

        Note note1 = new Note();
        note1.userId = "5bf56b9b10c7d641e6b913df";
        note1.firstName = "John";
        note1.lastName = "Doe";
        note1.noteText = "Yada";

        Note note2 = new Note();
        note2.userId = "5bf56b9b10c7d641e6b913df";
        note2.firstName = "Jane";
        note2.lastName = "Doe";
        note2.noteText = "Yada yada";

        List<Note> notes = new ArrayList<>();
        notes.add(note1);
        notes.add(note2);

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);

        doCallRealMethod().when(inventoryNoteUtil).addMultipleNotesToExistingList(any(), any());
        when(inventoryNoteUtil.noteIsValid(any(Note.class))).thenCallRealMethod();
        doCallRealMethod().when(inventoryNoteUtil).validateNotesAndPopulateIdAndDate(notes);

        // Run the method
        try {
            spy.saveStorageLocationNotes(StorageLocation.getId(), notes);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertNotNull(StorageLocation.notes);
        assertEquals(2, StorageLocation.notes.size());

        assertEquals(StorageLocation.notes.get(0).noteText, note1.noteText);
        assertEquals(StorageLocation.notes.get(0).firstName, note1.firstName);
        assertEquals(StorageLocation.notes.get(0).lastName, note1.lastName);
        assertEquals(StorageLocation.notes.get(0).userId, note1.userId);
        assertNotNull(StorageLocation.notes.get(0).dateCreated);
        assertNull(StorageLocation.notes.get(0).dateModified);

        assertEquals(StorageLocation.notes.get(1).noteText, note2.noteText);
        assertEquals(StorageLocation.notes.get(1).firstName, note2.firstName);
        assertEquals(StorageLocation.notes.get(1).lastName, note2.lastName);
        assertEquals(StorageLocation.notes.get(1).userId, note2.userId);
        assertNotNull(StorageLocation.notes.get(1).dateCreated);
        assertNull(StorageLocation.notes.get(1).dateModified);

        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).addMultipleNotesToExistingList(StorageLocation.notes, notes);
        verify(inventoryNoteUtil, times(1)).validateNotesAndPopulateIdAndDate(notes);
        verify(inventoryNoteUtil, times(1)).noteIsValid(note1);
        verify(inventoryNoteUtil, times(1)).noteIsValid(note2);
        verify(inventoryNoteUtil, times(0)).addOrUpdateNote(any(), any());
        verify(storageLocationDao, times(1)).update(StorageLocation);
    }

    @Test
    public void saveStorageAreaNotesTest3() throws ApplicationException {

        // This will test adding 1 valid note, and 1 invalid note to StorageLocation (verify exception thrown)
        // Set up StorageLocation, StorageLocation, and Notes for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Note note1 = new Note();
        note1.userId = "5bf56b9b10c7d641e6b913df";
        note1.firstName = "John";
        note1.lastName = "Doe";
        note1.noteText = "Yada";

        Note note2 = new Note();
        note2.userId = "5bf56b9b10c7d641e6b913df";
        note2.firstName = "Jane";
        note2.lastName = "Doe";

        boolean exceptionWasThrownForBadNote = false;

        List<Note> notes = new ArrayList<>();
        notes.add(note1);
        notes.add(note2);

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);

        doCallRealMethod().when(inventoryNoteUtil).addMultipleNotesToExistingList(any(), any());
        doCallRealMethod().when(inventoryNoteUtil).validateNotesAndPopulateIdAndDate(notes);
        when(inventoryNoteUtil.noteIsValid(any(Note.class))).thenCallRealMethod();

        // Run the method
        try {
            spy.saveStorageLocationNotes(StorageLocation.getId(), notes);
        } catch (ApplicationException e) {
            exceptionWasThrownForBadNote = true;
        }

        // Make assertions
        assertTrue(exceptionWasThrownForBadNote);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).noteIsValid(note1);
        verify(inventoryNoteUtil, times(1)).noteIsValid(note2);
        verify(storageLocationDao, times(0)).update(any(StorageLocation.class));
    }

    @Test
    public void saveStorageAreaNotesTest4() throws ApplicationException {

        // This will test adding 2 valid Notes to StorageLocation, one of which is an update
        // Set up StorageLocation, StorageLocation, and Notes for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        String theNoteId = "37bb79ea-d14f-49cd-9577-a96adae3ecf2";
        Note existingNote = new Note();
        existingNote.noteId = theNoteId;
        existingNote.userId = "5bf56b9b10c7d641e6b913df";
        existingNote.firstName = "John";
        existingNote.lastName = "Doe";
        existingNote.noteText = "yada yada";
        existingNote.userId = "5bf56b9b10c7d641e6b913e8";
        existingNote.dateCreated = genericCreatedDate;
        StorageLocation.notes = new ArrayList<>();
        StorageLocation.notes.add(existingNote);

        Note noteUpdate = new Note();
        noteUpdate.noteId = theNoteId;
        noteUpdate.firstName = "Wilson";
        noteUpdate.lastName = "Smith";
        noteUpdate.noteText = "Eat your damn oatmeal";
        noteUpdate.userId = "5bf56b9b10c7d641e6b913e3";

        Note noteNew = new Note();
        noteNew.userId = "5bf56b9b10c7d641e6b913df";
        noteNew.firstName = "Jane";
        noteNew.lastName = "Doe";
        noteNew.noteText = "Yada yada";
        noteNew.dateCreated = null;

        List<Note> notes = new ArrayList<>();
        notes.add(noteUpdate);
        notes.add(noteNew);

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);

        doCallRealMethod().when(inventoryNoteUtil).addMultipleNotesToExistingList(any(), any());
        doCallRealMethod().when(inventoryNoteUtil).validateNotesAndPopulateIdAndDate(notes);
        when(inventoryNoteUtil.noteIsValid(any(Note.class))).thenCallRealMethod();
        doCallRealMethod().when(inventoryNoteUtil).addOrUpdateNote(any(), any());

        // Run the method
        try {
            spy.saveStorageLocationNotes(StorageLocation.getId(), notes);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertNotNull(StorageLocation.notes);
        assertEquals(2, StorageLocation.notes.size());

        assertEquals(StorageLocation.notes.get(0).noteId, theNoteId);
        assertEquals(StorageLocation.notes.get(0).noteText, noteUpdate.noteText);
        assertEquals(StorageLocation.notes.get(0).firstName, noteUpdate.firstName);
        assertEquals(StorageLocation.notes.get(0).lastName, noteUpdate.lastName);
        assertEquals(StorageLocation.notes.get(0).userId, noteUpdate.userId);
        assertEquals(StorageLocation.notes.get(0).dateCreated, genericCreatedDate);
        assertNotNull(StorageLocation.notes.get(0).dateModified);

        assertEquals(StorageLocation.notes.get(1).noteId, noteNew.noteId);
        assertEquals(StorageLocation.notes.get(1).noteText, noteNew.noteText);
        assertEquals(StorageLocation.notes.get(1).firstName, noteNew.firstName);
        assertEquals(StorageLocation.notes.get(1).lastName, noteNew.lastName);
        assertEquals(StorageLocation.notes.get(1).userId, noteNew.userId);
        assertNotNull(StorageLocation.notes.get(1).dateCreated);
        assertNull(StorageLocation.notes.get(1).dateModified);

        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).addMultipleNotesToExistingList(StorageLocation.notes, notes);
        verify(inventoryNoteUtil, times(1)).validateNotesAndPopulateIdAndDate(notes);
        verify(inventoryNoteUtil, times(1)).noteIsValid(noteUpdate);
        verify(inventoryNoteUtil, times(1)).noteIsValid(noteNew);
        verify(inventoryNoteUtil, times(1)).addOrUpdateNote(StorageLocation.notes, noteUpdate);
        verify(inventoryNoteUtil, times(1)).addOrUpdateNote(StorageLocation.notes, noteNew);
        verify(storageLocationDao, times(1)).update(StorageLocation);
    }

    @Test
    public void saveStorageAreaAttachmentInfoTest1() {

        // Add attachment to StorageLocation that has zero attachments
        // Set up StorageLocation, StorageLocation, and Attachments for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Attachment attachment = new Attachment();
        attachment.fileRef = new FileRef();
        attachment.fileRef.id = "5bf56b9b10c7d641e6b913ec";
        attachment.description = "Description 1";

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);

        // Run the method
        try {
            spy.saveStorageLocationAttachmentInfo(StorageLocation.getId(), attachment);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertNotNull(StorageLocation.attachments);
        assertEquals(1, StorageLocation.attachments.size());

        assertEquals(StorageLocation.attachments.get(0).description, attachment.description);
        assertEquals(StorageLocation.attachments.get(0).section, attachment.section);
        assertEquals(StorageLocation.attachments.get(0).fileRef, attachment.fileRef);

        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(storageLocationDao, times(1)).update(StorageLocation);
    }

    @Test
    public void saveStorageAreaAttachmentInfoTest2() {

        // Add attachment to StorageLocation that already has one attachment
        // Set up StorageLocation, StorageLocation, and Attachments for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Attachment existingAttachment = new Attachment();
        existingAttachment.fileRef = new FileRef();
        existingAttachment.fileRef.id = "5bf56b9b10c7d641e6b913ec";
        existingAttachment.description = "Description Existing";
        List<Attachment> existingAttachments = new ArrayList<>();
        existingAttachments.add(existingAttachment);
        StorageLocation.attachments = existingAttachments;

        Attachment newAttachment = new Attachment();
        newAttachment.fileRef = new FileRef();
        newAttachment.fileRef.id = "5bf56b9b10c7d641e6b913f5";
        newAttachment.description = "Description New";

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);

        // Run the method
        try {
            spy.saveStorageLocationAttachmentInfo(StorageLocation.getId(), newAttachment);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertNotNull(StorageLocation.attachments);
        assertEquals(2, StorageLocation.attachments.size());

        assertEquals(StorageLocation.attachments.get(0).description, existingAttachment.description);
        assertEquals(StorageLocation.attachments.get(0).section, existingAttachment.section);
        assertEquals(StorageLocation.attachments.get(0).fileRef, existingAttachment.fileRef);

        assertEquals(StorageLocation.attachments.get(1).description, newAttachment.description);
        assertEquals(StorageLocation.attachments.get(1).section, newAttachment.section);
        assertEquals(StorageLocation.attachments.get(1).fileRef, newAttachment.fileRef);

        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(storageLocationDao, times(1)).update(StorageLocation);
    }

    @Test
    public void removeStorageAreaAttachmentInfoTest1() {

        // Remove attachmentInfo from StorageLocation that has 2 attachments (leaving the one remaining)
        // Set up StorageLocation, StorageLocation, and Attachments for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Attachment attachment1 = new Attachment();
        attachment1.fileRef = new FileRef();
        attachment1.fileRef.id = "5bf56b9b10c7d641e6b913ec";
        attachment1.description = "Description 1";

        Attachment attachment2 = new Attachment();
        attachment2.fileRef = new FileRef();
        attachment2.fileRef.id = "5c06b01d2a378f5102bf602b";
        attachment2.description = "Description 2";

        List<Attachment> attachments = new ArrayList<>();
        attachments.add(attachment1);
        attachments.add(attachment2);
        StorageLocation.attachments = attachments;

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);

        // Run the method
        try {
            spy.removeStorageLocationAttachmentInfo(StorageLocation.getId(), attachment1.fileRef.id);

            // Make assertions
            assertNotNull(StorageLocation.attachments);
            assertEquals(1, StorageLocation.attachments.size());

            assertEquals(StorageLocation.attachments.get(0).description, attachment2.description);
            assertEquals(StorageLocation.attachments.get(0).section, attachment2.section);
            assertEquals(StorageLocation.attachments.get(0).fileRef, attachment2.fileRef);

            assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

            // Verify expected behavior
            verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
            verify(storageLocationDao, times(1)).update(StorageLocation);

        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }
    }

    @Test
    public void removeStorageAreaAttachmentInfoTest2() {

        // Remove attachmentInfo from StorageLocation that has only 1 attachment
        // Set up StorageLocation, StorageLocation, and Attachments for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Attachment attachment1 = new Attachment();
        attachment1.fileRef = new FileRef();
        attachment1.fileRef.id = "5bf56b9b10c7d641e6b913ec";
        attachment1.description = "Description 1";

        List<Attachment> attachments = new ArrayList<>();
        attachments.add(attachment1);
        StorageLocation.attachments = attachments;

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);

        // Run the method
        try {
            spy.removeStorageLocationAttachmentInfo(StorageLocation.getId(), attachment1.fileRef.id);

            // Make assertions---should be left with blank attachments array
            assertNotNull(StorageLocation.attachments);
            assertEquals(0, StorageLocation.attachments.size());

            assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

            // Verify expected behavior
            verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
            verify(storageLocationDao, times(1)).update(StorageLocation);

        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }
    }

    @Test
    public void removeStorageAreaAttachmentInfoTest3() {

        // Try to remove attachmentInfo from StorageLocation, but fileId is incorrect (does not exist)
        // Should throw ApplicationException
        // Set up StorageLocation, StorageLocation, and Attachments for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Attachment attachment1 = new Attachment();
        attachment1.fileRef = new FileRef();
        attachment1.fileRef.id = "5bf56b9b10c7d641e6b913e0";
        attachment1.description = "Description 1";

        List<Attachment> attachments = new ArrayList<>();
        attachments.add(attachment1);
        StorageLocation.attachments = attachments;

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);

        // Run the method
        boolean exceptionThrown = false;
        try {
            spy.removeStorageLocationAttachmentInfo(StorageLocation.getId(), "5bf56b9b10c7d641e6b913ec");

            // Make assertions---should be left with a null StorageLocation
            assertNull(StorageLocation);
        } catch (ApplicationException e) {
            exceptionThrown = true;
        }

        // Verify expected behavior
        assertTrue(exceptionThrown);
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
    }


    @Test
    public void removeStorageAreaNoteTest1() throws ApplicationException {

        // Remove Note from StorageLocation that has 2 notes
        // Set up StorageLocation, StorageLocation, and Notes for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Note note1 = new Note();
        note1.noteId = "5e9bac82-f78b-4608-b38d-cd51d3e27913";
        note1.userId = "5bf56b9b10c7d641e6b913df";
        note1.firstName = "John";
        note1.lastName = "Doe";
        note1.noteText = "Yada";

        Note note2 = new Note();
        note2.noteId = "508621ae-046b-4881-b13f-aced2b2a90e2";
        note2.userId = "5bf56b9b10c7d641e6b913df";
        note2.firstName = "Jane";
        note2.lastName = "Doe";
        note2.noteText = "Yada yada";

        StorageLocation.notes = new ArrayList<>();
        StorageLocation.notes.add(note1);
        StorageLocation.notes.add(note2);

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);
        doCallRealMethod().when(inventoryNoteUtil).removeNoteFromList(any(), any());

        // Run the method
        try {
            spy.removeStorageLocationNote(StorageLocation.getId(), note1.noteId);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertEquals(1, StorageLocation.notes.size());
        assertEquals(StorageLocation.notes.get(0).noteId, note2.noteId);
        assertEquals(StorageLocation.notes.get(0).userId, note2.userId);
        assertEquals(StorageLocation.notes.get(0).firstName, note2.firstName);
        assertEquals(StorageLocation.notes.get(0).lastName, note2.lastName);
        assertEquals(StorageLocation.notes.get(0).noteText, note2.noteText);

        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).removeNoteFromList(StorageLocation.notes, note1.noteId);
        verify(storageLocationDao, times(1)).update(StorageLocation);
    }

    @Test
    public void removeStorageAreaNoteTest2() throws ApplicationException {

        // Try to remove Note from StorageLocation but noteId is invalid
        // Should get back StorageLocation unchanged (except for audit cols for the record)
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Note note1 = new Note();
        note1.noteId = "5e9bac82-f78b-4608-b38d-cd51d3e27913";
        note1.userId = "5bf56b9b10c7d641e6b913df";
        note1.firstName = "John";
        note1.lastName = "Doe";
        note1.noteText = "Yada";

        Note note2 = new Note();
        note2.noteId = "508621ae-046b-4881-b13f-aced2b2a90e2";
        note2.userId = "5bf56b9b10c7d641e6b913df";
        note2.firstName = "Jane";
        note2.lastName = "Doe";
        note2.noteText = "Yada yada";

        StorageLocation.notes = new ArrayList<>();
        StorageLocation.notes.add(note1);
        StorageLocation.notes.add(note2);

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);
        doCallRealMethod().when(inventoryNoteUtil).removeNoteFromList(any(), any());

        // Run the method
        String bogusNoteId = "cac3c811-2110-4c09-85ae-cf457e360e93";
        try {
            spy.removeStorageLocationNote(StorageLocation.getId(), bogusNoteId);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertEquals(2, StorageLocation.notes.size());
        assertEquals(StorageLocation.notes.get(0).noteId, note1.noteId);
        assertEquals(StorageLocation.notes.get(1).noteId, note2.noteId);

        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).removeNoteFromList(StorageLocation.notes, bogusNoteId);
        verify(storageLocationDao, times(1)).update(StorageLocation);
    }

    @Test
    public void removeStorageAreaNoteTest3() throws ApplicationException {

        // Try to remove Note from StorageLocation, passing in null noteId (should throw exception)
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Note note1 = new Note();
        note1.noteId = "5e9bac82-f78b-4608-b38d-cd51d3e27913";
        note1.userId = "5bf56b9b10c7d641e6b913df";
        note1.firstName = "John";
        note1.lastName = "Doe";
        note1.noteText = "Yada";

        Note note2 = new Note();
        note2.noteId = "508621ae-046b-4881-b13f-aced2b2a90e2";
        note2.userId = "5bf56b9b10c7d641e6b913df";
        note2.firstName = "Jane";
        note2.lastName = "Doe";
        note2.noteText = "Yada yada";

        StorageLocation.notes = new ArrayList<>();
        StorageLocation.notes.add(note1);
        StorageLocation.notes.add(note2);

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        doCallRealMethod().when(inventoryNoteUtil).removeNoteFromList(any(), any());

        // Run the method
        boolean exceptionThrown = false;
        try {
            spy.removeStorageLocationNote(StorageLocation.getId(), null);
        } catch (ApplicationException e) {
            exceptionThrown = true;
        }

        assertTrue(exceptionThrown);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).removeNoteFromList(StorageLocation.notes, null);
    }

    @Test
    public void removeStorageAreaNotesTest1() throws ApplicationException {

        // Remove array of 2 Note from StorageLocation that has 2 notes
        // Set up StorageLocation, StorageLocation, and Notes for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Note note1 = new Note();
        note1.noteId = "5e9bac82-f78b-4608-b38d-cd51d3e27913";
        note1.userId = "5bf56b9b10c7d641e6b913df";
        note1.firstName = "John";
        note1.lastName = "Doe";
        note1.noteText = "Yada";

        Note note2 = new Note();
        note2.noteId = "508621ae-046b-4881-b13f-aced2b2a90e2";
        note2.userId = "5bf56b9b10c7d641e6b913df";
        note2.firstName = "Jane";
        note2.lastName = "Doe";
        note2.noteText = "Yada yada";

        StorageLocation.notes = new ArrayList<>();
        StorageLocation.notes.add(note1);
        StorageLocation.notes.add(note2);

        List<String> noteIds = new ArrayList<>();
        noteIds.add(note1.noteId);
        noteIds.add(note2.noteId);

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);
        doCallRealMethod().when(inventoryNoteUtil).removeMultipleNotesFromList(any(), any());
        doCallRealMethod().when(inventoryNoteUtil).removeNoteFromList(any(), any());

        // Run the method
        try {
            spy.removeStorageLocationNotes(StorageLocation.getId(), noteIds);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertEquals(0, StorageLocation.notes.size());
        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).removeMultipleNotesFromList(StorageLocation.notes, noteIds);
        verify(inventoryNoteUtil, times(1)).removeNoteFromList(StorageLocation.notes, note1.noteId);
        verify(inventoryNoteUtil, times(1)).removeNoteFromList(StorageLocation.notes, note2.noteId);
        verify(storageLocationDao, times(1)).update(StorageLocation);
    }

    @Test
    public void removeStorageAreaNotesTest2() throws ApplicationException {

        // Remove array of 2 Note from StorageLocation that has 3 notes
        // Set up StorageLocation, StorageLocation, and Notes for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Note note1 = new Note();
        note1.noteId = "5e9bac82-f78b-4608-b38d-cd51d3e27913";
        note1.userId = "5bf56b9b10c7d641e6b913df";
        note1.firstName = "John";
        note1.lastName = "Doe";
        note1.noteText = "Yada";

        Note note2 = new Note();
        note2.noteId = "508621ae-046b-4881-b13f-aced2b2a90e2";
        note2.userId = "5bf56b9b10c7d641e6b913df";
        note2.firstName = "Jane";
        note2.lastName = "Doe";
        note2.noteText = "Yada yada";

        Note note3 = new Note();
        note3.noteId = "f969d6ba-b652-4c55-8383-0bb4172c351e";
        note3.userId = "5bf56b9b10c7d641e6b913df";
        note3.firstName = "Jane";
        note3.lastName = "Doe";
        note3.noteText = "Yada yada yada";

        StorageLocation.notes = new ArrayList<>();
        StorageLocation.notes.add(note1);
        StorageLocation.notes.add(note2);
        StorageLocation.notes.add(note3);

        List<String> noteIds = new ArrayList<>();
        noteIds.add(note1.noteId);
        noteIds.add(note2.noteId);

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);
        doCallRealMethod().when(inventoryNoteUtil).removeMultipleNotesFromList(any(), any());
        doCallRealMethod().when(inventoryNoteUtil).removeNoteFromList(any(), any());

        // Run the method
        try {
            spy.removeStorageLocationNotes(StorageLocation.getId(), noteIds);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertEquals(1, StorageLocation.notes.size());
        assertEquals(StorageLocation.notes.get(0).noteId, note3.noteId);
        assertEquals(StorageLocation.notes.get(0).userId, note3.userId);
        assertEquals(StorageLocation.notes.get(0).firstName, note3.firstName);
        assertEquals(StorageLocation.notes.get(0).lastName, note3.lastName);
        assertEquals(StorageLocation.notes.get(0).noteText, note3.noteText);
        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).removeMultipleNotesFromList(StorageLocation.notes, noteIds);
        verify(inventoryNoteUtil, times(1)).removeNoteFromList(StorageLocation.notes, note1.noteId);
        verify(inventoryNoteUtil, times(1)).removeNoteFromList(StorageLocation.notes, note2.noteId);
        verify(storageLocationDao, times(1)).update(StorageLocation);
    }

    @Test
    public void removeStorageAreaNotesTest3() throws ApplicationException {

        // Make method call but will pass null list of noteIds, should throw ApplicationException
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Note note1 = new Note();
        note1.noteId = "5e9bac82-f78b-4608-b38d-cd51d3e27913";
        note1.userId = "5bf56b9b10c7d641e6b913df";
        note1.firstName = "John";
        note1.lastName = "Doe";
        note1.noteText = "Yada";

        Note note2 = new Note();
        note2.noteId = "508621ae-046b-4881-b13f-aced2b2a90e2";
        note2.userId = "5bf56b9b10c7d641e6b913df";
        note2.firstName = "Jane";
        note2.lastName = "Doe";
        note2.noteText = "Yada yada";

        StorageLocation.notes = new ArrayList<>();
        StorageLocation.notes.add(note1);
        StorageLocation.notes.add(note2);

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        doCallRealMethod().when(inventoryNoteUtil).removeMultipleNotesFromList(any(), any());

        // Run the method
        boolean exceptionThrown = false;
        try {
            spy.removeStorageLocationNotes(StorageLocation.getId(), null);
        } catch (ApplicationException e) {
            exceptionThrown = true;
        }

        // Make assertions
        assertTrue(exceptionThrown);
        assertEquals(2, StorageLocation.notes.size());

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).removeMultipleNotesFromList(StorageLocation.notes, null);
    }

    @Test
    public void removeStorageAreaNotesTest4() throws ApplicationException {

        // Try to remove array of 3 Notes from StorageLocation, but one of the noteIds passed in is bogus
        // Should remove the 2 valid ones
        // Set up StorageLocation, StorageLocation, and Notes for testing
        StorageLocation StorageLocation = new StorageLocation();
        StorageLocation.setId("5bf56b9b10c7d641e6b913e0");
        setStorageAreaStartingValuesForAuditFields(StorageLocation);

        Note note1 = new Note();
        note1.noteId = "5e9bac82-f78b-4608-b38d-cd51d3e27913";
        note1.userId = "5bf56b9b10c7d641e6b913df";
        note1.firstName = "John";
        note1.lastName = "Doe";
        note1.noteText = "Yada";

        Note note2 = new Note();
        note2.noteId = "508621ae-046b-4881-b13f-aced2b2a90e2";
        note2.userId = "5bf56b9b10c7d641e6b913df";
        note2.firstName = "Jane";
        note2.lastName = "Doe";
        note2.noteText = "Yada yada";

        Note note3 = new Note();
        note3.noteId = "f969d6ba-b652-4c55-8383-0bb4172c351e";
        note3.userId = "5bf56b9b10c7d641e6b913df";
        note3.firstName = "Jane";
        note3.lastName = "Doe";
        note3.noteText = "Yada yada yada";

        String bogusNoteId = "bogus";

        StorageLocation.notes = new ArrayList<>();
        StorageLocation.notes.add(note1);
        StorageLocation.notes.add(note2);
        StorageLocation.notes.add(note3);

        List<String> noteIds = new ArrayList<>();
        noteIds.add(note1.noteId);
        noteIds.add(note2.noteId);
        noteIds.add(bogusNoteId);

        // Setup mock behavior
        when(storageLocationDao.findById(anyString())).thenReturn(StorageLocation);
        when(storageLocationDao.update(StorageLocation)).thenReturn(StorageLocation);
        doCallRealMethod().when(inventoryNoteUtil).removeMultipleNotesFromList(any(), any());
        doCallRealMethod().when(inventoryNoteUtil).removeNoteFromList(any(), any());

        // Run the method
        try {
            spy.removeStorageLocationNotes(StorageLocation.getId(), noteIds);
        } catch (ApplicationException e) {
            fail(String.format("ApplicationException thrown: %s", e.getMessage()));
        }

        // Make assertions
        assertEquals(1, StorageLocation.notes.size());
        assertEquals(StorageLocation.notes.get(0).noteId, note3.noteId);
        assertEquals(StorageLocation.notes.get(0).userId, note3.userId);
        assertEquals(StorageLocation.notes.get(0).firstName, note3.firstName);
        assertEquals(StorageLocation.notes.get(0).lastName, note3.lastName);
        assertEquals(StorageLocation.notes.get(0).noteText, note3.noteText);
        assertStorageAreaAuditFieldsCorrectAfterUpdate(StorageLocation);

        // Verify expected behavior
        verify(storageLocationDao, times(1)).findById(StorageLocation.getId());
        verify(inventoryNoteUtil, times(1)).removeMultipleNotesFromList(StorageLocation.notes, noteIds);
        verify(inventoryNoteUtil, times(1)).removeNoteFromList(StorageLocation.notes, note1.noteId);
        verify(inventoryNoteUtil, times(1)).removeNoteFromList(StorageLocation.notes, note2.noteId);
        verify(inventoryNoteUtil, times(1)).removeNoteFromList(StorageLocation.notes, bogusNoteId);

        verify(storageLocationDao, times(1)).update(StorageLocation);
    }



}
