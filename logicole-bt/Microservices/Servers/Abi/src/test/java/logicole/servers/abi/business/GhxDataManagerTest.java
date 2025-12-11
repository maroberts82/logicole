package logicole.servers.abi.business;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.servers.abi.dao.ProductNounDao;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.abi.dao.ProductTypeDao;
import logicole.servers.abi.dao.staging.CommodityTypeDao;
import logicole.servers.abi.dao.staging.HcpcsImplantDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class GhxDataManagerTest {
    @InjectMocks
    private GhxDataManager mgr;


    @Mock
    protected ILogger logger;
    @Mock
    protected JSONUtil jsonUtil;

    @Mock
    protected RequestData requestData;
    @Mock
    private MicroserviceRequestUtil microserviceRequestUtil;
    @Mock
    protected BusinessEventHistoryDao businessEventHistoryDao;
    @Mock
    protected ConfigurationDao configurationDao;
    @Mock
    private SearchHelper searchHelper;
    @Mock
    private HcpcsImplantDao hcpcsImplantDao;
    @Mock
    private CommodityTypeDao commodityTypeDao;
    @Mock
    private ProductNounDao productNounDao;
    @Mock
    private ProductTypeDao productTypeDao;

    @Test
    public void testAddDataToGhx() {
        AbiCatalogBase recordToUpdate = mock(AbiCatalogBase.class);

        recordToUpdate.age = "AGE STRING";
        recordToUpdate.color = "color string";
        recordToUpdate.disposableReusable = "disposable string";
        recordToUpdate.fragrance = "fragrance string";
        recordToUpdate.latexCode = "the latex value";
        recordToUpdate.manufacturer = "value for manufacturer";
        recordToUpdate.productNoun = "product noun";
        recordToUpdate.productType = "product type";
        recordToUpdate.sizeShape = "size shape";
        recordToUpdate.sterileNonsterile = "sterile string";
        recordToUpdate.fullDescription = "THIS IS ALL UPPERCASE BUT DON'T CHANGE IT";
        recordToUpdate.clinicalDescription = "this is all lowercase but please mr. please don't change it.";

        AbiCatalogBase result = mgr.addDataToGhx(recordToUpdate);
        verify(productNounDao).findFirst(any());
    }
}
