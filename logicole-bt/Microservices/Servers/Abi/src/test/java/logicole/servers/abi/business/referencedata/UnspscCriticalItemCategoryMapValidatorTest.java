package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.UnspscCriticalItemCategoryMap;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.abi.dao.staging.CriticalItemCategoryDao;
import logicole.servers.abi.dao.staging.UnspscCriticalItemCategoryMapDao;
import logicole.servers.abi.dao.taxonomy.ABiTaxonomyDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class UnspscCriticalItemCategoryMapValidatorTest {
    @InjectMocks
    private UnspscCriticalItemCategoryMapValidator unspscCriticalItemCategoryMapValidator;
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
    private UnspscCriticalItemCategoryMapDao unspscCriticalItemCategoryMapDao;
    @Mock
    private CriticalItemCategoryDao criticalItemCategoryDao;
    @Mock
    private ABiTaxonomyDao aBiTaxonomyDao;

    @Before
    public void before() {
    }

    @Test
    public void testValidateBeforeUpsert() {
        UnspscCriticalItemCategoryMap recordToUpsert = mock(UnspscCriticalItemCategoryMap.class);
        recordToUpsert.unspscCode = 22224444;
        recordToUpsert.criticalItemCategoryRef = new CriticalItemCategoryRef();
        recordToUpsert.criticalItemCategoryRef.name = "spanky";
        unspscCriticalItemCategoryMapValidator.validateBeforeUpsert(recordToUpsert);
    }
}
