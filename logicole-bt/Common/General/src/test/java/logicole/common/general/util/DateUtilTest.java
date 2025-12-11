package logicole.common.general.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DateUtilTest {

    @Spy
    @InjectMocks
    private DateUtil spy = new DateUtil();

    @Before
    public void setup() {
    }

    @After
    public void after() {
    }

    @Test
    public void getMillisTest() {
        long millis = 1535790600000L;
        Date testDate = new Date(millis); // equals 01-SEP-2018 08:30:00.0000 UTC
        long millisResult = spy.getMillis(testDate);
        assertEquals(millis, millisResult);
    }

    @Test
    public void manipulateDateTest1() throws java.text.ParseException {

        // Add days
        Date startDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:00:00");
        Date endDate = spy.manipulateDate(startDate, Calendar.DATE, 5);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-06-2018 00:00:00");

        assertEquals(expectedEndDate, endDate);
    }

    @Test
    public void manipulateDateTest2() throws java.text.ParseException {

        // Add lots of days (> 1 year)
        Date startDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 08:30:00");
        Date endDate = spy.manipulateDate(startDate, Calendar.DATE, 500);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT.parse("MAY-16-2019 08:30:00");

        assertEquals(expectedEndDate, endDate);
    }

    @Test
    public void manipulateDateTest3() throws java.text.ParseException {

        // Subtract days
        Date startDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-06-2018 08:30:00");
        Date endDate = spy.manipulateDate(startDate, Calendar.DATE, -5);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 08:30:00");

        assertEquals(expectedEndDate, endDate);
    }

    @Test
    public void manipulateDateTest4() throws java.text.ParseException {

        // Add hours
        Date startDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:00:00");
        Date endDate = spy.manipulateDate(startDate, Calendar.HOUR, 5);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 05:00:00");

        assertEquals(expectedEndDate, endDate);
    }

    @Test
    public void manipulateDateTest5() throws java.text.ParseException {

        // Add lots of hours (> 1 day)
        Date startDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:00:00");
        Date endDate = spy.manipulateDate(startDate, Calendar.HOUR, 25);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2018 01:00:00");

        assertEquals(expectedEndDate, endDate);
    }

    @Test
    public void manipulateDateTest6() throws java.text.ParseException {

        // Subtract hours
        Date startDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 08:00:00");
        Date endDate = spy.manipulateDate(startDate, Calendar.HOUR, -8);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:00:00");

        assertEquals(expectedEndDate, endDate);
    }

    @Test
    public void manipulateDateTest7() throws java.text.ParseException {

        // Add minutes
        Date startDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 08:00:00");
        Date endDate = spy.manipulateDate(startDate, Calendar.MINUTE, 30);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 08:30:00");

        assertEquals(expectedEndDate, endDate);
    }

    @Test
    public void manipulateDateTest8() throws java.text.ParseException {

        // Subtract minutes
        Date startDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:05:00");
        Date endDate = spy.manipulateDate(startDate, Calendar.MINUTE, -5);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:00:00");

        assertEquals(expectedEndDate, endDate);
    }

    @Test
    public void manipulateDateTest9() throws java.text.ParseException {

        // Add seconds
        Date startDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:05:00");
        Date endDate = spy.manipulateDate(startDate, Calendar.SECOND, 5);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:05:05");

        assertEquals(expectedEndDate, endDate);
    }

    @Test
    public void manipulateDateTest10() throws java.text.ParseException {

        // Subtract seconds
        Date startDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:05:05");
        Date endDate = spy.manipulateDate(startDate, Calendar.SECOND, -5);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:05:00");

        assertEquals(expectedEndDate, endDate);
    }

    @Test
    public void isDateInPastTest1() {

        Date testDate = new Date((new Date().getTime() - (1000L * 60L))); // 1 minute ago
        boolean inPast = spy.isDateInPast(testDate);
        assertTrue(inPast);
    }

    @Test
    public void isDateInPastTest2() {

        Date testDate = new Date(new Date().getTime() + (1000L * 60L * 60L * 12L)); // 12 hours from now
        boolean inPast = spy.isDateInPast(testDate);
        assertFalse(inPast);
    }

    @Test
    public void addMonthsTest1() throws java.text.ParseException {

        int numberOfMonths = 6;
        Date startDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:00:00");
        Date endDate = spy.addMonths(startDate, numberOfMonths);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT.parse("JUL-01-2018 00:00:00");

        assertEquals(expectedEndDate, endDate);
        verify(spy, times(1)).manipulateDate(startDate, Calendar.MONTH, numberOfMonths);
    }

    @Test
    public void addMonthsTest2() throws java.text.ParseException {

        int numberOfMonths = 6;
        Date startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.378");
        Date endDate = spy.addMonths(startDate, numberOfMonths);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUL-01-2018 16:30:44.378");

        assertEquals(expectedEndDate, endDate);
        verify(spy, times(1)).manipulateDate(startDate, Calendar.MONTH, numberOfMonths);
    }

    @Test
    public void addMonthsTest3() throws java.text.ParseException {

        // Add lots of months for this example!
        int numberOfMonths = 40;
        Date startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.378");
        Date endDate = spy.addMonths(startDate, numberOfMonths);
        Date expectedEndDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAY-01-2021 16:30:44.378");

        assertEquals(expectedEndDate, endDate);
        verify(spy, times(1)).manipulateDate(startDate, Calendar.MONTH, numberOfMonths);
    }

    @Test
    public void addMonthsTest4() throws java.text.ParseException {

        // Add 0 months in this example
        int numberOfMonths = 0;
        Date startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.378");
        Date endDate = spy.addMonths(startDate, numberOfMonths);

        assertEquals(endDate, startDate);
        verify(spy, times(1)).manipulateDate(startDate, Calendar.MONTH, numberOfMonths);
    }

    @Test
    public void addMonthsTest5() {

        // Verify correct behavior for version of method that takes only the # of months param
        int numberOfMonths = 6;
        spy.addMonths(numberOfMonths);
        verify(spy, times(1)).addMonths(any(Date.class), eq(numberOfMonths));
        verify(spy, times(1)).manipulateDate(any(Date.class), eq(Calendar.MONTH), eq(numberOfMonths));
    }

    @Test
    public void subtractMonthsTest1() throws java.text.ParseException {

        int numberOfMonths = 4;
        Date laterDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:00:00");
        Date earlierDate = spy.subtractMonths(laterDate, numberOfMonths);
        Date expectedEarlierDate = EDateTimeFormat.STRING_FORMAT.parse("SEP-01-2017 00:00:00");

        assertEquals(expectedEarlierDate, earlierDate);
        verify(spy, times(1)).manipulateDate(laterDate, Calendar.MONTH, -(numberOfMonths));
    }

    @Test
    public void subtractMonthsTest2() throws java.text.ParseException {

        int numberOfMonths = 4;
        Date laterDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.947");
        Date earlierDate = spy.subtractMonths(laterDate, numberOfMonths);
        Date expectedEarlierDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-01-2017 16:30:44.947");

        assertEquals(expectedEarlierDate, earlierDate);
        verify(spy, times(1)).manipulateDate(laterDate, Calendar.MONTH, -(numberOfMonths));
    }

    @Test
    public void subtractMonthsTest3() throws java.text.ParseException {

        // Subtract lots of months for this example!
        int numberOfMonths = 62;
        Date laterDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.332");
        Date earlierDate = spy.subtractMonths(laterDate, numberOfMonths);
        Date expectedEarlierDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("NOV-01-2012 16:30:44.332");

        assertEquals(expectedEarlierDate, earlierDate);
        verify(spy, times(1)).manipulateDate(laterDate, Calendar.MONTH, -(numberOfMonths));
    }

    @Test
    public void subtractMonthsTest4() throws java.text.ParseException {

        // Subtract 0 months in this example
        int numberOfMonths = 0;
        Date laterDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.332");
        Date earlierDate = spy.subtractMonths(laterDate, numberOfMonths);

        assertEquals(earlierDate, laterDate);
        verify(spy, times(1)).manipulateDate(laterDate, Calendar.MONTH, -(numberOfMonths));
    }

    @Test
    public void subtractMonthsTest5() {

        // Verify correct behavior for version of method that takes only the # of months param
        int numberOfMonths = 6;
        spy.subtractMonths(numberOfMonths);
        verify(spy, times(1)).subtractMonths(any(Date.class), eq(numberOfMonths));
        verify(spy, times(1)).manipulateDate(any(Date.class), eq(Calendar.MONTH), eq(-(numberOfMonths)));
    }

    @Test
    public void getMonthsBetweenTest1() throws java.text.ParseException {

        long expectedMonthsBetween = 7;
        Date startDate = EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2018 00:00:00");
        Date endDate = EDateTimeFormat.STRING_FORMAT.parse("AUG-24-2018 00:00:00");
        long monthsBetween = spy.getMonthsBetween(startDate, endDate);

        assertEquals(expectedMonthsBetween, monthsBetween);
    }

    @Test
    public void getMonthsBetweenTest2() throws java.text.ParseException {

        long expectedMonthsBetween = 7;
        Date startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.000");
        Date endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("AUG-24-2018 18:00:00.000");
        long monthsBetween = spy.getMonthsBetween(startDate, endDate);

        assertEquals(expectedMonthsBetween, monthsBetween);
    }

    @Test
    public void getMonthsBetweenTest3() {

        // 2 dates less than 1 month apart, method should return 0
        Date startDate = new Date();
        Date tenDaysFromNow = new Date(startDate.getTime() + (1000L * 60L * 60L * 24L * 10L));
        long monthsBetween = spy.getMonthsBetween(startDate, tenDaysFromNow);
        long expectedMonthsBetween = 0;

        assertEquals(expectedMonthsBetween, monthsBetween);
    }

    @Test
    public void getMonthsBetweenTest4() throws java.text.ParseException {

        // 2 dates with large difference
        long expectedMonthsBetween = 108;
        Date startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.111");
        Date endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-23-2027 18:00:00.111");
        long monthsBetween = spy.getMonthsBetween(startDate, endDate);

        assertEquals(expectedMonthsBetween, monthsBetween);
    }

    @Test
    public void getMonthsBetweenTest5() throws java.text.ParseException {

        // Test getMonthsBetween specifying UTC timezone (to simulate running on server that runs in UTC)
        spy.defaultZoneIdForMonthsBetween = ZoneId.of("UTC");
        Date startDate = new Date(1514795400000L); // equals 01-JAN-2018 08:30:00.0000 UTC
        Date endDate = new Date(1535790600000L); // equals 01-SEP-2018 08:30:0000 UTC
        long expectedMonthsBetween = 8;
        long monthsBetween = spy.getMonthsBetween(startDate, endDate);

        assertEquals(expectedMonthsBetween, monthsBetween);
    }


    @Test
    public void getMonthsSinceTest() {

        // Verify correct behavior for version of method that takes only a Date
        spy.getMonthsSince(new Date());
        verify(spy, times(1)).getMonthsBetween(any(Date.class), any(Date.class));
    }

    @Test
    public void safeDateCompareTest() {
        Date d1 = new Date(2);
        Date d1b = new Date(2);
        Date d2 = new Date(5);

        assertEquals(0, spy.safeDateCompare(null, null));
        assertEquals(-1, spy.safeDateCompare(null, d1));
        assertEquals(1, spy.safeDateCompare(d2, null));
        assertEquals(1, spy.safeDateCompare(d2, d1));
        assertEquals(0, spy.safeDateCompare(d1, d1b));

    }

    @Test
    public void calculateCalendarDaysBetweenDates() {
        LocalDateTime fromLocalDateTime = LocalDateTime.of(2019, Month.JUNE, 14, 10, 57, 8);
        LocalDateTime toLocalDateTime = LocalDateTime.of(2019, Month.JULY, 15, 14, 29, 52);
        CalendarDaySpan calendarDaySpan = DateUtil.calculateCalendarDaysBetweenDates(DateUtil.dateFromLocalDateTime(fromLocalDateTime), DateUtil.dateFromLocalDateTime(toLocalDateTime));
        assertEquals(31, calendarDaySpan.days);
        assertEquals(3, calendarDaySpan.hours);
        assertEquals(32, calendarDaySpan.minutes);
    }

    @Test
    public void calculate20BusinessDays() {
        LocalDateTime fromLocalDateTime = LocalDateTime.of(2019, Month.JUNE, 14, 10, 57, 8);
        LocalDateTime toLocalDateTime = LocalDateTime.of(2019, Month.JULY, 15, 14, 29, 52);
        int businessDays = DateUtil.calculateBusinessDays(DateUtil.dateFromLocalDateTime(fromLocalDateTime), DateUtil.dateFromLocalDateTime(toLocalDateTime));
        // 21 business days before July 4th, so 20 business days
        assertEquals(20, businessDays);
    }

    @Test
    public void calculate0BusinessDays() {
        LocalDateTime fromLocalDateTime = LocalDateTime.of(2019, Month.SEPTEMBER, 16, 13, 8, 27);
        LocalDateTime toLocalDateTime = LocalDateTime.of(2019, Month.SEPTEMBER, 16, 23, 0, 6);
        int businessDays = DateUtil.calculateBusinessDays(DateUtil.dateFromLocalDateTime(fromLocalDateTime), DateUtil.dateFromLocalDateTime(toLocalDateTime));
        assertEquals(0, businessDays);
    }

    @Test
    public void isDateOrderCorrect_goodStartDateAndNullEndDate() throws ParseException {
        Date startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.378");
        Date endDate = null;
        assertTrue(DateUtil.isDateOrderCorrect(startDate, endDate));
    }

    @Test
    public void isDateOrderCorrect_bothDatesNull() {
        Date startDate = null;
        Date endDate = null;
        assertFalse(DateUtil.isDateOrderCorrect(startDate, endDate));
    }

    @Test
    public void isDateOrderCorrect_startBeforeEnd() throws ParseException {
        Date startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.378");
        Date endDate1 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.379");
        Date endDate2 = new Date();
        assertTrue(DateUtil.isDateOrderCorrect(startDate, endDate1));
        assertTrue(DateUtil.isDateOrderCorrect(startDate, endDate2));
    }

    @Test
    public void isDateOrderCorrect_datesEqual() throws ParseException {
        Date startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.378");
        Date endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-2018 16:30:44.378");
        assertTrue(DateUtil.isDateOrderCorrect(startDate, endDate));
    }

    @Test
    public void getLastDayOfMonthOrdinaryYear() {
        int year = 2021;
        int lastDayOfJan = spy.getLastDayOfMonth(0, year);
        int lastDayOfFeb = spy.getLastDayOfMonth(1, year);
        int lastDayOfMar = spy.getLastDayOfMonth(2, year);
        int lastDayOfApr = spy.getLastDayOfMonth(3, year);
        int lastDayOfMay = spy.getLastDayOfMonth(4, year);
        int lastDayOfJun = spy.getLastDayOfMonth(5, year);
        int lastDayOfJul = spy.getLastDayOfMonth(6, year);
        int lastDayOfAug = spy.getLastDayOfMonth(7, year);
        int lastDayOfSep = spy.getLastDayOfMonth(8, year);
        int lastDayOfOct = spy.getLastDayOfMonth(9, year);
        int lastDayOfNov = spy.getLastDayOfMonth(10, year);
        int lastDayOfDec = spy.getLastDayOfMonth(11, year);

        assertEquals(lastDayOfJan, 31);
        assertEquals(lastDayOfFeb, 28);
        assertEquals(lastDayOfMar, 31);
        assertEquals(lastDayOfApr, 30);
        assertEquals(lastDayOfMay, 31);
        assertEquals(lastDayOfJun, 30);
        assertEquals(lastDayOfJul, 31);
        assertEquals(lastDayOfAug, 31);
        assertEquals(lastDayOfSep, 30);
        assertEquals(lastDayOfOct, 31);
        assertEquals(lastDayOfNov, 30);
        assertEquals(lastDayOfDec, 31);
    }

    @Test
    public void getLastDayOfMonthLeapYear() {
        int year = 2024;
        int lastDayOfJan = spy.getLastDayOfMonth(0, year);
        int lastDayOfFeb = spy.getLastDayOfMonth(1, year);
        int lastDayOfMar = spy.getLastDayOfMonth(2, year);
        int lastDayOfApr = spy.getLastDayOfMonth(3, year);
        int lastDayOfMay = spy.getLastDayOfMonth(4, year);
        int lastDayOfJun = spy.getLastDayOfMonth(5, year);
        int lastDayOfJul = spy.getLastDayOfMonth(6, year);
        int lastDayOfAug = spy.getLastDayOfMonth(7, year);
        int lastDayOfSep = spy.getLastDayOfMonth(8, year);
        int lastDayOfOct = spy.getLastDayOfMonth(9, year);
        int lastDayOfNov = spy.getLastDayOfMonth(10, year);
        int lastDayOfDec = spy.getLastDayOfMonth(11, year);

        assertEquals(lastDayOfJan, 31);
        assertEquals(lastDayOfFeb, 29);
        assertEquals(lastDayOfMar, 31);
        assertEquals(lastDayOfApr, 30);
        assertEquals(lastDayOfMay, 31);
        assertEquals(lastDayOfJun, 30);
        assertEquals(lastDayOfJul, 31);
        assertEquals(lastDayOfAug, 31);
        assertEquals(lastDayOfSep, 30);
        assertEquals(lastDayOfOct, 31);
        assertEquals(lastDayOfNov, 30);
        assertEquals(lastDayOfDec, 31);
    }

    @Test
    public void getLastDayOfMonthPassingLocalDate() throws ParseException {
        LocalDate jan = LocalDate.of(2018, 1, 01);
        LocalDate feb = LocalDate.of(2018, 2, 01);
        LocalDate febLeapYear = LocalDate.of(2024, 2, 01);
        LocalDate mar = LocalDate.of(2018, 3, 01);
        LocalDate apr = LocalDate.of(2018, 4, 01);
        LocalDate may = LocalDate.of(2018, 5, 01);
        LocalDate jun = LocalDate.of(2018, 6, 01);
        LocalDate jul = LocalDate.of(2018, 7, 01);
        LocalDate aug = LocalDate.of(2018, 8, 01);
        LocalDate sep = LocalDate.of(2018, 9, 01);
        LocalDate oct = LocalDate.of(2018, 10, 01);
        LocalDate nov = LocalDate.of(2018, 11, 01);
        LocalDate dec = LocalDate.of(2018, 12, 01);
        LocalDate dec2 = LocalDate.of(2018, 12, 31);

        int lastDayOfJan = spy.getLastDayOfMonth(jan);
        int lastDayOfFeb = spy.getLastDayOfMonth(feb);
        int lastDayOfFebLeapYear = spy.getLastDayOfMonth(febLeapYear);
        int lastDayOfMar = spy.getLastDayOfMonth(mar);
        int lastDayOfApr = spy.getLastDayOfMonth(apr);
        int lastDayOfMay = spy.getLastDayOfMonth(may);
        int lastDayOfJun = spy.getLastDayOfMonth(jun);
        int lastDayOfJul = spy.getLastDayOfMonth(jul);
        int lastDayOfAug = spy.getLastDayOfMonth(aug);
        int lastDayOfSep = spy.getLastDayOfMonth(sep);
        int lastDayOfOct = spy.getLastDayOfMonth(oct);
        int lastDayOfNov = spy.getLastDayOfMonth(nov);
        int lastDayOfDec = spy.getLastDayOfMonth(dec);
        int lastDayOfDec2 = spy.getLastDayOfMonth(dec2);

        assertEquals(lastDayOfJan, 31);
        assertEquals(lastDayOfFeb, 28);
        assertEquals(lastDayOfFebLeapYear, 29);
        assertEquals(lastDayOfMar, 31);
        assertEquals(lastDayOfApr, 30);
        assertEquals(lastDayOfMay, 31);
        assertEquals(lastDayOfJun, 30);
        assertEquals(lastDayOfJul, 31);
        assertEquals(lastDayOfAug, 31);
        assertEquals(lastDayOfSep, 30);
        assertEquals(lastDayOfOct, 31);
        assertEquals(lastDayOfNov, 30);
        assertEquals(lastDayOfDec, 31);
        assertEquals(lastDayOfDec2, 31);
    }

    @Test
    public void leapYear() {
        int[] years = {2020, 2021, 2022, 2023, 2024, 2025, 2026, 2027, 2028, 2029, 2030, 2031, 2032, 2033,
                2034, 2035, 2036, 2037, 2038, 2039, 2040, 2041, 2042, 2043, 2044, 2045, 2046, 2047, 2048, 2049, 2050,
                2051, 2052, 2053, 2054, 2055, 2056, 2057, 2058, 2059, 2060, 2061, 2062, 2063, 2064, 2065, 2066, 2067,
                2068, 2069, 2070, 2071, 2072, 2073, 2074, 2075, 2076, 2077, 2078, 2079, 2080};

        List<Integer> expectedLeapYears = new ArrayList<>();
        expectedLeapYears.add(2020);
        expectedLeapYears.add(2024);
        expectedLeapYears.add(2028);
        expectedLeapYears.add(2032);
        expectedLeapYears.add(2036);
        expectedLeapYears.add(2040);
        expectedLeapYears.add(2044);
        expectedLeapYears.add(2048);
        expectedLeapYears.add(2052);
        expectedLeapYears.add(2056);
        expectedLeapYears.add(2060);
        expectedLeapYears.add(2064);
        expectedLeapYears.add(2068);
        expectedLeapYears.add(2072);
        expectedLeapYears.add(2076);
        expectedLeapYears.add(2080);

        List<Integer> leapYears = new ArrayList<>();

        for (int i = 0; i < years.length; i++) {
            if (DateUtil.isLeapYear(years[i])) {
                leapYears.add(years[i]);
            }
        }
        assertEquals(leapYears, expectedLeapYears);
    }

    @Test
    public void getFiscalYearTest() throws ParseException {
        LocalDate date1 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2018-09-30 00:00:00"));
        LocalDate date2 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2018-09-30 16:30:00"));
        LocalDate date3 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2018-10-01 00:00:00"));
        LocalDate date4 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2018-10-01 15:00:00"));
        LocalDate date5 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2019-01-01 23:59:59"));
        LocalDate date6 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2024-06-01 23:59:59"));
        LocalDate date7 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2100-10-01 00:00:00"));
        LocalDate date8 = DateUtil.localDateFromDate(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("Sep-30-3000 23:59:59.999"));

        assertEquals(DateUtil.getFiscalYear(date1), 2018);
        assertEquals(DateUtil.getFiscalYear(date2), 2018);
        assertEquals(DateUtil.getFiscalYear(date3), 2019);
        assertEquals(DateUtil.getFiscalYear(date4), 2019);
        assertEquals(DateUtil.getFiscalYear(date5), 2019);
        assertEquals(DateUtil.getFiscalYear(date6), 2024);
        assertEquals(DateUtil.getFiscalYear(date7), 2101);
        assertEquals(DateUtil.getFiscalYear(date8), 3000);
    }

    @Test
    public void getLastDayOfFiscalYearTest() throws ParseException {
        LocalDate date1 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2018-09-30 00:00:00"));
        LocalDate date2 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2018-09-30 16:30:00"));
        LocalDate date3 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2018-10-01 00:00:00"));
        LocalDate date4 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2018-10-01 15:00:00"));
        LocalDate date5 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2019-01-01 23:59:59"));
        LocalDate date6 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2024-06-01 23:59:59"));
        LocalDate date7 = DateUtil.localDateFromDate(EDateTimeFormat.FRIENDLY.parse("2100-10-01 00:00:00"));
        LocalDate date8 = DateUtil.localDateFromDate(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("Sep-30-3000 23:59:59.999"));

        LocalDate expectedLastDayOfFy1 = LocalDate.of(2018, 9, 30);
        LocalDate expectedLastDayOfFy2 = LocalDate.of(2018, 9, 30);
        LocalDate expectedLastDayOfFy3 = LocalDate.of(2019, 9, 30);
        LocalDate expectedLastDayOfFy4 = LocalDate.of(2019, 9, 30);
        LocalDate expectedLastDayOfFy5 = LocalDate.of(2019, 9, 30);
        LocalDate expectedLastDayOfFy6 = LocalDate.of(2024, 9, 30);
        LocalDate expectedLastDayOfFy7 = LocalDate.of(2101, 9, 30);
        LocalDate expectedLastDayOfFy8 = LocalDate.of(3000, 9, 30);

        assertEquals(DateUtil.getLastDayOfFiscalYear(date1), expectedLastDayOfFy1);
        assertEquals(DateUtil.getLastDayOfFiscalYear(date2), expectedLastDayOfFy2);
        assertEquals(DateUtil.getLastDayOfFiscalYear(date3), expectedLastDayOfFy3);
        assertEquals(DateUtil.getLastDayOfFiscalYear(date4), expectedLastDayOfFy4);
        assertEquals(DateUtil.getLastDayOfFiscalYear(date5), expectedLastDayOfFy5);
        assertEquals(DateUtil.getLastDayOfFiscalYear(date6), expectedLastDayOfFy6);
        assertEquals(DateUtil.getLastDayOfFiscalYear(date7), expectedLastDayOfFy7);
        assertEquals(DateUtil.getLastDayOfFiscalYear(date8), expectedLastDayOfFy8);
    }

    @Test
    public void truncateTodayTest() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date todayFromCalendar = calendar.getTime();

        Date todayFromUtil = DateUtil.dateFromLocalDate(DateUtil.truncateToday());

        System.out.println("truncatedTodayFromCalendar... " + todayFromCalendar);
        System.out.println("truncatedTodayFromDateUtil... " + todayFromUtil);
        assertEquals(todayFromCalendar, todayFromUtil);
    }

    @Test
    public void dateIsLessThanNNDaysFromTodayTest() {
        LocalDate todayLocal = DateUtil.truncateToday();
        Date today = DateUtil.dateFromLocalDate(todayLocal);
        Date oneYearAgo = DateUtil.dateFromLocalDate(todayLocal.minusYears(1));
        Date yesterday = DateUtil.dateFromLocalDate(todayLocal.minusDays(1));
        Date fiveDaysFromNow = DateUtil.dateFromLocalDate(todayLocal.plusDays(5));
        Date sixDaysFromNow = DateUtil.dateFromLocalDate(todayLocal.plusDays(6));
        Date notQuiteSixDaysFromNow = new Date(sixDaysFromNow.getTime() - 3600001); //  one hour and 1 millisecond before 6 days from now
        Date sevenDaysFromNow = DateUtil.dateFromLocalDate(todayLocal.plusDays(7));
        Date oneYearFromNow = DateUtil.dateFromLocalDate(todayLocal.plusYears(1));

        int sixDayThreshold = 6;

        assertTrue(DateUtil.dateIsLessThanNNDaysFromToday(oneYearAgo, sixDayThreshold));
        assertTrue(DateUtil.dateIsLessThanNNDaysFromToday(yesterday, sixDayThreshold));
        assertTrue(DateUtil.dateIsLessThanNNDaysFromToday(today, sixDayThreshold));
        assertTrue(DateUtil.dateIsLessThanNNDaysFromToday(fiveDaysFromNow, sixDayThreshold));
        assertTrue(DateUtil.dateIsLessThanNNDaysFromToday(notQuiteSixDaysFromNow, sixDayThreshold));

//        assertTrue(DateUtil.dateIsLessThanNNDaysFromToday(sixDaysFromNow, sixDayThreshold));
        assertFalse(DateUtil.dateIsLessThanNNDaysFromToday(sevenDaysFromNow, sixDayThreshold));
        assertFalse(DateUtil.dateIsLessThanNNDaysFromToday(oneYearFromNow, sixDayThreshold));
    }

    @Test
    public void getCurrentMillisTest() {
        long nowMillis = new Date().getTime();
        long dateUtilCurrentMillis = spy.getCurrentMillis();
        // Account for slight variation between the two, in case of slow processing
        // Usually should be identical though
        assertTrue((dateUtilCurrentMillis - nowMillis) <= 5);
        System.out.println("Current millis...................... " + nowMillis);
        System.out.println("DateUtil.getCurrentMillis returns... " + dateUtilCurrentMillis);
    }

    @Test
    public void dateFromDateAndTimeTest() throws ParseException {
        Date date1 = EDateTimeFormat.FRIENDLY.parse("2021-01-11 00:00:00");
        Date date2 = EDateTimeFormat.FRIENDLY.parse("2021-12-31 13:30:00");

        String timeString1 = "00:00:00";
        String timeString2 = "10:15:30";
        String timeString3 = "23:15:30";

        Date expectedDate_date1TimeString1 = EDateTimeFormat.FRIENDLY.parse("2021-01-11 00:00:00");
        Date expectedDate_date1TimeString2 = EDateTimeFormat.FRIENDLY.parse("2021-01-11 10:15:30");
        Date expectedDate_date1TimeString3 = EDateTimeFormat.FRIENDLY.parse("2021-01-11 23:15:30");

        Date expectedDate_date2TimeString1 = EDateTimeFormat.FRIENDLY.parse("2021-12-31 00:00:00");
        Date expectedDate_date2TimeString2 = EDateTimeFormat.FRIENDLY.parse("2021-12-31 10:15:30");
        Date expectedDate_date2TimeString3 = EDateTimeFormat.FRIENDLY.parse("2021-12-31 23:15:30");

        assertEquals(expectedDate_date1TimeString1, DateUtil.dateFromDateAndTime(date1, timeString1));
        assertEquals(expectedDate_date1TimeString2, DateUtil.dateFromDateAndTime(date1, timeString2));
        assertEquals(expectedDate_date1TimeString3, DateUtil.dateFromDateAndTime(date1, timeString3));

        assertEquals(expectedDate_date2TimeString1, DateUtil.dateFromDateAndTime(date2, timeString1));
        assertEquals(expectedDate_date2TimeString2, DateUtil.dateFromDateAndTime(date2, timeString2));
        assertEquals(expectedDate_date2TimeString3, DateUtil.dateFromDateAndTime(date2, timeString3));
    }

    @Test
    public void julianDateTest() {

        Calendar cal = Calendar.getInstance();
        cal.set(2021,02,31);
        DateUtil dateUtil = new DateUtil();
        String val = dateUtil.getJulianDay(cal.getTime());
        assertEquals("090",val);
    }

}
