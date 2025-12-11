package logicole.common.general.util;

import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;

public final class NumberUtil {
   
    public static boolean canParseInteger(String value) {
        boolean canParse = true;
        try {
            int val = Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            canParse = false;
        }
        return canParse;
    }

    public static Integer tryParseInteger(String value, Integer defaultValue) {
        Integer parsedInt = defaultValue;
        try {
            parsedInt = Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            parsedInt = defaultValue;
        }
        return parsedInt;
    }

    public static boolean canParseDouble(String value) {
        boolean canParse = true;
        try {
            double val = Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            canParse = false;
        }
        return canParse;
    }
    
    public static boolean canParseFloat(String value) {
        boolean canParse = true;
        try { 
            float val = Float.parseFloat(value);
        } catch (NumberFormatException ex) {
            canParse = false;
        }
        return canParse;
    }

    public static String formatFloatToCurrency(Float number) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance();
        return formatter.format(number);
    }

    public static String getFormattedDecimal(Number value, String format) {
        DecimalFormat decimalFormat = new DecimalFormat(format);
        String formattedValue = "";
        if (value != null) {
            formattedValue = decimalFormat.format(value);
        }
        return formattedValue;
    }

    public static boolean validateMinMax(Double value, double min, double max) {
        if (value == null) return false;
        if (value.isNaN()) return false;

        double doubleValue = value.doubleValue();
        return ((doubleValue >= min) && (doubleValue <= max));
    }

    public static boolean validateMinMax(BigDecimal value, BigDecimal min, BigDecimal max) {
        if (value == null) return false;


        return ((value.compareTo(min) != -1) && (value.compareTo(max) != 1));
    }

    // Check if number of digits after the decimal point is less than or equal to a specified number
    public static boolean validatePrecision(Double value, int precision) {
        return (BigDecimal.valueOf(value).scale() <= precision);
    }

    public static boolean validatePrecision(BigDecimal value, int precision) {
        return (value.scale() <= precision);
    }

    public static boolean safeEquals(Integer val1, Integer val2) {
        boolean value = false;
        if (val1 != null && val2 != null &&
                NumberUtils.compare(val1, val2) == 0) {
            value = true;
        }
        return value;
    }
}
