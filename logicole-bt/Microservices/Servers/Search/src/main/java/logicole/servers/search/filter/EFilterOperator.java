package logicole.servers.search.filter;

public enum EFilterOperator {
    SINGLE_CHAR("?"),
    MULTI_CHAR("*"),
    FUZZ("~"),
    BOOST("^"),
    RANGE(" TO ");

    public final String operatorString;

    EFilterOperator(String operatorString) {
        this.operatorString = operatorString;
    }
}
