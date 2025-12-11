package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.abi.dao.BusinessDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class BusinessValidatorTest {
    @InjectMocks
    private BusinessValidator businessValidator;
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
    private BusinessDao businessDao;

    @Before
    public void before() {
    }

    @Test
    public void testValidateBeforeUpsert() {
        Business recordToUpsert = mock(Business.class);
        recordToUpsert.businessName = "Spanky McFardle Company";
        recordToUpsert.prefix = "SMC";
        recordToUpsert.isVerified = false;
        businessValidator.validateBeforeUpsert(recordToUpsert);
    }

    @Test
    public void testValidateBeforeBusinessUpsert() {
        Business business = new Business();
        business.setId("611d1cfc4a94af187c1c0e78");
        CollectionValidationResult result = businessValidator.validateBeforeBusinessUpsert(business);
    }

    @Test
    public void testCheckForBusinessNameDuplicates() {
        Business business = new Business();
        business.setId("611d1cfc4a94af187c1c0e78");

        List<String> associatedNames = new ArrayList<>();
        associatedNames.add("Spanky Industries");
        associatedNames.add("McFardle and sons");

        businessValidator.checkForBusinessNameDuplicates(business, null);
        businessValidator.checkForBusinessNameDuplicates(business, associatedNames);
    }
}
