package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.HcpcsImplant;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.abi.dao.staging.HcpcsImplantDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class HcpcsImplantValidatorTest {
    @InjectMocks
    private HcpcsImplantValidator hcpcsImplantValidator;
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
    private HcpcsImplantDao hcpcsImplantDao;

    @Before
    public void before() {
    }

    @Test
    public void testValidateBeforeUpsert() {
        HcpcsImplant recordToUpsert = mock(HcpcsImplant.class);
        recordToUpsert.hcpcsCode = "aaabbb";
        hcpcsImplantValidator.validateBeforeUpsert(recordToUpsert);
    }
}
