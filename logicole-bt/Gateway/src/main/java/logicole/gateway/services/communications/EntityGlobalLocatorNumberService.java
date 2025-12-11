package logicole.gateway.services.communications;

import logicole.apis.communications.IEntityGlobalLocationNumberMicroserviceApi;
import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.datamodels.user.CurrentUser;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class EntityGlobalLocatorNumberService extends BaseGatewayService<IEntityGlobalLocationNumberMicroserviceApi> {

    public EntityGlobalLocatorNumberService() {
        super("EntityGlobalLocatorNumber");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberById(String id) {
        return microservice.getEntityGlobalLocationNumberById(id);
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByEntityIdentifier(String entityIdentifier) {
        return microservice.getEntityGlobalLocationNumberByEntityIdentifier(entityIdentifier);
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByDuns(String duns) {
        return microservice.getEntityGlobalLocationNumberByDuns(duns);
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByGln(String globalLocationNumber) {
        return microservice.getEntityGlobalLocationNumberByGln(globalLocationNumber);
    }

    public List<EntityGlobalLocationNumber> getEntityGlobalLocationNumberList() {
        return microservice.getEntityGlobalLocationNumberList();
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberByNodeId(String nodeId) {
        return microservice.getEntityGlobalLocationNumberByNodeId(nodeId);
    }

    public EntityGlobalLocationNumber getEntityGlobalLocationNumberBySellerId(String sellerId) {
        return microservice.getEntityGlobalLocationNumberBySellerId(sellerId);
    }

    public EntityGlobalLocationNumber saveEntityGlobalLocationNumber(EntityGlobalLocationNumber entityGlobalLocationNumber) {
        return microservice.saveEntityGlobalLocationNumber(entityGlobalLocationNumber);
    }

    public void updateEntityGlobalLocationNumberNodeRef(OrganizationRef organizationRef) {
        microservice.updateEntityGlobalLocationNumberNodeRef(organizationRef);
    }

    public void updateEntityGlobalLocationNumberSellerRef(SellerRef sellerRef) {
        microservice.updateEntityGlobalLocationNumberSellerRef(sellerRef);
    }
}
