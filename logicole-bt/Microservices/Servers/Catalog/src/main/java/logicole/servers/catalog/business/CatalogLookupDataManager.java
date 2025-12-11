package logicole.servers.catalog.business;

import logicole.common.datamodels.abi.ControlledInventoryItemCode;
import logicole.common.datamodels.abi.Destruction;
import logicole.common.datamodels.catalog.*;
import logicole.common.servers.business.BaseManager;
import logicole.servers.catalog.dao.CommodityClassDao;
import logicole.servers.catalog.dao.ControlledInventoryItemCodeDao;
import logicole.servers.catalog.dao.SpecialHandlingDao;
import logicole.servers.catalog.dao.DestructionDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class CatalogLookupDataManager extends BaseManager {

    @Inject
    private CommodityClassDao commodityClassDao;
    @Inject
    private DestructionDao destructionDao;
    @Inject
    private SpecialHandlingDao specialHandlingDao;
    @Inject
    private ControlledInventoryItemCodeDao controlledInventoryItemCodeDao;

    public List<CommodityClass> getCommodityClasses() {
        return commodityClassDao.findAll();
    }

    public void createCommodityClass(CommodityClass commodityClass) {
        commodityClassDao.insert(commodityClass, true);
    }

    public CommodityClass updateCommodityClass(CommodityClass commodityClass) {
        return commodityClassDao.update(commodityClass);
    }

    public void deleteCommodityClass(CommodityClass commodityClass) {
        commodityClassDao.delete(commodityClass);
    }

    public List<SpecialHandling> getSpecialHandlings() {
        return specialHandlingDao.findAll();
    }

    public void createSpecialHandling(SpecialHandling specialHandling) {
        specialHandlingDao.insert(specialHandling);
    }

    public SpecialHandling updateSpecialHandling(SpecialHandling specialHandling) {
        return specialHandlingDao.update(specialHandling);
    }

    public void deleteSpecialHandling(SpecialHandling specialHandling) {
        specialHandlingDao.delete(specialHandling);
    }

    public Destruction getItemDestruction(String code, String description) {
        Destruction destruction = destructionDao.getByCode(code);
        if (destruction == null) {
            Destruction destruction1 = new Destruction();
            destruction1.code = code;
            destruction1.description = description;
            destruction = destructionDao.insert(destruction1);
        }
        return destruction;


    }

    public ControlledInventoryItemCode getItemControlledInventoryCode(String code) {
        return controlledInventoryItemCodeDao.getByCode(code);
    }

    public List<ControlledInventoryItemCode> getControlledInventoryCodes() {
        return controlledInventoryItemCodeDao.findAll();
    }

    public void createControlledInventoryItemCode(ControlledInventoryItemCode controlledInventoryItemCode) {
        controlledInventoryItemCodeDao.insert(controlledInventoryItemCode);
    }

    public ControlledInventoryItemCode updateControlledInventoryItemCode(ControlledInventoryItemCode controlledInventoryItemCode) {
        return controlledInventoryItemCodeDao.update(controlledInventoryItemCode);
    }

    public void deleteControlledInventoryItemCode(ControlledInventoryItemCode controlledInventoryItemCode) {
        controlledInventoryItemCodeDao.delete(controlledInventoryItemCode);
    }

}
