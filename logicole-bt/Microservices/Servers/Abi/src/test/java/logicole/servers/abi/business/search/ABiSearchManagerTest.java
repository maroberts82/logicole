package logicole.servers.abi.business.search;


import logicole.common.datamodels.abi.BarcodeInformation;
import logicole.common.datamodels.abi.staging.SearchAbiInput;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.general.exception.ApplicationException;
import logicole.servers.abi.business.barcodes.BarcodeParser;
import logicole.servers.abi.business.search.AbiSearchManager;
import logicole.servers.abi.dao.ProductNounDao;
import logicole.servers.abi.dao.ProductTypeDao;
import logicole.servers.abi.dao.search.AbiSearchDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.TestCase.fail;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ABiSearchManagerTest {

    @Mock
    private AbiSearchDao abiSearchDao;
    @Mock
    private ProductNounDao productNounDao;
    @Mock
    private ProductTypeDao productTypeDao;
    @Mock
    private BarcodeParser barcodeParser;
    @Mock
    private AbiAggregations abiAggregations;

    @InjectMocks
    private AbiSearchManager abiSearchManager;

    @Test
    public void testSetBaseDao() {
        abiSearchManager.setBaseDao();
    }

    @Test
    public void testBuildAbiSearchRequestWithNullInput() {
        DmlesSearchRequest searchRequest = abiSearchManager.buildAbiSearchRequest(null);
        Assert.assertNotNull(searchRequest);
    }

    @Test
    public void testBuildAbiSearchRequest() {
        SearchAbiInput searchAbiInput = mock(SearchAbiInput.class);
        searchAbiInput.queryString = "gauze";
        searchAbiInput.filters = new ArrayList<>();
        DmlesSearchRequest searchRequest = abiSearchManager.buildAbiSearchRequest(searchAbiInput);
    }


    @Test
    public void testBuildAbiSearchRequest2() {
        SearchAbiInput searchAbiInput = mock(SearchAbiInput.class);
        searchAbiInput.queryString = "gauze";
        searchAbiInput.filters = new ArrayList<>();
        searchAbiInput.operator = ESearchOperator.OR.operatorString;
        searchAbiInput.searchFields = new ArrayList<>();
        searchAbiInput.searchFields.add("shortDescription");
        DmlesSearchRequest searchRequest = abiSearchManager.buildAbiSearchRequest(searchAbiInput);
    }

    @Test
    public void testParseBarcodeString() {
        try {
            String barcodeString = "01507497566039161117050920011044904263";
            BarcodeInformation bi = abiSearchManager.parseBarcodeString(barcodeString);
        } catch (Exception ex) {
            fail(ex.getMessage());
        }
    }

    @Test
    public void testParseBarcodeSearchStringWithNullInput() throws ApplicationException {
        // Test that when you pass in null, get back null resp
        String response = null;
        String val = abiSearchManager.parseBarcodeSearchString(null);

        Assert.assertNull(val);
        Assert.assertEquals(response, val);
    }

    @Test
    public void testParseBarcodeSearchStringWithInvalidBarcode() throws ApplicationException {
        String barcode = "invalid";
        String val = abiSearchManager.parseBarcodeSearchString(barcode);

        Assert.assertNotNull(val);
    }

    @Test
    public void testParseBarcodeSearchStringWithBarcodeString() {
        List<String> barcodeList = new ArrayList();
        barcodeList = new ArrayList();
        barcodeList.add("01507497566039161117050920011044904263");
        barcodeList.add("0120304072223218172004131013708820 301");
        barcodeList.add("0160801902002855171809301016F17E0094");
        barcodeList.add("9622001900006314389000735701836079");
        barcodeList.add("0110084236081016");
        barcodeList.add("]E00100300090190095");
        barcodeList.add("]E00100300461103815");
        barcodeList.add("]E00110300490031834");
        barcodeList.add("049000042566"); // UPC

        try {
            for (String barcodeString : barcodeList) {
                String result = abiSearchManager.parseBarcodeSearchString(barcodeString);
                Assert.assertNotNull(result);
            }
        } catch (ApplicationException ex) {
            Assert.fail(ex.getMessage());
        }

    }

    @Test
    public void testGetCommodityTypes() {
        List<String> commodityTypeList = new ArrayList<>();
        when(abiSearchDao.getCommodityTypes()).thenReturn(commodityTypeList);

        List<String> ctList = abiSearchManager.getCommodityTypes();

        Assert.assertNotNull(ctList);
        Assert.assertEquals(commodityTypeList, ctList);
        verify(abiSearchDao).getCommodityTypes();
    }

    @Test
    public void testGetProductNouns() {
        List<String> productNounList = new ArrayList<String>();
        when(productNounDao.getProductNounList()).thenReturn(productNounList);

        List<String> pnList = abiSearchManager.getProductNouns();

        Assert.assertNotNull(pnList);
        Assert.assertEquals(productNounList, pnList);
        verify(productNounDao).getProductNounList();
    }

    @Test
    public void testGetProductTypes() {
        List<String> productTypeList = new ArrayList<String>();
        when(productTypeDao.getProductTypeList()).thenReturn(productTypeList);

        List<String> ptList = abiSearchManager.getProductTypes();

        Assert.assertNotNull(ptList);
        Assert.assertEquals(productTypeList, ptList);
        verify(productTypeDao).getProductTypeList();
    }

    @Test
    public void testGetUnspscSegments() {
        List<String> unspscSegmentList = new ArrayList<String>();
        when(abiSearchDao.getUnspscSegments()).thenReturn(unspscSegmentList);

        List<String> usList = abiSearchManager.getUnspscSegments();

        Assert.assertNotNull(usList);
        Assert.assertEquals(unspscSegmentList, usList);
        verify(abiSearchDao).getUnspscSegments();
    }
}
