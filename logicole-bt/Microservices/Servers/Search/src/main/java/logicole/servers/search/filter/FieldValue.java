package logicole.servers.search.filter;

public class FieldValue {
    private final String field;
    private final String value;

    public FieldValue(String field, String value) {
        this.field = field;
        this.value = value;
    }

    public String getField() {
        return field;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder(100);
        if (this.field != null && this.field.isEmpty() == false) {
            builder.append(this.field);
            builder.append(":");
        }
        builder.append(value);
        return builder.toString();

    }

}
