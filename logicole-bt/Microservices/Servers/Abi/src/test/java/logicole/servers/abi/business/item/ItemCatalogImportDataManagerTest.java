package logicole.servers.abi.business.item;

import logicole.common.datamodels.abi.item.CatalogImportData;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.servers.abi.dao.item.CatalogImportDataDao;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ItemCatalogImportDataManagerTest {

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
    private CatalogImportDataDao catalogImportDataDao;

    @InjectMocks
    protected ItemCatalogImportDataManager itemCatalogImportDataManager;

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
    public void testGetAllCatalogImportData() {
        List<CatalogImportData> results = itemCatalogImportDataManager.getAllCatalogImportData();
    }

    @Test
    public void testGetRequestDateList() {
        List<Date> results = itemCatalogImportDataManager.getRequestDateList();
    }

    @Test
    public void testGetCatalogImportDataByRequestDate() {
        Date requestDate = mock(Date.class);
        List<CatalogImportData> results = itemCatalogImportDataManager.getCatalogImportDataByRequestDate(requestDate);
    }

    @Test
    public void testGetCatalogImportDataById() {
        CatalogImportData result = itemCatalogImportDataManager.getCatalogImportDataById("123");
    }

    @Test
    public void testGetCatalogImportDataByRequestName() {
        List<CatalogImportData> results = itemCatalogImportDataManager.getCatalogImportDataByRequestName("spanky");
    }

    @Test
    public void testUpdateCatalogImportData() {
        CatalogImportData catalogUploadData = mock(CatalogImportData.class);
        CatalogImportData databaseRecord = mock(CatalogImportData.class);
        when( catalogImportDataDao.findById(catalogUploadData.getId())).thenReturn(databaseRecord);
        CatalogImportData result = itemCatalogImportDataManager.updateCatalogImportData(catalogUploadData);
    }

    @Test
    public void testGetCatalogImportDataByIds() {
        List<String> idsToProcess = new ArrayList<>();
        idsToProcess.add("111");
        idsToProcess.add("222");
        idsToProcess.add("333");
        idsToProcess.add("444");
        List<CatalogImportData> results = itemCatalogImportDataManager.getCatalogImportDataByIds(idsToProcess);
    }

    @Test
    public void testDeleteCatalogImportDataByIdList() {
        List<String> idsToDelete = new ArrayList<>();
        idsToDelete.add("5e417d3ad9f176256317b1de");
        idsToDelete.add("5e417d3ad9f176256317b1df");
        idsToDelete.add("5e417d3ad9f176256317b1da");
        idsToDelete.add("5e417d3ad9f176256317b1db");
        Integer result = itemCatalogImportDataManager.deleteCatalogImportDataByIdList(idsToDelete);
    }

    @Test
    public void testGetCatalogImportDataByRequestId() {
        List<CatalogImportData> result = itemCatalogImportDataManager.getCatalogImportDataByRequestId("abc");
    }
}
