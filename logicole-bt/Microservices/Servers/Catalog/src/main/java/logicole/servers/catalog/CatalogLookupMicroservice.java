package logicole.servers.catalog;

import logicole.apis.catalog.ICatalogLookupMicroserviceApi;
import logicole.common.datamodels.abi.ControlledInventoryItemCode;
import logicole.common.datamodels.abi.Destruction;
import logicole.common.datamodels.catalog.*;
import logicole.common.servers.servers.Microservice;
import logicole.servers.catalog.business.CatalogLookupDataManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.annotation.PostConstruct;
import java.util.List;

@ApplicationScoped
public class CatalogLookupMicroservice extends Microservice implements ICatalogLookupMicroserviceApi {

    @Inject
    private CatalogLookupDataManager catalogLookupDataManager;

    public CatalogLookupMicroservice() {
        super("Catalog Lookup");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = catalogLookupDataManager;
    }

    @Override
    public List<CommodityClass> getCommodityClasses() {
        return catalogLookupDataManager.getCommodityClasses();
    }

    @Override
    public List<CommodityClass> createCommodityClass(CommodityClass commodityClass) {
        catalogLookupDataManager.createCommodityClass(commodityClass);
        return catalogLookupDataManager.getCommodityClasses();
    }

    @Override
    public List<CommodityClass> updateCommodityClass(CommodityClass commodityClass) {
        catalogLookupDataManager.updateCommodityClass(commodityClass);
        return catalogLookupDataManager.getCommodityClasses();
    }

    @Override
    public List<CommodityClass> deleteCommodityClass(CommodityClass commodityClass) {
        catalogLookupDataManager.deleteCommodityClass(commodityClass);
        return catalogLookupDataManager.getCommodityClasses();
    }

    @Override
    public List<SpecialHandling> getSpecialHandlings() {
        return catalogLookupDataManager.getSpecialHandlings();
    }

    @Override
    public List<SpecialHandling> createSpecialHandling(SpecialHandling specialHandling) {
        catalogLookupDataManager.createSpecialHandling(specialHandling);
        return catalogLookupDataManager.getSpecialHandlings();
    }

    @Override
    public List<SpecialHandling> updateSpecialHandling(SpecialHandling specialHandling) {
        catalogLookupDataManager.updateSpecialHandling(specialHandling);
        return catalogLookupDataManager.getSpecialHandlings();
    }

    @Override
    public List<SpecialHandling> deleteSpecialHandling(SpecialHandling specialHandling) {
        catalogLookupDataManager.deleteSpecialHandling(specialHandling);
        return catalogLookupDataManager.getSpecialHandlings();
    }

    @Override
    public Destruction getItemDestruction(String code, String description) {
        return catalogLookupDataManager.getItemDestruction(code, description);
    }

    @Override
    public ControlledInventoryItemCode getItemControlledInventoryCode(String code) {
        return catalogLookupDataManager.getItemControlledInventoryCode(code);
    }

    @Override
    public List<ControlledInventoryItemCode> getControlledInventoryCodes() {
        return catalogLookupDataManager.getControlledInventoryCodes();
    }

    @Override
    public List<ControlledInventoryItemCode> createControlledInventoryItemCode(ControlledInventoryItemCode controlledInventoryItemCode) {
        catalogLookupDataManager.createControlledInventoryItemCode(controlledInventoryItemCode);
        return catalogLookupDataManager.getControlledInventoryCodes();
    }

    @Override
    public List<ControlledInventoryItemCode> updateControlledInventoryItemCode(ControlledInventoryItemCode controlledInventoryItemCode) {
        catalogLookupDataManager.updateControlledInventoryItemCode(controlledInventoryItemCode);
        return catalogLookupDataManager.getControlledInventoryCodes();
    }

    @Override
    public List<ControlledInventoryItemCode> deleteControlledInventoryItemCode(ControlledInventoryItemCode controlledInventoryItemCode) {
        catalogLookupDataManager.deleteControlledInventoryItemCode(controlledInventoryItemCode);
        return catalogLookupDataManager.getControlledInventoryCodes();
    }

}
