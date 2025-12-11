package logicole.servers.finance.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import logicole.common.datamodels.finance.referencedata.CommodityCode;
import logicole.common.datamodels.finance.referencedata.FundCodeRef;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.referencedata.MainAccountCode;
import logicole.common.datamodels.finance.referencedata.MainAccountTemplate;
import logicole.common.datamodels.finance.referencedata.MainAccountType;
import logicole.common.datamodels.finance.referencedata.SubAllocationHolderRef;
import logicole.common.general.util.ObjectMapper;
import logicole.common.servers.business.RequestData;
import logicole.servers.finance.dao.CommodityCodeDao;
import logicole.servers.finance.dao.FinancialSystemDao;
import logicole.servers.finance.dao.ForeignCurrencyDao;
import logicole.servers.finance.dao.FundCodeDao;
import logicole.servers.finance.dao.FundUsageTypeDao;
import logicole.servers.finance.dao.MainAccountCodeDao;
import logicole.servers.finance.dao.MainAccountTemplateDao;
import logicole.servers.finance.dao.MainAccountTypeDao;
import logicole.servers.finance.dao.MemorandumReasonDao;
import logicole.servers.finance.dao.SalesCodeTypeDao;
import logicole.servers.finance.dao.SubAllocationHolderDao;
import logicole.servers.finance.dao.SubClassDao;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;

@RunWith(MockitoJUnitRunner.class)
public class FinanceAdminManagerTest {


    private List<FundingSource> projectLst;

    @Spy
    @InjectMocks
    private FinanceAdminManager spy;

    @Mock
    private SLOA sloa;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private FinancialSystemDao financialSystemDao;
    @Mock
    private FundingSource fundingSource;
    @Mock
    private CommodityCodeDao commodityCodeDao;
    @Mock
    private ForeignCurrencyDao foreignCurrencyDao;
    @Mock
    private FundCodeDao fundCodeDao;
    @Mock
    private FundUsageTypeDao fundUsageTypeDao;
    @Mock
    private MainAccountCodeDao mainAccountCodeDao;
    @Mock
    private MainAccountTemplateDao mainAccountTemplateDao;
    @Mock
    private MainAccountTypeDao mainAccountTypeDao;
    @Mock
    private RequestData requestData;
    @Mock
    private SalesCodeTypeDao salesCodeTypeDao;
    @Mock
    private SubAllocationHolderDao subAllocationHolderDao;
    @Mock
    private SubClassDao subClassDao;
    @Mock
    private MemorandumReasonDao memorandumReasonDao;
    @Mock
    private FundingNodeManager fundingNodeManager;

    private SubAllocationHolderRef subAllocationHolderRef = new SubAllocationHolderRef();
    private FundCodeRef fundCodeRef = new FundCodeRef();

    @Before
    public void setup() {

        sloa.projectIdentifier = "1";
        fundingSource.target = new MonetaryValue(1000.00);

        fundingSource.setId(ObjectId.get().toHexString());
        fundingSource.sloa = sloa;
        projectLst = Arrays.asList(fundingSource);

        fundingSource = new FundingSource();
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.projectIdentifier = "1";
        subAllocationHolderRef.code = "XXXX";
        fundCodeRef.code = "XX";
    }

    @Test
    public void getFundingNodes() {
    }

    @Test
    public void getSubAllocationHoldersBySiteFundCode_Found() {
        String orgId = "TEST";
        String financialSystem = "GFEBS";
        String fiscalYear = "2018";
        String fundCode = "XX";
        String mainAccountCode = "0000";
        Integer duration = 1;
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact = new MainAccountTemplate();
        mact.fiscalYear = "2018";
        mact.duration = 1;
        mact.fundCodeRef = new FundCodeRef();
        mact.fundCodeRef.code = "XX";
        mact.subAllocationHolderRef = subAllocationHolderRef;
        templates.add(mact);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        List<String> retval = spy.getSubAllocationHoldersBySiteFundCode(orgId, financialSystem, mainAccountCode, fiscalYear, duration, fundCode);

        assertEquals(retval.get(0), subAllocationHolderRef);
    }

