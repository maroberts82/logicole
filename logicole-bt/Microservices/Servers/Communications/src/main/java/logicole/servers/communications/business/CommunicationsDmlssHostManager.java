package logicole.servers.communications.business;

import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.common.datamodels.communications.transmitproperty.DmlssHostRef;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.CommunicationsDmlssHostDao;

import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class CommunicationsDmlssHostManager extends BaseManager {
    @Inject
    private CommunicationsDmlssHostDao communicationsDmlssHostDao;

    public CommunicationsDmlssHost getCommsDmlssHostByDodaac(String dodaac) {
        return communicationsDmlssHostDao.getHostByDodaac(dodaac);
    }

    public List<CommunicationsDmlssHost> findActiveHosts() {
        return communicationsDmlssHostDao.findActiveHosts();
    }

    public CommunicationsDmlssHost saveHost(CommunicationsDmlssHost host) {
        return communicationsDmlssHostDao.saveHost(host);
    }

    public void deleteHost(CommunicationsDmlssHost host) {
        communicationsDmlssHostDao.delete(host);
    }


    public CommunicationsDmlssHost getCommsHostFromDmlssHost(DmlssHost dmlssHost) {
        CommunicationsDmlssHost host = getCommsDmlssHostByDodaac(dmlssHost.dodaac);

        if (host == null) {
            host = new CommunicationsDmlssHost();
            host.dmlssHostRef = new DmlssHostRef();
        }

        host.dmlssHostRef.hostname = dmlssHost.hostname;
        host.dmlssHostRef.dodaac = dmlssHost.dodaac;
        host.dmlssHostRef.ip = dmlssHost.ip;
        host.dmlssHostRef.organizationRef = dmlssHost.nodeRef;
        host.dmlssHostRef.id = dmlssHost.getId();

        return host;
    }

    public CommunicationsDmlssHost getCommsDmlssHostById(String id) {
        return communicationsDmlssHostDao.getHostById(id);
    }

    public List<CommunicationsDmlssHost> getCommsDmlssHostsByOrgId(String orgId) {
        return communicationsDmlssHostDao.getHostsByOrgId(orgId);
    }

    public void updateCommunicationsDmlssHostRef(DmlssHostRef dmlssHostRef) {
        communicationsDmlssHostDao.updateCommunicationsDmlssHostRef(dmlssHostRef);
    }

    public void updateCommunicationsDmlssHostRefNodeRef(OrganizationRef nodeRef) {
        communicationsDmlssHostDao.updateCommunicationsDmlssHostRefNodeRef(nodeRef);
    }
}
