package logicole.servers.abi.business;

import logicole.common.datamodels.abi.Business;
import logicole.servers.abi.dao.item.ItemDao;
import logicole.servers.abi.dao.BusinessDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import org.junit.Test;
import org.junit.Assert;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class EnterpriseCatalogLookupDataManagerTest {
    @Mock
    private BusinessDao businessDao;
    @Mock
    private PostProcessManager postProcessManager;
    @Mock
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Mock
    private ItemDao itemDao;

    @InjectMocks
    private EnterpriseCatalogLookupDataManager mgr;

    @Test
    public void testGetBusinessByName() {
        Business mfrPrefix = mock(Business.class);
        String manufacturerName = "Spanky McFardle Industries, Ltd.";
        when(businessDao.getBusinessByName(manufacturerName)).thenReturn(mfrPrefix);
        Business result = mgr.getBusinessByName(manufacturerName);
        Assert.assertNotNull(result);
    }

    @Test
    public void testGetProvisionalEPI() {
        String manufacturerName = "Spanky McFardle, Incorporated";
        String manufacturerPartNo = "AAA-1111";

        Business mfrPrefix = mock(Business.class);
        mfrPrefix.prefix = "SMI";
        mfrPrefix.businessName = manufacturerName;
        mfrPrefix.isVerified = true;

        when(businessDao.getBusinessByName(manufacturerName)).thenReturn(mfrPrefix);
        String provisionalEPI = mgr.getProvisionalEPI(manufacturerName, manufacturerPartNo);

        verify(businessDao).getBusinessByName(manufacturerName);
        Assert.assertEquals("SMIAAA1111", provisionalEPI);
    }

    @Test
    public void testGetProvisionalEPI2() {
        String manufacturerName = null;
        String manufacturerPartNo = null;

        String provisionalEPI = mgr.getProvisionalEPI(manufacturerName, manufacturerPartNo);
        Assert.assertEquals("NONENONE", provisionalEPI);

    }

    @Test
    public void testGetProvisionalEPI3() {
        String manufacturerName = "spanky mcFardle, incorporated";
        String manufacturerPartNo = "AAA-1111";

        Business mfrPrefix = mock(Business.class);
        mfrPrefix.prefix = "SMI";
        mfrPrefix.businessName = manufacturerName;
        mfrPrefix.isVerified = true;

        when(businessDao.getBusinessByName(manufacturerName)).thenReturn(mfrPrefix);
        String provisionalEPI = mgr.getProvisionalEPI(manufacturerName, manufacturerPartNo);

        verify(businessDao).getBusinessByName(manufacturerName);
        Assert.assertEquals("SMIAAA1111", provisionalEPI);
    }
}
