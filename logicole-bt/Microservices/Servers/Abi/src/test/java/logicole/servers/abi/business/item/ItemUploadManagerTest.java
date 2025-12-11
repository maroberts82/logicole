package logicole.servers.abi.business.item;

import logicole.common.datamodels.abi.item.ItemTaskRequest;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.servers.abi.business.SpreadsheetManager;
import logicole.servers.abi.dao.item.CatalogImportDataDao;
import org.apache.poi.ss.usermodel.Workbook;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.inject.Inject;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ItemUploadManagerTest {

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
    @Mock
    private SpreadsheetManager spreadsheetManager;
    @Mock
    private ItemTaskRequestManager itemTaskRequestManager;

    @InjectMocks
    protected ItemUploadManager itemUploadManager;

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
    public void testProcessUploadRequest() {
        SpreadsheetManager ssmgr = new SpreadsheetManager();
        Workbook workbook = ssmgr.createWorkbook();
        workbook.createSheet("sheet 1");
        try {
            when(spreadsheetManager.openWorkbook(anyString())).thenReturn(workbook);
            ItemTaskRequest result = itemUploadManager.processUploadRequest("123", "c:/foo/bar/file.xlsx");
        } catch (IOException ex) {
            Assert.fail("failure opening workbook");
        }
    }
}
