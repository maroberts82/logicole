package logicole.servers.communications;

import logicole.apis.communications.IEntityGlobalLocationNumberMicroserviceApi;
import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.EntityGlobalLocationNumberManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class EntityGlobalLocationNumberMicroservice extends Microservice implements IEntityGlobalLocationNumberMicroserviceApi {
    @Inject
    private EntityGlobalLocationNumberManager entityGlobalLocationNumberManager;

    public EntityGlobalLocationNumberMicroservice() {
        super("Communications Entity Location Number");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = entityGlobalLocationNumberManager;
    }

    @Override
    public EntityGlobalLocationNumber getEntityGlobalLocationNumberById(String id) {
        return entityGlobalLocationNumberManager.getEntityGlobalLocationNumberById(id);
    }

    @Override
    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByEntityIdentifier(String entityIdentifier) {
        return entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByEntityIdentifier(entityIdentifier);
    }

    @Override
    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByDuns(String duns) {
        return entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByDuns(duns);
    }

    @Override
    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByGln(String globalLocationNumber) {
        return entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByGln(globalLocationNumber);
    }

    @Override
    public List<EntityGlobalLocationNumber> getEntityGlobalLocationNumberList() {
        return entityGlobalLocationNumberManager.getEntityGlobalLocationNumberList();
    }

    @Override
    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByNodeId(String nodeId) {
        return entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByNodeId(nodeId);
    }

    @Override
    public EntityGlobalLocationNumber getEntityGlobalLocationNumberBySellerId(String sellerId) {
        return entityGlobalLocationNumberManager.getEntityGlobalLocationNumberBySellerId(sellerId);
    }

    @Override
    public EntityGlobalLocationNumber saveEntityGlobalLocationNumber(EntityGlobalLocationNumber entityGlobalLocationNumber) {
        return entityGlobalLocationNumberManager.saveEntityGlobalLocationNumber(entityGlobalLocationNumber);
    }

    @Override
    public void updateEntityGlobalLocationNumberNodeRef(OrganizationRef organizationRef) {
        entityGlobalLocationNumberManager.updateEntityGlobalLocationNumberNodeRef(organizationRef);
    }

    @Override
    public void updateEntityGlobalLocationNumberSellerRef(SellerRef sellerRef) {
        entityGlobalLocationNumberManager.updateEntityGlobalLocationNumberSellerRef(sellerRef);
    }
}
