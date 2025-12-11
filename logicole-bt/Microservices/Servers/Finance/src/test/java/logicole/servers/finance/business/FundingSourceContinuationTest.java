package logicole.servers.finance.business;

import static org.mockito.Mockito.*;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.FundingSourceContinuation;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.util.ObjectMapper;
import logicole.common.servers.business.RequestData;
import logicole.servers.finance.dao.FinancialSystemDao;
import logicole.servers.finance.dao.FundingSourceContinuationDao;
import org.bson.types.ObjectId;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

@RunWith(MockitoJUnitRunner.class)
public class FundingSourceContinuationTest{


    private List<FundingSource> projectLst;

    @Spy
    @InjectMocks
    private FundingSourceContinuationManager spy;

    @Mock
    private SLOA sloa;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private FinancialSystemDao financialSystemDao;
    @Mock
    private FundingSource FundingSource;
    @Mock
    private FundingSource fundingSource;

    private FundingSourceContinuation fundingSourceContinuation;
    @Mock
    private FundingSourceContinuationDao fundingSourceContinuationDao;
    @Mock
    private RequestData requestData;

    @BeforeClass
    public static void beforeClass()
    {


    }

    @AfterClass
    public static void afterClass() {

    }

    @Before
    public void setup() {

        sloa.projectIdentifier = "1";
        FundingSource.target = new MonetaryValue(1000.00);

        FundingSource.setId(ObjectId.get().toHexString());
        FundingSource.sloa = sloa;
        projectLst = Arrays.asList(FundingSource);

        fundingSource = new FundingSource();
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.projectIdentifier = "1";
        fundingSourceContinuation = new FundingSourceContinuation();
    }

    @After
    public void after() {


    }



    @Test(expected=FatalProcessingException.class)
    public void clearFundingSourceContinuation_Not_Found() {
        fundingSourceContinuation.setId(ObjectId.get().toHexString());

        spy.clearFundingSourceContinuation(fundingSourceContinuation);

        verify(fundingSourceContinuationDao).findById(fundingSourceContinuation.getId());
    }

    @Test(expected=FatalProcessingException.class)
    public void createFundingSourceContinuation_ActiveFound() {
        FundingSourceContinuation FundingSourceContinuation = new FundingSourceContinuation();
        String type = "TEST";

        when(fundingSourceContinuationDao.getActiveFundingSourceContinuation()).thenReturn(FundingSourceContinuation);

        spy.createFundingSourceContinuation(type, fundingSourceContinuation);

        verify(fundingSourceContinuationDao).getActiveFundingSourceContinuation();
    }

    @Test(expected=FatalProcessingException.class)
    public void extendFundingSourceContinuation_ActiveFound() {
        FundingSourceContinuation FundingSourceContinuation = new FundingSourceContinuation();
        String type = "TEST";
        FundingSourceContinuation.setId(ObjectId.get().toHexString());
        String priorFundingSourceContinuationId = "1";

        when(fundingSourceContinuationDao.getActiveFundingSourceContinuation()).thenReturn(FundingSourceContinuation);

        spy.extendFundingSourceContinuation(type, priorFundingSourceContinuationId, fundingSourceContinuation);

        verify(fundingSourceContinuationDao).getActiveFundingSourceContinuation();
    }

    @Test
    public void clearFundingSourceContinuation() {
        FundingSourceContinuation FundingSourceContinuation = new FundingSourceContinuation();
        FundingSourceContinuation.setId(ObjectId.get().toHexString());
        fundingSourceContinuation.setId(ObjectId.get().toHexString());

        when(fundingSourceContinuationDao.findById(fundingSourceContinuation.getId())).thenReturn(FundingSourceContinuation);
        when(fundingSourceContinuationDao.update(any(FundingSourceContinuation.class))).thenReturn(FundingSourceContinuation);

        spy.clearFundingSourceContinuation(fundingSourceContinuation);

        verify(fundingSourceContinuationDao).findById(fundingSourceContinuation.getId());
        verify(fundingSourceContinuationDao).update(any(FundingSourceContinuation.class));
    }

    @Test
    public void createFundingSourceContinuation() {
        FundingSourceContinuation FundingSourceContinuation = new FundingSourceContinuation();
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        String type = "TEST";

        when(fundingSourceContinuationDao.getActiveFundingSourceContinuation()).thenReturn(null);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        when(fundingSourceContinuationDao.insert(any(FundingSourceContinuation.class))).thenReturn(FundingSourceContinuation);

        spy.createFundingSourceContinuation(type, fundingSourceContinuation);

        verify(fundingSourceContinuationDao).getActiveFundingSourceContinuation();
        verify(requestData).getCurrentUserRef();
        verify(fundingSourceContinuationDao).insert(any(FundingSourceContinuation.class));
    }

