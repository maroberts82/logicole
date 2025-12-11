package logicole.servers.assemblage.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.assemblage.Assemblage;
import logicole.common.datamodels.assemblage.AssemblageBusinessEvent;
import logicole.common.datamodels.assemblage.AssemblageBusinessEventInfo;
import logicole.common.datamodels.assemblage.AssemblageConstants;
import logicole.common.datamodels.assemblage.AssemblageDashboardInfo;
import logicole.common.datamodels.assemblage.AssemblageItem;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageProduct;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchCriterion;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.assemblage.dao.AssemblageDao;
import logicole.servers.assemblage.dao.AssemblageItemDao;
import logicole.servers.assemblage.dao.AssociatedOrganizationDao;
import logicole.servers.assemblage.dao.AuthoritativeAssemblageDao;
import logicole.servers.assemblage.dao.AuthoritativeAssemblageProductDao;
import logicole.servers.assemblage.dao.AuthoritativeAssemblageStagingDao;
import logicole.servers.assemblage.dao.CommingledCodeDao;
import logicole.servers.assemblage.dao.ConfigurationDao;
import logicole.servers.assemblage.dao.CriticalCodeDao;
import logicole.servers.assemblage.dao.CustomerDao;
import logicole.servers.assemblage.dao.DeferredCodeDao;
import logicole.servers.assemblage.dao.EquipmentReportingCodeDao;
import logicole.servers.assemblage.dao.ExpenseCenterDao;
import logicole.servers.assemblage.dao.ManagedDao;
import logicole.servers.assemblage.dao.OperationalStatusDao;
import logicole.servers.assemblage.dao.ScopeDao;
import org.apache.commons.lang3.StringUtils;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@ApplicationScoped
public class AssemblageManager extends BaseManager {

