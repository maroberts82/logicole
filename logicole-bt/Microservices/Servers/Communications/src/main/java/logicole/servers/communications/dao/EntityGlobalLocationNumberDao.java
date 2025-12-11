package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class EntityGlobalLocationNumberDao extends BaseCommunicationsDao<EntityGlobalLocationNumber> {
    private static final String COLLECTION_NAME = "EntityGlobalLocationNumber";
    private static final String ENTITY_ORG_REF_ID = "entityOrganizationRef.id";
    private static final String ENTITY_ORG_REF = "entityOrganizationRef";
    public static final String DLA_ENTITY_GLOBAL_LOCATION_NUMBER = "S36121";
    private static final String ENTITY_SELLER_REF_ID = "sellerRef.id";
    private static final String ENTITY_SELLER_REF = "sellerRef";
    private static final String ENTITY_IDENTIFIER = "entityIdentifier";

    public EntityGlobalLocationNumberDao() { super(EntityGlobalLocationNumber.class, COLLECTION_NAME); }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberById(String id) {
        return findById(id);
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByEntityIdentifier(String entityIdentifier) {
        Query<EntityGlobalLocationNumber> query = getQuery();

        query.and(
                query.criteria(ENTITY_IDENTIFIER).equal(entityIdentifier)
        );

        return query.get();
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByDuns(String duns) {
        Query<EntityGlobalLocationNumber> query = getQuery();

        query.and(
                query.criteria("duns").equal(duns)
        );

        return query.get();
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByGln(String globalLocationNumber) {
        Query<EntityGlobalLocationNumber> query = getQuery();

        query.and(
                query.criteria("globalLocationNumber").equal(globalLocationNumber)
        );

        return query.get();
    }

    public List<EntityGlobalLocationNumber> getEntityGlobalLocationNumberList() {
        Query<EntityGlobalLocationNumber> query = getQuery();

        return query.asList();
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByNodeId(String nodeId) {
        Query<EntityGlobalLocationNumber> query = getQuery();
        query.and(
                query.criteria(ENTITY_ORG_REF_ID).equal(nodeId)
        );

        return query.get();
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberBySellerId(String sellerId) {
        Query<EntityGlobalLocationNumber> query = getQuery();
        query.and(
                query.criteria(ENTITY_SELLER_REF_ID).equal(sellerId)
        );

        return query.get();
    }

    public EntityGlobalLocationNumber saveEntityGlobalLocationNumber(EntityGlobalLocationNumber entityGlobalLocationNumber) {
        EntityGlobalLocationNumber returnEntityGlobalLocationNumber;

        if (StringUtil.isBlankOrNull(entityGlobalLocationNumber.getId())) {
            returnEntityGlobalLocationNumber = save(entityGlobalLocationNumber);
        } else {
            returnEntityGlobalLocationNumber = update(entityGlobalLocationNumber);
        }

        return returnEntityGlobalLocationNumber;
    }

    public void updateEntityGlobalLocationNumberNodeRef(OrganizationRef organizationRef) {
        Query<EntityGlobalLocationNumber> organizationRefQuery = getQuery();
        organizationRefQuery.criteria(ENTITY_ORG_REF_ID).equal(organizationRef.id);

        UpdateOperations<EntityGlobalLocationNumber> organizationRefOps = getDatabaseOperation();
        organizationRefOps.set(ENTITY_ORG_REF, organizationRef);

        if (!StringUtil.isBlankOrNull(organizationRef.nodeIdentifier)) {
            organizationRefOps.set(ENTITY_IDENTIFIER, organizationRef.nodeIdentifier);
        }

        update(organizationRefQuery, organizationRefOps);
    }

    public void updateEntityGlobalLocationNumberSellerRef(SellerRef sellerRef) {
        Query<EntityGlobalLocationNumber> sellerRefQuery = getQuery();
        sellerRefQuery.criteria(ENTITY_SELLER_REF_ID).equal(sellerRef.id);

        UpdateOperations<EntityGlobalLocationNumber> sellerRefOps = getDatabaseOperation();
        sellerRefOps.set(ENTITY_SELLER_REF, sellerRef);

        update(sellerRefQuery, sellerRefOps);
    }
}
