package logicole.servers.finance.business;

import logicole.common.general.util.DateUtil;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.Date;

@RunWith(MockitoJUnitRunner.class)
public class ReconciliationTest {

    @Spy
    DateUtil dateUtil;
    @InjectMocks
    private ReconciliationManager reconciliationManager;

    @Test
    public void getStartDateTest1() {

        LocalDate testDate = LocalDate.of(2021, 05, 10);
        LocalDate expectedDate = LocalDate.of(2021, 04, 15);

        Date result = reconciliationManager.getStartDate(15, testDate);

        Date expected = DateUtil.dateFromLocalDate(expectedDate);

        Assert.assertEquals(expected, result);
    }

    @Test
    public void getStartDateTest2() {

        LocalDate testDate = LocalDate.of(2021, 05, 20);
        LocalDate expectedDate = LocalDate.of(2021, 05, 10);

        Date result = reconciliationManager.getStartDate(10, testDate);

        Date expected = DateUtil.dateFromLocalDate(expectedDate);

        Assert.assertEquals(expected, result);
    }

    @Test
    public void getStartDateTest3() {

        LocalDate testDate = LocalDate.of(2021, 04, 01);
        LocalDate expectedDate = LocalDate.of(2021, 03, 20);

        Date result = reconciliationManager.getStartDate(20, testDate);

        Date expected = DateUtil.dateFromLocalDate(expectedDate);

        Assert.assertEquals(expected, result);
    }

    @Test
    public void getStartDateTest4() {

        LocalDate testDate = LocalDate.of(2021, 01, 01);
        LocalDate expectedDate = LocalDate.of(2020, 12, 20);

        Date result = reconciliationManager.getStartDate(20, testDate);

        Date expected = DateUtil.dateFromLocalDate(expectedDate);

        Assert.assertEquals(expected, result);
    }
}
