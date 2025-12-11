package logicole.servers.abi.business.item;

import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.abi.BusinessRef;
import logicole.common.datamodels.abi.item.*;
import logicole.common.datamodels.abi.Restriction;
import logicole.common.datamodels.abi.staging.CommodityClass;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.ItemSearchCriteria;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.business.SearchTextValuesManager;
import logicole.servers.abi.business.production.ABiCatalogManager;
import logicole.servers.abi.dao.ConfigurationDao;
import logicole.servers.abi.dao.item.ItemDao;
import logicole.servers.abi.dao.RestrictionDao;
import logicole.servers.abi.dao.WordSubstitutionDao;
import logicole.servers.abi.dao.staging.CommodityClassDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ItemManagerTest {
    @Mock
    StringUtil stringUtil;
    @InjectMocks
    private ItemManager mgr;

    @Mock
    protected ILogger logger;
    @Mock
    protected JSONUtil jsonUtil;
    @Mock
    protected RequestData requestData;
    @Mock
    protected BusinessEventHistoryDao businessEventHistoryDao;
    @Mock
    protected logicole.common.servers.persistence.ConfigurationDao configurationDao;

    @Mock
    private ObjectMapper mapper;
    @Mock
    private ItemDao itemDao;
    @Mock
    private SearchHelper searchHelper;
    @Mock
    private CommodityClassDao commodityClassDao;
    @Mock
    private ConfigurationDao myConfigurationDao;
    @Mock
    private RestrictionDao itemRestrictionDao;
    @Mock
    private WordSubstitutionDao wordSubstitutionDao;
    @Mock
    private PostProcessManager postProcessManager;
    @Mock
    private ItemUpdateManager itemUpdateManager;
    @Mock
    private SearchTextValuesManager searchTextValuesManager;
    @Mock
    private ABiCatalogManager aBiCatalogManager;

    @Before
    public void before() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Spanky McFardle, Esquire";
        currentUserBtRef.currentOrgId = "McFardle Industries";
        currentUserBtRef.pkiDn = "pkidn.for.spanky";
        currentUserBtRef.orgTypeId = "commercial";
        currentUserBtRef.correlationId = "spanky.corr";
        currentUserBtRef.organizationRef = new OrganizationRef();
//        when(requestData.hasCurrentUserRef()).thenReturn(true);
//        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
    }

    @Test
    public void testSetBaseDao() {
        mgr.setBaseDao();
    }

    @Test
    public void testGetCommodityClassByName() {
        String commodityClassName = "aaa";
        String commodityType = "bbb";
        String militaryServiceCode = "AF";

        CommodityClass result = mgr.getCommodityClassByName(commodityClassName, commodityType, militaryServiceCode);
    }

    @Test
    public void testUpdateItem() {
        Item item = mock(Item.class);
        item.managedByNodeRef = new OrganizationRef();
        item.managedByNodeRef.id = "foo";
        item.enterpriseProductIdentifier = "foo";
        when(postProcessManager.postProcessItem(item)).thenReturn(item);
        Item result = mgr.updateItem(item);
    }

    @Test
    public void testSyncItemWithAbiCatalog() {
        Item item = mock(Item.class);
        item.managedByNodeRef = new OrganizationRef();
        item.managedByNodeRef.id = OrganizationConstants.ROOT_ORG_ID;
//        when(postProcessManager.postProcessItem(item)).thenReturn(item);
        mgr.syncItemWithAbiCatalog(item);
    }

    @Test
    public void testGetItemSearchEngine() {
        Configuration config = mock(Configuration.class);
        config.value = "MONGO";
        when(myConfigurationDao.findByName(anyString())).thenReturn(config);
        ESearchEngine result = mgr.getItemSearchEngine();
    }

    @Test
    public void testGetItemSearchResults() {
        SearchInput searchInput = mock(SearchInput.class);
        searchInput.searchText = "foo 000123.456";
        SearchResult<ItemSummary> result = mgr.getItemSearchResults(searchInput);
    }

    @Test
    public void testGetItemRestriction() {
        String code = "code";
        String type = "type";
        String description = "description";
        Restriction result = mgr.getItemRestriction(code, type, description);
    }

    @Test
    public void testGetItemById() {
        String id = "1111";
        Item result = mgr.getItemById(id);
    }

    @Test
    public void testGetItemsByDeviceCode() {
        String deviceCode = "aaa";
        List<Item> result = mgr.getItemsByDeviceCode(deviceCode);
    }

    @Test
    public void testGetItemByEnterpriseIdOrNsn() {
        String productId = "aaa";
        Item result = mgr.getItemByEnterpriseIdOrNsn(productId);
    }

    @Test
    public void testGetByEnterpriseProductIdentifier() {
        String enterpriseProductIdentifier = "EPI111";
        Item result = mgr.getByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    @Test
    public void getByEnterpriseProductIdOrDescription() {
        String searchText = "epi1234";
        List<Item> result = mgr.getByEnterpriseProductIdOrDescription(searchText);
    }

    @Test
    public void testSaveItem() {
        Item item = mock(Item.class);
        item.catalogSource = "ITEM";
        item.manufacturer = "Spanky McFardle Industries";
        item.manufacturerCatalogNumber = "AAA123";
        item.shortItemDescription = "short item description";
        item.longItemDescription = "long Item Description.";
        item.productNoun = "noun";
        item.productType = "type";
        item.unspscCode = 10101010;
        Item result = mgr.saveItem(item);
    }

    @Test
    public void testGetItemByBarcode() {
        String barcode = "12341234";
        ItemPackaging result = mgr.getItemByBarcode(barcode);
    }

    @Test
    public void testGetByCatalogNumberOrNdc(){
        String manufacturerName = "Some Name";
        String manufacturerCatalogNumber = "123abc";
        String ndc = "12345678987";
        List<Item> result = mgr.getByCatalogNumberOrNdc(manufacturerName, manufacturerCatalogNumber, ndc);
    }

    @Test
    public void testGetItemCommodityResults(){
        String searchText = "sutures";
        List<Item> result = mgr.getItemCommodityResults(searchText);
    }

    @Test
    public void testGetItemProductGroupResults(){
        String searchText = "00002143400";
        List<Item> result = mgr.getItemProductGroupResults(searchText);
    }

    @Test
    public void testGetItemProductSubstituteGroupResults(){
        String searchText = "21044";
        List<Item> result = mgr.getItemProductSubstituteGroupResults(searchText);
    }

    @Test
    public void testGetItemRefs() {
        SearchInput searchInput = new SearchInput();
        SearchResult<Item> searchResults = new SearchResult<Item>();
        when (itemDao.getSearchResults(any())).thenReturn(searchResults);
        mgr.getItemRefs(searchInput);
    }

    @Test
    public void testValidateItem() {
        Item item = new Item();
        item.catalogSource = "ITEM";
        item.manufacturer = "Spanky McFardle Industries";
        item.manufacturerCatalogNumber = "AAA123";
        item.shortItemDescription = "short item description";
        item.longItemDescription = "long Item Description.";
        item.productNoun = "noun";
        item.productType = "type";
        item.unspscCode = 10101010;
        mgr.validateItem(item);
    }

    @Test
    public void testUpdateBasicProductInformation() {
        ItemUpdateRequest itemUpdateRequest = new ItemUpdateRequest();
        itemUpdateRequest.initialItem = new Item();
        itemUpdateRequest.updatedItem = new Item();

        ItemUpdateResult result = mgr.updateBasicProductInformation(itemUpdateRequest);
    }

    @Test
    public void testUpdateClinicalAttributes() {
        ItemUpdateRequest itemUpdateRequest = new ItemUpdateRequest();
        itemUpdateRequest.initialItem = new Item();
        itemUpdateRequest.updatedItem = new Item();

        ItemUpdateResult result = mgr.updateClinicalAttributes(itemUpdateRequest);
    }

    @Test
    public void testUpdateDescriptiveAttributes() {
        ItemUpdateRequest itemUpdateRequest = new ItemUpdateRequest();
        itemUpdateRequest.initialItem = new Item();
        itemUpdateRequest.updatedItem = new Item();

        ItemUpdateResult result = mgr.updateDescriptiveAttributes(itemUpdateRequest);
    }

    @Test
    public void testUpdatePackagingAttributes() {
        ItemUpdateRequest itemUpdateRequest = new ItemUpdateRequest();
        itemUpdateRequest.initialItem = new Item();
        itemUpdateRequest.updatedItem = new Item();

        ItemUpdateResult result = mgr.updatePackagingAttributes(itemUpdateRequest);
    }

    @Test
    public void testUpdateProductDocumentation() {
        ItemUpdateRequest itemUpdateRequest = new ItemUpdateRequest();
        itemUpdateRequest.initialItem = new Item();
        itemUpdateRequest.updatedItem = new Item();

        ItemUpdateResult result = mgr.updateProductDocumentation(itemUpdateRequest);
    }

    @Test
    public void testProcessDataReferenceUpdate() {
        DataReferenceUpdate dataReferenceUpdate = new DataReferenceUpdate("OrganizationRef", "foo", false);
        mgr.processDataReferenceUpdate(dataReferenceUpdate);
        dataReferenceUpdate = new DataReferenceUpdate("OrganizationRef", "foo", true);
        mgr.processDataReferenceUpdate(dataReferenceUpdate);

        dataReferenceUpdate = new DataReferenceUpdate("ControlledInventoryItemCodeRef", "foo", false);
        mgr.processDataReferenceUpdate(dataReferenceUpdate);
        dataReferenceUpdate = new DataReferenceUpdate("ControlledInventoryItemCodeRef", "foo", true);
        mgr.processDataReferenceUpdate(dataReferenceUpdate);

        dataReferenceUpdate = new DataReferenceUpdate("NomenclatureRef", "foo", false);
        mgr.processDataReferenceUpdate(dataReferenceUpdate);
        dataReferenceUpdate = new DataReferenceUpdate("NomenclatureRef", "foo", true);
        mgr.processDataReferenceUpdate(dataReferenceUpdate);

        dataReferenceUpdate = new DataReferenceUpdate("BusinessRef", "foo", false);
        mgr.processDataReferenceUpdate(dataReferenceUpdate);
        dataReferenceUpdate = new DataReferenceUpdate("BusinessRef", "foo", true);
        mgr.processDataReferenceUpdate(dataReferenceUpdate);
    }

    @Test
    public void testGetAllItemsWithDeviceCode() {
        List<Item> result = mgr.getAllItemsWithDeviceCode();
    }

    @Test
    public void testGetByCatalogNumberOrNdcByManagedByNodeId() {
        ItemSearchCriteria searchInput = mock(ItemSearchCriteria.class);
        List<Item> result = mgr.getByCatalogNumberOrNdcByManagedByNodeId(searchInput);
    }

    @Test
    public void testUpdateEquipmentAttributes() {
        ItemUpdateRequest itemUpdateRequest = mock(ItemUpdateRequest.class);
        ItemUpdateResult result = mgr.updateEquipmentAttributes(itemUpdateRequest);
    }

    @Test
    public void testSendItemRefs() {
        mgr.sendItemRefs();
    }

    @Test
    public void testGetDistinctManufacturerNames() {
        mgr.getDistinctManufacturerNames();
    }

    @Test
    public void testPopulateBusinessRefsForManufacturer() {
        String manufacturer = "Spanky McFardle Industries";
        BusinessRef businessRef = mock(BusinessRef.class);
        mgr.populateBusinessRefsForManufacturer(manufacturer, businessRef);
    }

    @Test
    public void testGetItemsWithExpirationDate() {
        List<String> itemIds = new ArrayList<>();
        mgr.getItemsWithExpirationDate(itemIds);
    }

    @Test
    public void testGetItemRecordCountForManufacturer() {
        mgr.getItemRecordCountForManufacturer("Spanky McFardle Industries");
    }

    @Test
    public void testGetItemRecordCountForManufacturerMap() {
        List<String> stringList = new ArrayList<>();
        mgr.getItemRecordCountForManufacturerMap(stringList);
    }
}
