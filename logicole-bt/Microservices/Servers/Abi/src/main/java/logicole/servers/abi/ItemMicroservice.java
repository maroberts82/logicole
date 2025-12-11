package logicole.servers.abi;


import logicole.apis.abi.item.IItemMicroserviceApi;
import logicole.common.datamodels.abi.*;
import logicole.common.datamodels.abi.item.*;
import logicole.common.datamodels.abi.staging.CommodityClass;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.ItemSearchCriteria;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.business.item.ItemManager;
import logicole.servers.abi.business.MmcManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;

@ApplicationScoped
public class ItemMicroservice extends Microservice implements IItemMicroserviceApi {

    @Inject
    private ItemManager itemManager;

    @Inject
    private MmcManager mmcManager;
    @Inject
    private PostProcessManager postProcessManager;



    public ItemMicroservice() {
        super("Catalog Item");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = itemManager;
    }

    @Override
    public void syncItemWithAbiCatalog(Item item) {
        itemManager.syncItemWithAbiCatalog(item);
    }

    @Override
    public ESearchEngine getItemSearchEngine() {
        return itemManager.getItemSearchEngine();
    }

    @Override
    public SearchResult<ItemSummary> getItemSearchResults(SearchInput searchInput) {
        return itemManager.getItemSearchResults(searchInput);
    }

    @Override
    public List<Item> getItemCommodityResults(String searchText) {
        return itemManager.getItemCommodityResults(searchText);
    }

    @Override
    public List<Item> getItemProductGroupResults(String searchText) {
        return itemManager.getItemProductGroupResults(searchText);
    }

    @Override
    public List<Item> getItemProductSubstituteGroupResults(String searchText) {
        return itemManager.getItemProductSubstituteGroupResults(searchText);
    }

    @Override
    public Item getItemById(String id) {
        return itemManager.getItemById(id);
    }

    @Override
    public List<Item> getItemsByDeviceCode(String deviceCode) {
        return itemManager.getItemsByDeviceCode(deviceCode);
    }

    @Override
    public Item getItemByEnterpriseIdOrNsn(String enterpriseId) {
        return itemManager.getItemByEnterpriseIdOrNsn(enterpriseId);
    }

    @Override
    public Item getByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return itemManager.getByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    @Override
    public List<Item> getByEnterpriseProductIdOrDescription(String searchText) {
        return itemManager.getByEnterpriseProductIdOrDescription(searchText);
    }

    @Override
    public ItemPackaging getItemByBarcode(String barcode) {
        return itemManager.getItemByBarcode(barcode);
    }

    @Override
    public Item updateItem(Item item) {
        return itemManager.updateItem(item);
    }

    @Override
    public Item saveItem(Item item) {
        return itemManager.saveItem(item);
    }

    @Override
    public CommodityClass getCommodityClassByName(String name, String type, String milServiceId) {
        return itemManager.getCommodityClassByName(name, type, milServiceId);
    }

    @Override
    public Restriction getItemRestriction(String code, String type, String description) {
        return itemManager.getItemRestriction(code, type, description);
    }

    @Override
    public List<Item> getAllItemsWithDeviceCode() {
        return itemManager.getAllItemsWithDeviceCode();
    }

    @Override
    public List<Item> findMmcItems(String manufacturerName, String manufacturerCatalogNumber, String ndc) {
        return mmcManager.findMmcItems(manufacturerName, manufacturerCatalogNumber, ndc);
    }

    @Override
    public List<Item> findExistingItems(String manufacturerName, String manufacturerCatalogNumber, String ndc) {
        List<Item> items = itemManager.getByCatalogNumberOrNdc(manufacturerName, manufacturerCatalogNumber, ndc);
        List<Item> mmcItems = mmcManager.findMmcItems(manufacturerName, manufacturerCatalogNumber, ndc);

        // Remove mmcItems where mmcProductIdentifier already exists in items
        List<Integer> mmcProductIdentifiers = new ArrayList<>(items.stream().flatMap(item -> item.mmcProductIdentifiers.stream()).collect(toList()));
        mmcProductIdentifiers.forEach(id -> mmcItems.removeIf(mmcItem -> mmcItem.mmcProductIdentifiers.contains(id)));

        items.addAll(mmcItems);
        return items;
    }

    @Override
    public List<Item> findItemsByCriteria(ItemSearchCriteria searchInput) {
        List<Item> items =  itemManager.getByCatalogNumberOrNdcByManagedByNodeId(searchInput);
        List<Item> mmcItems = mmcManager.findMmcItems(searchInput.manufacturerName, searchInput.manufacturerCatalogNumber, searchInput.ndc);

        // Remove mmcItems where mmcProductIdentifier already exists in items
        List<Integer> mmcProductIdentifiers = new ArrayList<>(items.stream().flatMap(item -> item.mmcProductIdentifiers.stream()).collect(toList()));
        mmcProductIdentifiers.forEach(id -> mmcItems.removeIf(mmcItem -> mmcItem.mmcProductIdentifiers.contains(id)));

        items.addAll(mmcItems);
        return items;
    }

    @Override
    public SearchResult<ItemRef> getItemRefs(SearchInput searchInput) {
        return itemManager.getItemRefs(searchInput);
    }

    @Override
    public ItemUpdateResult updateBasicProductInformation(ItemUpdateRequest itemUpdateRequest) {
        return itemManager.updateBasicProductInformation(itemUpdateRequest);
    }

    @Override
    public ItemUpdateResult updateDescriptiveAttributes(ItemUpdateRequest itemUpdateRequest) {
        return itemManager.updateDescriptiveAttributes(itemUpdateRequest);
    }

    @Override
    public ItemUpdateResult updateClinicalAttributes(ItemUpdateRequest itemUpdateRequest) {
        return itemManager.updateClinicalAttributes(itemUpdateRequest);
    }

    @Override
    public ItemUpdateResult updatePackagingAttributes(ItemUpdateRequest itemUpdateRequest) {
        return itemManager.updatePackagingAttributes(itemUpdateRequest);
    }

    @Override
    public ItemUpdateResult updateProductDocumentation(ItemUpdateRequest itemUpdateRequest) {
        return itemManager.updateProductDocumentation(itemUpdateRequest);
    }

    @Override
    public ItemUpdateResult updateEquipmentAttributes(ItemUpdateRequest itemUpdateRequest) {
        return itemManager.updateEquipmentAttributes(itemUpdateRequest);
    }

    @Override
    public void sendItemRefs() {
        itemManager.sendItemRefs();
    }

    @Override
    public List<Item> getItemsWithExpirationDate(List<String> itemIds) {
        return itemManager.getItemsWithExpirationDate(itemIds);
    }

    @Override
    public Integer getSearchLimit(){
        return itemManager.getSearchLimit();
    }
}
