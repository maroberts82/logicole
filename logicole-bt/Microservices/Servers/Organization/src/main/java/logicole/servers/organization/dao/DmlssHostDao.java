package logicole.servers.organization.dao;

import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.common.datamodels.communications.transmitproperty.DmlssHostRef;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class DmlssHostDao extends BaseOrganizationDao<DmlssHost> {

    private static final String COLLECTION_NAME = "DmlssHost";
    private static final String NODE_REF = "nodeRef";
    private static final String NODE_REF_ID = NODE_REF + ".id";
    private static final String DODAAC = "dodaac";

    public DmlssHostDao() {
        super(DmlssHost.class, COLLECTION_NAME, DmlssHostRef.class, true);
    }

    public List<DmlssHost> findActiveHosts() {
        Query<DmlssHost> query = getQuery();

        query.and(
                query.criteria("ip").exists(),
                query.criteria("ip").notEqual(null)
        );

        return query.asList();
    }

    public DmlssHost getHostByDodaac(String dodaac) {
        Query<DmlssHost> query = getQuery();
        query.field("dodaac").equal(dodaac);

        return query.get();
    }

    public void updateHostInfo(DmlssHost dmlssHost) {
        Query<DmlssHost> query = this.getQuery();
        query.criteria("_id").equal(dmlssHost._id);
        UpdateOperations<DmlssHost> ops = this.getDatabaseOperation();

        ops.set("dodaac", dmlssHost.dodaac);
        ops.set("isFacilitySyncEnabled", dmlssHost.isFacilitySyncEnabled);
        ops.set("isRPFuncEnabled", dmlssHost.isRPFuncEnabled);

        if (StringUtil.isEmptyOrNull(dmlssHost.hostname)){
            ops.unset("hostname");
        }else{
            ops.set("hostname", dmlssHost.hostname);
        }

        if (StringUtil.isEmptyOrNull(dmlssHost.ip)){
            ops.unset("ip");
        }else{
            ops.set("ip", dmlssHost.ip);
        }

        int numRecordsUpdated = this.update(query, ops);
    }
    
    public List<DmlssHost> findRPDisabledHosts() {
        Query<DmlssHost> query = getQuery();

        query.and(
                query.criteria("isRPFuncEnabled").equal(false),
                query.criteria(NODE_REF).exists(),
                query.criteria("nodeRef.nodeIdentifier").exists(),
                query.criteria("nodeRef.nodeIdentifier").notEqual(null)
        );

        return query.asList();
    }

    public DmlssHost getDmlssHostByNodeId(String nodeId) {
        Query<DmlssHost> query = getQuery();

        query.and(
                query.criteria(NODE_REF).exists(),
                query.criteria(NODE_REF_ID).equal(nodeId)
        );

        return query.get();
    }


    public void updateDmlssHostNodeRef(OrganizationRef organizationRef) {
        Query<DmlssHost> dmlssHostQuery = getQuery();
        dmlssHostQuery.criteria(NODE_REF_ID).equal(organizationRef.id);

        UpdateOperations<DmlssHost> refOps = getDatabaseOperation();
        refOps.set(NODE_REF, organizationRef);

        if (!StringUtil.isEmptyOrNull(organizationRef.nodeIdentifier)) {
            refOps.set(DODAAC, organizationRef.nodeIdentifier);
        }

        update(dmlssHostQuery, refOps);
    }

}
