package logicole.servers.inventory;

import logicole.apis.inventory.IReturnsMicroserviceApi;
import logicole.common.datamodels.inventory.Return.InventoryReturn;
import logicole.common.datamodels.inventory.Return.ReturnType;
import logicole.common.servers.servers.Microservice;
import logicole.servers.inventory.business.ReturnsManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class ReturnsMicroservice extends Microservice<ReturnsManager> implements IReturnsMicroserviceApi {


    @Inject
    ReturnsManager returnsManager;

    @Override
    protected void postConstruct() {
        manager = returnsManager;

    }

    public ReturnsMicroservice ()  {
        super("Returns");
    }

    @Override
    public InventoryReturn getReturnRecordById(String inventoryReturnId) {
        return returnsManager.getInventoryReturnById(inventoryReturnId);
    }

    @Override
    public List<InventoryReturn> getReturnRecordsByOrgId(String orgId) {
        return returnsManager.getInventoryReturnsByOrgId(orgId);
    }

    @Override
    public List<ReturnType> getReturnTypes() {
        return returnsManager.getReturnTypes();
    }

    @Override
    public InventoryReturn saveReturnInfo(InventoryReturn returnRecord) {
        return returnsManager.saveReturnInfo(returnRecord);
    }

    @Override
    public InventoryReturn saveReturnPickupInfo(InventoryReturn returnRecord) {
        return returnsManager.saveReturnPickupInfo(returnRecord);
    }

    @Override
    public InventoryReturn saveReturnDispositionInfo(String dispositionType, InventoryReturn returnRecord) {
        return returnsManager.saveReturnDispositionInfo(dispositionType, returnRecord);
    }

    @Override
    public InventoryReturn completeReturn(InventoryReturn returnRecord) {
        return returnsManager.completeReturn(returnRecord);
    }

    @Override
    public InventoryReturn cancelReturn(InventoryReturn returnRecord) {
        return returnsManager.cancelReturn(returnRecord);
    }

}
