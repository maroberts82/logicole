package logicole.servers.abi.business.item;

import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.abi.*;
import logicole.common.datamodels.abi.item.*;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.abi.staging.CommodityClass;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.general.search.*;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.business.SearchTextValuesManager;
import logicole.servers.abi.business.production.ABiCatalogManager;
import logicole.servers.abi.dao.ConfigurationDao;
import logicole.servers.abi.dao.item.ItemDao;
import logicole.servers.abi.dao.RestrictionDao;
import logicole.servers.abi.dao.staging.CommodityClassDao;
import org.bson.Document;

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
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class ItemManager extends BaseManager {

    @Inject
    StringUtil stringUtil;
    @Inject
    private ObjectMapper mapper;
    @Inject
    private ItemDao itemDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private CommodityClassDao commodityClassDao;
    @Inject
    private ConfigurationDao myConfigurationDao;
    @Inject
    private RestrictionDao itemRestrictionDao;
    @Inject
    private PostProcessManager postProcessManager;
    @Inject
    private ItemUpdateManager itemUpdateManager;
    @Inject
    private SearchTextValuesManager searchTextValuesManager;

    @Inject
    private ABiCatalogManager aBiCatalogManager;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = itemDao;
    }

    private String getConfigValue(String name) {
        Configuration config = myConfigurationDao.findByName(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public CommodityClass getCommodityClassByName(String commodityClassName, String commodityType, String militaryServiceCode) {
        CommodityClass commodityClass = commodityClassDao.getByName(commodityClassName, militaryServiceCode);
        if (commodityClass == null) {
            CommodityClass commodityClass1 = new CommodityClass();
            commodityClass1.commodityClassName = commodityClassName;
            commodityClass1.commodityType = commodityType;
            commodityClass1.militaryServiceCode = militaryServiceCode;
            commodityClass = commodityClassDao.insert(commodityClass1);
        }
        return commodityClass;
    }

    public Item updateItem(Item item) {
        String enterpriseProdId = item.enterpriseProductIdentifier;
        Item persisted = null;

        if (!StringUtil.isEmptyOrNull(item.enterpriseProductIdentifier)) {
            persisted = itemDao.findByEnterpriseProductIdentifier(enterpriseProdId);
        } else if ((Objects.nonNull(item.mmcProductIdentifiers)) && (!item.mmcProductIdentifiers.isEmpty())) {
            logger.info("findByMmcProductIdentifier size = " + item.mmcProductIdentifiers.size());
            persisted = itemDao.findByMmcProductIdentifier(item.mmcProductIdentifiers.get(0));
        } else if (!StringUtil.isEmptyOrNull(item.ndc)) {
            persisted = itemDao.findByEnterpriseProductIdentifier(enterpriseProdId);
        } else {
            if (!StringUtil.isEmptyOrNull(item.manufacturer) && !StringUtil.isEmptyOrNull(item.manufacturerCatalogNumber)) {
                persisted = itemDao.getByManufacturerNameAndCatalogNumber(item.manufacturer, item.manufacturerCatalogNumber);
            }
            if (persisted == null) {
                Item persistedManufacturer = itemDao.findByEnterpriseProductIdentifier(enterpriseProdId);
                if (persistedManufacturer != null) {
                    item.enterpriseProductIdentifier = item.enterpriseProductIdentifier + "-" + stringUtil.getUniqueIdentifier();
                    logger.info("NEW EPI  " + item.enterpriseProductIdentifier);
                    logger.info("NEW EPI manufacturer  " + item.manufacturer + "-" + item.manufacturerCatalogNumber);
                }
            }
        }

        item = postProcessManager.postProcessItem(item);
        searchTextValuesManager.updateSearchTextValues(item);

        if (persisted == null) {
            logger.info("ItemManager: insert " + item.enterpriseProductIdentifier);
            item.setId(null);

            if (StringUtil.isEmptyOrNull(item.catalogSource)) {
                item.catalogSource = CatalogSourceConstants.ABI;
            }

            if (!item.managedByNodeRef.getId().equals(OrganizationConstants.ROOT_ORG_ID)) {
                item.catalogSource = CatalogSourceConstants.CATALOG;
            }

            persisted = itemDao.insert(item);
        } else {
            logger.info("ItemManager: update " + persisted.enterpriseProductIdentifier);
            item.setId(persisted.getId());
            if (!persisted.mmcProductIdentifiers.isEmpty() && !item.mmcProductIdentifiers.isEmpty()) {
                LinkedHashSet<Integer> existingMmcProductIdentifiers = new LinkedHashSet<>(persisted.mmcProductIdentifiers);
                existingMmcProductIdentifiers.add(item.mmcProductIdentifiers.get(0));
                item.mmcProductIdentifiers = new ArrayList<>(existingMmcProductIdentifiers);
            }
            if (!persisted.dmlssLinks.isEmpty()) {
                List<DmlssLink> dmlssLinkList = item.dmlssLinks;
                DmlssLink dmlssLink = persisted.dmlssLinks.get(0);
                if (dmlssLinkList.stream().noneMatch(c -> c.itemSerial.equals(dmlssLink.itemSerial) && c.enterpriseItemIdentifier.equals(dmlssLink.enterpriseItemIdentifier))) {
                    item.dmlssLinks.add(persisted.dmlssLinks.get(0));
                }
            }
            if (StringUtil.isEmptyOrNull(item.catalogSource)) {
                item.managedByNodeRef = persisted.managedByNodeRef;
                item.catalogSource = persisted.catalogSource;
            }
            persisted = itemDao.update(item);
        }
        return persisted;
    }

    public void syncItemWithAbiCatalog(Item item) {

        AbiCatalogRecord abiCatalogRecord   =  aBiCatalogManager.getAbiCatalogRecordByEnterpriseProductIdentifier(item.enterpriseProductIdentifier);
        if (abiCatalogRecord == null ){
            return;
        }
        updateItem(item);
    }

    public ESearchEngine getItemSearchEngine() {
        return searchHelper.getSearchEngine(Objects.requireNonNull(getConfigValue("itemSearchEngine")));
    }

    public SearchResult<ItemSummary> getItemSearchResults(SearchInput searchInput) {
        SearchResult<ItemSummary> searchResult = new SearchResult<>();
        ItemAggregationCallback callback = new ItemAggregationCallback();
        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("itemTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("itemTextSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("itemTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("itemTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("itemTextSearchSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));
//        searchInput.logAggregationQuery = true;
        List<Document> returnDocuments = itemDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort, null, false, callback);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, ItemSummary.class, searchResult);
        return searchResult;
    }

    public List<Item> getItemCommodityResults(String searchText) {
        return itemDao.getItemCommodityResults(searchText);
    }

    public List<Item> getItemProductGroupResults(String searchText) {
        return itemDao.getItemProductGroupResults(searchText);
    }

    public List<Item> getItemProductSubstituteGroupResults(String searchText) {
        return itemDao.getItemProductSubstituteGroupResults(searchText);
    }

    public Restriction getItemRestriction(String code, String type, String description) {
        Restriction itemRestriction = itemRestrictionDao.getByCode(code);
        if (itemRestriction == null) {
            Restriction itemRestriction1 = new Restriction();
            itemRestriction1.code = code;
            itemRestriction1.type = type;
            itemRestriction1.description = description;
            itemRestriction = itemRestrictionDao.insert(itemRestriction1);
        }
        return itemRestriction;
    }

    public Item getItemById(String id) {
        return itemDao.findById(id);
    }

    public List<Item> getItemsByDeviceCode(String deviceCode) {
        return itemDao.findByDeviceCode(deviceCode);
    }

    public Item getItemByEnterpriseIdOrNsn(String productId) {
        return itemDao.findByEnterpriseProductIdentifierOrNsn(productId);
    }

    public Item getByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return itemDao.findByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    public List<Item> getByEnterpriseProductIdOrDescription(String searchText) {
        return itemDao.findByEnterpriseProductIdOrDescription(searchText);
    }

    public Item saveItem(Item item) {
        validateItem(item);
        item = postProcessManager.postProcessItem(item);
        searchTextValuesManager.updateSearchTextValues(item);
        return itemUpdateManager.saveItem(item);
    }

    public ItemPackaging getItemByBarcode(String barcode) {
        ItemPackaging itemPackaging = new ItemPackaging();
        Item item = itemDao.findItemByBarcode(barcode);
        if (Objects.nonNull(item)) {

            ItemRef itemRef = item.getRef();

            Optional<PackagingDetail> packagingDetail = item.packaging.stream().filter(p -> p.barcodes.contains(barcode)).findFirst();
            packagingDetail.ifPresent(detail -> itemPackaging.packagingDetail = detail);
            itemPackaging.itemRef = itemRef;
        }
        return itemPackaging;
    }

    public List<Item> getAllItemsWithDeviceCode() {
        return itemDao.findAllWithDeviceCode();
    }

    public List<Item> getByCatalogNumberOrNdc(String manufacturerName, String manufacturerCatalogNumber, String ndc) {
        int searchResultLimit = searchHelper.getSearchResultLimit((getConfigValue("searchResultLimit")));
        return itemDao.findByCatalogNumberOrNdc(manufacturerName, manufacturerCatalogNumber, ndc, searchResultLimit);
    }

    public SearchResult<ItemRef> getItemRefs(SearchInput searchInput) {
        AggregateSearch<Item> aggregateSearch = new AggregateSearch<>();
        String searchCriteria = "deviceCode:deviceCode,enterpriseProductIdentifier:enterpriseProductIdentifier";
        includeWhereFieldExists(searchInput, "enterpriseProductIdentifier");
        aggregateSearch.searchInput = searchInput;
        aggregateSearch.objectType = Item.class;
        aggregateSearch.limit = searchHelper.getSearchResultLimit((getConfigValue("searchResultLimit")));
        aggregateSearch.isPhraseUsedInTextSearch = true;
        aggregateSearch.searchFieldNames = List.of("enterpriseProductIdentifier", "commonModel");
        aggregateSearch.sort = List.of("enterpriseProductIdentifier:1", "commonModel:1");
        aggregateSearch.criteriaMap = searchHelper.getSearchCategoryMap(searchCriteria);

        SearchResult<Item> searchResults = itemDao.getSearchResults(aggregateSearch);
        SearchResult<ItemRef> searchResultsWithRefs = new SearchResult<>();
        searchResultsWithRefs.results = searchResults.results.stream().map(Item::getRef).collect(Collectors.toList());
        searchResultsWithRefs.limit = searchResults.limit;
        searchResultsWithRefs.total = searchResults.total;
        searchResultsWithRefs.aggregations = searchResults.aggregations;

        return searchResultsWithRefs;
    }

    private void includeWhereFieldExists(SearchInput searchInput, String name) {
        if (searchInput.searchCriteria == null) {
            searchInput.searchCriteria = new ArrayList<>();
        }

        SearchCriterion fieldExists = new SearchCriterion();
        fieldExists.propName = name;
        fieldExists.method = SearchCriterion.SEARCH_METHOD_EXISTS;
        fieldExists.propValues = new Object[0];
        searchInput.searchCriteria.add(fieldExists);
    }

    public void validateItem(Item item) {
        validateItem(item, null);
    }

    public void validateItem(Item item, List<String> fieldNames) {
        List<String> validationErrors = new ArrayList<>();

        if (needToCheckField("enterpriseProductIdentifier", fieldNames)) {
            try {
                postProcessManager.validateEnterpriseProductIdentifier(item);
            } catch (ValidationException ex) {
                validationErrors.add(ex.getMessage());
            }
        }
        validateRequiredFields(item, validationErrors, fieldNames);

        if (!ListUtil.isEmpty(validationErrors)) {
            throw new ValidationException(String.join(", ", validationErrors));
        }
    }

    private void validateRequiredFields(Item item, List<String> validationErrors, List<String> fieldNames) {
        if (needToCheckField("manufacturer", fieldNames)) {
            validateRequiredField(item.manufacturer, "Manufacturer is required.", validationErrors);
        }
        if ((needToCheckField("manufacturerCatalogNumber", fieldNames)) ||
                (needToCheckField("ndc", fieldNames))) {
            if ((StringUtil.isBlankOrNull(item.manufacturerCatalogNumber)) && (StringUtil.isBlankOrNull(item.ndc))) {
                validationErrors.add("Manufacturer Catalog Number or NDC is required.");
            }
        }
        if (needToCheckField("shortItemDescription", fieldNames)) {
            validateRequiredField(item.shortItemDescription, "Short Item Description is required.", validationErrors);
        }
        if (needToCheckField("longItemDescription", fieldNames)) {
            validateRequiredField(item.longItemDescription, "Long Item Description is required.", validationErrors);
        }

        if (!item.catalogSource.equals("CATALOG")) {
            if (needToCheckField("productNoun", fieldNames)) {
                validateRequiredField(item.productNoun, "Product Noun is required.", validationErrors);
            }
            if (needToCheckField("productType", fieldNames)) {
                validateRequiredField(item.productType, "Product Type is required.", validationErrors);
            }
            if (needToCheckField("unspscCode", fieldNames)) {
                validateRequiredField(item.unspscCode, "UNSPSC Code is required.", validationErrors);
            }
        }
    }

    private void validateRequiredField(String field, String errorMessage, List<String> validationErrors) {
        if (StringUtil.isBlankOrNull(field)) {
            validationErrors.add(errorMessage);
        }
    }

    private void validateRequiredField(Integer field, String errorMessage, List<String> validationErrors) {
        if (Objects.isNull(field)) {
            validationErrors.add(errorMessage);
        }
    }

    public ItemUpdateResult updateBasicProductInformation(ItemUpdateRequest itemUpdateRequest) {
        List<String> fieldNames = getBasicProductInformationAttributes();
        return itemUpdateManager.updateItemFields(itemUpdateRequest, fieldNames);
    }

    private List<String> getBasicProductInformationAttributes() {
        List<String> attributes = new ArrayList<>();

        attributes.add("enterpriseProductIdentifier");
        attributes.add("businessRef");
        attributes.add("manufacturer");
        attributes.add("manufacturerCatalogNumber");
        attributes.add("ndc");
        attributes.add("productUrl");
        attributes.add("productNoun");
        attributes.add("productType");
        attributes.add("unspscCode");
        attributes.add("unspscSegment");
        attributes.add("unspscFamily");
        attributes.add("unspscClass");
        attributes.add("unspscCommodity");
        attributes.add("commonModel");
        attributes.add("deviceCode");
        attributes.add("shortItemDescription");
        attributes.add("longItemDescription");

        attributes.add("hasExpirationDate");
        attributes.add("hasLotNumber");
        attributes.add("hasManufactureDate");
        attributes.add("isExtendableExpirationDate");
        attributes.add("isGreenProduct");
        attributes.add("isColdChainManaged");
        attributes.add("isSterile");
        attributes.add("isHazardous");

        attributes.add("secondaryProductIdentifiers");
        attributes.add("productImages");
        attributes.add("criticalItemCategoryRef");

        attributes.add("sterileNonsterile");

        return attributes;
    }

    public ItemUpdateResult updateClinicalAttributes(ItemUpdateRequest itemUpdateRequest) {
        List<String> fieldNames = getClinicalAttributesFields();
        return itemUpdateManager.updateItemFields(itemUpdateRequest, fieldNames);
    }

    private List<String> getClinicalAttributesFields() {
        List<String> attributes = new ArrayList<>();
        attributes.add("ehrIndicator");
        attributes.add("implant");
        attributes.add("chargeableIndicator");
        attributes.add("clinicalDescription");
        attributes.add("hcpcsCode");
        attributes.add("hcpcsDescription");
        return attributes;
    }

    public ItemUpdateResult updateDescriptiveAttributes(ItemUpdateRequest itemUpdateRequest) {
        List<String> fieldNames = getDescriptiveAttributesFields();
        return itemUpdateManager.updateItemFields(itemUpdateRequest, fieldNames);
    }

    private List<String> getDescriptiveAttributesFields() {
        List<String> attributes = new ArrayList<>();

        attributes.add("productComposition");
        attributes.add("trademarkBrandnames");
        attributes.add("age");
        attributes.add("gender");
        attributes.add("sizeShape");
        attributes.add("color");
        attributes.add("flavor");
        attributes.add("fragrance");
        attributes.add("sterileNonsterile");
        attributes.add("hazardCode");
        attributes.add("latexCode");
        attributes.add("disposableReusable");
        attributes.add("diameter");
        attributes.add("volume");
        attributes.add("weight");
        attributes.add("lengthWidthHeight");
        attributes.add("lengthWidthHeight2");
        attributes.add("productProperties");
        attributes.add("locations");
        attributes.add("miscellaneous");

        attributes.add("isSterile");
        return attributes;
    }

    public ItemUpdateResult updatePackagingAttributes(ItemUpdateRequest itemUpdateRequest) {
        List<String> fieldNames = getPackagingAttributesFields();
        return itemUpdateManager.updateItemFields(itemUpdateRequest, fieldNames);
    }

    private List<String> getPackagingAttributesFields() {
        List<String> attributes = new ArrayList<>();
        attributes.add("packagingDescription");
        attributes.add("netContentQuantity");
        attributes.add("netContentText");
        attributes.add("packaging");
        return attributes;
    }

    private boolean needToCheckField(String fieldName, List<String> fieldNames) {
        return (fieldNames == null) || (fieldNames.contains(fieldName));
    }

    public ItemUpdateResult updateProductDocumentation(ItemUpdateRequest itemUpdateRequest) {
        List<String> fieldNames = getProductDocumentationFields();
        return itemUpdateManager.updateItemFields(itemUpdateRequest, fieldNames);
    }

    private List<String> getProductDocumentationFields() {
        List<String> attributes = new ArrayList<>();
        attributes.add("productDocumentation");
        return attributes;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "OrganizationRef":
                OrganizationRef managedByNodeRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    itemDao.deleteManagedByNodeRef(managedByNodeRef);
                } else {
                    itemDao.updateManagedByNodeRef(managedByNodeRef);
                }
                break;
            case "ControlledInventoryItemCodeRef":
                ControlledInventoryItemCodeRef controlledInventoryItemCodeRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), ControlledInventoryItemCodeRef.class);
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    itemDao.deleteControlledInventoryItemCodeRef(controlledInventoryItemCodeRef);
                } else {
                    itemDao.updateControlledInventoryItemCodeRef(controlledInventoryItemCodeRef);
                }
                break;
            case "NomenclatureRef":
                NomenclatureRef nomenclatureRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), NomenclatureRef.class);
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    itemDao.deleteNomenclatureRef(nomenclatureRef);
                } else {
                    itemDao.updateNomenclatureRef(nomenclatureRef);
                }
                break;
            case "BusinessRef":
                BusinessRef businessRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), BusinessRef.class);
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    itemDao.deleteBusinessRef(businessRef);
                } else {
                    itemDao.updateBusinessRef(businessRef);
                }
                break;
            default:
                break;
        }
    }

    public List<Item> getByCatalogNumberOrNdcByManagedByNodeId(ItemSearchCriteria searchInput) {
        int searchResultLimit = searchHelper.getSearchResultLimit((getConfigValue("searchResultLimit")));
        return itemDao.getByCatalogNumberOrNdcByManagedByNodeId(searchInput, searchResultLimit);

    }

    public ItemUpdateResult updateEquipmentAttributes(ItemUpdateRequest itemUpdateRequest) {
        List<String> fieldNames = getEquipmentAttributesFields();
        return itemUpdateManager.updateItemFields(itemUpdateRequest, fieldNames);
    }

    private List<String> getEquipmentAttributesFields() {
        List<String> attributes = new ArrayList<>();
        attributes.add("isNetworkCapable");
        attributes.add("nomenclatureRefList");
        attributes.add("ecriStandardizedManufacturer");
        attributes.add("ecriStandardizedProduct");
        attributes.add("ecriGuid");
        return attributes;
    }

    public void sendItemRefs() {
        List<Item> items = itemDao.findAll();
        logger.info("Publish ItemRefs: Total Count:" + items.size());
        int count = 0;
        for (Item item : items) {
            count++;
            if ((count % 50) == 0) {
                logger.info("Publish ItemRefs: processing:" + (count + 1));
            }
            itemDao.sendItemRefs(item);
        }
        logger.info("Publish ItemRefs: completed:");
    }

    public List<String> getDistinctManufacturerNames() {
        return itemDao.getDistinctManufacturerNames();
    }

    public void populateBusinessRefsForManufacturer(String manufacturer, BusinessRef businessRef) {
        itemDao.populateBusinessRefsForManufacturer(manufacturer, businessRef);
    }

    public List<Item> getItemsWithExpirationDate(List<String> itemIds) {
        return itemDao.getItemsWithExpirationDate(itemIds);
    }
    Long getItemRecordCountForManufacturer(String searchText) {
        return itemDao.getItemRecordCountForManufacturer(searchText);
    }

    public Map<String, Long> getItemRecordCountForManufacturerMap(List<String> stringList) {
        return itemDao.getItemRecordCountForManufacturerMap(stringList);
    }

    public Item findByMmcProductIdentifier(Integer mmcProductIdentifier) {
        return itemDao.findByMmcProductIdentifier(mmcProductIdentifier);
    }

    public Integer getSearchLimit(){
        return searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));
    }
}
