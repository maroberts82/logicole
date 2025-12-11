package logicole.servers.catalog.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.catalog.CatalogDTO;
import logicole.common.datamodels.catalog.CatalogUpdateRequest;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.*;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.catalog.dao.CatalogDao;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CatalogManagerTest {
    @Mock
    protected ILogger logger;
    @Mock
    protected JSONUtil jsonUtil;
    @Mock
    protected RequestData requestData;
    @Mock
    private MicroserviceRequestUtil microserviceRequestUtil;
    @Mock
    protected BusinessEventHistoryDao businessEventHistoryDao;
    @Mock
    protected ConfigurationDao configurationDao;
    @Mock
    private SearchHelper searchHelper;


    @Mock
    private CatalogDao catalogDao;
    @Mock
    private logicole.servers.catalog.dao.ConfigurationDao catalogConfigurationDao;
    @Mock
    private ObjectMapper mapper;
    @Mock
    private CatalogUpdateManager catalogUpdateManager;
    @InjectMocks
    private CatalogManager catalogMgr;

    @Before
    public void before() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Spanky McFardle, Esquire";
        currentUserBtRef.currentOrgId = "McFardle Industries";
        currentUserBtRef.pkiDn = "pkidn.for.spanky";
        currentUserBtRef.orgTypeId = "commercial";
        currentUserBtRef.correlationId = "spanky.corr";
        currentUserBtRef.organizationRef = new OrganizationRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
    }

    @Test
    public void testDoesCatalogRecordExist() {
        Catalog record = mock(Catalog.class);
        catalogMgr.doesCatalogRecordExist(record);
        //    public List<Catalog> doesCatalogRecordExist(Catalog catalog) {
//        List<Catalog> returnList = new ArrayList<>();
//        if (catalog.getId() != null) {
//            returnList.add(catalogDao.findById(catalog.getId()));
//        } else {
//            returnList = catalogDao.findCatalogRecordsByCriteria(catalog);
//        }
//        return  returnList;
//    }
    }
