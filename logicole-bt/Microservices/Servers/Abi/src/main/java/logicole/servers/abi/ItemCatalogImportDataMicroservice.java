package logicole.servers.abi;

import logicole.apis.abi.item.IItemCatalogImportDataMicroserviceApi;
import logicole.apis.abi.item.IItemUploadMicroserviceApi;
import logicole.common.datamodels.abi.item.CatalogImportData;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.item.ItemCatalogImportDataManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class ItemCatalogImportDataMicroservice extends Microservice implements IItemCatalogImportDataMicroserviceApi {
    @Inject
    private ItemCatalogImportDataManager itemCatalogImportDataManager;

    public ItemCatalogImportDataMicroservice() {
        super("Item Catalog Import Data");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = itemCatalogImportDataManager;
    }

    @Override
    public List<CatalogImportData> getAllCatalogImportData() {
        return itemCatalogImportDataManager.getAllCatalogImportData();
    }

    @Override
    public List<Date> getRequestDateList() {
        return itemCatalogImportDataManager.getRequestDateList();
    }

    @Override
    public List<CatalogImportData> getCatalogImportDataByRequestDate(Date requestDate) {
        return itemCatalogImportDataManager.getCatalogImportDataByRequestDate(requestDate);
    }

    @Override
    public CatalogImportData getCatalogImportDataById(String id) {
        return itemCatalogImportDataManager.getCatalogImportDataById(id);
    }

    @Override
    public List<CatalogImportData> getCatalogImportDataByRequestName(String requestName) {
        return itemCatalogImportDataManager.getCatalogImportDataByRequestName(requestName);
    }

    @Override
    public List<CatalogImportData> getCatalogImportDataByRequestId(String requestId) {
        return itemCatalogImportDataManager.getCatalogImportDataByRequestId(requestId);
    }

    @Override
    public CatalogImportData updateCatalogImportData(CatalogImportData catalogUploadData) {
        return itemCatalogImportDataManager.updateCatalogImportData(catalogUploadData);
    }

    @Override
    public Integer deleteCatalogImportDataByIdList(List<String> idsToDelete) {
        return itemCatalogImportDataManager.deleteCatalogImportDataByIdList(idsToDelete);
    }

    @Override
    public List<CatalogImportData> getCatalogImportDataByIds(List<String> idsToProcess) {
        return itemCatalogImportDataManager.getCatalogImportDataByIds(idsToProcess);
    }


}
