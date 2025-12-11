package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.BusinessSummary;
import logicole.common.datamodels.abi.MergeBusinessInfo;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SimpleSearchResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.servers.abi.business.item.ItemManager;
import logicole.servers.abi.business.production.ABiCatalogManager;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.dao.BusinessDao;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.inject.Inject;
import java.lang.reflect.Field;
import java.util.*;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class BusinessManagerTest {
    @InjectMocks
    private BusinessManager businessManager;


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
    private ABiCatalogManager aBiCatalogManager;
    @Mock
    private AbiStagingManager abiStagingManager;


    @Mock
    private BusinessDao businessDao;
    @Mock
    private ItemManager itemManager;
    @Mock
    private BusinessValidator businessValidator;

    @Before
    public void before() {
    }

    @Test
    public void testGetBusinessById() {
        Business result = businessManager.getBusinessById("621aada7055bbb108c6151c0");
    }

    @Test
    public void testSaveBusiness() {
        Business business = mock(Business.class);
        business._id = new ObjectId("621aada7055bbb108c6151c0");
        business.businessName = "Spanky";
        business.prefix = "SPA";
        Business result = businessManager.saveBusiness(business);
    }

    @Test
    public void testInsertBusiness() {
        Business business = mock(Business.class);
        business._id = new ObjectId("621aada7055bbb108c6151c0");
        business.businessName = "McFardle";
        business.prefix = "MCF";
        Business result = businessManager.insertBusiness(business);
    }

    @Test
    public void testUpdateBusiness() {
        Business oldBusiness = mock(Business.class);
        oldBusiness._id = new ObjectId("621aada7055bbb108c6151c0");
        oldBusiness.businessName = "Spanky";
        oldBusiness.prefix = "SPA";
        Business newBusiness = mock(Business.class);
        newBusiness._id = new ObjectId("621aada7055bbb108c6151c0");
        newBusiness.businessName = "Spanky";
        newBusiness.prefix = "SPK";
        Business result = businessManager.updateBusiness(oldBusiness, newBusiness);

    }

    @Test
    public void testGetAllModelFields() {
        List<Field> fields = businessManager.getAllModelFields();
    }

    @Test
    public void testDeleteBusiness() {
        Business business = mock(Business.class);
        business._id = new ObjectId("621aada7055bbb108c6151c0");
        business.businessName = "McFardle";
        business.prefix = "MCF";
        Integer result = businessManager.deleteBusiness(business);
    }

    @Test
    public void testGetBusinessSearchResults() {
        SimpleSearchResult<BusinessSummary> result = businessManager.getBusinessSearchResults("spanky");
    }

    @Test
    public void testGetAllBusinesses() {
        List<BusinessSummary> results = businessManager.getAllBusinesses();
    }

    @Test
    public void testGetBusinessesNeedingReview() {
        List<BusinessSummary> results = businessManager.getBusinessesNeedingReview();
    }

    @Test
    public void testPopulateBusinessRefs() {
        String manufacturer = "Spanky McFardle Industries, LLC";
        Business business = mock(Business.class);

        businessManager.populateBusinessRefs(manufacturer, business);
    }

    @Test
    public void testMergeBusinesses() {
        MergeBusinessInfo mbi = mock(MergeBusinessInfo.class);
        mbi.primaryBusiness = new Business();
        mbi.primaryBusiness.setId("611d1cfc4a94af187c1c0e78");
        Business result = businessManager.mergeBusinesses(mbi);
    }

    @Test
    public void testGetBusinessesByIds() {
        List<String> ids = new ArrayList<>();
        ids.add("123");
        ids.add("456");
        List<Business> results = businessManager.getBusinessesByIds(ids);
    }

    @Test
    public void testSearchForBusinesses() {
        SearchInput searchInput = new SearchInput();
        searchInput.searchText = "3m care";
        searchInput.resultSetSize = 20;
        searchInput.resultSetOffset = 0;
        searchInput.searchCriteria = new ArrayList<>();
        businessManager.searchForBusinesses(searchInput);
    }
}
