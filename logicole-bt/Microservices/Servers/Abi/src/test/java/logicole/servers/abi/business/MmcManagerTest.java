package logicole.servers.abi.business;

import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.UdrTransaction;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.servers.abi.business.referencedata.BusinessManager;
import logicole.servers.abi.dao.IMmcMapper;
import org.apache.ibatis.session.SqlSession;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class MmcManagerTest {

    @InjectMocks
    private MmcManager mgr;

    @Mock
    protected ILogger logger;
    @Mock
    protected JSONUtil jsonUtil;
    @Mock
    private ConfigurationManager configurationManager;
    @Mock
    private ABiConfigurationManager abiConfigurationManager;
    @Mock
    private PostProcessManager postProcessManager;
    @Mock
    private BusinessManager businessManager;
    @Mock
    protected IMmcMapper iMmcMapper;

    @Test
    public void testFindMmcItems() {
        String manufacturerName = "Spanky";
        String manufacturerCatalogNumber = "sp111";
        String ndc = "111222";

        // TODO: fix this unit test in the future.
//        List<Item> results = mgr.findMmcItems(manufacturerName, manufacturerCatalogNumber, ndc);
//        Assert.notNull(results);
    }

    @Test
    public void testProcessUdrTransactions() {

        Configuration configuration = mock(Configuration.class);
        configuration.name = "lastUdrTransaction";
        configuration.value = "1";
//        when(abiConfigurationManager.getConfigurationByName("lastUdrTransaction")).thenReturn(configuration);

        Business business = mock(Business.class);
        business.businessName = "Test Business";
//        when(businessManager.getBusinessByName("Test Business")).thenReturn(business);

        SqlSession session = mock(SqlSession.class);
//        when(mgr.getSession()).thenReturn(session);

        Integer lastUdrTransaction = 1;
        List<String> transactions = new ArrayList<>();
        IMmcMapper mapper = mock(IMmcMapper.class);
//        when(mapper.getUdrTransactions(lastUdrTransaction)).thenReturn(transactions);
//        mgr.processUdrTransactions();

//        verify(abiConfigurationManager).getConfigurationByName("lastUdrTransaction");
//        verify(businessManager).getBusinessByName("Test Business");
    }
}
