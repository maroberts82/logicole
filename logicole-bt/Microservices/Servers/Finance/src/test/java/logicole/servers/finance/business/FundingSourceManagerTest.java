//package logicole.servers.finance.business;
//
//import logicole.common.datamodels.MonetaryValue;
//import logicole.common.datamodels.finance.EFundingStatus;
//import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
//import logicole.common.datamodels.finance.FundingNodeConfig;
//import logicole.common.datamodels.finance.FundingNodeConfigChild;
//import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
//import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
//import logicole.common.datamodels.finance.fundingsource.FundingSource;
//import logicole.common.datamodels.finance.fundingsource.FundingSourceWrapper;
//import logicole.common.datamodels.finance.fundingsource.SLOA;
//import logicole.common.datamodels.finance.response.Balances;
//import logicole.common.datamodels.user.CurrentUserBtRef;
//import logicole.common.general.exception.FatalProcessingException;
//import logicole.common.general.exception.InvalidDataException;
//import logicole.common.general.logging.ILogger;
//import logicole.common.general.util.ObjectMapper;
//import logicole.common.servers.business.RequestData;
//import logicole.servers.finance.business.balance.ProcessingBalanceFactory;
//import logicole.servers.finance.dao.FinancialSystemDao;
//import logicole.servers.finance.dao.FundingSourceDao;
//import org.bson.types.ObjectId;
//import org.junit.After;
//import org.junit.AfterClass;
//import org.junit.Before;
//import org.junit.BeforeClass;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.ArgumentCaptor;
//import org.mockito.Captor;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Spy;
//import org.mockito.junit.MockitoJUnitRunner;
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//import static org.junit.Assert.assertArrayEquals;
//import static org.junit.Assert.assertEquals;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.any;
//import static org.mockito.Mockito.doReturn;
//import static org.mockito.Mockito.times;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//@RunWith(MockitoJUnitRunner.class)
//public class FundingSourceManagerTest {
//
//    private FundingNodeConfig fundingNodeConfig = new FundingNodeConfig();
//    private FundingNodeConfigChild fundingNodeConfigChild = new FundingNodeConfigChild();
//    private List<FundingSource> projectLst;
//    private String financialSystem = "GFEBS";
//    private EFundingSourceType type = EFundingSourceType.APPROPRIATION;
//    EFundingSourceSubType subType = EFundingSourceSubType.ADMINISTRATIVE;
//
//    @Spy
//    @InjectMocks
//    private FundingSourceManager spy;
//
//    @Mock
//    private ILogger logger;
//    @Mock
//    private ProcessingBalanceFactory processingBalanceFactory;
//    @Mock
//    private SLOA sloa;
//    @Mock
//    private ObjectMapper objectMapper;
//    @Mock
//    private FinancialSystemDao financialSystemDao;
//    @Mock
//    private FundingNodeManager fundingNodeManager;
//    @Mock
//    private FundingSourceDao fundingSourceDao;
//    @Mock
//    private FundingSourceFactory fundingSourceFactory;
//
//    private FundingSource fundingSource;
//    @Mock
//    private FinanceValidationManager financeValidationManager;
//    @Mock
//    private RequestData requestData;
//
//    @Captor
//    ArgumentCaptor<String> stringArgumentCaptor;
//
//    @BeforeClass
//    public static void beforeClass() {
//    }
//
//    @AfterClass
//    public static void afterClass() {
//    }
//
//    @Before
//    public void setup() {
//
//        sloa.projectIdentifier = "1";
//        fundingSource = new FundingSource();
//        fundingSource._id = ObjectId.get();
//        fundingSource.target = new MonetaryValue(1000.00);
//
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.financialSystemRef = new FinancialSystemRef();
//        fundingSource.sloa = sloa;
//        projectLst = Arrays.asList(fundingSource);
//
//        fundingSource = new FundingSource();
//        fundingSource.financialSystemRef = new FinancialSystemRef();
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.sloa = new SLOA();
//        fundingSource.sloa.projectIdentifier = "1";
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//
//        fundingNodeConfig.allowCreate = true;
//    }
//
//    @After
//    public void after() {
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void createFundingSource_exists_Exception() throws Exception {
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//
//        spy.createFundingSource(wrapper);
//
//        verify(fundingNodeManager, times(0)).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(spy, times(0)).checkIsDuplicate(fundingSource);
//        verify(fundingSourceFactory, times(0)).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(0)).insert(any(FundingSource.class));
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void createFundingSource_duplicate_Exception() throws Exception {
//        fundingNodeConfig.isDuplicateError = true;
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//        List<FundingSource> duplicates = new ArrayList<>();
//        duplicates.add(new FundingSource());
//
//        doReturn(fundingNodeConfig).when(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//        doReturn(fundingSource).when(fundingSourceFactory).createFundingSource(any(FundingSource.class));
//        doReturn(duplicates).when(spy).checkIsDuplicate(fundingSource);
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//
//        spy.createFundingSource(wrapper);
//
//        verify(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(spy).checkIsDuplicate(fundingSource);
//        verify(fundingSourceFactory).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(0)).insert(any(FundingSource.class));
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void createFundingSource_allowCreate_Exception() throws Exception {
//        fundingNodeConfig.allowCreate = false;
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//
//        spy.createFundingSource(wrapper);
//
//        verify(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(spy, times(0)).checkIsDuplicate(any(FundingSource.class));
//        verify(fundingSourceFactory, times(0)).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(0)).insert(any(FundingSource.class));
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void createFundingSource_nullConfig_Exception() throws Exception {
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(null);
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//
//        spy.createFundingSource(wrapper);
//
//        verify(fundingSourceFactory, times(0)).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(0)).insert(any(FundingSource.class));
//        verify(spy, times(0)).checkIsDuplicate(fundingSource);
//        verify(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void createFundingSource_InvalidData_Exception() throws Exception {
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//        when(fundingSourceFactory.createFundingSource(any(FundingSource.class))).thenThrow(InvalidDataException.class);
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//
//        spy.createFundingSource(wrapper);
//
//        verify(fundingSourceFactory).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(0)).insert(any(FundingSource.class));
//    }
//
//    @Test (expected=FatalProcessingException.class)
//    public void createFundingSource_nullDO() throws Exception {
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//        when(fundingSourceFactory.createFundingSource(any(FundingSource.class))).thenReturn(null);
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//
//        spy.createFundingSource(wrapper);
//
//        verify(spy, times(0)).checkIsDuplicate(fundingSource);
//        verify(fundingSourceFactory).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(0)).insert(any(FundingSource.class));
//    }
//
//    @Test (expected=NullPointerException.class)
//    public void createFundingSource_insert() throws Exception {
//        List<FundingSource> duplicates = new ArrayList<>();
//        fundingNodeConfigChild.autoGenerate = false;
//        fundingNodeConfig.children.add(fundingNodeConfigChild);
//
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//        when(fundingSourceFactory.createFundingSource(any(FundingSource.class))).thenReturn(fundingSource);
//        doReturn(duplicates).when(spy).checkIsDuplicate(fundingSource);
//        when(fundingSourceDao.insert(any(FundingSource.class))).thenReturn(fundingSource);
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//
//        spy.createFundingSource(wrapper);
//
//        verify(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(fundingSourceFactory).createFundingSource(any(FundingSource.class));
//        verify(spy, times(0)).checkIsDuplicate(any(FundingSource.class));
//        verify(fundingSourceDao).insert(any(FundingSource.class));
//        verify(fundingNodeManager, times(0)).autoGenerateParentNode(
//                any(FundingSource.class), any(FundingNodeConfig.class), null);
//    }
//
//    @Test
//    public void createFundingSource_update() throws Exception {
//        fundingNodeConfig.isDuplicateError = false;
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//        List<FundingSource> duplicates = new ArrayList<>();
//        FundingSource dup = new FundingSource();
//        dup._id = ObjectId.get();
//        duplicates.add(dup);
//
//        doReturn(fundingNodeConfig).when(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//        doReturn(fundingSource).when(fundingSourceFactory).createFundingSource(any(FundingSource.class));
//        doReturn(duplicates).when(spy).checkIsDuplicate(fundingSource);
//        doReturn(fundingSource).when(spy).updateFundingSource(any(FundingSourceWrapper.class));
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//
//        spy.createFundingSource(wrapper);
//
//        verify(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(spy).checkIsDuplicate(fundingSource);
//        verify(fundingSourceFactory).createFundingSource(any(FundingSource.class));
//        verify(spy).updateFundingSource(any(FundingSourceWrapper.class));
//        verify(fundingSourceDao, times(0)).insert(any(FundingSource.class));
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void updateFundingSource_nullId_Exception() throws Exception {
//        FundingSource newFs = new FundingSource();
//        newFs._id = ObjectId.get();
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = newFs;
//        spy.updateFundingSource(wrapper);
//
//        verify(fundingSourceFactory, times(0)).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(0)).update(any(FundingSource.class));
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void updateFundingSource_notFound_Exception() throws Exception {
//        FundingSource newFs = new FundingSource();
//        newFs.setId(ObjectId.get().toHexString());
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = newFs;
//
//        when(fundingSourceDao.findById(newFs.getId())).thenReturn(null);
//
//        spy.updateFundingSource(wrapper);
//
//        verify(fundingSourceFactory, times(0)).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(0)).update(any(FundingSource.class));
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void updateFundingSource_invalidData_Exception() throws Exception {
//        fundingSource.setId(ObjectId.get().toHexString());
//
//        when(fundingSourceDao.findById(fundingSource.getId())).thenReturn(fundingSource);
//        doReturn(true).when(spy).fundingSourceIsEditable(any(FundingSource.class), any(FundingNodeConfig.class));
//        when(fundingSourceFactory.createFundingSource(any(FundingSource.class))).thenThrow(InvalidDataException.class);
//
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//        spy.updateFundingSource(wrapper);
//
//        verify(fundingSourceFactory, times(1)).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(0)).update(any(FundingSource.class));
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void updateFundingSource_invalidConfig_Exception() throws Exception {
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.target = new MonetaryValue(5.0);
//        fundingNodeConfig.isTargetEditable = false;
//        FundingSource updateFunding = new FundingSource();
//        updateFunding.setId(ObjectId.get().toHexString());
//        updateFunding.target = new MonetaryValue(4.0);
//
//        when(fundingSourceDao.findById(fundingSource.getId())).thenReturn(updateFunding);
//        doReturn(false).when(spy).fundingSourceIsEditable(any(FundingSource.class), any(FundingNodeConfig.class));
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//        spy.updateFundingSource(wrapper);
//
//        verify(fundingSourceFactory, times(0)).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(0)).update(any(FundingSource.class));
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void updateFundingSource_nullConfig_Exception() throws Exception {
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.target = new MonetaryValue(5.0);
//        fundingNodeConfig.isTargetEditable = false;
//        FundingSource updateFunding = new FundingSource();
//        updateFunding.setId(ObjectId.get().toHexString());
//        updateFunding.target = new MonetaryValue(4.0);
//
//        when(fundingSourceDao.findById(fundingSource.getId())).thenReturn(updateFunding);
//        doReturn(false).when(spy).fundingSourceIsEditable(any(FundingSource.class), any(FundingNodeConfig.class));
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(null);
//
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//        spy.updateFundingSource(wrapper);
//
//        verify(fundingSourceFactory, times(0)).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(0)).update(any(FundingSource.class));
//    }
//
//    @Test
//    public void updateFundingSource_updateAll() throws Exception {
//        String id = new ObjectId().toString();
//        fundingSource.setId(id);
//
//        when(fundingSourceDao.findById(fundingSource.getId())).thenReturn(fundingSource);
//        doReturn(true).when(spy).fundingSourceIsEditable(any(FundingSource.class), any(FundingNodeConfig.class));
//        when(fundingSourceFactory.createFundingSource(any(FundingSource.class))).thenReturn(fundingSource);
//        when(fundingSourceDao.update(any(FundingSource.class))).thenReturn(fundingSource);
//
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//        spy.updateFundingSource(wrapper);
//
//        verify(fundingSourceFactory, times(1)).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(1)).update(any(FundingSource.class));
//    }
//
//    @Test
//    public void updateFundingSource_updateTarget() throws Exception {
//        String id = ObjectId.get().toHexString();
//        fundingSource.setId(id);
//        fundingSource.target = new MonetaryValue(5.0);
//        fundingNodeConfig.isTargetEditable = true;
//        FundingSource updateFunding = new FundingSource();
//        updateFunding.setId(id);
//        updateFunding.target = new MonetaryValue(4.0);
//
//        when(fundingSourceDao.findById(fundingSource.getId())).thenReturn(updateFunding);
//        doReturn(false).when(spy).fundingSourceIsEditable(any(FundingSource.class), any(FundingNodeConfig.class));
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//        when(fundingSourceDao.update(any(FundingSource.class))).thenReturn(fundingSource);
//
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//        spy.updateFundingSource(wrapper);
//
//        verify(fundingSourceFactory, times(0)).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(1)).update(any(FundingSource.class));
//    }
//
//    @Test
//    public void updateFundingSource_noUpdate() throws Exception {
//        String id = ObjectId.get().toHexString();
//        fundingSource.setId(id);
//        fundingSource.target = new MonetaryValue(5.0);
//        fundingNodeConfig.isTargetEditable = true;
//
//        when(fundingSourceDao.findById(id)).thenReturn(fundingSource);
//        doReturn(false).when(spy).fundingSourceIsEditable(any(FundingSource.class), any(FundingNodeConfig.class));
//
//        FundingSourceWrapper wrapper = new FundingSourceWrapper();
//        wrapper.fundingSource = fundingSource;
//        spy.updateFundingSource(wrapper);
//
//        verify(fundingSourceFactory, times(0)).createFundingSource(any(FundingSource.class));
//        verify(fundingSourceDao, times(0)).update(any(FundingSource.class));
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void getNewFundingSource_InvalidData_Exception()  {
//        when(fundingSourceFactory.newFundingSource(any(EFundingSourceType.class), any(EFundingSourceSubType.class), any(String.class))).
//                thenThrow(InvalidDataException.class);
//
//        spy.getNewFundingSource(financialSystem, type, subType);
//
//        verify(fundingSourceFactory).newFundingSource(any(EFundingSourceType.class), any(EFundingSourceSubType.class), any(String.class));
//    }
//
//    @Test
//    public void getNewFundingSource()  {
//        when(fundingSourceFactory.newFundingSource(any(EFundingSourceType.class), any(EFundingSourceSubType.class), any(String.class))).thenReturn(fundingSource);
//
//        spy.getNewFundingSource(financialSystem, type, subType);
//
//        verify(fundingSourceFactory).newFundingSource(any(EFundingSourceType.class), any(EFundingSourceSubType.class), any(String.class));
//    }
//
//    @Test
//    public void getFundingSourceById() {
//        fundingSource.setId(ObjectId.get().toHexString());
//
//        when(fundingSourceDao.findById(fundingSource.getId())).thenReturn(fundingSource);
//        doReturn(true).when(spy).fundingSourceIsEditable(any(FundingSource.class), any(FundingNodeConfig.class));
//
//        spy.getFundingSourceById(fundingSource.getId());
//    }
//
//    @Test
//    public void getFinancialSystemFieldConfigList() {
//        String financialSystem = "GFEBS";
//        spy.getFinancialSystemFieldConfigList(financialSystem);
//    }
//
//    @Test
//    public void getFinancialSystemFieldConfigListByType() {
//        String financialSystem = "GFEBS";
//        String type = "ACCOUNTING";
//        spy.getFinancialSystemFieldConfigListByType(financialSystem, type);
//    }
//
//    @Test
//    public void getAllFundingSources() {
//        String fiscalYear = "2021";
//        List<FundingSource> fundingSources = new ArrayList<>();
//        List<String> fundingSourceIds = new ArrayList<>();
//        CurrentUserBtRef ref = new CurrentUserBtRef();
//        ref.currentOrgId = "";
//        when(requestData.getCurrentUserRef()).thenReturn(ref);
//
//        doReturn(fundingSourceIds).when(fundingNodeManager).getfundingSourceIds(anyString(), anyString());
//        doReturn(fundingSources).when(fundingSourceDao).findByIds(fundingSourceIds);
//
//        spy.getAllFundingSources(fiscalYear);
//    }
//
//    @Test
//    public void getActiveFundingSourcesByType() {
//        String owingOrgId = "1";
//        EFundingSourceSubType subType = EFundingSourceSubType.ADMINISTRATIVE;
//        List<FundingSource> fundingSources = new ArrayList<>();
//
//        doReturn(fundingSources).when(fundingSourceDao).findByOwningOrgTypeSubtypeActive(owingOrgId, type, subType);
//
//        spy.getActiveFundingSourcesByType(owingOrgId, type, subType);
//    }
//
//    @Test
//    public void getExpiredFundingSourcesByType() {
//        String owingOrgId = "1";
//        EFundingSourceSubType subType = EFundingSourceSubType.ADMINISTRATIVE;
//        List<FundingSource> fundingSources = new ArrayList<>();
//
//        doReturn(fundingSources).when(fundingSourceDao).findByOwningOrgTypeSubtypeExpired(owingOrgId, type, subType);
//
//        spy.getExpiredFundingSourcesByType(owingOrgId, type, subType);
//    }
//
//    @Test
//    public void getAllFundingSourceFiscalYears_NotNumbers() {
//        List<String> owingOrgIds = new ArrayList<>();
//        List<String> startFiscalYears = new ArrayList<>();
//        startFiscalYears.add(" ");
//        List<String> endFiscalYears = new ArrayList<>();
//        endFiscalYears.add(" ");
//        List<String> expected = new ArrayList<>();
//
//        when(fundingSourceDao.getStartFiscalYearsByOwningOrg(owingOrgIds)).thenReturn(startFiscalYears);
//        when(fundingSourceDao.getEndFiscalYearsByOwningOrg(owingOrgIds)).thenReturn(endFiscalYears);
//
//        List<String> retval = spy.getAllFundingSourceFiscalYears(owingOrgIds);
//
//        assertArrayEquals(expected.toArray(), retval.toArray());
//    }
//
//    @Test
//    public void getAllFundingSourceFiscalYears_ZeroStart() {
//        List<String> owingOrgIds = new ArrayList<>();
//        List<String> startFiscalYears = new ArrayList<>();
//        startFiscalYears.add("0");
//        List<String> endFiscalYears = new ArrayList<>();
//        endFiscalYears.add("2019");
//        List<String> expected = new ArrayList<>();
//
//        when(fundingSourceDao.getStartFiscalYearsByOwningOrg(owingOrgIds)).thenReturn(startFiscalYears);
//        when(fundingSourceDao.getEndFiscalYearsByOwningOrg(owingOrgIds)).thenReturn(endFiscalYears);
//
//        List<String> retval = spy.getAllFundingSourceFiscalYears(owingOrgIds);
//
//        assertArrayEquals(expected.toArray(), retval.toArray());
//    }
//
//    @Test
//    public void getAllFundingSourceFiscalYears() {
//        List<String> owingOrgIds = new ArrayList<>();
//        List<String> startFiscalYears = new ArrayList<>();
//        startFiscalYears.add("2018");
//        List<String> endFiscalYears = new ArrayList<>();
//        endFiscalYears.add("2019");
//        List<String> expected = new ArrayList<>();
//        expected.add("2018");
//        expected.add("2019");
//
//        when(fundingSourceDao.getStartFiscalYearsByOwningOrg(owingOrgIds)).thenReturn(startFiscalYears);
//        when(fundingSourceDao.getEndFiscalYearsByOwningOrg(owingOrgIds)).thenReturn(endFiscalYears);
//
//        List<String> retval = spy.getAllFundingSourceFiscalYears(owingOrgIds);
//
//        assertArrayEquals(expected.toArray(), retval.toArray());
//    }
//
//    @Test
//    public void fundingSourceIsEditable_true() {
//        Balances balances = new Balances();
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.status = EFundingStatus.ACTIVE;
//        fundingNodeConfig.isEditable = true;
//
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//        when(fundingNodeManager.getTotalBalancesForFundingSource(fundingSource.getId())).thenReturn(balances);
//
//        boolean retval = spy.fundingSourceIsEditable(fundingSource, fundingNodeConfig);
//
//        assertEquals(retval, true);
//    }
//
//    @Test
//    public void fundingSourceIsEditable_falseStatus() {
//        Balances balances = new Balances();
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.status = EFundingStatus.RETIRED;
//        fundingNodeConfig.isEditable = true;
//
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//        when(fundingNodeManager.getTotalBalancesForFundingSource(fundingSource.getId())).thenReturn(balances);
//
//        boolean retval = spy.fundingSourceIsEditable(fundingSource, fundingNodeConfig);
//
//        assertEquals(retval, false);
//    }
//
//    @Test
//    public void fundingSourceIsEditable_falseNotEditable() {
//        Balances balances = new Balances();
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.status = EFundingStatus.ACTIVE;
//        fundingNodeConfig.isEditable = false;
//
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//        when(fundingNodeManager.getTotalBalancesForFundingSource(fundingSource.getId())).thenReturn(balances);
//
//        boolean retval = spy.fundingSourceIsEditable(fundingSource, fundingNodeConfig);
//
//        assertEquals(retval, false);
//    }
//
//    @Test
//    public void fundingSourceIsEditable_falseNullConfig() {
//        Balances balances = new Balances();
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.status = EFundingStatus.ACTIVE;
//        fundingNodeConfig.isEditable = true;
//
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(null);
//        when(fundingNodeManager.getTotalBalancesForFundingSource(fundingSource.getId())).thenReturn(balances);
//
//        boolean retval = spy.fundingSourceIsEditable(fundingSource, fundingNodeConfig);
//
//        assertEquals(retval, false);
//    }
//
//    @Test
//    public void fundingSourceIsEditable_falseObligations() {
//        Balances balances = new Balances();
//        balances.obligations = new MonetaryValue(1.0);
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.status = EFundingStatus.ACTIVE;
//        fundingNodeConfig.isEditable = true;
//
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//        when(fundingNodeManager.getTotalBalancesForFundingSource(fundingSource.getId())).thenReturn(balances);
//
//        boolean retval = spy.fundingSourceIsEditable(fundingSource, fundingNodeConfig);
//
//        assertEquals(retval, false);
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void retireFundingSource_notExists_Exception() throws Exception {
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//
//        doReturn(null).when(fundingSourceDao).findById(any(String.class));
//
//        spy.updateFundingSourceStatus(fundingSource.getId(), EFundingStatus.RETIRED);
//
//        verify(fundingSourceDao).findById(any(String.class));
//        verify(fundingNodeManager, times(0)).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(fundingSourceDao, times(0)).update(any(FundingSource.class));
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void retireFundingSource_nullConfig_Exception() throws Exception {
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//
//        doReturn(fundingSource).when(fundingSourceDao).findById(any(String.class));
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(null);
//
//        spy.updateFundingSourceStatus(fundingSource.getId(), EFundingStatus.RETIRED);
//
//        verify(fundingSourceDao).findById(any(String.class));
//        verify(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(fundingSourceDao, times(0)).update(any(FundingSource.class));
//
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void retireFundingSource_allowRetire_Exception() throws Exception {
//        fundingNodeConfig.allowRetire = false;
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//
//        doReturn(fundingSource).when(fundingSourceDao).findById(any(String.class));
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//
//        spy.updateFundingSourceStatus(fundingSource.getId(), EFundingStatus.RETIRED);
//
//        verify(fundingSourceDao).findById(any(String.class));
//        verify(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(fundingSourceDao, times(0)).update(any(FundingSource.class));
//    }
//
//    @Test
//    public void retireFundingSource() throws Exception {
//        fundingNodeConfig.allowRetire = true;
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//
//        doReturn(fundingSource).when(fundingSourceDao).findById(any(String.class));
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//        doReturn(fundingSource).when(fundingSourceDao).update(any(FundingSource.class));
//
//        spy.updateFundingSourceStatus(fundingSource.getId(), EFundingStatus.RETIRED);
//
//        verify(fundingSourceDao).findById(any(String.class));
//        verify(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(fundingSourceDao).update(any(FundingSource.class));
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void unRetireFundingSource_notExists_Exception() throws Exception {
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//
//        doReturn(null).when(fundingSourceDao).findById(any(String.class));
//
//        spy.unRetireFundingSource(fundingSource.getId());
//
//        verify(fundingSourceDao).findById(any(String.class));
//        verify(fundingNodeManager, times(0)).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(fundingSourceDao, times(0)).update(any(FundingSource.class));
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void unRetireFundingSource_nullConfig_Exception() throws Exception {
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//
//        doReturn(fundingSource).when(fundingSourceDao).findById(any(String.class));
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(null);
//
//        spy.unRetireFundingSource(fundingSource.getId());
//
//        verify(fundingSourceDao).findById(any(String.class));
//        verify(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(fundingSourceDao, times(0)).update(any(FundingSource.class));
//
//    }
//
//    @Test(expected=FatalProcessingException.class)
//    public void unRetireFundingSource_allowRetire_Exception() throws Exception {
//        fundingNodeConfig.allowRetire = false;
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//
//        doReturn(fundingSource).when(fundingSourceDao).findById(any(String.class));
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//
//        spy.unRetireFundingSource(fundingSource.getId());
//
//        verify(fundingSourceDao).findById(any(String.class));
//        verify(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(fundingSourceDao, times(0)).update(any(FundingSource.class));
//    }
//
//    @Test
//    public void unRetireFundingSource() throws Exception {
//        fundingNodeConfig.allowRetire = true;
//        fundingSource.setId(ObjectId.get().toHexString());
//        fundingSource.financialSystemRef.name = financialSystem;
//        fundingSource.type = type;
//        fundingSource.subType = subType;
//
//        doReturn(fundingSource).when(fundingSourceDao).findById(any(String.class));
//        when(fundingNodeManager.getFundingNodeConfigByType(financialSystem, type, subType)).thenReturn(fundingNodeConfig);
//        doReturn(fundingSource).when(fundingSourceDao).update(any(FundingSource.class));
//
//        spy.unRetireFundingSource(fundingSource.getId());
//
//        verify(fundingSourceDao).findById(any(String.class));
//        verify(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
//        verify(fundingSourceDao).update(any(FundingSource.class));
//    }
//}
