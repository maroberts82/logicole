package logicole.servers.finance.business;

import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class FinanceCommonUtilTest {

    @InjectMocks
    private FinanceCommonUtil util;

    @Test
    public void getExpiredDateTest() {

        String endFiscalYear = "2019";
        FinancialSystem financialSystem = new FinancialSystem();

        int day = 30;
        financialSystem.endFiscalYearDay = day;
        int month = 9;
        financialSystem.endFiscalYearMonth = month;

        Date result = util.getExpiredDate(endFiscalYear, financialSystem);

        assertNotNull(result);
        Calendar cal = Calendar.getInstance();
        cal.setTime(result);

        assertEquals(endFiscalYear, Integer.toString(cal.get(Calendar.YEAR)));
        assertEquals(month-1 , cal.get(Calendar.MONTH));
        assertEquals(day, cal.get(Calendar.DAY_OF_MONTH));
        int zero = 0;
        assertEquals(zero, cal.get(Calendar.HOUR));
        assertEquals(zero, cal.get(Calendar.MINUTE));
        assertEquals(zero, cal.get(Calendar.SECOND));

    }

    @Test
    public void getClosedDateTest() {

        String endFiscalYear = "2019";
        FinancialSystem financialSystem = new FinancialSystem();

        int day = 30;
        financialSystem.endFiscalYearDay = day;
        int month = 9;
        financialSystem.endFiscalYearMonth = month;
        int duration = 5;
        financialSystem.yearsDurationUntilClose = duration;

        Date result = util.getClosedDate(endFiscalYear, financialSystem);

        assertNotNull(result);
        Calendar cal = Calendar.getInstance();
        cal.setTime(result);

        assertEquals("2024", Integer.toString(cal.get(Calendar.YEAR)));
        assertEquals(month -1, cal.get(Calendar.MONTH));
        assertEquals(day, cal.get(Calendar.DAY_OF_MONTH));
        int zero = 0;
        assertEquals(zero, cal.get(Calendar.HOUR));
        assertEquals(zero, cal.get(Calendar.MINUTE));
        assertEquals(zero, cal.get(Calendar.SECOND));

    }

    @Test
    public void getBeginDateTest() {

        String startFiscalYear = "2019";
        int expectedFY = 2018;
        FinancialSystem financialSystem = new FinancialSystem();

        int day = 1;
        financialSystem.startFiscalYearDay = day;
        int month = 10;
        financialSystem.startFiscalYearMonth = month;

        Date result = util.getBeginDate(startFiscalYear, financialSystem);

        assertNotNull(result);
        Calendar cal = Calendar.getInstance();
        cal.setTime(result);

        assertEquals(expectedFY, cal.get(Calendar.YEAR));

        int expectedMonth = month -1;

        assertEquals(expectedMonth, cal.get(Calendar.MONTH));
        assertEquals(day, cal.get(Calendar.DAY_OF_MONTH));
        int zero = 0;
        assertEquals(zero, cal.get(Calendar.HOUR));
        assertEquals(zero, cal.get(Calendar.MINUTE));
        assertEquals(zero, cal.get(Calendar.SECOND));

    }

    @Test
    public void getEndDateTest() {

        String startFiscalYear = "2018";
        FinancialSystem financialSystem = new FinancialSystem();

        int day = 30;
        financialSystem.endFiscalYearDay = day;
        int month = 9;
        financialSystem.endFiscalYearMonth = month;
        int duration = 3;

        Date result = util.getEndDate(startFiscalYear, financialSystem, duration);

        assertNotNull(result);
        Calendar cal = Calendar.getInstance();
        cal.setTime(result);

        assertEquals(2020, cal.get(Calendar.YEAR));
        assertEquals(month - 1, cal.get(Calendar.MONTH));
        assertEquals(day, cal.get(Calendar.DAY_OF_MONTH));
        int zero = 0;
        assertEquals(zero, cal.get(Calendar.HOUR));
        assertEquals(zero, cal.get(Calendar.MINUTE));
        assertEquals(zero, cal.get(Calendar.SECOND));

    }

    @Test
    public void isIntegerTest() {
        assertTrue(util.isInteger("2022", 10));
        assertTrue(util.isInteger("12021", 10));
        assertTrue(util.isInteger("11", 10));
        assertFalse(util.isInteger(" ", 10));
        assertFalse(util.isInteger("A", 10));
        assertFalse(util.isInteger("133456A", 10));
        assertFalse(util.isInteger("133456.11", 10));
        assertFalse(util.isInteger(null, 10));
    }
}
