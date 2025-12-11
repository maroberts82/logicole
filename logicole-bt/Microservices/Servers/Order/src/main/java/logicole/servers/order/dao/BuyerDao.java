package logicole.servers.order.dao;

import logicole.common.datamodels.order.buyer.Buyer;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class BuyerDao extends BaseOrderDao<Buyer> {

    private static final String COLLECTION_NAME = "Buyer";
    private static final String NODE_REF = "nodeRef";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public BuyerDao() {
        super(Buyer.class, COLLECTION_NAME, BuyerRef.class);
    }

    public List<Buyer> getBuyersForOrganizationId(String organizationId) {
        Query<Buyer> query = getQuery();
        query.field("nodeRef.id").equal(organizationId);
        List<Buyer> buyers = query.asList();
        return buyers;
    }

    public List<Buyer> getBuyersForOrganizationIds(List<String> nodeIds) {
        Query<Buyer> query = getQuery();
        query.field("nodeRef.id").in(nodeIds);
        List<Buyer> buyers = query.asList();
        return  buyers;
    }

    public List<Buyer> getBuyersForManagedByNodeIdentifier(String nodeIdentifier) {
        Query<Buyer> query = getQuery();
        query.field("managedByNodeRef.nodeIdentifier").equal(nodeIdentifier);
        List<Buyer> buyers = query.asList();
        return buyers;
    }


    public Buyer getBuyerForNodeId(String nodeId) {
        Query<Buyer> query = getQuery();
        query.field("nodeRef.id").equal(nodeId);
        return query.get();
    }

    public void updateOrganizationRef(OrganizationRef organizationRef) {
        updateRefs(NODE_REF, organizationRef);
        updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}