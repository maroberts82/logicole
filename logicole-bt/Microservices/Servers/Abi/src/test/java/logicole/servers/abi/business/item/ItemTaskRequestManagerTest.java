package logicole.servers.abi.business.item;

import logicole.common.datamodels.abi.item.ItemTaskRequest;
import logicole.common.datamodels.abi.item.ItemTaskRequestDetail;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.servers.abi.dao.item.CatalogImportDataDao;
import logicole.servers.abi.dao.item.ItemTaskRequestDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.inject.Inject;
import java.util.List;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class ItemTaskRequestManagerTest {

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
    protected ItemTaskRequestDao itemTaskRequestDao;
    @Mock
    private CatalogImportDataDao catalogImportDataDao;
    
    @InjectMocks
    protected ItemTaskRequestManager itemTaskRequestManager;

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
    public void testGetAllItemTaskRequests() {
        List<ItemTaskRequest> results = itemTaskRequestManager.getAllItemTaskRequests();
    }

    @Test
    public void testDeleteTaskRequest() {
        Integer result = itemTaskRequestManager.deleteTaskRequest("123");
    }

    @Test
    public void testSaveRequest() {
        ItemTaskRequest request = mock(ItemTaskRequest.class);
        ItemTaskRequest result = itemTaskRequestManager.saveRequest(request);
    }

    @Test
    public void testUpdateStatus() {
        ItemTaskRequest result = itemTaskRequestManager.updateStatus("123", "Completed");
    }

    @Test
    public void testAddDetail() {
        ItemTaskRequest result = itemTaskRequestManager.addDetail("123", "Test", "Information", "Hello Spanky");
    }

    @Test
    public void testAddInformationMessage() {
        ItemTaskRequest result = itemTaskRequestManager.addInformationMessage("123", "Test", "Hello Ms. McFardle");
    }

    @Test
    public void testAddErrorMessage() {
        ItemTaskRequest result = itemTaskRequestManager.addErrorMessage("123", "Test", "Arthur 'two sheds' Jackson");
    }

    @Test
    public void testAddException2() {
        ItemTaskRequest result = itemTaskRequestManager.addException("123", "Test", "A man with two noses", new Exception());
    }

    @Test
    public void testAddException1() {
        ItemTaskRequest result = itemTaskRequestManager.addException("123", "Test", new Exception());
    }
}
