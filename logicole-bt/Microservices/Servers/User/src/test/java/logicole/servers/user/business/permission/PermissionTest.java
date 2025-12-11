package logicole.servers.user.business.permission;

import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.Element;
import logicole.common.datamodels.user.Endpoint;
import logicole.common.datamodels.user.EndpointRef;
import logicole.common.datamodels.user.Permission;
import logicole.common.datamodels.user.State;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.exception.ObjectNotFoundException;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.TestCase.assertNotNull;
import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PermissionTest extends BasePermissionTest {

    @Test
    public void getPermissions() {
        List<Permission> returnedFunctionalAreas = permissionManager.getFullPermissions();
        verify(permissionDao, times(1)).findAll();
    }

    @Test
    public void getPermissionById() {
        Permission permission = new Permission();
        permission.endpointRefs = new ArrayList<>();
        EndpointRef endpointRef = new EndpointRef();
        String id = ObjectId.get().toHexString();
        endpointRef.id = id;
        endpointRef.name = "name";
        permission.endpointRefs.add(endpointRef);
        when(permissionDao.findById(id)).thenReturn(permission);

        Permission permissionReturned = permissionManager.getPermissionById(id);

        verify(permissionDao, times(1)).findById(id);
    }

    @Test
    public void getPermNames() {

        // empty element
        List<Element> elements = new ArrayList<>();
        List<String> permNamesByElement = new ArrayList<>();
        when(elementDao.findByName("elementName")).thenReturn(elements);

        List<String> returnedPermNamesByElement = permissionManager.getPermissionNamesByElement("elementName");
        verify(elementDao, times(1)).findByName("elementName");
        assertNotNull(elementDao);
        assertEquals(0, returnedPermNamesByElement.size());

        // contains names by elements
        Element elementDo = new Element();
        elementDo.setId("59723d10c657cd24542a5b5b");
        elements.add(elementDo);
        List<Permission > permissionsByElement = new ArrayList<>();
        Permission  permElement = new Permission ();
        permElement.name = "perm1";
        permissionsByElement.add(permElement);
        when(permissionDao.findByElementId("59723d10c657cd24542a5b5b")).thenReturn(permissionsByElement);

        returnedPermNamesByElement = permissionManager.getPermissionNamesByElement("elementName");
        verify(elementDao, times(2)).findByName("elementName");
        verify(permissionDao, times(1)).findByElementId("59723d10c657cd24542a5b5b");
        assertNotNull(elementDao);
        assertEquals(1, returnedPermNamesByElement.size());

        // empty element
        List<Endpoint> endpoints = new ArrayList<>();
        List<String> permNamesByEndpoint = new ArrayList<>();
        when(endpointDao.findByName("endpointName")).thenReturn(endpoints);

        List<String> returnedPermNamesByEndpoint = permissionManager.getPermissionNamesByEndpoint("endpointName");
        verify(endpointDao, times(1)).findByName("endpointName");
        assertNotNull(endpointDao);
        assertEquals(0, returnedPermNamesByEndpoint.size());

        // contains names by endpoint
        Endpoint endpointDo = new Endpoint();
        endpointDo.setId("59723d10c657cd24542a5b5b");
        endpoints.add(endpointDo);
        List<Permission > permissionsByEndpoint = new ArrayList<>();
        Permission  permEndpoint = new Permission ();
        permEndpoint.name = "perm1";
        permissionsByEndpoint.add(permEndpoint);
        when(permissionDao.findByEndpointId("59723d10c657cd24542a5b5b")).thenReturn(permissionsByEndpoint);

        returnedPermNamesByEndpoint = permissionManager.getPermissionNamesByEndpoint("endpointName");
        verify(endpointDao, times(2)).findByName("endpointName");
        verify(permissionDao, times(1)).findByEndpointId("59723d10c657cd24542a5b5b");
        assertNotNull(endpointDao);
        assertEquals(1, returnedPermNamesByEndpoint.size());

        // get permission by state

        // empty state
        List<State> states = new ArrayList<>();
        List<String> permNamesByState = new ArrayList<>();
        when(stateDao.findByName("stateName")).thenReturn(states);

        List<String> returnedPermNamesByState = permissionManager.getPermissionNamesByState("stateName");
        verify(stateDao, times(1)).findByName("stateName");
        assertNotNull(stateDao);
        assertEquals(0, returnedPermNamesByState.size());

        // contains names by state
        State stateDo = new State();
        stateDo.setId("59723d10c657cd24542a5b5b");
        states.add(stateDo);
        List<Permission > permissionsByState = new ArrayList<>();
        Permission  permState = new Permission ();
        permState.name = "perm1";
        permissionsByState.add(permState);
        when(permissionDao.findByStateId("59723d10c657cd24542a5b5b")).thenReturn(permissionsByState);

        returnedPermNamesByState = permissionManager.getPermissionNamesByState("stateName");
        verify(stateDao, times(2)).findByName("stateName");
        verify(permissionDao, times(1)).findByStateId("59723d10c657cd24542a5b5b");
        assertNotNull(stateDao);
        assertEquals(1, returnedPermNamesByState.size());
    }

    @Test
    public void crudPermissionTest() throws ObjectNotFoundException {

        // create permission
        Permission permission = new Permission();
        Permission  permissionCreate = new Permission ();
        permissionCreate.setId("59723d10c657cd24542a5b5b");
        Permission  persistedCreateDO = new Permission ();
        persistedCreateDO.setId("59723d10c657cd24542a5b5b");
//        when(permissionDao.insert(permissionCreate)).thenReturn(permissionCreate);
        // when(permissionDao.findById("59723d10c657cd24542a5b5b")).thenReturn(persistedCreateDO);
        doReturn("Doe, John").when(permissionManager).getFullName();

        Permission returnedCreatedPermission = permissionManager.createPermission(permission);
        verify(permissionDao, times(1)).insert(permission);

        // save permission
        Permission  persistedPermission = new Permission ();
        Permission permissionFullSave = new Permission();
        permissionFullSave.setId( "59723d10c657cd24542a5b5b");
        permissionFullSave.description = "description";
        permissionFullSave.name = "name";
        permissionFullSave.functionalArea = "functionalArea";
    //    when(permissionDao.findById("59723d10c657cd24542a5b5b")).thenReturn(persistedPermission);
//        verify(permissionDao, times(1)).update(persistedPermission);

        // save permission endpoints
        Permission  permissionSaveEndpoints = new Permission ();
        permissionSaveEndpoints.setId("59723d10c657cd24542a5b5b");
        Permission  persistedPermissionSaveEndpoints = new Permission ();
        Permission permissionFullSaveEndpoints = new Permission();
        permissionFullSaveEndpoints.setId("59723d10c657cd24542a5b5b");
        // when(permissionDao.findById("59723d10c657cd24542a5b5b")).thenReturn(persistedPermissionSaveEndpoints);

        // save permission elements
        Permission  permissionSaveElements = new Permission ();
        permissionSaveElements.setId("59723d10c657cd24542a5b5b");
        Permission  persistedPermissionSaveElements = new Permission ();
        Permission permissionFullSaveElements = new Permission();
       // when(permissionDao.findById("59723d10c657cd24542a5b5b")).thenReturn(persistedPermissionSaveElements);

        // save permission states
        Permission  permissionSaveStates = new Permission ();
        permissionSaveStates.setId("59723d10c657cd24542a5b5b");
        Permission  persistedPermissionSaveStates = new Permission ();
        Permission permissionFullSaveStates = new Permission();
    //    when(permissionDao.findById("59723d10c657cd24542a5b5b")).thenReturn(persistedPermissionSaveStates);

        // delete permission
        Permission permissionToDelete = new Permission();
        permissionToDelete.setId("59723d10c657cd24542a5b5b");

        when(permissionDao.findById(permissionToDelete.getId())).thenReturn(permissionToDelete);

        Boolean isDeleted = permissionManager.deletePermission(permissionToDelete.getId());
        verify(permissionDao, times(1)).findById(permissionToDelete.getId());
        verify(permissionDao, times(1)).delete(permissionToDelete);
        assertTrue(isDeleted);

        permissionManager.setBaseDao();
    }

//    @Test(expected = ObjectNotFoundException.class)
//    public void savePermissionTextException() throws ObjectNotFoundException {
//        Permission permissionFullSave = new Permission();
//        permissionFullSave.id = "59723d10c657cd24542a5b5b";
//        // verify(permissionManager, times(1)).savePermission(permissionFullSave);
//    }

    @Test
    public void savePermissionEndpointsTest() throws ObjectNotFoundException {
        Permission permissionToSave = new Permission();
        permissionToSave.setId("59723d10c657cd24542a5b5b");
        permissionToSave.stateRefs = new ArrayList<>();

        Permission permissionFullSaveEndpoints = new Permission();
        permissionFullSaveEndpoints.setId("59723d10c657cd24542a5b5b");

        when(permissionDao.findById(permissionFullSaveEndpoints.getId())).thenReturn(permissionFullSaveEndpoints);
        getCurrentUser();

        permissionManager.savePermissionEndpoints(permissionToSave);
        verify(permissionDao, times(1)).update(permissionFullSaveEndpoints);
    }

    @Test(expected = ObjectNotFoundException.class)
    public void savePermissionEndpointsTestException() throws ObjectNotFoundException {
        Permission permissionFullSaveEndpoints = new Permission();
        permissionFullSaveEndpoints.setId(ObjectId.get().toHexString());
        permissionManager.savePermissionEndpoints(permissionFullSaveEndpoints);
    }

    @Test
    public void createEndpointTest() {
        Endpoint endpointCreate = new Endpoint();
        endpointCreate.businessMethod = "businessMethod";
        List<Endpoint> allEndpoints = new ArrayList<>();
        allEndpoints.add(endpointCreate);
        when(endpointDao.findByName("businessMethod")).thenReturn(allEndpoints);
        permissionManager.createEndpoint(endpointCreate);
        verify(endpointDao, times(1)).insert(endpointCreate);
        verify(endpointDao, times(1)).findByName("businessMethod");
    }

    @Test
    public void saveEndpointTest() {
        Endpoint endpointToSave = new Endpoint();
        endpointToSave.businessMethod = "businessMethod";
        endpointToSave.logMessage = "logMessage";
        endpointToSave.userMessage = "userMessage";
        Endpoint persistedEndpoint = new Endpoint();

        when(endpointDao.findById(endpointToSave.getId())).thenReturn(persistedEndpoint);
        when(endpointDao.update(persistedEndpoint)).thenReturn(persistedEndpoint);

        persistedEndpoint = permissionManager.saveEndpoint(endpointToSave);
        verify(endpointDao, times(1)).update(persistedEndpoint);
        Assert.assertEquals(persistedEndpoint.businessMethod, "businessMethod");
        Assert.assertEquals(persistedEndpoint.logMessage, "logMessage");
        Assert.assertEquals(persistedEndpoint.userMessage, "userMessage");
    }

    @Test
    public void testEndpointFeatureFlagApis() {
        List<Endpoint> endpoints = new ArrayList<>();

        Endpoint endpointToCreate = new Endpoint();
        endpointToCreate.setId("59723d10c657cd24542a5b5b");

     
        // test addEndpointFeatureFlag
        when(endpointDao.update(endpointToCreate)).thenReturn(endpointToCreate);
        endpointToCreate = endpointDao.update(endpointToCreate);
        verify(endpointDao, times(1)).update(endpointToCreate);

        // test removeEndpointFeatureFlag
        Endpoint persistedEndpoint = new Endpoint();
        persistedEndpoint.setId("59723d10c657cd24542a5b5b");
        when(endpointDao.findById(persistedEndpoint.getId())).thenReturn(persistedEndpoint);
        persistedEndpoint = endpointDao.findById(persistedEndpoint.getId());
        verify(endpointDao, times(1)).findById(persistedEndpoint.getId());
    }

    @Test   
    public void savePermissionStatesTest() throws ObjectNotFoundException {
        Permission permissionToSave = new Permission();
        permissionToSave.setId("59723d10c657cd24542a5b5b");
        permissionToSave.stateRefs = new ArrayList<>();

        Permission permissionFullSaveStates = new Permission();
        permissionFullSaveStates.setId("59723d10c657cd24542a5b5b");

        when(permissionDao.findById(permissionFullSaveStates.getId())).thenReturn(permissionFullSaveStates);
        getCurrentUser();

        permissionManager.savePermissionStates(permissionToSave);
        verify(permissionDao, times(1)).update(permissionFullSaveStates);
    }

    @Test(expected = ObjectNotFoundException.class)
    public void savePermissionStatesTestException() throws ObjectNotFoundException {
        Permission permissionFullSaveStates = new Permission();
        permissionFullSaveStates.setId(ObjectId.get().toHexString());
        permissionManager.savePermissionStates(permissionFullSaveStates);
    }

    @Test
    public void savePermissionTest() throws ObjectNotFoundException {
        Permission permissionToSave = new Permission();
        permissionToSave.setId("59723d10c657cd24542a5b5b");
        permissionToSave.stateRefs = new ArrayList<>();

        Permission permissionFullSave = new Permission();
        permissionFullSave.setId("59723d10c657cd24542a5b5b");

        when(permissionDao.findById(permissionFullSave.getId())).thenReturn(permissionFullSave);
        getCurrentUser();

        permissionManager.savePermission(permissionToSave);
        verify(permissionDao, times(1)).update(permissionFullSave);
    }

    @Test(expected = ObjectNotFoundException.class)
    public void savePermissionTestException() throws ObjectNotFoundException {
        Permission permissionFullSave = new Permission();
        permissionFullSave.setId(ObjectId.get().toHexString());
        permissionManager.savePermission(permissionFullSave);
    }

    @Test
    public void savePermissionElementsTest() throws ObjectNotFoundException {
        Permission permissionToSave = new Permission();
        permissionToSave.setId("59723d10c657cd24542a5b5b");
        permissionToSave.stateRefs = new ArrayList<>();

        Permission permissionFullSaveElements = new Permission();
        permissionFullSaveElements.setId("59723d10c657cd24542a5b5b");

        when(permissionDao.findById(permissionFullSaveElements.getId())).thenReturn(permissionFullSaveElements);
        getCurrentUser();

        permissionManager.savePermissionElements(permissionToSave);
        verify(permissionDao, times(1)).update(permissionFullSaveElements);
    }

    @Test(expected = ObjectNotFoundException.class)
    public void savePermissionElementsTestException() throws ObjectNotFoundException {
        Permission permissionFullSaveElements = new Permission();
        permissionFullSaveElements.setId(ObjectId.get().toHexString());
        permissionManager.savePermissionElements(permissionFullSaveElements);
    }

    @Test
    public void getAllElementsTest() {
        List<Element> allElements = new ArrayList<>();
        when(elementDao.findAll()).thenReturn(allElements);
        permissionManager.getAllElements();
        verify(elementDao, times(1)).findAll();
    }

    @Test
    public void saveElementTest() {
        Element elementToSave = new Element();
        elementToSave.name = "elementName";
        elementToSave.functionalArea = "functionalArea";
        Element persistedElement = new Element();

        when(elementDao.findById(elementToSave.getId())).thenReturn(persistedElement);
        when(elementDao.update(persistedElement)).thenReturn(persistedElement);

        persistedElement = permissionManager.saveElement(elementToSave);
        verify(elementDao, times(1)).update(persistedElement);
        Assert.assertEquals(persistedElement.name, "elementName");
        Assert.assertEquals(persistedElement.functionalArea, "functionalArea");
    }

    @Test
    public void createElementTest() {
        Element elementToCreate = new Element();

        when(elementDao.insert(elementToCreate)).thenReturn(elementToCreate);

        elementToCreate = permissionManager.createElement(elementToCreate);
        verify(elementDao, times(1)).insert(elementToCreate);
    }

    @Test
    public void testElementFeatureFlagApis() {
        List<Element> elements = new ArrayList<>();

        Element elementToCreate = new Element();
        elementToCreate.setId("59723d10c657cd24542a5b5b");
      
        // test addElementFeatureFlag
        when(elementDao.update(elementToCreate)).thenReturn(elementToCreate);
        elementToCreate = elementDao.update(elementToCreate);
        verify(elementDao, times(1)).update(elementToCreate);

        // test removeElementFeatureFlag
        Element persistedElement = new Element();
        persistedElement.setId("59723d10c657cd24542a5b5b");
        when(elementDao.findById(persistedElement.getId())).thenReturn(persistedElement);
        persistedElement = elementDao.findById(persistedElement.getId());
        verify(elementDao, times(1)).findById(persistedElement.getId());
    }

    @Test
    public void createStateTest() {
        State stateCreate = new State();
        stateCreate.name = "stateCreate";
        stateCreate.setId("59723d10c657cd24542a5b5b");
        List<State> persistedStates = new ArrayList<>();
        persistedStates.add(stateCreate);
        permissionManager.createState(stateCreate);
        verify(stateDao, times(1)).insert(stateCreate);
    }

    @Test
    public void saveStateTest() {
        State stateToSave = new State();
        stateToSave.setId("59723d10c657cd24542a5b5b");
        stateToSave.name = "stateToSave";
        stateToSave.functionalArea = "functionalArea";
        State persistedState = new State();

        when(stateDao.findById(stateToSave.getId())).thenReturn(persistedState);
        when(stateDao.update(persistedState)).thenReturn(persistedState);

        persistedState = permissionManager.saveState(stateToSave);
        verify(stateDao, times(1)).update(persistedState);
        Assert.assertEquals(persistedState.name, "stateToSave");
        Assert.assertEquals(persistedState.functionalArea, "functionalArea");
    }

    @Test
    public void testStateFeatureFlagApis() {
        List<State> states = new ArrayList<>();

        State stateToCreate = new State();
        stateToCreate.setId("59723d10c657cd24542a5b5b");

  
        // test addStateFeatureFlag
        when(stateDao.update(stateToCreate)).thenReturn(stateToCreate);
        stateToCreate = stateDao.update(stateToCreate);
        verify(stateDao, times(1)).update(stateToCreate);

        // test removeStateFeatureFlag
        State persistedState = new State();
        when(stateDao.findById(stateToCreate.getId())).thenReturn(persistedState);
        persistedState = stateDao.findById("59723d10c657cd24542a5b5b");
        verify(stateDao, times(1)).findById("59723d10c657cd24542a5b5b");
    }

    @Test
    public void testGetPermissionApis() {
        Permission permission = new Permission();
        Permission foundPermission = new Permission();
        permission.setId("59723d10c657cd24542a5b5b");

        when(permissionDao.findById(permission.getId())).thenReturn(foundPermission);
        permissionManager.getPermission(permission.getId());
        verify(permissionDao, times(1)).findById(permission.getId());

        List<Permission> permissionsForState = new ArrayList<>();
        when(permissionDao.findByStateId(permission.getId())).thenReturn(permissionsForState);
        permissionManager.getPermissionsForState(permission.getId());
        verify(permissionDao, times(1)).findByStateId(permission.getId());

        List<Permission> permissionsForElement = new ArrayList<>();
        when(permissionDao.findByElementId(permission.getId())).thenReturn(permissionsForElement);
        permissionManager.getPermissionsForElement(permission.getId());
        verify(permissionDao, times(1)).findByElementId(permission.getId());

        List<Permission> permissionsForEndpoint = new ArrayList<>();
        when(permissionDao.findByEndpointId(permission.getId())).thenReturn(permissionsForEndpoint);
        permissionManager.getPermissionsForEndpoint(permission.getId());
        verify(permissionDao, times(1)).findByEndpointId(permission.getId());
    }

    private void getCurrentUser() {
        String pkiDn = "pkiDn";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        currentUserBtRef.pkiDn = pkiDn;
        UserProfile foundUserProfile = new UserProfile();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

    }

    @Test
    public void getAllPermissionsEmptyTest() {
        roleManager.getAllPermissions();
        verify(permissionDao, times(1)).findAll();
    }

    @Test
    public void getAllPermissionsTest() {
        List<Permission> permissions = new ArrayList<>();
        Permission perm1 = new Permission();
        perm1.functionalArea = "functionalArea1";
        Permission perm2 = new Permission();
        perm2.functionalArea = "functionalArea2";
        Permission perm3 = new Permission();
        perm3.functionalArea = "functionalArea1";
        permissions.add(perm1);
        permissions.add(perm2);
        permissions.add(perm3);
        when(permissionDao.findAll()).thenReturn(permissions);

        roleManager.getAllPermissions();
        verify(permissionDao, times(1)).findAll();
    }
}
