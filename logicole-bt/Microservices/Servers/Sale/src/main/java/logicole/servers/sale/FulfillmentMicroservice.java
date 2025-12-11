package logicole.servers.sale;


import logicole.apis.sale.IFulfillmentMicroserviceApi;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.datamodels.sale.fulfillment.Fulfillment;
import logicole.common.datamodels.sale.fulfillment.FulfillmentHistory;
import logicole.common.servers.servers.Microservice;
import logicole.servers.sale.business.FulfillmentManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;


@ApplicationScoped
public class FulfillmentMicroservice extends Microservice implements IFulfillmentMicroserviceApi {

    @Inject
    private FulfillmentManager fulfillmentManager;

    public FulfillmentMicroservice() {
        super("Sale Fulfillment");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = fulfillmentManager;
    }

    @Override
    public List<Fulfillment> acceptOrder(String inventoryOwnerId, OrderDTO order) {
        return fulfillmentManager.acceptOrder(inventoryOwnerId, order);
    }

    @Override
    public Fulfillment addFulfillmentHistory(String id, FulfillmentHistory history) {
        return fulfillmentManager.addFulfillmentHistory(id, history);
    }

    @Override
    public List<Fulfillment> getFulfillmentActivity(String inventoryOwnerId) {
        return fulfillmentManager.getFulfillmentActivity(inventoryOwnerId);
    }
}
