package logicole.servers.abi.business;

import logicole.common.datamodels.abi.Business;
import logicole.servers.abi.dao.BusinessDao;
import logicole.servers.abi.business.referencedata.BusinessManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class BusinessManagerTest {
    @InjectMocks
    public BusinessManager businessManager;

    @Mock
    public BusinessDao businessDao;

    @Test
    public void testGetBusinessByName() {
        Business result = businessManager.getBusinessByName("McFardle");
    }

    @Test
    public void testInsertBusiness() {
        Business business = mock(Business.class);
        Business result = businessManager.insertBusiness(business);
    }
}
