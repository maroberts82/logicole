package logicole.servers.communications.business;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.common.datamodels.communications.transmitproperty.DmlssHostRef;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.servers.communications.dao.CommunicationsDmlssHostDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class CommunicationsDmlssHostManagerTest {
    @Mock
    private CommunicationsDmlssHostDao communicationsDmlssHostDao;

    @InjectMocks
    private CommunicationsDmlssHostManager mgr;

    @Test
    public void getCommsDmlssHostByDodaacTest() {
        CommunicationsDmlssHost host = new CommunicationsDmlssHost();
        String dodaac = "W33DME";

        when(communicationsDmlssHostDao.getHostByDodaac(dodaac)).thenReturn(host);
        host = mgr.getCommsDmlssHostByDodaac(dodaac);

        Assert.assertNotNull(host);
    }

    @Test
    public void findActiveHostsTest() {
        List<CommunicationsDmlssHost> hosts = new ArrayList<>();
        hosts.add(new CommunicationsDmlssHost());
        when(communicationsDmlssHostDao.findActiveHosts()).thenReturn(hosts);
        hosts = mgr.findActiveHosts();

        Assert.assertTrue(hosts.size() == 1);
    }

    @Test
    public void saveHostTest() {
        CommunicationsDmlssHost host = new CommunicationsDmlssHost();
        when(communicationsDmlssHostDao.saveHost(host)).thenReturn(host);
        host = mgr.saveHost(host);

        Assert.assertNotNull(host);
    }

    @Test
    public void getCommsHostFromDmlssHostTest() {
        DmlssHost dmlssHost = new DmlssHost();
        dmlssHost.dodaac = "XXXX";
        dmlssHost.hostname = "hostName";
        dmlssHost.ip = "000.000.000.000";
        dmlssHost.nodeRef = new OrganizationRef();
        dmlssHost.setId("59079746b24118332e70e496");
        CommunicationsDmlssHost host = new CommunicationsDmlssHost();
        host.dmlssHostRef = new DmlssHostRef();

        when(mgr.getCommsDmlssHostByDodaac(dmlssHost.dodaac)).thenReturn(host);
        host = mgr.getCommsHostFromDmlssHost(dmlssHost);

        Assert.assertTrue(host.dmlssHostRef.hostname.equalsIgnoreCase("hostname"));
        Assert.assertTrue(host.dmlssHostRef.getId().equalsIgnoreCase("59079746b24118332e70e496"));
    }

    @Test
    public void getCommsDmlssHostByIdTest() {
        CommunicationsDmlssHost host = new CommunicationsDmlssHost();

        when(communicationsDmlssHostDao.getHostById(anyString())).thenReturn(host);
        host = mgr.getCommsDmlssHostById(anyString());

        Assert.assertNotNull(host);
    }

    @Test
    public void getCommsDmlssHostsByOrgIdTest() {
        List<CommunicationsDmlssHost> hosts = new ArrayList<>();
        hosts.add(new CommunicationsDmlssHost());

        when(communicationsDmlssHostDao.getHostsByOrgId(anyString())).thenReturn(hosts);
        hosts = mgr.getCommsDmlssHostsByOrgId(anyString());

        Assert.assertTrue(hosts.size() == 1);
    }
}