    @Inject
    private AssemblageDao assemblageDao;
    @Inject
    private AssemblageItemDao assemblageItemDao;
    @Inject
    private AuthoritativeAssemblageDao authoritativeAssemblageDao;
    @Inject
    private AuthoritativeAssemblageProductDao authoritativeAssemblageProductDao;
    @Inject
    private AssociatedOrganizationDao associatedOrganizationDao;
    @Inject
    private AuthoritativeAssemblageStagingDao authoritativeAssemblageStagingDao;
    @Inject
    private ConfigurationDao configurationDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private BusinessEventProcessor businessEventProcessor;
    @Inject
    private CommingledCodeDao commingledCodeDao;
    @Inject
    private CriticalCodeDao criticalCodeDao;
    @Inject
    private DeferredCodeDao deferredCodeDao;
    @Inject
    private OperationalStatusDao operationalStatusDao;
    @Inject
    private EquipmentReportingCodeDao equipmentReportingCodeDao;
    @Inject
    private ScopeDao scopeDao;
    @Inject
    private ManagedDao managedDao;
    @Inject
    private CustomerDao customerDao;
    @Inject
    private ExpenseCenterDao expenseCenterDao;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = assemblageDao;
        setDatabaseProperties("assemblage");
    }

    public Assemblage getAssemblageById(String id) {
        return assemblageDao.findById(id);
    }

    public ESearchEngine getAssemblageSearchEngine() {
        return searchHelper.getSearchEngine(Objects.requireNonNull(getConfigValue("assemblageSearchEngine")));
    }

    public SearchResult<Assemblage> getAssemblageSearchResults(SearchInput searchInput, String customerId, String currentNodeName, String currentNodeAncestry) {

        SearchResult<Assemblage> searchResult = new SearchResult<>();

        addAssemblageSearchCriteria(searchInput, currentNodeName, currentNodeAncestry);
        addSearchCriteria(searchInput, AssemblageConstants.CUSTOMER, customerId);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("assemblageSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("assemblageSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("assemblageTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("assemblageProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("assemblageSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("assemblageSearchResultLimit"));
        List<Document> returnDocuments = assemblageDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, Assemblage.class, searchResult);

        return searchResult;
    }

    private void addAssemblageSearchCriteria(SearchInput searchInput, String currentNodeName, String currentNodeAncestry) {

        String currentOrgId = getCurrentUser().currentOrgId;

        if (AssemblageConstants.CUSTOMER_ORG_TYPE_ID.equalsIgnoreCase(getCurrentUser().orgTypeId)) {
            if (isLog(currentNodeName)) {
                // if the user searching is a log customer
                List<String> currentNodeAncestorIds = StringUtil.convertCsvToList(currentNodeAncestry, StringUtil.EIncludeEmpty.No);
                currentOrgId = currentNodeAncestorIds.get(currentNodeAncestorIds.size() - 2);
                searchHelper.includeAncestrySearchCriteria(currentOrgId, searchInput);
            } else {
                // if the user searching is a non-log customer
                addSearchCriteria(searchInput, AssemblageConstants.CUSTOMER_NODE_REF_ID, currentOrgId);
            }
        }
        else {
            searchHelper.includeAncestrySearchCriteria(currentOrgId, searchInput);
        }
    }

    private void addSearchCriteria(SearchInput searchInput, String propName, String propValue) {
        if  (!StringUtil.isBlankOrNull(propValue)) {
            if (searchInput.searchCriteria == null) {
                searchInput.searchCriteria = new ArrayList<>();
            }
            SearchCriterion searchCriterion = new SearchCriterion();
            searchCriterion.propName = propName;
            searchCriterion.propValues = new String[1];
            searchCriterion.propValues[0] = propValue;
            searchInput.searchCriteria.add(searchCriterion);
        }
    }

    private boolean isLog(String currentNodeName) {
        return currentNodeName.endsWith(AssemblageConstants.LOG_SUFFIX);
    }

    public AssemblageDashboardInfo getAssemblageDashboardStats(String currentNodeName, String currentNodeAncestry) {

        boolean isLog = isLog(currentNodeName);

        String currentOrgId = getCurrentUser().currentOrgId;
        String orgTypeId = getCurrentUser().orgTypeId;

        Date dateMinus1 = dateUtil.manipulateDate(Calendar.DATE, -1);
        Date datePlus30 = dateUtil.manipulateDate(Calendar.DATE, 30);
        Date datePlus60 = dateUtil.manipulateDate(Calendar.DATE, 60);
        Date datePlus90 = dateUtil.manipulateDate(Calendar.DATE, 90);
        Date datePlus180 = dateUtil.manipulateDate(Calendar.DATE, 180);
        Date datePlus12 = dateUtil.manipulateDate(Calendar.MONTH, 12);
        Date datePlus24 = dateUtil.manipulateDate(Calendar.MONTH, 24);

        AssemblageDashboardInfo assemblageDashboardInfo = new AssemblageDashboardInfo();
        assemblageDashboardInfo.buildControlNumberCount = assemblageDao.getMissingBuildControlNumberCount(currentOrgId, orgTypeId, currentNodeAncestry, isLog);
        assemblageDashboardInfo.inventoryCycleCount = assemblageDao.getMissingInventoryCycleCount(currentOrgId, orgTypeId, currentNodeAncestry, isLog);
        assemblageDashboardInfo.inventoryCycleCount30Day = assemblageDao.getInventoryDueCount(currentOrgId, datePlus30, orgTypeId, currentNodeAncestry, isLog);
        assemblageDashboardInfo.inventoryCycleCount60Day = assemblageDao.getInventoryDueCount(currentOrgId, datePlus60, orgTypeId, currentNodeAncestry, isLog);
        assemblageDashboardInfo.inventoryCycleCount90Day = assemblageDao.getInventoryDueCount(currentOrgId, datePlus90, orgTypeId, currentNodeAncestry, isLog);
        assemblageDashboardInfo.inventoryCycleCount180Day = assemblageDao.getInventoryDueCount(currentOrgId, datePlus180, orgTypeId, currentNodeAncestry, isLog);
        assemblageDashboardInfo.inventoryCycleCount12Month = assemblageDao.getInventoryDueCount(currentOrgId, datePlus12, orgTypeId, currentNodeAncestry, isLog);
        assemblageDashboardInfo.inventoryCycleCount24Month = assemblageDao.getInventoryDueCount(currentOrgId, datePlus24, orgTypeId, currentNodeAncestry, isLog);
        assemblageDashboardInfo.inventoryCycleCountPastDue = assemblageDao.getInventoryDueCount(currentOrgId, dateMinus1, orgTypeId, currentNodeAncestry, isLog);
        assemblageDashboardInfo.missingFundCountLog = assemblageDao.getMissingFundCountLog(currentOrgId, orgTypeId, currentNodeAncestry);
        return assemblageDashboardInfo;
    }

    public ESearchEngine getAuthoritativeAssemblageSearchEngine() {
        return searchHelper.getSearchEngine(Objects.requireNonNull(getConfigValue("authoritativeAssemblageSearchEngine")));
    }

    public SearchResult<AuthoritativeAssemblage> getAuthoritativeAssemblageSearchResults(SearchInput searchInput, String currentNodeId, String currentNodeAncestry) {
        SearchResult<AuthoritativeAssemblage> searchResult = new SearchResult<>();

        if (!StringUtil.isEmptyOrNull(currentNodeId) && !StringUtil.isEmptyOrNull(currentNodeAncestry)) {
            searchHelper.includeHigherOrgsSearchCriteria(searchInput, currentNodeId, currentNodeAncestry);
        }

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("authoritativeAssemblageSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("authoritativeAssemblageSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("authoritativeAssemblageTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("authoritativeAssemblageProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("authoritativeAssemblageSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("authoritativeAssemblageSearchResultLimit"));
        List<Document> returnDocuments = authoritativeAssemblageDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, AuthoritativeAssemblage.class, searchResult);

        return searchResult;
    }

    public SearchResult<AuthoritativeAssemblage> getAuthoritativeAssemblageSearchResultsForAssemblageCreate(SearchInput searchInput, String currentNodeId, String currentNodeAncestry) {
        SearchResult<AuthoritativeAssemblage> searchResult = new SearchResult<>();

        if (!StringUtil.isEmptyOrNull(currentNodeId) && !StringUtil.isEmptyOrNull(currentNodeAncestry)) {
            searchHelper.includeHigherOrgsSearchCriteria(searchInput, currentNodeId, currentNodeAncestry);
        }

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("authoritativeAssemblageTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("authoritativeAssemblageProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("authoritativeAssemblageSortFields"));

        searchResult.results = authoritativeAssemblageDao.getAuthoritativeAssemblageSearchResultsForAssemblageCreate(searchInput, textSearchFields, sort, projection);

        return searchResult;
    }

    public SearchResult<Assemblage> getAssemblageFundSearchResults(SearchInput searchInput, String currentNodeName, String currentNodeAncestry) {

        SearchResult<Assemblage> searchResult = new SearchResult<>();

        addAssemblageSearchCriteria(searchInput, currentNodeName, currentNodeAncestry);
        addSearchCriteria(searchInput, AssemblageConstants.SCOPE, AssemblageConstants.LOG);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("assemblageFundSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("assemblageFundSearchFacetCategories"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("assemblageProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("assemblageSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("assemblageSearchResultLimit"));
        List<Document> returnDocuments = assemblageDao.aggregateSearch(searchInput, null, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, Assemblage.class, searchResult);

        return searchResult;
    }

    public List<AuthoritativeAssemblage> getAuthoritativeAssemblageByIdentifierAndIncrement(String identifier, String increment) {
        return authoritativeAssemblageDao.getAuthoritativeAssemblageByIdentifierAndIncrement(identifier, increment);
    }

    public List<Assemblage> getAssemblages(String identifier, String increment, String subAssemblage) {
        return assemblageDao.getAssemblages(identifier, increment, subAssemblage);
    }

    public List<Assemblage> getSubAssemblages(String identifier, String increment, String instance) {
        return assemblageDao.getSubAssemblages(identifier, increment, instance);
    }

    public List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsById(String id)
    {
        return authoritativeAssemblageProductDao.getAuthoritativeAssemblageProductsById(id);
    }

    public List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsByProductIdentifier(String productIdentifier)
    {
        return authoritativeAssemblageProductDao.getAuthoritativeAssemblageProductsByProductIdentifier(productIdentifier);
    }

    public List<AssemblageItem> getItemsByAssemblageId(String id)
    {
        return assemblageItemDao.getItemsByAssemblageId(id);
    }

    public List<AssemblageItem> getItemsByAssemblageItemIds(List<String> ids)
    {
        return assemblageItemDao.getItemsByAssemblageItemIds(ids);
    }

    public List<AssemblageItem> getAssemblageItemsByItemId(String id)
    {
        return assemblageItemDao.getAssemblageItemsByItemId(id);
    }

    public float getAssemblageTotalCost(String id) {

        MonetaryValue assemblageTotal = new MonetaryValue(0);

        List<AssemblageItem> assemblageItems = assemblageItemDao.getItemsByAssemblageId(id);

        for (AssemblageItem assemblageItem: assemblageItems) {

            MonetaryValue price = assemblageItem.catalogRef.price;
            Integer onHandQuantity = assemblageItem.onHandQuantity;
            MonetaryValue lineTotal = price.multiply(onHandQuantity);

            assemblageTotal = assemblageTotal.add(lineTotal);
        }

        return assemblageTotal.getFloatVal();
    }

    public List<AuthoritativeAssemblage> getAuthoritativeAssemblagesByKeyFields(List<AuthoritativeAssemblage> assemblagesToSearchFor)
    {
        return authoritativeAssemblageDao.getAuthoritativeAssemblagesByKeyFields(assemblagesToSearchFor);
    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        return (config != null ? config.value : null);
    }

    public Assemblage addAssemblage(Assemblage assemblage) {
        StringBuilder errMsg = new StringBuilder("Failed to create ! Missing");
        if (!validateRequiredFieldsForCreate(assemblage, errMsg)) {
            throw new ApplicationException(errMsg.toString());
        }
        assemblageDao.insert(assemblage);
        return assemblage;
    }

    public int getLastInstanceForIdentifierIncrementSubAssemblage(String identifier, String increment, String subAssemblage) {
        return assemblageDao.getLastInstanceForIdentifierIncrementSubAssemblage(identifier, increment,subAssemblage);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;
        String updateMessage = "Updated {} {} in {} Assemblage(s)";

        switch (refObjectName) {

            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = assemblageDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = associatedOrganizationDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = authoritativeAssemblageDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = authoritativeAssemblageStagingDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = assemblageItemDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = commingledCodeDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = criticalCodeDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = customerDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = deferredCodeDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = equipmentReportingCodeDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = expenseCenterDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = managedDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = operationalStatusDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = scopeDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                break;

            default:
                logger.warn("no {} case found for switch to update Assemblage data reference", refObjectName);
                break;
        }
    }

    private boolean validateRequiredFieldsForCreate(Assemblage assemblage, StringBuilder errMsg) {
        boolean isValid = true;

        if (StringUtil.isEmptyOrNull(assemblage.type)) {
            errMsg.append(" Assemblage Type");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(assemblage.associatedOrganizationRef.code)) {
            errMsg.append(" Associated Organization");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(assemblage.identifier)) {
            errMsg.append(" Identifier");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(assemblage.increment)) {
            errMsg.append(" Increment");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(assemblage.subAssemblage)) {
            errMsg.append(" Sub Assemblage");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(assemblage.description)) {
            errMsg.append(" Description");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(assemblage.operationalStatus)) {
            errMsg.append(" Operational Status");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(assemblage.scope)) {
            errMsg.append(" Owner");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(assemblage.customer) && "Customer".equals(assemblage.scope)) {
            errMsg.append(" Customer");
            isValid = false;
        }
        if (assemblage.expenseCenter ==null && !("LOG".equals(assemblage.scope))) {
            errMsg.append(" Expense Center");
            isValid = false;
        }
        return isValid;
    }

    public void deleteAssemblageById(String assemblageId) {
        assemblageDao.deleteById(assemblageId);
    }

    public Assemblage updateAssemblage(Assemblage assemblage) {
        return assemblageDao.update(assemblage);
    }

    public AuthoritativeAssemblage updateAuthoritativeAssemblage(AuthoritativeAssemblage authoritativeAssemblage) {
        return authoritativeAssemblageDao.update(authoritativeAssemblage);
    }

    public AssemblageItem addAssemblageItem(AssemblageItem assemblageItem) {
        return assemblageItemDao.insert(assemblageItem);
    }

    public AssemblageItem updateAssemblageItem(AssemblageItem assemblageItem) {
        return assemblageItemDao.update(assemblageItem);
    }

    public void saveEndItems(List<AssemblageItem> assemblageItems) {
        assemblageItemDao.saveEndItems(assemblageItems);
    }

    public List<AssemblageItem> getCurrentEndItems(String id) {
        return assemblageItemDao.getCurrentEndItems(id);
    }

    public void saveSupportItems(List<AssemblageItem> assemblageItems) {
        assemblageItemDao.saveSupportItems(assemblageItems);
    }

    public List<AssemblageItem> getCurrentSupportItems(String id) {
        return assemblageItemDao.getCurrentSupportItems(id);
    }

    public int addAssemblageItems(List<AssemblageItem> assemblageItems) {
        return assemblageItemDao.addAssemblageItems(assemblageItems);
    }

    public int getNewAuthoritativeAssemblageIndicatorDays() {
        return Integer.parseInt(getConfigValue("newAuthoritativeAssemblageIndicatorDays"));
    }

    public List<AuthoritativeAssemblageProduct> getProductsByAuthAssemblageRefIdAndProductId(String authAssemblageRefId, String productIdentifier) {
        return authoritativeAssemblageProductDao.getProductsByAuthAssemblageRefIdAndProductId(authAssemblageRefId, productIdentifier);
    }

    public String getItemCountByAssemblageId(String id)
    {
        return assemblageItemDao.getItemCountByAssemblageId(id);
    }

    public String getCriticalItemCountByAssemblageId(String id)
    {
        return assemblageItemDao.getCriticalItemCountByAssemblageId(id);
    }

    public void updateInventoryCycle(Assemblage assemblage) {
        assemblageDao.updateInventory(assemblage.getId(), assemblage.inventory);
    }

    public void savePrimeSubItems(List<AssemblageItem> assemblageItems) {
        assemblageItemDao.savePrimeSubItems(assemblageItems);
    }

    public List<AssemblageItem> getAssemblageItemsByPrimeItemId(String id)
    {
        return assemblageItemDao.getAssemblageItemsByPrimeItemId(id);
    }

    public List<AssemblageItem> getItemsAvailableForPrimeSub(String id)
    {
        return assemblageItemDao.getItemsAvailableForPrimeSub(id);
    }

    public AssemblageItem getAssemblageItemById(String id) {
        return assemblageItemDao.getAssemblageItemById(id);
    }

    public AssemblageItem updateOnHandQuantity(String assemblageId, String itemId, Integer onHandQuantity) {
        return assemblageItemDao.updateOnHandQuantity(assemblageId, itemId, onHandQuantity);
    }

    public void saveBusinessEventsHistory(List<AssemblageBusinessEventInfo> assemblageBusinessEventInfo) {
        for (AssemblageBusinessEventInfo assemblageBusinessEvent : assemblageBusinessEventInfo) {
            saveBusinessEventHistory(assemblageBusinessEvent);
        }
    }

    public AssemblageBusinessEvent saveBusinessEventHistory(AssemblageBusinessEventInfo assemblageBusinessEventInfo) {
        EBusinessEventType eBusinessEventType = EBusinessEventType.fromString(assemblageBusinessEventInfo.businessEventType);
        return businessEventProcessor.handleEvent(this, businessEvent -> {
            businessEvent.microservice = EMicroservice.Assemblage;
            businessEvent.businessEventType = eBusinessEventType;
            businessEvent.documentId = generateDocumentId(assemblageBusinessEventInfo);
            AssemblageBusinessEvent assemblageBusinessEvent = new AssemblageBusinessEvent();
            assemblageBusinessEvent.assemblageIdentifier = assemblageBusinessEventInfo.assemblage.identifier
                    + assemblageBusinessEventInfo.assemblage.increment
                    + assemblageBusinessEventInfo.assemblage.instance
                    + assemblageBusinessEventInfo.assemblage.subAssemblage;
            assemblageBusinessEvent.legacyTransactionCode = assemblageBusinessEventInfo.legacyCode;
            assemblageBusinessEvent.transactionDescription = eBusinessEventType.displayText;
            assemblageBusinessEvent.owningOrganization = assemblageBusinessEventInfo.inventoryRecord.inventorySystemRef.nodeIdentifier;
            assemblageBusinessEvent.customerItemIdentifier = assemblageBusinessEventInfo.inventoryRecord.catalogRef.catalogItemIdentifier;
            assemblageBusinessEvent.enterpriseProductIdentifier = assemblageBusinessEventInfo.inventoryRecord.itemRef.enterpriseProductIdentifier;
            assemblageBusinessEvent.shortDescription = assemblageBusinessEventInfo.inventoryRecord.itemRef.shortItemDescription;
            assemblageBusinessEvent.quantity = assemblageBusinessEventInfo.quantity;
            assemblageBusinessEvent.fundCenter = assemblageBusinessEventInfo.assemblage.expenseCenter.name;
            assemblageBusinessEvent.unitOfPurchaseCode = assemblageBusinessEventInfo.inventoryRecord.catalogRef.sellerPackageUnitText;
            assemblageBusinessEvent.unitOfPurchasePrice = assemblageBusinessEventInfo.inventoryRecord.catalogRef.price;
            assemblageBusinessEvent.sourceOfSupplyCode = assemblageBusinessEventInfo.inventoryRecord.sellerRef.sellerName;
            assemblageBusinessEvent.sourceOfSupplyType = assemblageBusinessEventInfo.inventoryRecord.sellerRef.sellerType;
            assemblageBusinessEvent.userName = getCurrentUser().fullName;
            assemblageBusinessEvent.updateDate = new Date();
            assemblageBusinessEvent.transactionReversed = false;
            assemblageBusinessEvent.reasonCode = assemblageBusinessEventInfo.reasonCode;
            assemblageBusinessEvent.reasonText = assemblageBusinessEventInfo.reasonText;
            assemblageBusinessEvent.stratificationName = assemblageBusinessEventInfo.stratificationName;
            businessEvent.assemblageBusinessEvent = assemblageBusinessEvent;
            return assemblageBusinessEvent;
        });
    }

    // TODO: replace this with the common method that is being worked
    public String generateDocumentId(AssemblageBusinessEventInfo assemblageBusinessEventInfo)
    {
        return assemblageBusinessEventInfo.assemblage.customerNodeRef.nodeIdentifier
                + dateUtil.getJulianDay()
                + StringUtils.defaultString(stringUtil.getUniqueIdentifier().substring(4),"0000");
    }

    public List<AssemblageItem> getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId(String assemblageId, String customerItemId, String enterpriseProductId)
    {
        return assemblageItemDao.getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId(assemblageId, customerItemId, enterpriseProductId);
    }

    public void deleteAssemblageItem(AssemblageItem assemblageItem) {
        assemblageItemDao.delete(assemblageItem);
    }

    public void deleteAssemblages(List<Assemblage> assemblages) {
        List<ObjectId> assemblageObjectIdsToDelete = new ArrayList<>();
        List<ObjectId> assemblageItemObjectIdsToDelete = new ArrayList<>();
        List<String> assemblageIds = new ArrayList<>();

        for (Assemblage assemblage : assemblages) {
            assemblageIds.add(assemblage.getId());
            assemblageObjectIdsToDelete.add(new ObjectId(assemblage.getId()));
        }
        for (AssemblageItem assemblageItem: getItemsByAssemblageIds(assemblageIds)) {
            assemblageItemObjectIdsToDelete.add(new ObjectId(assemblageItem.getId()));
        }

        assemblageItemDao.deleteByIds(assemblageItemObjectIdsToDelete);
        assemblageDao.deleteByIds(assemblageObjectIdsToDelete);
    }

    public List<AssemblageItem> getItemsByAssemblageIds(List<String> assemblageIds)
    {
        return assemblageItemDao.getItemsByAssemblageIds(assemblageIds);
    }
}
