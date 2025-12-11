package logicole.servers.user.business.permission;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.user.*;
import logicole.servers.user.business.EndpointManager;
import logicole.servers.user.dao.EndpointDao;
import org.bson.types.ObjectId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class EndpointTest {

    private static final String BUSINESS_METHOD = "businessMethod";

    @Mock
    private EndpointDao endpointDao;

    @InjectMocks
    private EndpointManager endpointManager;

    @Test
    public void testEndpoints() {
        // List<Endpoint> returnedEndpoints = permissionManager.getAllEndpoints();

        List<Endpoint> endpoints = new ArrayList<>();
        when(endpointDao.findAll()).thenReturn(endpoints);
        List<Endpoint> returnedNotCached = endpointManager.getAllEndpointsNotCached();
        verify(endpointDao, times(1)).findAll();

        List<Endpoint> endpointsByBusMethod = new ArrayList<>();
        when(endpointDao.findByName(BUSINESS_METHOD)).thenReturn(endpointsByBusMethod);

        // the list is empty, false should be returned
        boolean found = endpointManager.doesEndpointExistByBusinessMethod(BUSINESS_METHOD);
        assertEquals(false, found);

        Endpoint endpoint = new Endpoint();
        endpoint.businessMethod = BUSINESS_METHOD;
        endpointsByBusMethod.add(endpoint);

        // the list now contains what we're looking for, the result should be true
        found = false;
        found = endpointManager.doesEndpointExistByBusinessMethod(BUSINESS_METHOD);
        assertEquals(true, found);
    }

    @Test
    public void crudEndpointsTest() {
        String id = ObjectId.get().toHexString();
        Endpoint endpoint = new Endpoint();
        endpoint.setId(id);

        EndpointRef endpointRef = new EndpointRef();
        endpointRef.id = id;

        List<EndpointRef> endpointRefs = new ArrayList<>();
        endpointRefs.add(endpointRef);

        Permission permission = new Permission();
        permission.endpointRefs = endpointRefs;

        List<Permission> endpointIds = new ArrayList<>();
        endpointIds.add(permission);

        Boolean isDeleted = endpointManager.deleteEndpoint(id);

        verify(endpointDao, times(1)).deleteById(id);
        assertTrue(isDeleted);
    }
}
