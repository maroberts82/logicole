package logicole.servers.communications.business.electronichealthrecords;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.communications.ehr.EhrEndpoint;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.ehr.EEhrRequestType;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.dao.EhrEndpointDao;
import logicole.servers.communications.dao.EhrRequestQueueDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class EhrEndpointManagerTest {
    @Mock
    private EhrEndpointDao ehrEndpointDao;
    @Mock
    private EhrRequestQueueDao ehrRequestQueueDao;
    @Mock
    private EhrRequestQueueManager ehrRequestQueueManager;
    @Mock
    private JSONUtil jsonUtil;

    @InjectMocks
    private EhrEndpointManager mgr;

    @Test
    public void getEndpointByIdTest() {
        String id = "123";
        EhrEndpoint ep = new EhrEndpoint();

        when(ehrEndpointDao.getEndpointById(id)).thenReturn(ep);
        ep = mgr.getEndpointById(id);

        Assert.assertNotNull(ep);
    }

    @Test
    public void getEhrEndpointsTest() {
        List<EhrEndpoint> epList = new ArrayList<>();
        epList.add(new EhrEndpoint());

        when(ehrEndpointDao.getEhrEndpoints()).thenReturn(epList);

        epList = mgr.getEhrEndpoints();

        Assert.assertNotNull(epList);
    }

    @Test
    public void getActiveEndpointTest() {
        List<EhrEndpoint> epList = new ArrayList<>();
        epList.add(new EhrEndpoint());

        when(mgr.getEhrEndpoints()).thenReturn(epList);
        EhrEndpoint ehrEndpoint = mgr.getEhrEndpoint();

        Assert.assertNotNull(ehrEndpoint);
    }

    @Test
    public void checkDmlssConnectivityFalseTest() {
        List<String> dodaacs = new ArrayList<>();
        dodaacs.add("W33DME");
        EhrRequestResponse response = new EhrRequestResponse();
        when(ehrRequestQueueDao.isRequestTypeQueued(EEhrRequestType.CHECK_DMLSS_CONNECTIVITY)).thenReturn(false);

        response = mgr.checkDmlssConnectivity(dodaacs);

        Assert.assertTrue(response.notes.equalsIgnoreCase("A New Check Connectivity Request was queued for processing."));
    }

    @Test
    public void checkDmlssConnectivityTrueTest() {
        List<String> dodaacs = new ArrayList<>();
        dodaacs.add("W33DME");
        EhrRequestResponse response = new EhrRequestResponse();
        when(ehrRequestQueueDao.isRequestTypeQueued(EEhrRequestType.CHECK_DMLSS_CONNECTIVITY)).thenReturn(true);

        response = mgr.checkDmlssConnectivity(dodaacs);

        Assert.assertTrue(response.notes.equalsIgnoreCase("A Check Connectivity Request is already being processed."));
    }

    @Test
    public void saveEhrEndpointTest() {
        EhrEndpoint ehrEndpoint = new EhrEndpoint();

        when(ehrEndpointDao.saveEhrEndpoint(any())).thenReturn(ehrEndpoint);
        ehrEndpoint = mgr.saveEhrEndpoint(ehrEndpoint);

        Assert.assertTrue(ehrEndpoint != null);
    }

    @Test
    public void updateEhrEndpointTest() {
        EhrEndpoint ehrEndpoint = new EhrEndpoint();
        ehrEndpoint.setId("5d52b87804b1b32e487bb8f7");

        when(ehrEndpointDao.saveEhrEndpoint(any())).thenReturn(ehrEndpoint);
        ehrEndpoint = mgr.saveEhrEndpoint(ehrEndpoint);

        Assert.assertTrue(ehrEndpoint != null);
    }
}
