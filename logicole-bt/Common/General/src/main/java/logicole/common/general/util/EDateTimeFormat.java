package logicole.common.general.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public enum EDateTimeFormat {
    TECH("yyyy-MM-dd'T'HH:mm:ss.SSSX"),
    DATE_TIME_PATTERN_DDMMMYYY_WITH_MILLISECONDS("ddMMMyyyy-HH.mm.ss.SSS"),
    DATE_TIME_PATTERN_YYYYMMYDD_HHMMSS("yyyyMMdd_HHmmss"),
    TSV("MM/dd/yyyy HH:mm:ss", ""),

    DMLSS("yyyy-MM-dd'T'HH:mm:ss"),
    FRIENDLY("yyyy-MM-dd HH:mm:ss"),
    STRING_FORMAT("MMM-dd-yyyy HH:mm:ss"),
    STRING_FORMAT_WITH_MILLISECONDS("MMM-dd-yyyy HH:mm:ss.SSS"),
    FRIENDLY_WITH_MILLISECONDS("yyyy-MM-dd HH:mm:ss.SSS"),
    YYYYMMMDDHHMMSS_FORMAT("yyyy-MMM-dd HH:mm:ss"),
    MAXIMO("yyyy-MMM-dd HH:mm"),
    PLWS("MM/dd/yyyy HH:mm:ss a");

    public final String formatString;
    private final ThreadLocal<SimpleDateFormat> formatter;
    private String nullFormatValue;

    EDateTimeFormat(String format){
        this(format, null);
    }

    EDateTimeFormat(final String format, final String nullFormatValue){
        formatString = format;
        formatter = ThreadLocal.withInitial(() -> new SimpleDateFormat(format));
        this.nullFormatValue = nullFormatValue;
    }

    public String format(final Date date){
        if (date == null) return nullFormatValue;
        return formatter.get().format(date);
    }

    public String format(final Date date, String nullFormatValue){
        if (date == null) return nullFormatValue;
        return formatter.get().format(date);
    }


    public Date parse(final String string) throws ParseException {
        return formatter.get().parse(string);
    }

    public Date parse(final String string, Date defaultDate) {
        try {
            return parse(string);
        } catch (ParseException e) {
            return defaultDate;
        }
    }

}
