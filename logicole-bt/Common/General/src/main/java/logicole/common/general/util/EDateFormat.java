package logicole.common.general.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public enum EDateFormat {
    MDY("MM/dd/yyyy"),
    DMY("dd/MM/yyyy"),
    DMLSS("MM/dd/yyyy"),
    FRIENDLY("yyyy-MM-dd"),
    RPIM("yyyy-MM-dd"),
    EDI_860("yyyy/MM/dd"),
    X12_2DIGIT("yy"),
    X12_6DIGIT("yyMMdd"),
    X12_8DIGIT("yyyyMMdd"),
    MMYY_FORMAT("MMyy"),
    MMDDYY_FORMAT("MMddyy"),
    YYDDD_FORMAT("yyDDD"),
    STRING_FORMAT("MMMM d, yyyy"),
    MMMDDYYY_FORMAT("MMM dd yyyy"),
    //added time component here for HibccBarcodeParser.java
    YYMMDDHH_FORMAT("yyMMddHH"),
    YYDDDHH_FORMAT("yydddHH"),
    MAXIMO("yyyy-MMM-dd");

    public final String formatString;

    private final ThreadLocal<SimpleDateFormat> formatter;
    private String nullFormatValue;

    EDateFormat(String format) {
        this(format, null);
    }

    EDateFormat(final String format, final String nullFormatValue) {
        formatString = format;
        formatter = ThreadLocal.withInitial(() -> new SimpleDateFormat(format));
        this.nullFormatValue = nullFormatValue;
    }

    public String format(final Date date) {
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
