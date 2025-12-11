package logicole.servers.order;

import logicole.apis.order.IBuyerMicroserviceApi;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.order.buyer.Buyer;
import logicole.common.servers.servers.Microservice;
import logicole.servers.order.business.BuyerManager;

import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;


@ApplicationScoped
public class BuyerMicroservice extends Microservice implements IBuyerMicroserviceApi {

    @Inject
    private BuyerManager buyerManager;

    public BuyerMicroservice() {
        super("Order Buyer");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = buyerManager;
    }

    public List<Buyer> getMyBuyerList() {
        return buyerManager.getMyBuyerList();
    }

    public Buyer getBuyerById(String buyerId) {
        return buyerManager.getBuyerById(buyerId);
    }

    public Buyer saveBuyer(Buyer buyer) {
        return buyerManager.saveBuyer(buyer);
    }

    public Buyer deleteBuyer(String buyerId) {
        return buyerManager.deleteBuyer(buyerId);
    }

    @Override
    public List<Buyer> getBuyersForOrganizationId(String organizationId) {
        return buyerManager.getBuyersForOrganizationId(organizationId);
    }

    @Override
    public List<Buyer> getBuyersForOrganizationIds(List<String> nodeIds) {
        return buyerManager.getBuyersForOrganizationIds(nodeIds);
    }

    @Override
    public List<Buyer> getBuyersForManagedByNodeIdentifier(String nodeIdentifier) {
        return buyerManager.getBuyersForManagedByNodeIdentifier(nodeIdentifier);
    }

    @Override
    public Buyer getBuyerForNodeId(String nodeId) {
        return buyerManager.getBuyerForNodeId(nodeId);
    }

    @Override
    public Buyer saveBuyersShippingAddress(Address address){
        return buyerManager.saveBuyersShippingAddress(address);
    }

}
