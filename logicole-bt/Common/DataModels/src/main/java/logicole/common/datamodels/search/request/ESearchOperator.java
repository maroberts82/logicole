package logicole.common.datamodels.search.request;

import logicole.common.general.util.string.StringUtil;

public enum ESearchOperator {
    AND("and"),
    OR("or");

    public String operatorString;


    ESearchOperator(String operatorString) {
        this.operatorString = operatorString;
    }

    public static ESearchOperator getValue(String operatorString) {
        return ESearchOperator.valueOf(StringUtil.safeToUppercase(operatorString));
    }
}
