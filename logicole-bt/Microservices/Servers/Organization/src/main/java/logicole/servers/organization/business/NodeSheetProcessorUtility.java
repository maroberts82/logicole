package logicole.servers.organization.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.util.string.StringUtil;

import java.util.Date;
import java.util.regex.Pattern;

public abstract class NodeSheetProcessorUtility {

    private NodeSheetProcessorUtility() {
    }

    public static String getStringValue(Object val) {
        return getStringValue(val, null);
    }

    public static String getStringValue(Object val, String defaultVal) {
        String result;
        if ((val instanceof String) && (!StringUtil.isEmptyOrNull(val.toString()))) {
            result = (String) val;
        } else {
            result = (val).toString();
            if (result.contains(".")) {
                result = result.split(Pattern.quote("."))[0];
            }
        }

        if (result != null){
            result = result.trim();
        }

        if (StringUtil.isEmptyOrNull(result)) {
            result = defaultVal;
        }

        return result;
    }

    public static Date getDateValue(Object val) {
        return getDateValue(val, null);
    }

    public static Date getDateValue(Object val, Date defaultVal) {
        Date result = defaultVal;
        if ((val instanceof Date) && (!StringUtil.isEmptyOrNull(val.toString()))) {
            result = (Date) val;
        }
        return result;
    }

    public static Integer getIntegerValue(Object val) {
        return getIntegerValue(val, null);
    }

    public static Integer getIntegerValue(Object val, Integer defaultVal) {
        Integer result = defaultVal;
        if ((val instanceof Integer) && (!StringUtil.isEmptyOrNull(val.toString()))) {
            result = (Integer) val;
        }
        return result;
    }

    public static Double getDoubleValue(Object val) {
        return getDoubleValue(val, null);
    }

    public static Double getDoubleValue(Object val, Double defaultVal) {
        Double result = defaultVal;
        if ((val != null) && (!StringUtil.isEmptyOrNull(val.toString()))) {
            if (val instanceof Double) {
                result = (Double) val;
            } else if (val instanceof MonetaryValue) {
                MonetaryValue mv = (MonetaryValue) val;
                result = mv.getDoubleVal();
            }
        }
        return result;
    }
}

