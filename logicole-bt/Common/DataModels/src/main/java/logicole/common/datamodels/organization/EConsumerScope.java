package logicole.common.datamodels.organization;

public enum EConsumerScope {
    AT_NODE("AtNode"),
    BELOW_NODE("BelowNode");

    public final String displayText;

    EConsumerScope(String displayText) {
        this.displayText = displayText;
    }

}