    @Test
    public void getSubAllocationHoldersBySiteFundCode_FoundDuplicate() {
        String orgId = "TEST";
        String financialSystem = "GFEBS";
        String fiscalYear = "2018";
        String fundCode = "XX";
        String mainAccountCode = "0000";
        Integer duration = 1;
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact1 = new MainAccountTemplate();
        mact1.fiscalYear = "2018";
        mact1.duration = 1;
        mact1.subAllocationHolderRef = subAllocationHolderRef;
        templates.add(mact1);
        MainAccountTemplate mact2 = new MainAccountTemplate();
        mact2.fiscalYear = "";
        mact2.duration = 1;
        mact2.fundCodeRef = fundCodeRef;
        mact2.subAllocationHolderRef = subAllocationHolderRef;
        templates.add(mact2);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        List<String> retval = spy.getSubAllocationHoldersBySiteFundCode(orgId, financialSystem, mainAccountCode, fiscalYear, duration, fundCode);

        assertEquals(retval.get(0), subAllocationHolderRef.code);
        assertEquals(retval.size(), 1);
    }

    @Test
    public void getSubAllocationHoldersBySiteFundCode_FiscalYearNull() {
        String orgId = "TEST";
        String financialSystem = "GFEBS";
        String fiscalYear = "2018";
        String mainAccountCode = "0000";
        Integer duration = 1;
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact = new MainAccountTemplate();
        mact.fiscalYear = null;
        mact.duration = 1;
        mact.fundCodeRef = fundCodeRef;
        mact.subAllocationHolderRef = subAllocationHolderRef;
        templates.add(mact);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        List<String> retval = spy.getSubAllocationHoldersBySiteFundCode(orgId, financialSystem, mainAccountCode, fiscalYear, duration, fundCodeRef.code);

        assertEquals(retval.get(0), subAllocationHolderRef.code);
    }

    @Test
    public void getSubAllocationHoldersBySiteFundCode_FiscalYearBlank() {
        String orgId = "TEST";
        String financialSystem = "GFEBS";
        String fiscalYear = "2018";
        String mainAccountCode = "0000";
        Integer duration = 1;
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact = new MainAccountTemplate();
        mact.fiscalYear = "";
        mact.duration = 1;
        mact.fundCodeRef = fundCodeRef;
        mact.subAllocationHolderRef = subAllocationHolderRef;
        templates.add(mact);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        List<String> retval = spy.getSubAllocationHoldersBySiteFundCode(orgId, financialSystem, mainAccountCode, fiscalYear, duration, fundCodeRef.code);

        assertEquals(retval.get(0), subAllocationHolderRef.code);
    }

    @Test
    public void getSubAllocationHoldersBySiteFundCode_NotFundCode() {
        String orgId = "TEST";
        String financialSystem = "GFEBS";
        String fiscalYear = "2018";
        String mainAccountCode = "0000";
        Integer duration = 1;
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact = new MainAccountTemplate();
        mact.fiscalYear = "";
        mact.duration = 1;
        mact.fundCodeRef = fundCodeRef;
        mact.subAllocationHolderRef = subAllocationHolderRef;
        templates.add(mact);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        List<String> retval = spy.getSubAllocationHoldersBySiteFundCode(orgId, financialSystem, mainAccountCode, fiscalYear, duration, fundCodeRef.code);

        assertEquals(retval.size(), 0);
    }

    @Test
    public void getSubAllocationHoldersBySiteFundCode_NotFiscalYear() {
        String orgId = "TEST";
        String financialSystem = "GFEBS";
        String fiscalYear = "2018";
        String mainAccountCode = "0000";
        Integer duration = 1;
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact = new MainAccountTemplate();
        mact.fiscalYear = "2017";
        mact.duration = 1;
        mact.fundCodeRef = fundCodeRef;
        mact.subAllocationHolderRef = subAllocationHolderRef;
        templates.add(mact);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        List<String> retval = spy.getSubAllocationHoldersBySiteFundCode(orgId, financialSystem, mainAccountCode, fiscalYear, duration, fundCodeRef.code);

        assertEquals(retval.size(), 0);
    }

    @Test
    public void getFundCodesByFinancialSystem() {
        String financialSystem = "GFEBS";
        spy.getFundCodesByFinancialSystem(financialSystem);
    }

