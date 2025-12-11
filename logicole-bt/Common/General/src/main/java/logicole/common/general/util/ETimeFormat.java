package logicole.common.general.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public enum ETimeFormat {
    TECH("HH:mm:ss.SSSX"),
    X12_4DIGIT("HHmm"),
    FRIENDLY("HH:mm:ss");

    public final String formatString;
    private final ThreadLocal<SimpleDateFormat> formatter;
    public final String nullFormatValue;

    ETimeFormat(String format){
        this(format, null);
    }

    ETimeFormat(final String format, final String nullFormatValue){
        formatString = format;
        formatter = ThreadLocal.withInitial(() -> new SimpleDateFormat(format));
        this.nullFormatValue = nullFormatValue;
    }

    public String format(final Date date){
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
