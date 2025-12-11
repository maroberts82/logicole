package logicole.servers.catalog.business;

import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.catalog.CatalogItem;
import logicole.common.datamodels.catalog.CatalogUpdateRequest;
import logicole.common.datamodels.catalog.update.ChangeHistory;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.catalog.dao.CatalogDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CatalogUpdateManagerTest {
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
    private CatalogManager itemManager;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private CatalogChangeHistoryManager catalogChangeHistoryManager;
    @Mock
    private CatalogSearchTextValuesManager catalogSearchTextValuesManager;
    
    @InjectMocks
    private CatalogUpdateManager catalogUpdateManager;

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
    public void testUpdateCatalogFields() {
        CatalogUpdateRequest catalogUpdateRequest = new CatalogUpdateRequest();

        CatalogItem updatedRecord = new CatalogItem();
        updatedRecord.catalogItemIdentifier = "catalog123";
        updatedRecord.isActive = false;

        catalogUpdateRequest.updatedCatalogItemRecord = updatedRecord;
        catalogUpdateRequest.initialCatalogItemRecord = new CatalogItem();
        catalogUpdateRequest.initialCatalogItemRecord.catalogItemIdentifier = "catalog122";

        List<String> fieldNames = new ArrayList<>();
        fieldNames.add("catalogItemIdentifier");
        fieldNames.add("isActive");

        Catalog initialCatalogRecord = new Catalog();
        initialCatalogRecord.catalogItemIdentifier = "catalog122";
        when(objectMapper.getObject(Catalog.class, catalogUpdateRequest.initialCatalogItemRecord)).thenReturn(initialCatalogRecord);

        Catalog updatedCatalogRecord = new Catalog();
        updatedCatalogRecord.catalogItemIdentifier = "catalog123";
        updatedCatalogRecord.isActive = false;
        when(objectMapper.getObject(Catalog.class, catalogUpdateRequest.updatedCatalogItemRecord)).thenReturn(updatedCatalogRecord);

        when(catalogDao.findById(any())).thenReturn(updatedRecord);
        catalogUpdateManager.updateCatalogFields(catalogUpdateRequest, fieldNames);
    }

    @Test
    public void testSaveCatalogRecordOne() {
        Catalog catalogRecord = mock(Catalog.class);
        catalogRecord.catalogItemIdentifier = "foo";
        catalogRecord.buyerRef = new BuyerRef();
        catalogRecord.isPreferredSource = true;
        when(catalogDao.save(catalogRecord)).thenReturn(catalogRecord);
        catalogUpdateManager.saveCatalogRecord(catalogRecord);
    }

    @Test
    public void testSaveCatalogRecordTwo() {
        Catalog catalogRecord = mock(Catalog.class);
        catalogRecord.isPreferredSource = false;
        List<String> fieldNames = new ArrayList<>();
        fieldNames.add("field1");
        fieldNames.add("field2");
        when(catalogDao.save(catalogRecord)).thenReturn(catalogRecord);
        catalogUpdateManager.saveCatalogRecord(catalogRecord, fieldNames);
    }

    @Test
    public void testAddCatalogChangeHistory() {
        String updatedRecordId = "foo";
        Catalog left = mock(Catalog.class);
        Catalog right = mock(Catalog.class);
        List<Field> changedFields = new ArrayList<>();
        ChangeHistory history =
                catalogUpdateManager.addCatalogChangeHistory(updatedRecordId, left, right, changedFields, "create");
    }

    @Test
    public void testGetAllModelFields() {
        List<Field> modelFields = catalogUpdateManager.getAllModelFields();
    }
}
