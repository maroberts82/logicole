package logicole.servers.inventory;

import logicole.apis.inventory.ITransportationMicroserviceApi;
import logicole.common.datamodels.inventory.Shipment;
import logicole.common.datamodels.inventory.Shipper;
import logicole.common.servers.servers.Microservice;
import logicole.servers.inventory.business.ShipmentManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class TransportationMicroservice extends Microservice<ShipmentManager> implements ITransportationMicroserviceApi {


    @Inject
    private ShipmentManager shipmentManager;


    public TransportationMicroservice() {
        super("Transportation");
    }

    @PostConstruct
    public void postConstruct() {
        manager = shipmentManager;
    }


    @Override
    public List<Shipment> getShipments() {
        return shipmentManager.getShipments();
    }

    @Override
    public Shipment getShipmentById(String shipmentId) {
        return shipmentManager.getShipmentRecordById(shipmentId);
    }

    @Override
    public List<Shipment> getInShipments() {
        return shipmentManager.getInShipments();
    }

    @Override
    public List<Shipment> getOutShipments() {
        return shipmentManager.getOutShipmentsList();
    }

    @Override
    public List<Shipper> getShippers() {
        return shipmentManager.getShippersList();
    }

    @Override
    public Shipper getShipperById(String shipperId) {
        return shipmentManager.getShipperRecordById(shipperId);
    }

    @Override
    public Shipper getShipperByName(String shipperName) {
        return shipmentManager.getShipperByName(shipperName);
    }



}