    @Test
    public void getFundCodesBySiteMac_Found() {
        String orgId = "TEST";
        String financialSystem = "GFEBS";
        String fiscalYear = "2018";
        String mainAccountCode = "0000";
        Integer duration = 1;
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact = new MainAccountTemplate();
        mact.fiscalYear = "2018";
        mact.duration = 1;
        mact.fundCodeRef = fundCodeRef;
        templates.add(mact);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        List<String> retval = spy.getFundCodesBySiteMac(orgId, financialSystem, mainAccountCode, fiscalYear, duration);

        assertEquals(retval.get(0), fundCodeRef.code);
    }

    @Test
    public void getFundCodesBySiteMac_FoundDuplicates() {
        String orgId = "TEST";
        String financialSystem = "GFEBS";
        String fiscalYear = "2018";
        String fundCode = "XX";
        String mainAccountCode = "0000";
        Integer duration = 1;
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact1 = new MainAccountTemplate();
        mact1.fiscalYear = "2018";
        mact1.duration = 1;
        mact1.fundCodeRef = fundCodeRef;
        templates.add(mact1);
        MainAccountTemplate mact2 = new MainAccountTemplate();
        mact2.fiscalYear = "";
        mact2.duration = 1;
        mact2.fundCodeRef = fundCodeRef;
        templates.add(mact2);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        List<String> retval = spy.getFundCodesBySiteMac(orgId, financialSystem, mainAccountCode, fiscalYear, duration);

        assertEquals(retval.get(0), fundCode);
        assertEquals(retval.size(), 1);
    }

    @Test
    public void getFundCodesBySiteMac_FiscalYearNull() {
        String orgId = "TEST";
        String financialSystem = "GFEBS";
        String fiscalYear = "2018";
        String fundCode = "XX";
        String mainAccountCode = "0000";
        Integer duration = 1;
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact = new MainAccountTemplate();
        mact.fiscalYear = null;
        mact.duration = 1;
        mact.fundCodeRef = fundCodeRef;
        templates.add(mact);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        List<String> retval = spy.getFundCodesBySiteMac(orgId, financialSystem, mainAccountCode, fiscalYear, duration);

        assertEquals(retval.get(0), fundCode);
    }

    @Test
    public void getFundCodesBySiteMac_FiscalYearBlank() {
        String orgId = "TEST";
        String financialSystem = "GFEBS";
        String fiscalYear = "2018";
        String mainAccountCode = "0000";
        Integer duration = 1;
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact = new MainAccountTemplate();
        mact.fiscalYear = "";
        mact.duration = 1;
        mact.fundCodeRef = fundCodeRef;
        templates.add(mact);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        List<String> retval = spy.getFundCodesBySiteMac(orgId, financialSystem, mainAccountCode, fiscalYear, duration);

        assertEquals(retval.get(0), fundCodeRef.code);
    }

    @Test
    public void getFundCodesBySiteMac_NotFiscalYear() {
        String orgId = "TEST";
        String financialSystem = "GFEBS";
        String fiscalYear = "2018";
        String mainAccountCode = "0000";
        Integer duration = 1;
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact = new MainAccountTemplate();
        mact.fiscalYear = "2017";
        mact.duration = 1;
        templates.add(mact);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        List<String> retval = spy.getFundCodesBySiteMac(orgId, financialSystem, mainAccountCode, fiscalYear, duration);

        assertEquals(retval.size(), 0);
    }

    @Test
    public void getMainAccountCodesBySite() {
        String orgId = "TEST";
        String financialSystem = "GFEBS";
        String mainAccountCode = "0000";
        List<MainAccountCode> macs = new ArrayList<>();
        MainAccountCode mac = new MainAccountCode();
        mac.code = mainAccountCode;
        macs.add(mac);

        doReturn(macs).when(mainAccountTemplateDao).getMainAccountCodesBySite(orgId, financialSystem);

        List<String> retval = spy.getMainAccountCodesBySite(orgId, financialSystem);

        assertEquals(retval.get(0), mainAccountCode);
    }

    @Test
    public void getCommodityCodesByFinancialSystem() {
        List<CommodityCode> commodityCodes = new ArrayList<>();
        String financialSystem = "GFEBS";
        CommodityCode comCode1 = new CommodityCode();
        comCode1.code = "Test1";
        commodityCodes.add(comCode1);
        CommodityCode comCode2 = new CommodityCode();
        comCode2.code = "Test2";
        commodityCodes.add(comCode2);
        CommodityCode comCode3 = new CommodityCode();
        comCode3.code = "Test1";
        commodityCodes.add(comCode3);

        doReturn(commodityCodes).when(commodityCodeDao).getCommodityByFinancialSystem(any(String.class));

        List<FundingCategory> retval = spy.getFundingCategoriesByFinancialSystem(financialSystem);

        assertEquals(2, retval.size());
    }

