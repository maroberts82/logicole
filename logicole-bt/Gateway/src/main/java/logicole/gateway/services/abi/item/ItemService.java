package logicole.gateway.services.abi.item;

import logicole.apis.abi.item.IItemMicroserviceApi;
import logicole.common.datamodels.abi.*;
import logicole.common.datamodels.abi.item.*;
import logicole.common.datamodels.abi.staging.ABiCatalogRecordUpdate;
import logicole.common.datamodels.abi.staging.CommodityClass;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.general.search.*;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.abi.EnterpriseCatalogLookupService;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.catalog.CatalogService;
import logicole.gateway.services.organization.OrganizationService;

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
import java.util.*;
import java.util.stream.Collectors;


@ApplicationScoped
public class ItemService extends BaseGatewayService<IItemMicroserviceApi> {
    @Inject
    EnterpriseCatalogLookupService enterpriseCatalogLookupService;

    @Inject
    OrganizationService organizationService;

    @Inject
    AssetClassificationService assetClassificationService;

    @Inject
    CatalogService catalogService;

    @Inject
    private ObjectMapper objectMapper;

    public ItemService() {
        super("Abi");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public void syncItemWithAbiCatalog(ABiCatalogRecordUpdate aBiCatalogRecordUpdate) {
        logger.info("ItemService: SyncProductFromAbi  " + aBiCatalogRecordUpdate.syncProduct);

        if (Boolean.TRUE.equals(aBiCatalogRecordUpdate.syncProduct)) {
            logger.info("ItemService: syncItemWithAbiCatalog  " + aBiCatalogRecordUpdate.abiCatalogRecord.enterpriseProductIdentifier);
            Item syncItem = objectMapper.getObject(Item.class, aBiCatalogRecordUpdate.abiCatalogRecord);
            syncItem.catalogSource = CatalogSourceConstants.ABI;
            syncItem.managedByNodeRef = organizationService.getOrganization(OrganizationConstants.ROOT_ORG_ID).getRef();
            microservice.syncItemWithAbiCatalog(syncItem);
        }
    }

    public Item getItemById(String id) {
        return microservice.getItemById(id);
    }

    public List<Item> getItemsByDeviceCode(String deviceCode) {
        return microservice.getItemsByDeviceCode(deviceCode);
    }

    public Item getItemByEnterpriseIdOrNsn(String productId) {
        return microservice.getItemByEnterpriseIdOrNsn(productId);
    }

    public Item getByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return microservice.getByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    public List<Item> getByEnterpriseProductIdOrDescription(String searchText) {
        return microservice.getByEnterpriseProductIdOrDescription(searchText);
    }

    public ItemPackaging getItemByBarcode(String barcode) {
        ItemPackaging itemPackaging = microservice.getItemByBarcode(barcode);
        if (Objects.isNull(itemPackaging.itemRef)) {
            throw new ApplicationException(String.format("Item not found for barcode value %s", barcode));
        }
        return itemPackaging;
    }

    public SearchResult<ItemSummary> getItemSearchResults(SearchInput searchInput) {
        ESearchEngine searchEngine = microservice.getItemSearchEngine();
        String managedByNodeId = this.currentUserBT.getCurrentNodeId();
        Organization logicoleOrg = organizationService.getOrganization(OrganizationConstants.ROOT_ORG_ID);

        SearchCriterion managedByNodeSearchCriterion = new SearchCriterion();
        managedByNodeSearchCriterion.propName = "managedByNodeRefId";
        managedByNodeSearchCriterion.method = SearchCriterion.SEARCH_METHOD_IN;
        ArrayList<String> managedByNodeIds = new ArrayList<>();
        managedByNodeIds.add(managedByNodeId);
        managedByNodeIds.add(logicoleOrg.getId());
        managedByNodeSearchCriterion.propValues = managedByNodeIds.toArray();
        searchInput.searchCriteria.add(managedByNodeSearchCriterion);


        if (searchEngine.equals(ESearchEngine.ELASTIC)) {
            throw new ApplicationException("Elastic search is not supported now");
        } else {
            SearchResult<ItemSummary> results = microservice.getItemSearchResults(searchInput);
            List<ItemSummary> itemSummaryList = results.results;
            List<String> itemIds = itemSummaryList.stream().map(itemSummary -> itemSummary.id).collect(Collectors.toList());

            if (itemIds.size() > 0) {
                Map<String, Long> m = catalogService.getItemCountByCustomer(itemIds);

                for (var entry : m.entrySet()) {
                    if (entry.getValue() > 0) {
                        ItemSummary itemSummary = itemSummaryList.stream().filter(c -> c.id.equals(entry.getKey())).findAny().get();
                        if (entry.getKey().equals(itemSummary.id)){
                            itemSummary.totalCatalogRecords = entry.getValue();
                        }
                    }
                }
            }
            results.results = itemSummaryList;
            return results;
        }
    }

    public List<Item> getItemCommodityResults(String searchText) {
        return microservice.getItemCommodityResults(searchText);
    }

    public List<Item> getItemProductGroupResults(String searchText) {
        return microservice.getItemProductGroupResults(searchText);
    }

    public List<Item> getItemProductSubstituteGroupResults(String searchText) {
        return microservice.getItemProductSubstituteGroupResults(searchText);
    }

    public CommodityClass getCommodityClassByName(String commodityClsNm, String commType, String milServiceId) {
        return microservice.getCommodityClassByName(commodityClsNm, commType, milServiceId);
    }

    public Restriction getItemRestriction(String code, String type, String description) {
        return microservice.getItemRestriction(code, type, description);
    }

    public Item updateItem(Item item) {
        item = this.updateRefs(item);
        return microservice.updateItem(item);
    }

    public Item saveItem(Item item) {
        item = this.updateRefs(item);
        return microservice.saveItem(item);
    }

    public PackagingDetail getPackagingFromItem(Item item, Integer packageQuantity) {
        List<PackagingDetail> packagingDetailList = item.packaging;
        return packagingDetailList.stream().min(Comparator.comparing(i -> Math.abs(i.packageQuantity - packageQuantity))).orElseThrow(() -> new NoSuchElementException("No value present"));
    }

    public PackagingDetail getPackagingFromItemByPackUnit(Item item, String packageUnit) {
        List<PackagingDetail> packagingDetailList = item.packaging;
        return packagingDetailList.stream().filter(packagingDetail -> packagingDetail.packageUnit.equals(packageUnit)).findFirst().get();
    }

    public String getProvisionalEPI(String manufacturerName, String manufacturerPartNumber) {
        return enterpriseCatalogLookupService.getProvisionalEPI(manufacturerName, manufacturerPartNumber);
    }

    public List<Item> getAllItemsWithDeviceCode() {
        return microservice.getAllItemsWithDeviceCode();
    }

    public SearchResult<ItemRef> getItemRefs(SearchInput searchInput) {
        return microservice.getItemRefs(searchInput);
    }

    public List<Item> findMmcItems(String manufacturerName, String manufacturerCatalogNumber, String ndc) {
        return microservice.findMmcItems(manufacturerName, manufacturerCatalogNumber, ndc);
    }

    public List<SuggestedItemDTO> findExistingItems(String manufacturerName, String
            manufacturerCatalogNumber, String ndc) {
        String currentNodeId = this.currentUserBT.getCurrentNodeId();
        Organization logicoleOrg = organizationService.getOrganization(OrganizationConstants.ROOT_ORG_ID);
        List<String> managedByNodeIds = new ArrayList<>();
        managedByNodeIds.add(logicoleOrg.getId());
        Organization siteNode = organizationService.getAncestorOrgOfOrgType(currentNodeId, OrganizationConstants.SITE_ORG_TYPE_ID);
        if (!Objects.isNull(siteNode)) {
            managedByNodeIds.add(siteNode.getId());
        }
        ItemSearchCriteria itemSearchCriteria = new ItemSearchCriteria();
        itemSearchCriteria.manufacturerCatalogNumber = manufacturerCatalogNumber;
        itemSearchCriteria.manufacturerName = manufacturerName;
        itemSearchCriteria.ndc = ndc;
        itemSearchCriteria.managedByNodeIds = managedByNodeIds;

        List<Item> items = microservice.findItemsByCriteria(itemSearchCriteria);
        return convertItemsToSuggestedItems(items);
    }

    public ItemUpdateResult updateBasicProductInformation(ItemUpdateRequest itemUpdateRequest) {
        return microservice.updateBasicProductInformation(itemUpdateRequest);
    }

    public ItemUpdateResult updateDescriptiveAttributes(ItemUpdateRequest itemUpdateRequest) {
        return microservice.updateDescriptiveAttributes(itemUpdateRequest);
    }

    public ItemUpdateResult updateClinicalAttributes(ItemUpdateRequest itemUpdateRequest) {
        return microservice.updateClinicalAttributes(itemUpdateRequest);
    }

    public ItemUpdateResult updatePackagingAttributes(ItemUpdateRequest itemUpdateRequest) {
        return microservice.updatePackagingAttributes(itemUpdateRequest);
    }

    public ItemUpdateResult updateProductDocumentation(ItemUpdateRequest itemUpdateRequest) {
        return microservice.updateProductDocumentation(itemUpdateRequest);
    }

    private List<SuggestedItemDTO> convertItemsToSuggestedItems(List<Item> items) {
        List<SuggestedItemDTO> suggestedItemDTOList = new ArrayList<>();
        Organization logicoleOrg = organizationService.getOrganization(OrganizationConstants.ROOT_ORG_ID);
        for (Item item : items) {
            SuggestedItemDTO suggestedItemDTO = objectMapper.getObject(SuggestedItemDTO.class, item);
            String epi = item.enterpriseProductIdentifier;
            if (StringUtil.isEmptyOrNull(epi)) {
                suggestedItemDTO.source = "Medical Master Catalog";
            } else if (item.managedByNodeRef.getId().equals(logicoleOrg.getId())) {
                suggestedItemDTO.source = "Enterprise Item";
            } else {
                suggestedItemDTO.source = "Local Catalog Item";
            }
            suggestedItemDTO.catalogItemIdentifier = null;
            suggestedItemDTOList.add(suggestedItemDTO);
        }
        return suggestedItemDTOList;
    }

    public List<NomenclatureRef> getNomenclatureList() {
        return assetClassificationService.getNomenclatureRefsByUserAgency();
    }

    public ItemUpdateResult updateEquipmentAttributes(ItemUpdateRequest itemUpdateRequest) {
        return microservice.updateEquipmentAttributes(itemUpdateRequest);
    }

    public Item updateRefs(Item item) {
        if (Objects.isNull(item.managedByNodeRef)) {
            item.managedByNodeRef = organizationService.getOrganization(OrganizationConstants.ROOT_ORG_ID).getRef();
        }
        if (StringUtil.isAlphanumericString(item.ecriDeviceCode)) {
            NomenclatureRef nomenclatureRef = assetClassificationService.getNomenclatureByCodeTypeAndOrg(
                    item.ecriDeviceCode, EAssetType.MEDICAL_EQUIPMENT.name(), OrganizationConstants.ROOT_ORG_ID).getRef();
            if (!item.nomenclatureRefList.contains(nomenclatureRef)) {
                item.nomenclatureRefList.add(nomenclatureRef);
            }
        }
        return item;
    }

    public void sendItemRefs() {
        microservice.sendItemRefs();
    }

    public List<Item> getItemsWithExpirationDate(List<String> itemIds) {
        return microservice.getItemsWithExpirationDate(itemIds);
    }

    public Integer getSearchLimit() {
        return microservice.getSearchLimit();
    }
}
