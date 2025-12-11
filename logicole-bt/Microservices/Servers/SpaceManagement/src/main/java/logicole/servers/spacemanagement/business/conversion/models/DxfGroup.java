package logicole.servers.spacemanagement.business.conversion.models;

public class DxfGroup {
    public Integer code;
    public Object value;

    public String toString() {
        return "{ Code: " + code + ", Value: " + value + "}";
    }

    public boolean isGroup(Integer code, String strValue) {
        return ((this.code.equals(code)) && (this.value.toString().equalsIgnoreCase(strValue)));
    }

    public boolean valueMatches(String strValue) {
        return ((this.value.getClass().getName().equalsIgnoreCase(value.getClass().getName())) && (this.value.toString().equalsIgnoreCase(strValue)));
    }

    public boolean valueMatches(Integer intValue) {
        return ((this.value.getClass().getName().equalsIgnoreCase(value.getClass().getName())) && (((Integer)this.value).equals(intValue)));
    }

    public static Object parseValue(Integer code, String value) {
        value = value.trim();
        if (code <= 9) return value;
        if (code >= 10 && code <= 59) return Double.parseDouble(value);
        if (code >= 60 && code <= 99) return Integer.parseInt(value);
        if (code >= 100 && code <= 109) return value;
        if (code >= 110 && code <= 149) return Double.parseDouble(value);
        if (code >= 160 && code <= 179) return Integer.parseInt(value);
        if (code >= 210 && code <= 239) return Double.parseDouble(value);
        if (code >= 270 && code <= 289) return Integer.parseInt(value);
        if (code >= 290 && code <= 299) return Integer.parseInt(value);
        if (code >= 300 && code <= 369) return value;
        if (code >= 370 && code <= 389) return Integer.parseInt(value);
        if (code >= 390 && code <= 399) return value;
        if (code >= 400 && code <= 409) return Integer.parseInt(value);
        if (code >= 410 && code <= 419) return value;
        if (code >= 420 && code <= 429) return Integer.parseInt(value);
        if (code >= 430 && code <= 439) return value;
        if (code >= 440 && code <= 459) return Integer.parseInt(value);
        if (code >= 460 && code <= 469) return Double.parseDouble(value);
        if (code >= 470 && code <= 481) return value;
        if (code == 999) return value;
        if (code >= 1000 && code <= 1009) return value;
        if (code >= 1010 && code <= 1059) return Double.parseDouble(value);
        if (code >= 1060 && code <= 1071) return Integer.parseInt(value);

        return value;
    }

    public static Boolean parseBoolean(String value) {
        return (value.trim().equalsIgnoreCase("0"));
    }

    public Boolean getBooleanValue() {
        return (this.value.toString().trim().equalsIgnoreCase("0"));
    }
}
