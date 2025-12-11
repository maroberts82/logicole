package logicole.servers.catalog.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.catalog.*;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.*;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.catalog.dao.ConfigurationDao;
import logicole.servers.catalog.dao.CatalogDao;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.*;

@ApplicationScoped
public class CatalogManager extends BaseManager {
    @Inject
    private CatalogDao catalogDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private ConfigurationDao catalogConfigurationDao;
    @Inject
    private CatalogUpdateManager catalogUpdateManager;

    private static final String CATALOG_ITEM_IDENTIFIER = "catalogItemIdentifier";

    public List<Catalog> doesCatalogRecordExist(Catalog catalog) {
        List<Catalog> returnList = new ArrayList<>();
        if (catalog.getId() != null) {
            returnList.add(catalogDao.findById(catalog.getId()));
        } else {
            returnList = catalogDao.findCatalogRecordsByCriteria(catalog);
        }
        return returnList;
    }

    public Catalog getById(@NotNull String id) {
        return catalogDao.findById(id);
    }

    public Catalog saveCatalogRecord(Catalog catalog) {
        validateCatalogRecord(catalog);
        if (!Objects.isNull(catalog.catalogItemIdentifier)) {
            catalog.catalogItemIdentifier = catalog.catalogItemIdentifier.toUpperCase();
        }
        return catalogUpdateManager.saveCatalogRecord(catalog);


    }

    public Catalog updateCatalogRecord(Catalog catalog) {
        return this.saveCatalogRecord(catalog);
    }

    public List<Catalog> saveCatalogRecords(List<Catalog> catalogList) {

        for (int i = 0; i < catalogList.size(); i++) {
            Catalog catalog1;
            if (Objects.nonNull(catalogList.get(i).catalogItemIdentifier)) {
                catalog1 = catalogDao.getCatalogByUniqueKey(catalogList.get(i).catalogItemIdentifier, catalogList.get(i).sellerRef.getId(), catalogList.get(i).itemPackaging.packageUnit, catalogList.get(i).buyerRef.getId());

                if (catalog1 == null) {
                    catalog1 = catalogUpdateManager.saveCatalogRecord(catalogList.get(i));
                    catalogList.set(i, catalog1);
                } else {
                    catalogList.get(i).setId(catalog1.getId());
                    catalog1 = catalogUpdateManager.saveCatalogRecord(catalogList.get(i));
                    catalogList.set(i, catalog1);
                }

            } else {
                catalog1 = catalogUpdateManager.saveCatalogRecord(catalogList.get(i));
                catalogList.set(i, catalog1);
            }

            catalogList.set(i, catalog1);
        }
        return catalogList;

    }

