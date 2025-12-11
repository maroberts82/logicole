package logicole.servers.delivery;

import logicole.apis.delivery.IDeliveryMicroserviceApi;
import logicole.common.datamodels.delivery.DeliveryList;
import logicole.common.datamodels.inventory.PickList;
import logicole.common.datamodels.sale.fulfillment.AutomaticFulfillmentDTO;
import logicole.common.servers.servers.Microservice;
import logicole.servers.delivery.business.DeliveryManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class DeliveryMicroservice extends Microservice<DeliveryManager> implements IDeliveryMicroserviceApi {

    @Inject
    private DeliveryManager deliveryManager;

    public DeliveryMicroservice() {
        super("Delivery");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = deliveryManager;
    }

    @Override
    public boolean generateDeliveryList(PickList pickList){
        return deliveryManager.generateDeliveryList(pickList);
    }

    @Override
    public List<DeliveryList> generateBackOrderDeliveryList(AutomaticFulfillmentDTO automaticFulfillmentDTO) {
        return deliveryManager.generateBackOrderDeliveryList(automaticFulfillmentDTO);
    }

    @Override
    public List<DeliveryList> getGeneratedDeliveryListsByInventorySystemId(String ownerId){
        return deliveryManager.getGeneratedDeliveryListsByInventorySystemId(ownerId);
    }

    @Override
    public DeliveryList getDeliveryListById(String deliveryListId) {
        return deliveryManager.getDeliveryListById(deliveryListId);
    }

    @Override
    public List<DeliveryList> getProcessedDeliveryListsByInventorySystemId(String inventorySystemId) {
        return deliveryManager.getProcessedDeliveryListsByInventorySystemId(inventorySystemId);
    }

    @Override
    public DeliveryList processDeliveryList(DeliveryList deliveryList){
        return deliveryManager.processDeliveryList(deliveryList);
    }

    @Override
    public DeliveryList updateDeliveryListItem(String deliveryListId,String deliveryListItemIdentifier, String status){
        return deliveryManager.updateDeliveryListItem(deliveryListId, deliveryListItemIdentifier, status);
    }

    @Override
    public void setDeliveryListToProcessStatus(DeliveryList deliveryList) {
        deliveryManager.setProcessedStatus(deliveryList);
    }

}
