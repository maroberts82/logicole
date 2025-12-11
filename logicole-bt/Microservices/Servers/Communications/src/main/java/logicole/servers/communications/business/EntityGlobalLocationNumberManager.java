package logicole.servers.communications.business;

import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.EntityGlobalLocationNumberDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class EntityGlobalLocationNumberManager extends BaseManager {
    @Inject
    private EntityGlobalLocationNumberDao entityGlobalLocationNumberDao;

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberById(String id) {
        return entityGlobalLocationNumberDao.getEntityGlobalLocationNumberById(id);
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByEntityIdentifier(String entityIdentifier) {
        return entityGlobalLocationNumberDao.getEntityGlobalLocationNumberByEntityIdentifier(entityIdentifier);
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByDuns(String duns) {
        return entityGlobalLocationNumberDao.getEntityGlobalLocationNumberByDuns(duns);
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByGln(String globalLocationNumber) {
        return entityGlobalLocationNumberDao.getEntityGlobalLocationNumberByGln(globalLocationNumber);
    }

    public List<EntityGlobalLocationNumber> getEntityGlobalLocationNumberList() {
        return entityGlobalLocationNumberDao.getEntityGlobalLocationNumberList();
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByNodeId(String nodeId) {
        return entityGlobalLocationNumberDao.getEntityGlobalLocationNumberByNodeId(nodeId);
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberBySellerId(String sellerId) {
        return entityGlobalLocationNumberDao.getEntityGlobalLocationNumberBySellerId(sellerId);
    }

    public EntityGlobalLocationNumber saveEntityGlobalLocationNumber(EntityGlobalLocationNumber entityGlobalLocationNumber) {
        return entityGlobalLocationNumberDao.saveEntityGlobalLocationNumber(entityGlobalLocationNumber);
    }

    public void updateEntityGlobalLocationNumberNodeRef(OrganizationRef orgRef) {
        entityGlobalLocationNumberDao.updateEntityGlobalLocationNumberNodeRef(orgRef);
    }

    public void updateEntityGlobalLocationNumberSellerRef(SellerRef sellerRef) {
        entityGlobalLocationNumberDao.updateEntityGlobalLocationNumberSellerRef(sellerRef);
    }
}
