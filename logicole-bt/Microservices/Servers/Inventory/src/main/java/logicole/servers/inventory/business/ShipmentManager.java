package logicole.servers.inventory.business;

import logicole.common.datamodels.inventory.Shipment;
import logicole.common.datamodels.inventory.Shipper;
import logicole.common.servers.business.BaseManager;
import logicole.servers.inventory.dao.ShipmentDao;
import logicole.servers.inventory.dao.ShipperDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class ShipmentManager extends BaseManager {
    @Inject
    ShipmentDao shipmentDao;
    @Inject
    ShipperDao shipperDao;

    public List<Shipment> getShipments() {
        return shipmentDao.findAll();
    }

    public Shipment getShipmentRecordById(String shipmentId) {
        return shipmentDao.findById(shipmentId);
    }

    public List<Shipment> getInShipments() {
        logger.info("calling shipmentDao.getInShipments()");
        return shipmentDao.getInShipments();
    }

    public List<Shipment> getOutShipmentsList() {
        logger.info("calling shipmentDao.getOutShipments()");
        return shipmentDao.getOutShipments();
    }

    public List<Shipper> getShippersList() {
        return shipperDao.findAll();
    }

    public Shipper getShipperRecordById(String shipperId) {
        return shipperDao.findById(shipperId);
    }

    public Shipper getShipperByName(String shipperName) {
        return shipperDao.findByName(shipperName);
    }

}