    @Test
    public void extendFundingSourceContinuation() {
        FundingSourceContinuation fsc = new FundingSourceContinuation();
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        String type = "TEST";
        String priorFundingSourceContinuationId = ObjectId.get().toHexString();
        fsc.setId(priorFundingSourceContinuationId);

        when(fundingSourceContinuationDao.getActiveFundingSourceContinuation()).thenReturn(fsc);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        when(fundingSourceContinuationDao.insert(any(FundingSourceContinuation.class))).thenReturn(fsc);
        doReturn(fundingSourceContinuation).when(spy).clearFundingSourceContinuation(any(FundingSourceContinuation.class));
        fundingSourceContinuation.setId(priorFundingSourceContinuationId);

        spy.extendFundingSourceContinuation(type, priorFundingSourceContinuationId, fundingSourceContinuation);

        verify(fundingSourceContinuationDao).getActiveFundingSourceContinuation();
        verify(requestData).getCurrentUserRef();
        verify(fundingSourceContinuationDao).insert(any(FundingSourceContinuation.class));
        verify(spy).clearFundingSourceContinuation(any(FundingSourceContinuation.class));
    }

    @Test
    public void getActiveFundingSourceContinuation() { spy.getActiveFundingSourceContinuation(); }

    @Test
    public void getFundingSourceContinuations() { spy.getFundingSourceContinuations(); }

    @Test(expected=FatalProcessingException.class)
    public void updateFundingSourceContinuation_Not_Found() {
        fundingSourceContinuation.setId(ObjectId.get().toHexString());

        spy.updateFundingSourceContinuation(fundingSourceContinuation);

        verify(fundingSourceContinuationDao).findById(fundingSourceContinuation.getId());
    }
    @Test(expected=FatalProcessingException.class)
    public void updateFundingSourceContinuation_Invalid_EndDate() {
        FundingSourceContinuation FundingSourceContinuation = new FundingSourceContinuation();
        FundingSourceContinuation.setId(ObjectId.get().toHexString());
        fundingSourceContinuation.setId(ObjectId.get().toHexString());
        fundingSourceContinuation.endDate = new Date();
        Calendar c = Calendar.getInstance();
        c.setTime(fundingSourceContinuation.endDate);
        c.add(Calendar.DAY_OF_MONTH, 1);
        FundingSourceContinuation.endDate = c.getTime();

        when(fundingSourceContinuationDao.findById(fundingSourceContinuation.getId())).thenReturn(FundingSourceContinuation);

        spy.updateFundingSourceContinuation(fundingSourceContinuation);

        verify(fundingSourceContinuationDao).findById(fundingSourceContinuation.getId());
    }

    @Test
    public void updateFundingSourceContinuation_Diff_EndDates() {
        FundingSourceContinuation FundingSourceContinuation = new FundingSourceContinuation();
        FundingSourceContinuation.setId(ObjectId.get().toHexString());
        FundingSourceContinuation.endDate = new Date();
        fundingSourceContinuation.setId(ObjectId.get().toHexString());
        Calendar c = Calendar.getInstance();
        c.setTime(FundingSourceContinuation.endDate);
        c.add(Calendar.DAY_OF_MONTH, 1);
        fundingSourceContinuation.endDate = c.getTime();

        when(fundingSourceContinuationDao.findById(fundingSourceContinuation.getId())).thenReturn(FundingSourceContinuation);
        when(fundingSourceContinuationDao.update(any(FundingSourceContinuation.class))).thenReturn(FundingSourceContinuation);

        spy.updateFundingSourceContinuation(fundingSourceContinuation);

        verify(fundingSourceContinuationDao).findById(fundingSourceContinuation.getId());
        verify(fundingSourceContinuationDao).update(any(FundingSourceContinuation.class));
    }

    @Test
    public void updateFundingSourceContinuation_Same_EndDates() {
        FundingSourceContinuation FundingSourceContinuation = new FundingSourceContinuation();
        FundingSourceContinuation.setId(ObjectId.get().toHexString());
        fundingSourceContinuation.setId(ObjectId.get().toHexString());
        fundingSourceContinuation.endDate = new Date();
        Calendar c = Calendar.getInstance();
        c.setTime(fundingSourceContinuation.endDate);
        FundingSourceContinuation.endDate = c.getTime();

        when(fundingSourceContinuationDao.findById(fundingSourceContinuation.getId())).thenReturn(FundingSourceContinuation);
        when(fundingSourceContinuationDao.update(any(FundingSourceContinuation.class))).thenReturn(FundingSourceContinuation);

        spy.updateFundingSourceContinuation(fundingSourceContinuation);

        verify(fundingSourceContinuationDao).findById(fundingSourceContinuation.getId());
        verify(fundingSourceContinuationDao).update(any(FundingSourceContinuation.class));
    }


}