    private String getConfigValue(String name) {
        Configuration config = catalogConfigurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public ESearchEngine getCatalogSearchEngine() {
        return searchHelper.getSearchEngine(Objects.requireNonNull(getConfigValue("catalogSearchEngine")));
    }

    public SearchResult<CatalogDTO> getCatalogSearchResults(SearchInput searchInput) {
        return getScopedCatalogSearchResults(null,searchInput);
    }

    public SearchResult<CatalogDTO> getScopedCatalogSearchResults(String scope, SearchInput searchInput) {
        SearchResult<CatalogDTO> searchResult = new SearchResult<>();
        CatalogAggregationCallback callback = new CatalogAggregationCallback();

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("catalogTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("catalogTextSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("catalogTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("catalogTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("catalogSearchSortFields"));
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));

        if (!StringUtil.isEmptyOrNull(scope)) {
            SearchCriterion typeCriteria = new SearchCriterion();
            typeCriteria.propName = "preferredSource";
            typeCriteria.propValues = List.of().toArray();
            typeCriteria.method = SearchCriterion.CUSTOM_BSON_ONLY;
            searchInput.searchCriteria.add(typeCriteria);
            SearchCategory tasksExistCategory = criteriaMap.get("preferredSource");
            tasksExistCategory.customizedBson = "$or: [{\"isPreferredSource\": true},{$and: [{\"isPreferredSource\": false},{\"sellerRef.id\": {$eq:'' }}]}]";
        }

        List<Document> returnDocuments = catalogDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort, null, false, callback);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, CatalogDTO.class, searchResult);
        return  searchResult;
    }




    public List<Catalog> getPreferredSourcesByEnterpriseProductIdentifier(String buyerId, String enterpriseProductIdentifier) {
        return catalogDao.getPreferredSourcesByEnterpriseProductIdentifier(buyerId, enterpriseProductIdentifier, true);
    }

    public List<Catalog> getRecordsByCustomerItemIdentifier(String buyerId, String itemIdentifier) {
        return catalogDao.getRecordsByCatalogItemIdentifier(buyerId, itemIdentifier);
    }

    public List<Catalog> getRecordsByCustomerItemIdentifierOrDescription(String buyerId, String searchText) {
        return catalogDao.getRecordsByCustomerItemIdentifierOrDescription(buyerId, searchText);
    }

    public List<Catalog> getAncestryRecordsByCustomerItemIdentifierOrDescription(String buyerId, String searchText) {
        return catalogDao.getAncestryRecordsByCustomerItemIdentifierOrDescription(buyerId, searchText);
    }

    public List<Catalog> getDefaultRecordsByEnterpriseProductIdentifier(String buyerId, String enterpriseProductIdentifier) {
        return catalogDao.getDefaultRecordsByEnterpriseProductIdentifier(buyerId, enterpriseProductIdentifier);
    }

    public CatalogUpdateResult updateLocalItemInformation(CatalogUpdateRequest catalogUpdateRequest) {
        List<String> fieldNames = getLocalInformationAttributes();
        return catalogUpdateManager.updateCatalogFields(catalogUpdateRequest, fieldNames);

    }

    private List<String> getLocalInformationAttributes() {
        List<String> attributes = new ArrayList<>();
        attributes.add(CATALOG_ITEM_IDENTIFIER);
        attributes.add("commodityCodeRef");
        attributes.add("isActive");
        attributes.add("isStandardized");
        attributes.add("customAttributes");
        attributes.add("shortDescription");
        attributes.add("longDescription");
        attributes.add("additionalCatalogItemIdentifiers");
        return attributes;
    }

    public SearchResult<CatalogDTO> getCatalogSearchResultsForAssemblage(List<String> catalogIds) {
        SearchResult<CatalogDTO> searchResult = new SearchResult<>();
        searchResult.results = searchHelper.convertFromDocument(catalogDao.getCatalogSearchResultsForAssemblage(catalogIds), CatalogDTO.class, null);
        return searchResult;
    }

    public List<Catalog> getMedicalEquipmentRepairParts(String managedByNodeId) {
        return catalogDao.getMedicalEquipmentRepairParts(managedByNodeId);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "BuyerRef":
                BuyerRef buyerRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), BuyerRef.class);
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    catalogDao.deleteBuyerRef(buyerRef);
                } else {
                    catalogDao.updateBuyerRef(buyerRef);
                }
                break;
            case "CommodityCodeRef":
                CommodityCodeRef commodityCodeRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), CommodityCodeRef.class);
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    catalogDao.deleteCommodityCodeRef(commodityCodeRef);
                } else {
                    catalogDao.updateCommodityCodeRef(commodityCodeRef);
                }
                break;
            case "ItemRef":
                ItemRef itemRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), ItemRef.class);
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    catalogDao.deleteItemRef(itemRef);
                } else {
                    catalogDao.updateItemRef(itemRef);
                }
                break;
            case "SellerRef":
                SellerRef sellerRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), SellerRef.class);
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    catalogDao.deleteSellerRef(sellerRef);
                } else {
                    catalogDao.updateSellerRef(sellerRef);
                }
                break;
            default:
                break;
        }
    }

    public void validateCatalogRecord(Catalog catalogRecord) {
        validateCatalogRecord(catalogRecord, true);
    }

    public void validateCatalogRecord(Catalog catalogRecord, boolean checkDuplicateCatalogItemIdentifier) {
        validateCatalogRecord(catalogRecord, null, checkDuplicateCatalogItemIdentifier);
    }

    public void validateCatalogRecord(Catalog catalogRecord, List<String> fieldNames, boolean checkDuplicateCatalogItemIdentifier) {
        List<String> validationErrors = new ArrayList<>();

        if (checkDuplicateCatalogItemIdentifier) {
            if (needToCheckField(CATALOG_ITEM_IDENTIFIER, fieldNames)) {
                try {
                    validateCatalogItemIdentifier(catalogRecord);
                } catch (ValidationException ex) {
                    validationErrors.add(ex.getMessage());
                }
            }
        }
        validateRequiredFields(catalogRecord, validationErrors, fieldNames);

        if (!ListUtil.isEmpty(validationErrors)) {
            throw new ValidationException(String.join(", ", validationErrors));
        }
    }

    private void validateRequiredFields(Catalog catalogRecord, List<String> validationErrors, List<String> fieldNames) {
        if (needToCheckField(CATALOG_ITEM_IDENTIFIER, fieldNames)) {
            validateRequiredField(catalogRecord.catalogItemIdentifier, "Catalog Item Identifier is required.", validationErrors);
        }
        if (needToCheckField("commodityCodeRef", fieldNames)) {
            validateRequiredField(catalogRecord.commodityCodeRef, "Fund Category is required.", validationErrors);
        }
        if (needToCheckField("longDescription", fieldNames)) {
            validateRequiredField(catalogRecord.longDescription, "Long Description is required.", validationErrors);
        }
        if (needToCheckField("shortDescription", fieldNames)) {
            validateRequiredField(catalogRecord.shortDescription, "Short Description is required.", validationErrors);
        }
    }

    private void validateRequiredField(String field, String errorMessage, List<String> validationErrors) {
        if (StringUtil.isBlankOrNull(field)) {
            validationErrors.add(errorMessage);
        }
    }

    private void validateRequiredField(CommodityCodeRef commodityCodeRef, String errorMessage, List<String> validationErrors) {
        if (Objects.isNull(commodityCodeRef) || StringUtil.isEmptyOrNull(commodityCodeRef.code)) {
            validationErrors.add(errorMessage);
        }
    }

    private void validateRequiredField(SellerRef sellerRef, String errorMessage, List<String> validationErrors) {
        if (Objects.isNull(sellerRef) ||
                StringUtil.isEmptyOrNull(sellerRef.sellerName) ||
                StringUtil.isEmptyOrNull(sellerRef.sellerType)) {
            validationErrors.add(errorMessage);
        }
    }

    private void validateRequiredField(MonetaryValue monetaryValue, String errorMessage, List<String> validationErrors) {
        if (Objects.isNull(monetaryValue)) {
            validationErrors.add(errorMessage);
        }
    }

    private boolean needToCheckField(String fieldName, List<String> fieldNames) {
        return (fieldNames == null) || (fieldNames.contains(fieldName));
    }

    public List<Catalog> getCatalogCommodityResults(String searchText, String siteId) {
        return catalogDao.getCatalogCommodityResults(searchText, siteId);
    }

    public List<Catalog> getCatalogProductGroupResults(String searchText, String siteId) {
        return catalogDao.getCatalogProductGroupResults(searchText, siteId);
    }

    public List<Catalog> getCatalogProductSubstituteGroupResults(String searchText, String siteId) {
        return catalogDao.getCatalogProductSubstituteGroupResults(searchText, siteId);
    }

    public List<Catalog> findCatalogByCriteria(ItemSearchCriteria searchInput) {
        return catalogDao.findCatalogByCriteria(searchInput);
    }

    public void validateCatalogItemIdentifier(Catalog catalog) {
        Catalog existingCatalog = catalogDao.getCatalogByUniqueKey(catalog.catalogItemIdentifier, catalog.sellerRef.getId(), catalog.sellerPackageUnit, catalog.buyerRef.getId());
        if (!Objects.isNull(existingCatalog)) {
            String catalogId = catalog.getId();
            if ((Objects.isNull(catalogId)) || (!catalogId.equalsIgnoreCase(existingCatalog.getId()))) {
                throw new ValidationException("Catalog Item Identifier " + catalog.catalogItemIdentifier + " already exists.");
            }
        }
    }

    public List<Catalog> getCatalogRecordsByCatalogItemIdentifier(String catalogItemIdentifier, String currentNodeId) {
        return catalogDao.getCatalogRecordsByCatalogItemIdentifier(catalogItemIdentifier, currentNodeId);
    }

    public Catalog saveCatalogSourcingRecord(Catalog catalogSourcingRecord) {
        validateSourcingFields(catalogSourcingRecord);
        applySourcingEdits(catalogSourcingRecord);
        List<String> fieldNames = getSourcingFieldNames();
        if (StringUtil.isEmptyOrNull(catalogSourcingRecord.getId())) {
            return catalogUpdateManager.saveCatalogRecord(catalogSourcingRecord, fieldNames);
        } else {
            Catalog initialCatalogSourcingRecord = catalogDao.findById(catalogSourcingRecord.getId());

            if (catalogSourcingRecord.isPreferredSource) {
                Long updatereturn = catalogDao.updateIsPreferredSource(catalogSourcingRecord.getId(), catalogSourcingRecord.catalogItemIdentifier, catalogSourcingRecord.buyerRef.getId());
            }
            CatalogUpdateResult result = catalogUpdateManager.updateCatalogFields(initialCatalogSourcingRecord,
                    catalogSourcingRecord, fieldNames);

            return result.databaseCatalogItemRecord;
        }
    }


    public Integer getCountByCustomer(String itemId){
        return  catalogDao.getCountByCustomer(itemId);
    }

    public Map<String, Long> getCatalogRecordCountForItemIdMap(List<String> stringList) {
        return catalogDao.getCatalogRecordCountForItemIdMap(stringList);
    }

    public Map<String, Long> getItemCountByCustomer(List<String> itemIds) {
        return  getCatalogRecordCountForItemIdMap(itemIds);
    }


    private List<String> getSourcingFieldNames() {
        List<String> attributes = new ArrayList<>();
        attributes.add("isActive");
        attributes.add("isPreferredSource");
        attributes.add("itemPackaging");
        attributes.add("buyerRef");
        attributes.add("sellerRef");
        attributes.add("price");
        attributes.add("priceEffectiveDate");
        attributes.add("priceExpireDate");
        attributes.add("pricingAgreementIdentifier");
        attributes.add("pricingAgreementType");
        attributes.add("sellerPackageQuantity");
        attributes.add("sellerPackageUnit");
        attributes.add("sellerPackageUnitText");
        attributes.add("sellerProductIdentifier");
        attributes.add("sellerProductIdentifierType");
        attributes.add("leadTimeDays");
        attributes.add("minimumOrderQuantity");
        attributes.add("maximumOrderQuantity");
        attributes.add("multipleOrderQuantity");
        return attributes;
    }

    protected void validateSourcingFields(Catalog catalogSourcingRecord) {
        List<String> validationErrors = new ArrayList<>();
        try {
            validateCatalogRecord(catalogSourcingRecord, false);
        } catch (ValidationException ve) {
            validationErrors.add(ve.getMessage());
        }

        validateRequiredField(catalogSourcingRecord.sellerRef, "Supplier is required.", validationErrors);
        validateRequiredField(catalogSourcingRecord.sellerProductIdentifier, "Supplier Item Identifier is required.", validationErrors);
        validateRequiredField(catalogSourcingRecord.sellerProductIdentifierType, "Supplier Item Type is required.", validationErrors);
        validateRequiredField(catalogSourcingRecord.price, "Price is required.", validationErrors);
        validateMaxValue(catalogSourcingRecord.leadTimeDays, 999, "Lead Time Days", validationErrors);
        validateMaxValue(catalogSourcingRecord.minimumOrderQuantity, 9999, "Minimum Order Quantity", validationErrors);
        validateMaxValue(catalogSourcingRecord.maximumOrderQuantity, 999999, "Minimum Order Quantity", validationErrors);
        validateMaxValue(catalogSourcingRecord.multipleOrderQuantity, 9999, "Minimum Order Quantity", validationErrors);
        validateMaxLength(catalogSourcingRecord.pricingAgreementIdentifier, 30, "Pricing Agreement Number", validationErrors);

        validateBuyerPackaging(catalogSourcingRecord, "Catalog Packaging is required.", validationErrors);
        validateSupplierPackaging(catalogSourcingRecord, "Equivalent Supplier Packaging is required.", validationErrors);

        validateSupplierSourcing(catalogSourcingRecord, validationErrors);

        if (!ListUtil.isEmpty(validationErrors)) {
            throw new ValidationException(String.join(", ", validationErrors));
        }
    }

    protected void validateSupplierSourcing(Catalog catalogSourcingRecord, List<String> validationErrors) {
        CurrentUserBtRef currentUser = this.getCurrentUser();
        String currentOrgId = currentUser.currentOrgId;
        List<Catalog> supplierRecords = catalogDao.getSupplierCatalogRecordsByCatalogItemIdentifier(
                catalogSourcingRecord.catalogItemIdentifier,
                catalogSourcingRecord.sellerRef.id, currentOrgId);
        if ((Objects.nonNull(supplierRecords)) && (supplierRecords.size() > 0)) {
            removeMatchingRecordFromList(supplierRecords, catalogSourcingRecord.getId());
            if (supplierRecords.size() > 0) {
//                validationErrors.add("An organization cannot have more than 1 sourcing record per supplier.");
                validationErrors.add("This supplier already exists for this item.");
            }
        }
    }

    protected void removeMatchingRecordFromList(List<Catalog> supplierRecords, String id) {
        supplierRecords.removeIf((record) -> record.getId().equalsIgnoreCase(id));
    }

    protected void validateMaxValue(Integer field, int maxValue, String fieldName, List<String> validationErrors) {
        if (!Objects.isNull(field)) {
            if (field > maxValue) {
                validationErrors.add(fieldName + " value may not exceed " + maxValue + ".");
            }
        }
    }

    protected void validateMaxValue(Long field, int maxValue, String fieldName, List<String> validationErrors) {
        if (!Objects.isNull(field)) {
            if (field > maxValue) {
                validationErrors.add(fieldName + " value may not exceed " + maxValue + ".");
            }
        }
    }

    protected void validateMaxLength(String field, int maxLen, String fieldName, List<String> validationErrors) {
        if (!Objects.isNull(field)) {
            if (field.length() > maxLen) {
                validationErrors.add(fieldName + " value may not exceed " + maxLen + " characters.");
            }
        }
    }

    protected void applySourcingEdits(Catalog catalogSourcingRecord) {
        if (!Objects.isNull(catalogSourcingRecord.sellerProductIdentifier)) {
            catalogSourcingRecord.sellerProductIdentifier = catalogSourcingRecord.sellerProductIdentifier.toUpperCase();
        }

        if (!Objects.isNull(catalogSourcingRecord.catalogItemIdentifier)) {
            catalogSourcingRecord.catalogItemIdentifier = catalogSourcingRecord.catalogItemIdentifier.toUpperCase();
        }
        if (Objects.isNull(catalogSourcingRecord.isActive)) {
            catalogSourcingRecord.isActive = true;
        }
    }

    protected void validateBuyerPackaging(Catalog catalogSourcingRecord, String errorMessage, List<String> validationErrors) {
        if (Objects.isNull(catalogSourcingRecord) || (Objects.isNull(catalogSourcingRecord.itemPackaging))) {
            validationErrors.add(errorMessage);
        } else {
            List<String> missingFields = new ArrayList<>();
            if (StringUtil.isEmptyOrNull(catalogSourcingRecord.itemPackaging.packageUnit)) {
                missingFields.add("Package Unit");
            }
            if (StringUtil.isEmptyOrNull(catalogSourcingRecord.itemPackaging.packageUnitText)) {
                missingFields.add("Package Unit Text");
            }
            if (StringUtil.isEmptyOrNull(catalogSourcingRecord.itemPackaging.packageUnitDescription)) {
                missingFields.add("Package Unit Description");
            }
            if (!missingFields.isEmpty()) {
                String detailMessage = errorMessage + " Missing Buyer Packaging Fields: " + String.join(",", missingFields);
                validationErrors.add(detailMessage);
            }
        }
    }

    protected void validateSupplierPackaging(Catalog catalogSourcingRecord, String errorMessage, List<String> validationErrors) {
        if (Objects.isNull(catalogSourcingRecord)) {
            validationErrors.add(errorMessage);
        } else {
            List<String> missingFields = new ArrayList<>();
            if (StringUtil.isEmptyOrNull(catalogSourcingRecord.sellerPackageUnit)) {
                missingFields.add("Package Unit");
            }
            if (StringUtil.isEmptyOrNull(catalogSourcingRecord.sellerPackageUnitText)) {
                missingFields.add("Package Unit Text");
            }
            if (Objects.isNull(catalogSourcingRecord.sellerPackageQuantity)) {
                missingFields.add("Package Quantity");
            }
            if (!missingFields.isEmpty()) {
                String detailMessage = errorMessage + " Missing Seller Packaging Fields: " + String.join(",", missingFields);
                validationErrors.add(detailMessage);
            }
        }
    }


    public Catalog getCatalogByUniqueKey(String catalogItemIdentifier, String sellerId, String packageUnit, String buyerId) {
        return catalogDao.getCatalogByUniqueKey(catalogItemIdentifier,sellerId,packageUnit,buyerId);
    }

    public List<Catalog> getCatalogListByUniqueKey(String catalogItemIdentifier, String packageUnit, String buyerId, List<String> sellerIds) {
        return catalogDao.getCatalogListByUniqueKey(catalogItemIdentifier, packageUnit, buyerId, sellerIds);
    }

    public Catalog getPreferredSourceCatalog(String catalogItemIdentifier, String buyerId) {
        return catalogDao.getPreferredSourceCatalog(catalogItemIdentifier,buyerId);
    }

    public Integer getSearchLimit(){
        return searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));
    }
}
