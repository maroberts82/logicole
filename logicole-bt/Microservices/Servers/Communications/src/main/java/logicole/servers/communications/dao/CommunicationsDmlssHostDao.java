package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.common.datamodels.communications.transmitproperty.DmlssHostRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class CommunicationsDmlssHostDao extends BaseCommunicationsDao<CommunicationsDmlssHost> {

    private static final String COLLECTION_NAME = "CommunicationsDmlssHost";
    private static final String DMLSS_HOST_REF = "dmlssHostRef";
    private static final String DMLSS_HOST_REF_ID = "dmlssHostRef.id";
    private static final String NODE_REF = "dmlssHostRef.organizationRef";
    private static final String NODE_REF_ID = "dmlssHostRef.organizationRef.id";
    private static final String DMLSS_HOST_REF_DODAAC = "dmlssHostRef.dodaac";

    public CommunicationsDmlssHostDao() {
        super(CommunicationsDmlssHost.class, COLLECTION_NAME);
    }

    public List<CommunicationsDmlssHost> findActiveHosts() {
        Query<CommunicationsDmlssHost> query = getQuery();
        query.and(
            query.criteria(DMLSS_HOST_REF_ID).exists(),
            query.criteria(DMLSS_HOST_REF_ID).notEqual(null)
        );
        return query.asList();
    }

    public CommunicationsDmlssHost getHostByDodaac(String dodaac) {
        Query<CommunicationsDmlssHost> query = getQuery();
        query.field(DMLSS_HOST_REF_DODAAC).equal(dodaac);
        return query.get();
    }

    public CommunicationsDmlssHost saveHost(CommunicationsDmlssHost host) {
        CommunicationsDmlssHost savedHost;

        if (StringUtil.isBlankOrNull(host.getId())) {
            savedHost = insert(host);
        } else {
            savedHost = update(host);
        }

        return savedHost;
    }

    public CommunicationsDmlssHost getHostById(String id) {
        Query<CommunicationsDmlssHost> query = getQuery();
        query.field(DMLSS_HOST_REF_ID).equal(id);
        return query.get();
    }

    public List<CommunicationsDmlssHost> getHostsByOrgId(String orgId) {
        Query<CommunicationsDmlssHost> query = getQuery();
        query.field(NODE_REF_ID).equal(orgId);
        return query.asList();
    }

    public void updateCommunicationsDmlssHostRef(DmlssHostRef dmlssHostRef) {
        Query<CommunicationsDmlssHost> communicationsDmlssHostQuery = getQuery();
        communicationsDmlssHostQuery.criteria(DMLSS_HOST_REF_ID).equal(dmlssHostRef.id);

        UpdateOperations<CommunicationsDmlssHost> refOps = getDatabaseOperation();
        refOps.set(DMLSS_HOST_REF, dmlssHostRef);

        update(communicationsDmlssHostQuery, refOps);
    }

    public void updateCommunicationsDmlssHostRefNodeRef(OrganizationRef organizationRef) {
        Query<CommunicationsDmlssHost> communicationsDmlssHostQuery = getQuery();
        communicationsDmlssHostQuery.criteria(NODE_REF_ID).equal(organizationRef.id);

        UpdateOperations<CommunicationsDmlssHost> refOps = getDatabaseOperation();
        refOps.set(NODE_REF, organizationRef);

        update(communicationsDmlssHostQuery, refOps);
    }

}
