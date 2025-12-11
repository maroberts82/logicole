package logicole.servers.finance.business;

import logicole.common.datamodels.finance.FundUsageType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import logicole.common.datamodels.finance.referencedata.CommodityCode;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.referencedata.ForeignCurrency;
import logicole.common.datamodels.finance.referencedata.FundCode;
import logicole.common.datamodels.finance.referencedata.FundCodeRef;
import logicole.common.datamodels.finance.referencedata.MainAccountCode;
import logicole.common.datamodels.finance.referencedata.MainAccountType;
import logicole.common.datamodels.finance.referencedata.SalesCodeType;
import logicole.common.datamodels.finance.referencedata.SubAllocationHolder;
import logicole.common.datamodels.finance.referencedata.SubAllocationHolderRef;
import logicole.common.datamodels.finance.referencedata.SubClass;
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
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FinanceReferenceDataManagerTest {


    private List<FundingSource> projectLst;

    @Spy
    @InjectMocks
    private FinanceReferenceDataManager spy;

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

    @Test
    public void getRefDataDetailCommodityCode() {
        String collectionName;

        collectionName = "CommodityCode";
        List<CommodityCode> rc = new ArrayList<>();
        when(commodityCodeDao.findAll()).thenReturn(rc);
        spy.getRefDataDetail(collectionName, null);
    }

    @Test
    public void getRefDataDetailFinancialSystem() {
        String collectionName;

        collectionName = "FinancialSystem";
        List<FinancialSystem> rc = new ArrayList<>();
        when(financialSystemDao.findAll()).thenReturn(rc);
        spy.getRefDataDetail(collectionName, null);
    }

    @Test
    public void getRefDataDetailForeignCurrency() {
        String collectionName;

        collectionName = "ForeignCurrency";
        List<ForeignCurrency> rc = new ArrayList<>();
        when(foreignCurrencyDao.findAll()).thenReturn(rc);
        spy.getRefDataDetail(collectionName, null);
    }

    @Test
    public void getRefDataDetailFundCode() {
        String collectionName;

        collectionName = "FundCode";
        List<FundCode> rc = new ArrayList<>();
        when(fundCodeDao.findAll()).thenReturn(rc);
        spy.getRefDataDetail(collectionName, null);
    }

    @Test
    public void getRefDataDetailFundUsageType() {
        String collectionName;

        collectionName = "FundUsageType";
        List<FundUsageType> rc = new ArrayList<>();
        when(fundUsageTypeDao.findAll()).thenReturn(rc);
        spy.getRefDataDetail(collectionName, null);
    }

    @Test
    public void getRefDataDetailMainAccountCode() {
        String collectionName;

        collectionName = "MainAccountCode";
        List<MainAccountCode> rc = new ArrayList<>();
        when(mainAccountCodeDao.findAll()).thenReturn(rc);
        spy.getRefDataDetail(collectionName, null);
    }

    @Test
    public void getRefDataDetailMainAccountType() {
        String collectionName;

        collectionName = "MainAccountType";
        List<MainAccountType> rc = new ArrayList<>();
        when(mainAccountTypeDao.findAll()).thenReturn(rc);
        spy.getRefDataDetail(collectionName, null);
    }

    @Test
    public void getRefDataDetailSalesCodeType() {
        String collectionName;

        collectionName = "SalesCodeType";
        List<SalesCodeType> rc = new ArrayList<>();
        when(salesCodeTypeDao.findAll()).thenReturn(rc);
        spy.getRefDataDetail(collectionName, null);
    }

    @Test
    public void getRefDataDetailSubAllocationHolder() {
        String collectionName;

        collectionName = "SubAllocationHolder";
        List<SubAllocationHolder> rc = new ArrayList<>();
        when(subAllocationHolderDao.findAll()).thenReturn(rc);
        spy.getRefDataDetail(collectionName, null);
    }

    @Test
    public void getRefDataDetailSubClass() {
        String collectionName;

        collectionName = "SubClass";
        List<SubClass> rc = new ArrayList<>();
        when(subClassDao.findAll()).thenReturn(rc);
        spy.getRefDataDetail(collectionName, null);
    }

}
