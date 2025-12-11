package logicole.common.datamodels.finance;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.general.util.DateUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Calendar;

import static org.junit.Assert.assertEquals;

@RunWith(MockitoJUnitRunner.class)
public class IDynamicStatusTest {

    private FundingSource dynamicStatus;
    private DateUtil dateUtil = new DateUtil();

    @Before
    public void before() {
        dynamicStatus = new FundingSource();
    }

    @Test
    public void TestClosed() {

        dynamicStatus.closedDate = dateUtil.manipulateDate(Calendar.DAY_OF_MONTH, -1);
        dynamicStatus.expiredDate = dateUtil.manipulateDate(Calendar.DAY_OF_MONTH, +1);

        dynamicStatus.setStatus();

        assertEquals(EFundingStatus.CLOSED.toString(), dynamicStatus.status.toString());
    }

    @Test
    public void TestExpired1() {

        dynamicStatus.closedDate = dateUtil.manipulateDate(Calendar.DAY_OF_MONTH, +1);
        dynamicStatus.expiredDate = dateUtil.manipulateDate(Calendar.DAY_OF_MONTH, -1);

        dynamicStatus.setStatus();

        assertEquals(EFundingStatus.EXPIRED.toString(), dynamicStatus.status.toString());
    }

    @Test
    public void TestRetired() {

        dynamicStatus.closedDate = dateUtil.manipulateDate(Calendar.DAY_OF_MONTH, +1);
        dynamicStatus.expiredDate = dateUtil.manipulateDate(Calendar.DAY_OF_MONTH, +1);
        dynamicStatus.retiredDate = dateUtil.manipulateDate(Calendar.DAY_OF_MONTH, +1);

        dynamicStatus.setStatus();

        assertEquals(EFundingStatus.RETIRED.toString(), dynamicStatus.status.toString());
    }

    @Test
    public void TestActive() {

        dynamicStatus.closedDate = dateUtil.manipulateDate(Calendar.DAY_OF_MONTH, +1);
        dynamicStatus.expiredDate = dateUtil.manipulateDate(Calendar.DAY_OF_MONTH, +1);

        dynamicStatus.setStatus();

        assertEquals(EFundingStatus.ACTIVE.toString(), dynamicStatus.status.toString());
    }
}
