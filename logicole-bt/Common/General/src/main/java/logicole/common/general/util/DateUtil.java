package logicole.common.general.util;

import logicole.common.general.util.string.StringUtil;
import logicole.common.general.util.time.MoreDates;
import org.apache.commons.lang3.ObjectUtils;

import javax.enterprise.context.ApplicationScoped;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class DateUtil {
    // This variable is set as a protected class-level variable to facilitate unit testing
    protected ZoneId defaultZoneIdForMonthsBetween = ZoneId.systemDefault();

    public static long getMillis(Date unlockedDate) {
        long millis = 0;

        if (null != unlockedDate) {
            millis = unlockedDate.getTime();
        }

        return millis;
    }

    public static Date copyDate(Date another) {
        if (another == null) {
            return null;
        }

        return new Date(another.getTime());
    }

    public static Date convertStrToDate(String dateStr) throws ParseException {
        return EDateFormat.MDY.parse(dateStr);
    }

    public static Date convertStrToDateDdmmyyyy(String dateStr) throws ParseException {
        return EDateFormat.DMY.parse(dateStr);
    }

    public static Date convertStrToDateyyyyMMdd(String dateStr) throws ParseException {
        return EDateFormat.X12_8DIGIT.parse(dateStr);
    }

    public static Date convertStrToDateTimeWithMilliseconds(String dateStr) throws ParseException {
        return EDateTimeFormat.FRIENDLY_WITH_MILLISECONDS.parse(dateStr);
    }

    public static boolean isValidLocalDate(String dateStr, String dateFormat) {
        if (StringUtil.isEmptyOrNull(dateStr) || StringUtil.isEmptyOrNull(dateFormat)) {
            return false;
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat);
            LocalDate.parse(dateStr, formatter);
        } catch (DateTimeParseException e) {
            return false;
        }
        return true;
    }

    public static boolean isValidLocalDateTime(String dateStr, String dateFormat) {
        if (StringUtil.isEmptyOrNull(dateStr) || StringUtil.isEmptyOrNull(dateFormat)) {
            return false;
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat);
            LocalDateTime.parse(dateStr, formatter);
        } catch (DateTimeParseException e) {
            return false;
        }
        return true;
    }

    public static String formatDateForTsv(Date date) {
        // CODE REVIEW NOTE: THIS METHOD FORMATS A DATE FOR A TAB-SEPARATED-VALUE (*.TSV) FILE,
        // INTENDED FOR VIEWING IN EXCEL.
        // THE DATE FORMAT IS INTENTIONALLY NOT USING DateAndTime.DEFAULT.

        return EDateTimeFormat.TSV.format(date);
    }

    public static String getFriendlyDateString(Date date) {
        return EDateFormat.FRIENDLY.format(date);
    }

    public static String getFriendlyDateTimeString(Date date) {
        return EDateTimeFormat.FRIENDLY.format(date);
    }

    public static String getTsvDateTimeString(Date date) {
        return EDateTimeFormat.TSV.format(date);
    }

    public static String getPlwsDateTimeString(Date date) { return EDateTimeFormat.PLWS.format(date); }

    public static Date getMinValue() {
        return new Date(0L);
    }

    public static boolean safeDateEquals(Date date1, Date date2) {
        return Objects.equals(date1, date2);
    }

    public static int safeDateCompare(Date date1, Date date2) {
        return ObjectUtils.compare(date1, date2);
    }

    public Timestamp getCurrentUTCTimestamp() {
        ZonedDateTime utc = ZonedDateTime.now(ZoneOffset.UTC);
        Date date = Date.from(utc.toInstant());
        return new Timestamp(date.getTime());
    }

    public Date getCurrentUTCDate() {
        ZonedDateTime utc = ZonedDateTime.now(ZoneOffset.UTC);
        return Date.from(utc.toInstant());
    }

    /*
    dateVar: Date to be manipulated
    calendarType: Calendar.YEAR, Calendar.MONTH, Calendar.DATE, Calendar.HOUR, Calendar.MINUTE, Calendar.SECOND
    i: amount to add or subtract from the date
     */
    public Date manipulateDate(Date dateVar, int calendarType, int i) {
        Calendar c = Calendar.getInstance();
        c.setTime(dateVar);
        c.add(calendarType, i);
        return c.getTime();
    }

    public Date manipulateDate(int calendarType, int i) {
        Calendar c = Calendar.getInstance();
        c.add(calendarType, i);
        return c.getTime();
    }

    public long getSecondsSince(Date checkDate){
        Date today = new Date();
        long days = today.getTime() - checkDate.getTime();

        return TimeUnit.SECONDS.convert(days, TimeUnit.MILLISECONDS);
    }

    public long getDaysSince(Date checkDate) {
        Date today = new Date();
        long days = today.getTime() - checkDate.getTime();

        return TimeUnit.DAYS.convert(days, TimeUnit.MILLISECONDS);
    }

    public boolean isDateInPast(Date expirationDate) {
        return expirationDate.before(getCurrentUTCDate());
    }

    public Date addMonths(Date startingDate, int numberOfMonths) {
        return manipulateDate(startingDate, Calendar.MONTH, numberOfMonths);
    }

    public Date addMonths(int numberOfMonths) {
        return addMonths(new Date(), numberOfMonths);
    }

    public Date subtractMonths(Date startingDate, int numberOfMonths) {
        return manipulateDate(startingDate, Calendar.MONTH, -(numberOfMonths));
    }

    public Date subtractMonths(int numberOfMonths) {
        return subtractMonths(new Date(), numberOfMonths);
    }

    public int getMonthsBetween(Date startingDate, Date endingDate) {
        return getChronoUnitBetween(startingDate, endingDate, ChronoUnit.MONTHS);
    }

    public int getMonthsSince(Date checkDate) {
        return getMonthsBetween(checkDate, new Date());
    }

    public Date addYears(Date startingDate, int numberOfYears) {
        return manipulateDate(startingDate, Calendar.YEAR, numberOfYears);
    }

    public Date addYears(int numberOfYears) {
        return addYears(new Date(), numberOfYears);
    }

    public Date subtractYears(Date startingDate, int numberOfYears) {
        return manipulateDate(startingDate, Calendar.YEAR, -(numberOfYears));
    }

    public Date subtractYears(int numberOfYears) {
        return subtractYears(new Date(), numberOfYears);
    }

    public int getYearsBetween(Date startingDate, Date endingDate) {
        return getChronoUnitBetween(startingDate, endingDate, ChronoUnit.YEARS);
    }

    public Date addDaysOfYear(int days) {
        return manipulateDate(Calendar.DAY_OF_YEAR, days);
    }

    public static int getLastDayOfMonth(int month, int fullYear) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, fullYear);
        cal.set(Calendar.MONTH, month);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    public static int getLastDayOfMonth(LocalDate localDate) {
        int month = localDate.getMonthValue() - 1;  //shift months to 0 to 11 scale
        int year = localDate.getYear();
        return getLastDayOfMonth(month, year);
    }

    public static LocalDate localDateFromDate(Date date) {
        return Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static LocalDateTime localDateTimeFromDate(Date date) {
        return Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    public static Date dateFromLocalDate(LocalDate localDate) {
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public static Date dateFromLocalDateTime(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static Date startOfDay(Date date) {
        LocalDateTime localDateTime = dateToLocalDateTime(date);
        LocalDateTime startOfDay = localDateTime.with(LocalTime.MIN);
        return dateFromLocalDateTime(startOfDay);
    }

    public static Date endOfDay(Date date) {
        LocalDateTime localDateTime = dateToLocalDateTime(date);
        LocalDateTime endOfDay = localDateTime.with(LocalTime.MAX);
        return dateFromLocalDateTime(endOfDay);
    }

    private static LocalDateTime dateToLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    public static CalendarDaySpan calculateCalendarDaysBetweenDates(Date from, Date to) {
        Instant fromInstant = Instant.ofEpochMilli(from.getTime());
        Instant toInstant = Instant.ofEpochMilli(to.getTime());
        Duration duration = Duration.between(fromInstant, toInstant);
        return new CalendarDaySpan(duration);
    }

    public static int calculateBusinessDays(Date from, Date to) {
        return MoreDates.totalBusinessDaysBetween(from, to);
    }

    public static boolean isDateOrderCorrect(Date startDate, Date endDate) {
        boolean retVal = false;
        if (startDate != null && endDate == null) {
            retVal = true;
        } else if (startDate != null) {
            long startMillis = startDate.getTime();
            long endMillis = endDate.getTime();
            if (startMillis <= endMillis) {
                retVal = true;
            }
        }
        return retVal;
    }

    public static boolean isLeapYear(int year) {
        boolean retVal = false;
        if ((year % 400 == 0) || ((year % 4 == 0) && (year % 100 != 0))) {
            retVal = true;
        }
        return retVal;
    }

    public static int getFiscalYear(LocalDate date) {
        final int monthOfSeptember = 9;
        if (date.getMonthValue() <= monthOfSeptember) {
            return date.getYear();
        } else {
            return date.getYear() + 1;
        }
    }

    public static LocalDate getLastDayOfFiscalYear(LocalDate date) {
        final int monthOfSeptember = 9;
        final int lastDayOfSeptember = 30;
        return LocalDate.of(getFiscalYear(date), monthOfSeptember, lastDayOfSeptember);
    }

    public static LocalDate truncateToday() {
        return LocalDateTime.now().atZone(ZoneId.systemDefault()).truncatedTo(ChronoUnit.DAYS).toLocalDate();
    }

    public static boolean dateIsLessThanNNDaysFromToday(Date date, int numberOfDays) {
        boolean retVal = false;
        Date today = DateUtil.dateFromLocalDate(DateUtil.truncateToday());
        int daysBetween = (int) DateUtil.calculateCalendarDaysBetweenDates(today, date).days;
        if (daysBetween < numberOfDays) {
            retVal = true;
        }
        return retVal;
    }

    public int getChronoUnitBetween(Date startingDate, Date endingDate, ChronoUnit chronoUnit) {
        LocalDateTime startingDateTime = startingDate.toInstant().atZone(defaultZoneIdForMonthsBetween).toLocalDateTime();
        LocalDateTime endingDateTime = endingDate.toInstant().atZone(defaultZoneIdForMonthsBetween).toLocalDateTime();
        long chronoUnitBetween = startingDateTime.until(endingDateTime, chronoUnit);
        return (int) chronoUnitBetween;
    }

    public int getDaysBetween(Date startingDate, Date endingDate) {
        return getChronoUnitBetween(startingDate, endingDate, ChronoUnit.DAYS);
    }

    public Date removeTime(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    public static int getCurrentFiscalYear() {
        return DateUtil.getFiscalYear(DateUtil.truncateToday());
    }

    public static long getCurrentMillis() {
        return DateUtil.getMillis(new Date());
    }

    public static boolean isSameMonthAndYear(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return false;
        }
        LocalDate localDate1 = localDateFromDate(date1);
        LocalDate localDate2 = localDateFromDate(date2);
        return Objects.equals(localDate1.getYear(), localDate2.getYear()) && Objects.equals(localDate1.getMonth(), localDate2.getMonth());
    }

    public static Date dateFromDateAndTime(Date date, String time) {
        LocalTime localTime = LocalTime.parse(time);
        LocalDateTime localDateTime = LocalDateTime.of(localDateFromDate(date), localTime);
        return DateUtil.dateFromLocalDateTime(localDateTime);
    }

    public String getJulianDay() {
        return getJulianDay(new Date());
    }

    public String getJulianDay(Date date) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("D");
        String strJulian = simpleDateFormat.format(date);
        return ("000" + strJulian).substring(strJulian.length());
    }

    public Date setDate(Date date, int calendarElement, int value) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(calendarElement, value);
        return cal.getTime();
    }

    public String getDateTimeStampForFilename() {
        DateFormat df = new SimpleDateFormat("yyyyMMdd");
        return df.format(new Date());
    }
}
