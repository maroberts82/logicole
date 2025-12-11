package logicole.servers.equipment.business;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import logicole.common.datamodels.ehr.equipment.EhrEquipmentRecord;
import logicole.common.datamodels.ehr.equipment.EhrEquipmentSynchronizationSearchResult;
import logicole.common.datamodels.equipment.record.*;
import logicole.common.datamodels.search.filter.FilterElement;
import logicole.common.datamodels.search.filter.RequestFilter;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.general.logging.ILogger;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class EquipmentRecordManagerTest extends EquipmentRecordBaseTest {
    
    @InjectMocks
    @Spy
    private EquipmentRecordManager mgrSpy;
    @Mock
    private EquipmentRecordAggregations equipmentRecordAggregations;
    @Mock
    private ILogger logger;

    private EquipmentRecord newRecord;
    private EquipmentRecord existing;
    private FilterElement filterElement;
    private SearchInputEquipmentRecord searchInputEquipmentRecord;
    private RequestFilter requestFilter;
    private DmlesSearchRequest dmlesSearchRequest;

    @Before
    public void setup() {
        existing = new EquipmentRecord();
        newRecord = new EquipmentRecord();
        filterElement = new FilterElement();
        searchInputEquipmentRecord = new SearchInputEquipmentRecord();
        requestFilter = new RequestFilter();
    }
    
    @Test
    public void testBuildEquipmentSearchRequestFilters() {
        
        filterElement.field = "dummyField";
        filterElement.value = "dummy value";
        requestFilter.fieldValues.add(filterElement);
        FilterElement filterElement2 = new FilterElement();
        filterElement2.field = "siteDoDAAC";
        filterElement2.value = "W33DME";
        RequestFilter requestFilter2 = new RequestFilter();
        requestFilter2.fieldValues.add(filterElement2);
        searchInputEquipmentRecord.filters = new ArrayList<RequestFilter>();
        searchInputEquipmentRecord.filters.add(requestFilter);
        searchInputEquipmentRecord.filters.add(requestFilter2);
        
        when(equipmentRecordAggregations.getAggregations()).thenReturn(null);
        
        dmlesSearchRequest = mgrSpy.buildEquipmentSearchRequest(searchInputEquipmentRecord);
        
        assertEquals(2, dmlesSearchRequest.filters.size());
        assertNull(dmlesSearchRequest.aggregations);
    }
    
    @Test
    public void testDoesFilterExistFalse() {
        filterElement.field = "dummyField";
        filterElement.value = "dummy value";
        requestFilter.fieldValues.add(filterElement);
        searchInputEquipmentRecord.filters = new ArrayList<RequestFilter>();
        searchInputEquipmentRecord.filters.add(requestFilter);
    
        boolean filterExists = mgrSpy.doesFilterExist(searchInputEquipmentRecord.filters, "siteDoDAAC");
        
        assertFalse(filterExists);
    }
    
    @Test
    public void testDoesFilterExistTrue() {
        filterElement.field = "dummyField";
        filterElement.value = "dummy value";
        requestFilter.fieldValues.add(filterElement);
        FilterElement filterElement2 = new FilterElement();
        filterElement2.field = "siteDoDAAC";
        filterElement2.value = "W33DME";
        RequestFilter requestFilter2 = new RequestFilter();
        requestFilter2.fieldValues.add(filterElement2);
        searchInputEquipmentRecord.filters = new ArrayList<RequestFilter>();
        searchInputEquipmentRecord.filters.add(requestFilter);
        searchInputEquipmentRecord.filters.add(requestFilter2);
    
        boolean filterExists = mgrSpy.doesFilterExist(searchInputEquipmentRecord.filters, "siteDoDAAC");
        
        assertTrue(filterExists);
    }
    
    @Test
    public void testCreateDodaacFilter() {
        filterElement.field = "dummyField";
        filterElement.value = "dummy value";
        requestFilter.fieldValues.add(filterElement);
        searchInputEquipmentRecord.filters = new ArrayList<RequestFilter>();
        searchInputEquipmentRecord.filters.add(requestFilter);
        
        List<String> dodaacs = new ArrayList<String>();
        dodaacs.add("W33BRE");
        
        mgrSpy.createDodaacFilter(searchInputEquipmentRecord.filters, dodaacs);
        
        assertEquals(2, searchInputEquipmentRecord.filters.size());
    }
    
    @Test
    public void testCreateDodaacFilterNullFilter() {
    
        List<String> dodaacs = new ArrayList<String>();
        dodaacs.add("W33BRE");
        
        mgrSpy.createDodaacFilter(searchInputEquipmentRecord.filters, dodaacs);
        
        assertNull(searchInputEquipmentRecord.filters);
    }
    
    @Test
    public void testCreateDodaacFilterNullOrgIds() {
        List<String> dodaacs = null;
        filterElement.field = "dummyField";
        filterElement.value = "dummy value";
        requestFilter.fieldValues.add(filterElement);
        searchInputEquipmentRecord.filters = new ArrayList<RequestFilter>();
        searchInputEquipmentRecord.filters.add(requestFilter);
    
        mgrSpy.createDodaacFilter(searchInputEquipmentRecord.filters, dodaacs);
    
        assertEquals(1, searchInputEquipmentRecord.filters.size());
    }
    
    @Test
    public void testCreateDodaacFilterEmptyOrgIds() {
        List<String> dodaacs = new ArrayList<String>();
        filterElement.field = "dummyField";
        filterElement.value = "dummy value";
        requestFilter.fieldValues.add(filterElement);
        searchInputEquipmentRecord.filters = new ArrayList<RequestFilter>();
        searchInputEquipmentRecord.filters.add(requestFilter);
        
        mgrSpy.createDodaacFilter(searchInputEquipmentRecord.filters, dodaacs);
        
        assertEquals(1, searchInputEquipmentRecord.filters.size());
    }
 
    @Test
    public void testCreateRequestFilter() {
        String fieldName = "field1";
        String value = "value1";
        String operator = "and";

        List<String> values = new ArrayList<String>();
        values.add(value);
    
        RequestFilter filter = mgrSpy.createRequestFilter(fieldName, values, operator);
        
        assertNotNull(filter);
        assertNotNull(filter.fieldValues);
        assertEquals(filter.operator, operator);
        assertEquals(1, filter.fieldValues.size());
        assertEquals(filter.fieldValues.get(0).field, fieldName);
        assertEquals(filter.fieldValues.get(0).value, value);
    }
    
    @Test
    public void testGetEquipmentRecord() {
        String dodaac = "W33DME";
        String ecn = "000001";
        int meId = 1;
        
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.meEcnId = ecn;
        equipmentRecord.meId = meId;
        equipmentRecord.siteDodaac = dodaac;
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        equipmentRecordList.add(equipmentRecord);
        
        when(equipmentRecordDao.getDmlssEquipmentRecord(anyString(), anyInt())).thenReturn(equipmentRecordList);
        
        EquipmentRecord returnedEquipmentRecord = mgrSpy.getDmlssEquipmentRecord(dodaac, meId);
        
        verify(logger, times(0)).error(anyString());
        assertNotNull(returnedEquipmentRecord);
        assertEquals(returnedEquipmentRecord.meEcnId, ecn);
        assertEquals(returnedEquipmentRecord.siteDodaac, dodaac);
        assertEquals((long)(returnedEquipmentRecord.meId), (long) meId);
        assertNull(returnedEquipmentRecord.systemEcn);
    }
    
    @Test
    public void testGetEquipmentRecordNoRecordFound() {
        String dodaac = "W33DME";
        String ecn = "000001";
        int meId = 1;
        
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        
        when(equipmentRecordDao.getDmlssEquipmentRecord(anyString(), anyInt())).thenReturn(equipmentRecordList);
        doNothing().when(logger).error(anyString());
        
        EquipmentRecord returnedEquipmentRecord = mgrSpy.getDmlssEquipmentRecord(dodaac, meId);
        
        verify(logger).error(anyString());
        assertNotNull(returnedEquipmentRecord);
        assertNull(returnedEquipmentRecord.meEcnId);
        assertNull(returnedEquipmentRecord.siteDodaac);
        assertNull(returnedEquipmentRecord.meId);
    }
    
    @Test
    public void testGetEquipmentRecordSystemEcn() {
        String dodaac = "W33DME";
        String ecn = "000001";
        String meSystemEcn = "000002";
        int meId = 1;
        int meSystemId = 2;
        
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.meEcnId = ecn;
        equipmentRecord.meId = meId;
        equipmentRecord.systemId = meSystemId;
        equipmentRecord.siteDodaac = dodaac;
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        equipmentRecordList.add(equipmentRecord);
        
        when(equipmentRecordDao.getDmlssEquipmentRecord(anyString(), anyInt())).thenReturn(equipmentRecordList);

        EquipmentRecord returnedEquipmentRecord = mgrSpy.getDmlssEquipmentRecord(dodaac, meId);
        
        verify(logger, times(0)).error(anyString());
        assertNotNull(returnedEquipmentRecord);
        assertEquals(returnedEquipmentRecord.meEcnId, ecn);
        assertEquals(returnedEquipmentRecord.siteDodaac, dodaac);
        assertEquals((long)(returnedEquipmentRecord.meId), (long) meId);
    }
    
    @Test
    public void testGetEcnByMeId() {
        String dodaac = "W33DME";
        String ecn = "000001";
        int meId = 1;
    
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.siteDodaac = dodaac;
        equipmentRecord.meId = meId;
        equipmentRecord.meEcnId = ecn;
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        equipmentRecordList.add(equipmentRecord);
    
        when(equipmentRecordDao.getDmlssEquipmentRecord(dodaac, meId)).thenReturn(equipmentRecordList);
    
        String ecnReturned = mgrSpy.getEcnByMeId(dodaac, meId);
        
        assertEquals(ecnReturned, ecn);
    }
    
    @Test
    public void testGetEcnByMeIdNoRecord() {
        String dodaac = "W33DME";
        String ecn = "000001";
        int meId = 1;
        
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        
        when(equipmentRecordDao.getDmlssEquipmentRecord(dodaac, meId)).thenReturn(equipmentRecordList);
        
        String ecnReturned = mgrSpy.getEcnByMeId(dodaac, meId);
        
        assertEquals("", ecnReturned);
    }
    
    @Test
    public void testGetEquipRecordDashboardStats() {
        EquipRecordDashboardInfo equipRecordDashboardInfo = new EquipRecordDashboardInfo();
        CurrentUser currentUser = user.getCurrentUser();
        List<String> siteDodaacs = new ArrayList<>();

        when(equipmentRecordDao.getDmlssEquipRecordDashboardStats(siteDodaacs)).thenReturn(equipRecordDashboardInfo);
    
        EquipRecordDashboardInfo returnedEquipRecordDashboardInfo = mgrSpy.getDmlssEquipRecordDashboardStats(siteDodaacs);
        
        verify(equipmentRecordDao).getDmlssEquipRecordDashboardStats(siteDodaacs);
        assertNotNull(returnedEquipRecordDashboardInfo);
    }
    
    @Test
    public void testGetSiteEquipmentRecordByEcnAndCustomerId() {
        String dodaac = "W33DME";
        String customerId = "123456";
        String ecn = "000001";
        int meId = 1;
    
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.orgID = customerId;
        equipmentRecord.siteDodaac = dodaac;
        equipmentRecord.meId = meId;
        equipmentRecord.meEcnId = ecn;
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        equipmentRecordList.add(equipmentRecord);
    
        when(equipmentRecordDao.findRecordByEcnAndCustomerId(dodaac, ecn, customerId)).thenReturn(equipmentRecordList);
        
        EquipmentRecord returnedRecord = mgrSpy.getSiteEquipmentRecordByEcnAndCustomerId(ecn, customerId, dodaac);
        assertEquals(returnedRecord.siteDodaac, dodaac);
        assertEquals(returnedRecord.orgID, customerId);
        assertEquals(returnedRecord.meEcnId, ecn);
        assertEquals((long) (returnedRecord.meId), (long) meId);
    }
    
    @Test
    public void testGetSiteEquipmentRecordByEcnAndCustomerIdNoRecord() {
        String dodaac = "W33DME";
        String customerId = "123456";
        String ecn = "000001";
        int meId = 1;
    
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        
        when(equipmentRecordDao.findRecordByEcnAndCustomerId(dodaac, ecn, customerId)).thenReturn(equipmentRecordList);
        
        EquipmentRecord returnedRecord = mgrSpy.getSiteEquipmentRecordByEcnAndCustomerId(ecn, customerId, dodaac);
        assertNull(returnedRecord);
    }
    
    @Test
    public void testSearchEquipmentRecords() {
        String dodaac = "W33DME";
        String customerId = "123456";
        String ecn = "000001";
        int meId = 1;
        String descriptionFilter = "description filter";
        String enterpriseProductIdentifierFilter = "ePIdFilter";
        String manufacturerFilter = "manufacturer filter";
        String modelNumberFilter = "model number filter";
        EhrEquipmentSynchronizationSearchResult result;
    
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.orgID = customerId;
        equipmentRecord.siteDodaac = dodaac;
        equipmentRecord.meId = meId;
        equipmentRecord.meEcnId = ecn;
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        equipmentRecordList.add(equipmentRecord);
    
        when(equipmentRecordDao.search(dodaac, customerId, enterpriseProductIdentifierFilter, descriptionFilter, manufacturerFilter, modelNumberFilter)).thenReturn(equipmentRecordList);
    
        result = mgrSpy.searchDmlssEquipmentRecords(dodaac,
                                               customerId,
                                               enterpriseProductIdentifierFilter,
                                               descriptionFilter,
                                               manufacturerFilter,
                                               modelNumberFilter);

        verify(equipmentRecordDao).search(dodaac,
                                          customerId,
                                          enterpriseProductIdentifierFilter,
                                          descriptionFilter,
                                          manufacturerFilter,
                                          modelNumberFilter);
        assertNotNull(result);
        assertNotNull(result.equipmentSyncRecords);
        assertEquals(1, result.equipmentSyncRecords.size());
        EquipmentRecord record = result.equipmentSyncRecords.get(0);
        assertEquals(record.meEcnId, ecn);
        assertEquals((long)(record.meId), (long)meId);
        assertEquals(record.siteDodaac, dodaac);
        assertEquals(record.orgID, customerId);
    }
    
    @Test
    public void testSearchEquipmentRecordsEmptyResults() {
        String dodaac = "W33DME";
        String customerId = "123456";
        String ecn = "000001";
        int meId = 1;
        String descriptionFilter = "description filter";
        String enterpriseProductIdentifierFilter = "ePIdFilter";
        String manufacturerFilter = "manufacturer filter";
        String modelNumberFilter = "model number filter";
        EhrEquipmentSynchronizationSearchResult result;
        
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        
        when(equipmentRecordDao.search(dodaac, customerId, enterpriseProductIdentifierFilter, descriptionFilter, manufacturerFilter, modelNumberFilter)).thenReturn(equipmentRecordList);
        
        result = mgrSpy.searchDmlssEquipmentRecords(dodaac,
                                               customerId,
                                               enterpriseProductIdentifierFilter,
                                               descriptionFilter,
                                               manufacturerFilter,
                                               modelNumberFilter);
        
        verify(equipmentRecordDao).search(dodaac,
                                          customerId,
                                          enterpriseProductIdentifierFilter,
                                          descriptionFilter,
                                          manufacturerFilter,
                                          modelNumberFilter);
        assertNotNull(result);
        assertNull(result.equipmentSyncRecords);
    }
    
    @Test
    public void testSearchEquipmentRecordsNullResults() {
        String dodaac = "W33DME";
        String customerId = "123456";
        String ecn = "000001";
        int meId = 1;
        String descriptionFilter = "description filter";
        String enterpriseProductIdentifierFilter = "ePIdFilter";
        String manufacturerFilter = "manufacturer filter";
        String modelNumberFilter = "model number filter";
        EhrEquipmentSynchronizationSearchResult result;
        
        when(equipmentRecordDao.search(dodaac, customerId, enterpriseProductIdentifierFilter, descriptionFilter, manufacturerFilter, modelNumberFilter)).thenReturn(null);
        
        result = mgrSpy.searchDmlssEquipmentRecords(dodaac,
                                               customerId,
                                               enterpriseProductIdentifierFilter,
                                               descriptionFilter,
                                               manufacturerFilter,
                                               modelNumberFilter);
        
        verify(equipmentRecordDao).search(dodaac,
                                          customerId,
                                          enterpriseProductIdentifierFilter,
                                          descriptionFilter,
                                          manufacturerFilter,
                                          modelNumberFilter);
        assertNotNull(result);
        assertNull(result.equipmentSyncRecords);
    }
    
    @Test
    public void testConvertMultiple() {
        String commonModel = "Common model";
        String commonModel2 = "Common model 2";
        String dodaac = "W33DME";
        String ecn = "000001";
        String ecn2 = "000002";
        int meId = 1;
        int meId2 = 2;
    
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.meEcnId = ecn;
        equipmentRecord.meId = meId;
        equipmentRecord.siteDodaac = dodaac;
        Product product = new Product();
        product.commonModel = commonModel;
        equipmentRecord.product.add(product);
        equipmentRecordList.add(equipmentRecord);
    
        EquipmentRecord equipmentRecord2 = new EquipmentRecord();
        equipmentRecord2.meEcnId = ecn2;
        equipmentRecord2.meId = meId2;
        equipmentRecord2.siteDodaac = dodaac;
        Product product2 = new Product();
        product2.commonModel = commonModel2;
        equipmentRecord2.product.add(product2);
        equipmentRecordList.add(equipmentRecord2);
        
        when(mgrSpy.convert(any(EquipmentRecord.class))).thenCallRealMethod();
    
        List<EhrEquipmentRecord> results = mgrSpy.convert(equipmentRecordList);
        
        verify(mgrSpy, times(2)).convert(any(EquipmentRecord.class));
        assertEquals(2, results.size());
        EhrEquipmentRecord record1 = results.get(0);
        assertEquals(ecn, record1.meEcnId);
        assertEquals(dodaac, record1.siteDoDDAC);
        assertEquals(1, record1.product.size());
        assertEquals(commonModel, record1.product.get(0).commonModel);
        EhrEquipmentRecord record2 = results.get(0);
        assertEquals(ecn, record2.meEcnId);
        assertEquals(dodaac, record2.siteDoDDAC);
        assertEquals(1, record2.product.size());
        assertEquals(commonModel, record2.product.get(0).commonModel);
    }
    
    @Test
    public void testConvertSingle() {
        String commonModel = "Common model";
        String dodaac = "W33DME";
        String ecn = "000001";
        int meId = 1;
        
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.meEcnId = ecn;
        equipmentRecord.meId = meId;
        equipmentRecord.siteDodaac = dodaac;
        Product product = new Product();
        product.commonModel = commonModel;
        equipmentRecord.product.add(product);
        equipmentRecordList.add(equipmentRecord);
        
        when(mgrSpy.convert(any(EquipmentRecord.class))).thenCallRealMethod();
        
        List<EhrEquipmentRecord> results = mgrSpy.convert(equipmentRecordList);
        
        verify(mgrSpy, times(1)).convert(any(EquipmentRecord.class));
        assertEquals(1, results.size());
        EhrEquipmentRecord record = results.get(0);
        assertEquals(ecn, record.meEcnId);
        assertEquals(dodaac, record.siteDoDDAC);
        assertEquals(1, record.product.size());
        assertEquals(commonModel, record.product.get(0).commonModel);
    }
    
    @Test
    public void testConvertOne() {
        String commonModel = "Common model";
        String dodaac = "W33DME";
        String ecn = "000001";
        int meId = 1;
        
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.meEcnId = ecn;
        equipmentRecord.meId = meId;
        equipmentRecord.siteDodaac = dodaac;
        Product product = new Product();
        product.commonModel = commonModel;
        equipmentRecord.product.add(product);
        
        when(mgrSpy.convert(any(EquipmentRecord.class))).thenCallRealMethod();
        
        EhrEquipmentRecord result = mgrSpy.convert(equipmentRecord);
        
        assertNotNull(result);
        assertEquals(ecn, result.meEcnId);
        assertEquals(dodaac, result.siteDoDDAC);
        assertEquals(1, result.product.size());
        assertEquals(commonModel, result.product.get(0).commonModel);
    }
    
    @Test
    public void testConvertOneNoProduct() {
        String dodaac = "W33DME";
        String ecn = "000001";
        int meId = 1;
        
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.meEcnId = ecn;
        equipmentRecord.meId = meId;
        equipmentRecord.siteDodaac = dodaac;
        
        when(mgrSpy.convert(any(EquipmentRecord.class))).thenCallRealMethod();
        
        EhrEquipmentRecord result = mgrSpy.convert(equipmentRecord);
        
        assertNotNull(result);
        assertEquals(ecn, result.meEcnId);
        assertEquals(dodaac, result.siteDoDDAC);
        assertEquals(0, result.product.size());
    }
    
    @Test
    public void testConvertOneNull() {
        EhrEquipmentRecord result = mgrSpy.convert((EquipmentRecord)null);
        
        assertNull(result);
    }
    
    @Test
    public void testGetByEntProdId() {
        String commonModel = "Common model";
        String commonModel2 = "Common model 2";
        String dodaac = "W33DME";
        String ecn = "000001";
        String ecn2 = "000002";
        int meId = 1;
        int meId2 = 2;
    
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.meEcnId = ecn;
        equipmentRecord.meId = meId;
        equipmentRecord.siteDodaac = dodaac;
        Product product = new Product();
        product.commonModel = commonModel;
        equipmentRecord.product.add(product);
        equipmentRecordList.add(equipmentRecord);
    
        EquipmentRecord equipmentRecord2 = new EquipmentRecord();
        equipmentRecord2.meEcnId = ecn2;
        equipmentRecord2.meId = meId2;
        equipmentRecord2.siteDodaac = dodaac;
        Product product2 = new Product();
        product2.commonModel = commonModel2;
        equipmentRecord2.product.add(product2);
        equipmentRecordList.add(equipmentRecord2);
    
        when(equipmentRecordDao.getDmlssEquipmentByEntProdId(anyString())).thenReturn(equipmentRecordList);
        
        List<EquipmentRecord> returnList = mgrSpy.getDmlssEquipmentByEntProdId("Product Identifier");
        
        verify(equipmentRecordDao).getDmlssEquipmentByEntProdId(anyString());
        assertNotNull(returnList);
        assertEquals(2, returnList.size());
    }
    
    @Test
    public void testFindById() {
        String commonModel = "Common model";
        String dodaac = "W33DME";
        String ecn = "000001";
        String id = "1234567890";
        int meId = 1;
    
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.meEcnId = ecn;
        equipmentRecord.meId = meId;
        equipmentRecord.siteDodaac = dodaac;
        Product product = new Product();
        product.commonModel = commonModel;
        equipmentRecord.product.add(product);
    
        when(equipmentRecordDao.findById(anyString())).thenReturn(equipmentRecord);
        
        EquipmentRecord result = mgrSpy.findById(id);
        
        verify(equipmentRecordDao).findById(id);
        assertNotNull(result);
        assertEquals(result.meId, result.meId);
    }
    
    @Test
    public void testAddRecords() {
        String commonModel = "Common model";
        String commonModel2 = "Common model 2";
        String dodaac = "W33DME";
        String ecn = "000001";
        String ecn2 = "000002";
        String updateDate = "10/01/2017  19:46:21";
        String updateDate2 = "07/31/2019  18:05:31";
        int meId = 1;
        int meId2 = 2;
    
        List<EquipmentRecord> equipmentRecordList = new ArrayList<>();
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.meEcnId = ecn;
        equipmentRecord.meId = meId;
        equipmentRecord.siteDodaac = dodaac;
        equipmentRecord.dmlesModifiedDate = updateDate;
        Product product = new Product();
        product.commonModel = commonModel;
        equipmentRecord.product.add(product);
        equipmentRecordList.add(equipmentRecord);
    
        EquipmentRecord equipmentRecord2 = new EquipmentRecord();
        equipmentRecord2.meEcnId = ecn2;
        equipmentRecord2.meId = meId2;
        equipmentRecord2.siteDodaac = dodaac;
        equipmentRecord2.dmlesModifiedDate = updateDate2;
        Product product2 = new Product();
        product2.commonModel = commonModel2;
        equipmentRecord2.product.add(product2);
        equipmentRecordList.add(equipmentRecord2);
    
        when(equipmentRecordDao.insert(equipmentRecord)).thenReturn(equipmentRecord);
        when(equipmentRecordDao.insert(equipmentRecord2)).thenReturn(equipmentRecord2);
        
        List<EquipmentRecord> resultList = mgrSpy.addRecords(equipmentRecordList);
        
        verify(equipmentRecordDao, times(2)).insert(any(EquipmentRecord.class));
        assertNotNull(resultList);
        assertEquals(2, resultList.size());
    }
    
    @Test
    public void testUpdateRecord() {
        String commonModel = "Common model";
        String dodaac = "W33DME";
        String ecn = "000001";
        String updateDate = "10/01/2017  19:46:21";
        int meId = 1;
    
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.meEcnId = ecn;
        equipmentRecord.meId = meId;
        equipmentRecord.siteDodaac = dodaac;
        equipmentRecord.dmlesModifiedDate = updateDate;
        Product product = new Product();
        product.commonModel = commonModel;
        equipmentRecord.product.add(product);
    
        when(equipmentRecordDao.update(equipmentRecord)).thenReturn(equipmentRecord);
        
        EquipmentRecord result = mgrSpy.updateRecord(equipmentRecord);
    
        verify(equipmentRecordDao).update(equipmentRecord);
        assertNotNull(result);
    }
    
//    @Test
//    public void testGetItemMasterSupplyCatalog() {
//        EquipmentRecordManager equipmentRecordManagerSpy = spy(manager);
//        EquipmentCatalog catalog = equipmentRecordManagerSpy.getItemMasterSupplyCatalog();
//        assertNull(catalog);
//    }
//
//    @Test
//    public void testGetItemMasterSupplyCatalogDelta() {
//        EquipmentRecordManager equipmentRecordManagerSpy = spy(manager);
//        EquipmentCatalog catalog = equipmentRecordManagerSpy.getItemMasterSupplyCatalog();
//        assertNull(catalog);
//    }
    
    @Test
    public void testConvertDate() {
        String strDate = "10/01/2017  19:46:21";
        Date expectedDate = new Date(strDate);
        Date val = mgrSpy.convertUpdateDate(strDate);
        assertEquals(1, val.compareTo(expectedDate));
        
        strDate = "07/08/2017  09:14:35";
        expectedDate = new Date(strDate);
        val = mgrSpy.convertUpdateDate(strDate);
        assertEquals(1, val.compareTo(expectedDate));
    }

    @Test
    public void handleAddedDeletedDatesTestExistingDelNewNot() {
        existing.ehrDeletedDate = new Date();
        newRecord.deleteInd = "N";
    
        mgrSpy.handleAddedDeletedDates(existing, newRecord);
        
        assertNull(newRecord.ehrDeletedDate);
        assertNotNull(newRecord.ehrAddedDate);
    }
    
    @Test
    public void handleAddedDeletedDatesTestExistingDelNewDel() {
        existing.ehrDeletedDate = new Date();
        existing.ehrAddedDate = new Date();
        newRecord.deleteInd = "";
        
        mgrSpy.handleAddedDeletedDates(existing, newRecord);
        
        assertEquals(newRecord.ehrDeletedDate.toString(), existing.ehrDeletedDate.toString());
        assertNotNull(newRecord.ehrAddedDate);
    }
    
    @Test
    public void handleAddedDeletedDatesTestExistingNotDelNewNotDel() {
        existing.ehrDeletedDate = null;
        existing.ehrAddedDate = new Date();
        newRecord.deleteInd = "N";
        
        mgrSpy.handleAddedDeletedDates(existing, newRecord);
        
        assertNull(newRecord.ehrDeletedDate);
        assertNotNull(newRecord.ehrAddedDate);
    }
    
    @Test
    public void handleAddedDeletedDatesTestExistingNotDelNewDel() {
        existing.ehrDeletedDate = null;
        existing.ehrAddedDate = new Date();
        newRecord.deleteInd = "";
        
        mgrSpy.handleAddedDeletedDates(existing, newRecord);
        
        assertNotNull(newRecord.ehrDeletedDate);
        assertNotNull(newRecord.ehrAddedDate);
    }
    
    @Test
    public void buildUpdateResponseTest() {
        String newEcriProductId = "New ECRI Product Id";
        String oldEcriProductId = "Old ECRI Product Id";
    
        AbiCountAdjustment abiCountAdjustment = mock(AbiCountAdjustment.class);
        abiCountAdjustment.ecriGuids = new ArrayList<>();
        abiCountAdjustment.counts = new ArrayList<>();
        
        newRecord.ecriProductId = newEcriProductId;
        newRecord.deleteInd = "N";
        
        existing.ecriProductId = oldEcriProductId;
        existing.deleteInd = "N";
        
        AbiCountAdjustment result = mgrSpy.buildUpdateResponse(abiCountAdjustment, existing, newRecord);
        
        assertNotNull(result);
        assertEquals(0, result.ecriGuids.size());
        assertEquals(0, result.counts.size());
    }
    
    @Test
    public void buildUpdateResponseTestNoExisting() {
        String newEcriProductId = "New ECRI Product Id";
        
        AbiCountAdjustment abiCountAdjustment = mock(AbiCountAdjustment.class);
        abiCountAdjustment.ecriGuids = new ArrayList<>();
        abiCountAdjustment.counts = new ArrayList<>();
        
        newRecord.ecriProductId = newEcriProductId;
        newRecord.deleteInd = "N";
        
        AbiCountAdjustment result = mgrSpy.buildUpdateResponse(abiCountAdjustment, null, newRecord);
        
        assertNotNull(result);
        assertEquals(0, result.ecriGuids.size());
        assertEquals(0, result.counts.size());
    }
    
    @Test
    public void buildUpdateResponseTestGuidsEqual() {
        String newEcriProductId = "New ECRI Product Id";
        String oldEcriProductId = "Old ECRI Product Id";
    
        AbiCountAdjustment abiCountAdjustment = new AbiCountAdjustment();
        abiCountAdjustment.ecriGuids = new ArrayList<>();
        abiCountAdjustment.counts = new ArrayList<>();
        
        newRecord.ecriProductId = newEcriProductId;
        newRecord.deleteInd = "N";
        
        existing.ecriProductId = oldEcriProductId;
        existing.deleteInd = "Y";
        
        AbiCountAdjustment result = mgrSpy.buildUpdateResponse(abiCountAdjustment, existing, newRecord);
        
        assertNotNull(result);
        assertEquals(2, result.ecriGuids.size());
        assertEquals(2, result.counts.size());
    }
    
    @Test
    public void areDifferentTrue() {
        String string1 = "String 1";
        String string2 = "String 2";
        
        Boolean result = mgrSpy.areDifferent(string1, string2);
        
        assertNotNull(result);
        assertEquals(true, result);
    }
    
    @Test
    public void areDifferentFalse() {
        String string1 = "String 1";
        String string2 = "String 1";
        
        Boolean result = mgrSpy.areDifferent(string1, string2);
        
        assertNotNull(result);
        assertEquals(false, result);
    }
    
    @Test
    public void hasChangesTestFalse() {
        String commonModel = "Common Model";
        String deviceText = "Device Text";
        String ehrPreviousEnterpriseProductIdentifier = "EHR Prvious Enterprise Product Identifier";
        String longItemDescription = "Long Item Description";
        String manufacturer = "Manufacturer";
        String manufacturerCatalogNumber = "Manufacturer Catalog Number";
        String meMfgSerialId = "Manufacturer Serial";
        String shortItemDescription = "Short Item Description";
        
        existing.meMfgSerialId = meMfgSerialId;
        existing.availableForService = true;
        existing.ehrPreviousEnterpriseProductIdentifier = ehrPreviousEnterpriseProductIdentifier;
        Product existingProduct = mock(Product.class);
        existingProduct.longItemDescription = longItemDescription;
        existingProduct.shortItemDescription = shortItemDescription;
        existingProduct.deviceText = deviceText;
        existingProduct.manufacturer = manufacturer;
        existingProduct.manufacturerCatalogNumber = manufacturerCatalogNumber;
        existingProduct.commonModel = commonModel;
        existing.product.add(existingProduct);
        newRecord.meMfgSerialId = meMfgSerialId;
        newRecord.availableForService = true;
        newRecord.ehrPreviousEnterpriseProductIdentifier = ehrPreviousEnterpriseProductIdentifier;
        Product newProduct = mock(Product.class);
        newProduct.longItemDescription = longItemDescription;
        newProduct.shortItemDescription = shortItemDescription;
        newProduct.deviceText = deviceText;
        newProduct.manufacturer = manufacturer;
        newProduct.manufacturerCatalogNumber = manufacturerCatalogNumber;
        newProduct.commonModel = commonModel;
        newRecord.product.add(newProduct);
        Boolean booleanFalse = new Boolean(false);
        
        boolean result = mgrSpy.hasChanges(existing, newRecord);
        
        assertEquals(false, result);
    }
    
    @Test
    public void hasChangesTestTrue() {
        String commonModel = "Common Model";
        String deviceText = "Device Text";
        String ehrPreviousEnterpriseProductIdentifier = "EHR Prvious Enterprise Product Identifier";
        String longItemDescription = "Long Item Description";
        String manufacturer = "Manufacturer";
        String manufacturerCatalogNumber = "Manufacturer Catalog Number";
        String meMfgSerialIdExisting = "Current Manufacturer Serial";
        String meMfgSerialIdNew = "New Current Manufacturer Serial";
        String shortItemDescription = "Short Item Description";
        
        existing.meMfgSerialId = meMfgSerialIdExisting;
        existing.availableForService = true;
        existing.ehrPreviousEnterpriseProductIdentifier = ehrPreviousEnterpriseProductIdentifier;
        Product existingProduct = mock(Product.class);
        existingProduct.longItemDescription = longItemDescription;
        existingProduct.shortItemDescription = shortItemDescription;
        existingProduct.deviceText = deviceText;
        existingProduct.manufacturer = manufacturer;
        existingProduct.manufacturerCatalogNumber = manufacturerCatalogNumber;
        existingProduct.commonModel = commonModel;
        existing.product.add(existingProduct);
        newRecord.meMfgSerialId = meMfgSerialIdNew;
        newRecord.availableForService = true;
        newRecord.ehrPreviousEnterpriseProductIdentifier = ehrPreviousEnterpriseProductIdentifier;
        Product newProduct = mock(Product.class);
        newProduct.longItemDescription = longItemDescription;
        newProduct.shortItemDescription = shortItemDescription;
        newProduct.deviceText = deviceText;
        newProduct.manufacturer = manufacturer;
        newProduct.manufacturerCatalogNumber = manufacturerCatalogNumber;
        newProduct.commonModel = commonModel;
        newRecord.product.add(newProduct);
        Boolean booleanFalse = new Boolean(false);
        
        boolean result = mgrSpy.hasChanges(existing, newRecord);
        
        assertEquals(true, result);
    }
    
}