    @Test
    public void getCommodityByFinancialSystemType() {
        List<CommodityCode> commodityCodes = new ArrayList<>();
        String financialSystem = "GFEBS";
        String commodityType = "Test";
        doReturn(commodityCodes).when(commodityCodeDao).getCommodityByFinancialSystemType(
                any(String.class), any(String.class));
        spy.getCommodityByFinancialSystemType(financialSystem, commodityType);
    }

    @Test
    public void getMainAccountTypesBySiteMac() {
        List<Integer> durations = new ArrayList<>();
        durations.add(1);
        String orgId = "TEST";
        String financialSystemId = "58cafe46bf94032ebdf3efb7";
        String mainAccountCode = "0000";
        String mainAccountType = "OM";
        List<MainAccountType> matcs = new ArrayList<>();
        MainAccountType matc = new MainAccountType();
        matc.code = mainAccountType;
        matcs.add(matc);

        doReturn(durations).when(spy).getDurationsBySiteMac(orgId, financialSystemId, mainAccountCode);
        doReturn(matcs).when(mainAccountTypeDao).findByDuration(durations);

        List<String> retval = spy.getMainAccountTypesBySiteMac(orgId, financialSystemId, mainAccountCode);

        assertEquals(retval.get(0), mainAccountType);
    }

    @Test
    public void getDurationsBySiteMac() {
        Integer duration = 1;
        List<Integer> durations = new ArrayList<>();
        durations.add(duration);
        String orgId = "TEST";
        String financialSystemId = "58cafe46bf94032ebdf3efb7";
        String mainAccountCode = "0000";
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact = new MainAccountTemplate();
        mact.fiscalYear = "2018";
        mact.duration = 1;
        mact.fundCodeRef = fundCodeRef;
        templates.add(mact);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplates(orgId, financialSystemId, mainAccountCode);

        List<Integer> retval = spy.getDurationsBySiteMac(orgId, financialSystemId, mainAccountCode);

        assertEquals(retval.get(0), duration);
    }

    @Test
    public void getDurationsBySiteMac_Duplicate() {
        Integer duration = 1;
        List<Integer> durations = new ArrayList<>();
        durations.add(duration);
        String orgId = "TEST";
        String financialSystemId = "58cafe46bf94032ebdf3efb7";
        String mainAccountCode = "0000";
        List<MainAccountTemplate> templates = new ArrayList<>();
        MainAccountTemplate mact1 = new MainAccountTemplate();
        mact1.fiscalYear = "2018";
        mact1.duration = 1;
        mact1.fundCodeRef = fundCodeRef;
        templates.add(mact1);
        MainAccountTemplate mact2 = new MainAccountTemplate();
        mact2.fiscalYear = "2017";
        mact2.duration = 1;
        mact2.fundCodeRef = fundCodeRef;
        templates.add(mact2);

        doReturn(templates).when(mainAccountTemplateDao).getMacTemplates(orgId, financialSystemId, mainAccountCode);

        List<Integer> retval = spy.getDurationsBySiteMac(orgId, financialSystemId, mainAccountCode);

        assertEquals(retval.get(0), duration);
        assertEquals(retval.size(), 1);
    }

    @Test
    public void getFundingSourceById() {
    }

    @Test
    public void getAllFundingSource() {
    }

    @Test
    public void getFundingNodesWithFundingSourceId() {
    }

    @Test
    public void getFundingNodeById() {
    }

    @Test
    public void getFundingNodeChildren() {
    }

    @Test
    public void getYearsTest() {
        List<Integer> yearsInt = new ArrayList<>();
        yearsInt.add(1);
        List<String> years = spy.getYears(yearsInt);
        assertNotNull(years);
        assertEquals(1, years.size());
    }

    @Test
    public void getYearsTest5() {
        List<Integer> yearsInt = new ArrayList<>();
        yearsInt.add(5);
        List<String> years = spy.getYears(yearsInt);
        assertNotNull(years);
        assertEquals(5, years.size());
    }

}
