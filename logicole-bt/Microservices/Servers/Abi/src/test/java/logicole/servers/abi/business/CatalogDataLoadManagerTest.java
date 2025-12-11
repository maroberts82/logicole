package logicole.servers.abi.business;

import logicole.common.datamodels.abi.item.Item;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.abi.business.item.ItemManager;
import logicole.servers.abi.business.production.ABiCatalogManager;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.dao.BusinessDao;
import logicole.servers.abi.dao.item.ItemDao;
import logicole.servers.abi.dao.production.AbiCatalogDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.business.referencedata.BusinessManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CatalogDataLoadManagerTest {
    @InjectMocks
    private CatalogDataLoadManager catalogDataLoadManager;
    @Mock
    protected ILogger logger;
    @Mock
    protected JSONUtil jsonUtil;
    @Mock
    protected RequestData requestData;
    @Mock
    protected BusinessEventHistoryDao businessEventHistoryDao;
    @Mock
    protected ConfigurationDao configurationDao;
    @Mock
    private MicroserviceRequestUtil microserviceRequestUtil;
    @Mock
    private SearchHelper searchHelper;
    @Mock
    private ItemDao itemDao;
    @Mock
    private BusinessDao businessDao;
    @Mock
    private ItemManager itemManager;
    @Mock
    private PostProcessManager postProcessManager;
    @Mock
    private BusinessManager businessManager;
    @Mock
    private ABiCatalogManager aBiCatalogManager;
    @Mock
    private AbiStagingManager abiStagingManager;

    @Before
    public void before() {
        when(postProcessManager.applyFormatting(anyString())).thenReturn("Formatted Business Name");
    }

    @Test
    public void testLoadBusinesses1() {
        catalogDataLoadManager.loadBusinesses();
    }

    @Test
    public void testLoadBusinesses2() {
        List<String> businessNames = new ArrayList<>();
        businessNames.add("Spanky Industries");
        businessNames.add("McFardle LLC");
        catalogDataLoadManager.loadBusinesses(businessNames);
    }

    @Test
    public void testPopulateBusinessRefs() {
        catalogDataLoadManager.populateBusinessRefs();
    }

    @Test
    public void testUpdateItem() {
        Item item = mock(Item.class);
        Item result = catalogDataLoadManager.updateItem(item);
    }
}
