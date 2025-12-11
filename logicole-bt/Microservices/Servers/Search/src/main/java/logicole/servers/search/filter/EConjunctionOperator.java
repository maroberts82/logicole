package logicole.servers.search.filter;

public enum EConjunctionOperator {
    AND("AND"),
    OR("OR"),
    NOT("NOT"),
    REQUIRED("+"),
    PROHIBIT("-");

    public final String operatorString;

    EConjunctionOperator(String operatorString) {
        this.operatorString = operatorString;
    }
}