//

    @Test
    public void testGetById() {
        String id = "foo";
        catalogMgr.getById(id);
    }

    @Test
    public void testSaveCatalogRecord() {
        Catalog record = mock(Catalog.class);
        record.sellerRef = new SellerRef();
        record.buyerRef = new BuyerRef();
        record.catalogItemIdentifier = "foo";
        record.commodityCodeRef = new CommodityCodeRef();
        record.commodityCodeRef.id = "111";
        record.commodityCodeRef.code = "foo";
        record.commodityCodeRef.name = "foo";
        record.commodityCodeRef.type = "foo";
        record.commodityCodeRef.commodityType = "foo";
        record.commodityCodeRef.commodityClassName = "foo";
        record.longDescription = "foo";
        record.shortDescription = "foo";
        catalogMgr.saveCatalogRecord(record);
    }


    @Test
    public void testUpdateCatalogRecord() {
        Catalog record = mock(Catalog.class);
        record.sellerRef = new SellerRef();
        record.buyerRef = new BuyerRef();
        // Catalog Item Identifier is required., Fund Category is required., Long Description is required., Short Description is required.
        record.catalogItemIdentifier = "spanky";
        record.commodityCodeRef = new CommodityCodeRef();
        record.commodityCodeRef.id = ObjectId.get().toString();
        record.commodityCodeRef.code = "sp1";
        record.commodityCodeRef.name = "spankster";
        record.commodityCodeRef.commodityType = "mcfardle";
        record.commodityCodeRef.type = "spanky";
        record.commodityCodeRef.commodityClassName = "Spanky McFardle";
        record.commodityCodeRef.usageType = new ArrayList<>();
        record.longDescription = "long spanky";
        record.shortDescription = "short spanky";
        catalogMgr.updateCatalogRecord(record);
    }

    @Test
    public void testSaveCatalogRecords() {
        List<Catalog> list = new ArrayList<>();
        list.add(new Catalog());
        list.add(new Catalog());
        list.add(new Catalog());
        catalogMgr.saveCatalogRecords(list);
    }

    @Test
    public void testGetPreferredSourcesByEnterpriseProductIdentifier() {
        catalogMgr.getPreferredSourcesByEnterpriseProductIdentifier("buyer123", "epi123");
    }

    @Test
    public void testGetRecordsByCustomerItemIdentifier() {
        catalogMgr.getRecordsByCustomerItemIdentifier("buyer1234", "itemid1234");
    }

    @Test
    public void testGetRecordsByCustomerItemIdentifierOrDescription() {
        catalogMgr.getRecordsByCustomerItemIdentifierOrDescription("buyer12", "searchtext");
    }

    @Test
    public void testGetAncestryRecordsByCustomerItemIdentifierOrDescription() {
        catalogMgr.getAncestryRecordsByCustomerItemIdentifierOrDescription("buyer1234", "search test");
    }

    @Test
    public void testGetDefaultRecordsByEnterpriseProductIdentifier() {
        catalogMgr.getDefaultRecordsByEnterpriseProductIdentifier("buyer1234", "epi111");
    }

    @Test
    public void testUpdateLocalItemInformation() {
        CatalogUpdateRequest catalogUpdateRequest = mock(CatalogUpdateRequest.class);
        catalogMgr.updateLocalItemInformation(catalogUpdateRequest);
    }

    @Test
    public void testGetCatalogSearchResultsForAssemblage() {
        List<String> catalogIds = new ArrayList<>();
        catalogIds.add("0001");
        catalogIds.add("0002");
        SearchResult<CatalogDTO> result = catalogMgr.getCatalogSearchResultsForAssemblage(catalogIds);
    }

    @Test
    public void testProcessDataReferenceUpdate() {
        DataReferenceUpdate dataReferenceUpdate = new DataReferenceUpdate("ItemRef", "foo", false);
        catalogMgr.processDataReferenceUpdate(dataReferenceUpdate);
        dataReferenceUpdate = new DataReferenceUpdate("ItemRef", "foo", true);
        catalogMgr.processDataReferenceUpdate(dataReferenceUpdate);

        dataReferenceUpdate = new DataReferenceUpdate("CommodityCodeRef", "foo", false);
        catalogMgr.processDataReferenceUpdate(dataReferenceUpdate);
        dataReferenceUpdate = new DataReferenceUpdate("CommodityCodeRef", "foo", true);
        catalogMgr.processDataReferenceUpdate(dataReferenceUpdate);

        dataReferenceUpdate = new DataReferenceUpdate("BuyerRef", "foo", false);
        catalogMgr.processDataReferenceUpdate(dataReferenceUpdate);
        dataReferenceUpdate = new DataReferenceUpdate("BuyerRef", "foo", true);
        catalogMgr.processDataReferenceUpdate(dataReferenceUpdate);

        dataReferenceUpdate = new DataReferenceUpdate("SellerRef", "foo", false);
        catalogMgr.processDataReferenceUpdate(dataReferenceUpdate);
        dataReferenceUpdate = new DataReferenceUpdate("SellerRef", "foo", true);
        catalogMgr.processDataReferenceUpdate(dataReferenceUpdate);
    }

    @Test
    public void testGetCatalogRecordsByCatalogItemIdentifier() {
        catalogMgr.getCatalogRecordsByCatalogItemIdentifier("foo", "bar");
    }

    @Test
    public void testGetCatalogSearchEngine() {
        Configuration config = new Configuration();
        config.property = "catalogSearchEngine";
        config.value = "Spanky";
        when(catalogConfigurationDao.getConfigProperty(anyString())).thenReturn(config);

        ESearchEngine result = catalogMgr.getCatalogSearchEngine();
    }

    @Test
    public void testGetCatalogSearchResults() {
        SearchInput searchInput = mock(SearchInput.class);
        SearchResult<CatalogDTO> result = catalogMgr.getCatalogSearchResults(searchInput);
    }

    @Test
    public void testGetMedicalEquipmentRepairParts() {
        List<Catalog> result = catalogMgr.getMedicalEquipmentRepairParts("foo");
    }

    @Test
    public void testGetCatalogCommodityResults() {
        List<Catalog> result = catalogMgr.getCatalogCommodityResults("foo", "bar");
    }

    @Test
    public void testGetCatalogProductGroupResults() {
        List<Catalog> result = catalogMgr.getCatalogProductGroupResults("foo", "bar");
    }

    @Test
    public void testGetCatalogProductSubstituteGroupResults() {
        List<Catalog> result = catalogMgr.getCatalogProductSubstituteGroupResults("foo", "bar");
    }

    @Test
    public void testFindCatalogByCriteria() {
        ItemSearchCriteria searchInput = mock(ItemSearchCriteria.class);
        List<Catalog> result = catalogMgr.findCatalogByCriteria(searchInput);
    }

    @Test
    public void testSaveCatalogSourcingRecord() {
        Catalog sourcingRecord = mock(Catalog.class);
        applySaveCatalogTestingFields(sourcingRecord, "tink");
        Catalog result = catalogMgr.saveCatalogSourcingRecord(sourcingRecord);
    }

    @Test
    public void testGetCatalogByUniqueKey() {
        String catalogItemIdentifier = "Spanky";
        String sellerId = "McFardle";
        String packageUnit = "EA";
        String buyerId = "Punky";
        Catalog result = catalogMgr.getCatalogByUniqueKey(catalogItemIdentifier, sellerId, packageUnit, buyerId);
    }

    @Test
    public void testGetCountByCustomer() {
        String itemId = "aaabbb111";
        Integer result = catalogMgr.getCountByCustomer(itemId);
    }

    @Test
    public void testGetCatalogRecordCountForItemIdMap() {
        List<String> stringList = new ArrayList<>();
        stringList.add("aaabbb111");
        stringList.add("bbbccc111");
        Map<String, Long> result = catalogMgr.getCatalogRecordCountForItemIdMap(stringList);
    }

    @Test
    public void testGetItemCountByCustomer() {
        List<String> itemIds = new ArrayList<>();
        itemIds.add(ObjectId.get().toString());
        itemIds.add(ObjectId.get().toString());
        itemIds.add(ObjectId.get().toString());
        Map<String, Long> result = catalogMgr.getItemCountByCustomer(itemIds);
    }

    @Test
    public void testGetCatalogListByUniqueKey() {
        String catalogItemIdentifier = "SPANKY111";
        String packageUnit = "EA";
        String buyerId = "SPANKY11122";
        List<String> sellerIds = new ArrayList<>();
        sellerIds.add("Joe College Industries");
        sellerIds.add("Jane Doe Company");
        List<Catalog> result = catalogMgr.getCatalogListByUniqueKey(catalogItemIdentifier, packageUnit, buyerId, sellerIds);
    }

    @Test
    public void testGetPreferredSourceCatalog() {
        String catalogItemIdentifier = "SPANKY111";
        String buyerId = "SPANKY11122";
        Catalog result = catalogMgr.getPreferredSourceCatalog(catalogItemIdentifier, buyerId);
    }

    @Test
    public void testGetSearchLimit() {
        Integer result = catalogMgr.getSearchLimit();
    }

    @Test
    public void testDoesCatalogRecordExist2() {
        Catalog record = mock(Catalog.class);
        record._id = ObjectId.get();
        catalogMgr.doesCatalogRecordExist(record);
    }

    @Test
    public void testSaveCatalogRecords2() {
        List<Catalog> list = new ArrayList<>();
        Catalog c = new Catalog();
        c.catalogItemIdentifier = "c1";
        applySaveCatalogTestingFields(c, "tinkpot");
        list.add(c);
        c = new Catalog();
        c.catalogItemIdentifier = "c2";
        applySaveCatalogTestingFields(c, "-banky");
        list.add(c);
        c = new Catalog();
        c.catalogItemIdentifier = "c3";
        applySaveCatalogTestingFields(c, "-two-sheds");
        list.add(c);
        catalogMgr.saveCatalogRecords(list);
    }

    @Test
    public void testGetScopedCatalogSearchResults() {
        SearchInput searchInput = mock(SearchInput.class);
        searchInput.searchCriteria = new ArrayList<>();
        Map<String, SearchCategory> criteriaMap = new HashMap<>();
        SearchCategory sc = new SearchCategory();
        sc.dataType = "string";
        sc.name = "preferredSource";
        criteriaMap.put("preferredSource", sc);
        when(searchHelper.getSearchCategoryMap(any())).thenReturn(criteriaMap);

        SearchResult<CatalogDTO> result = catalogMgr.getScopedCatalogSearchResults("catalog", searchInput);
    }

    @Test(expected = ValidationException.class)
    public void testValidateCatalogItemIdentifier() {
        Catalog c = mock(Catalog.class);
        applySaveCatalogTestingFields(c, "-raymond-luxury-yacht");
        c._id = ObjectId.get();
        Catalog existingClass = mock(Catalog.class);
        existingClass._id = ObjectId.get();
        when(catalogDao.getCatalogByUniqueKey(any(), any(), any(), any())).thenReturn(existingClass);
        catalogMgr.validateCatalogItemIdentifier(c);
    }

    private void applySaveCatalogTestingFields(Catalog sourcingRecord, String suffix) {
        sourcingRecord.catalogItemIdentifier = "foo" + suffix;
        sourcingRecord.commodityCodeRef = new CommodityCodeRef();
        sourcingRecord.commodityCodeRef.code = "foo" + suffix;
        sourcingRecord.longDescription = "foo bar" + suffix;
        sourcingRecord.shortDescription = "foo" + suffix;
        sourcingRecord.sellerRef = new SellerRef();
        sourcingRecord.sellerRef.sellerName = "spanky" + suffix;
        sourcingRecord.sellerRef.sellerType = "commercial" + suffix;
        sourcingRecord.buyerRef = new BuyerRef();
        sourcingRecord.sellerProductIdentifier = "sps111" + suffix;
        sourcingRecord.sellerProductIdentifierType = "bbb" + suffix;
        sourcingRecord.price = new MonetaryValue(100.00);
        sourcingRecord.itemPackaging = new PackagingDetail();
        sourcingRecord.itemPackaging.packageQuantity = 1;
        sourcingRecord.itemPackaging.packageUnit = "EA";
        sourcingRecord.itemPackaging.packageUnitText = "Each";
        sourcingRecord.itemPackaging.packageUnitDescription = "1 of Each";
        sourcingRecord.sellerPackageUnit = "EA";
        sourcingRecord.sellerPackageUnitText = "Each";
        sourcingRecord.sellerPackageQuantity = 1;
    }
}

