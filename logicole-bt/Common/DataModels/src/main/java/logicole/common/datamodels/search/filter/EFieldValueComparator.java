package logicole.common.datamodels.search.filter;

public enum EFieldValueComparator {
    GREATER_THAN("gt"),
    GREATER_THAN_EQUALS("gte"),
    LESS_THAN("lt"),
    LESS_THAN_EQUALS("lte");

    public final String comparatorString;

    private EFieldValueComparator(String comparatorString) {
        this.comparatorString = comparatorString;
    }

    @Override
    public String toString() {
        return this.comparatorString;
    }

}
