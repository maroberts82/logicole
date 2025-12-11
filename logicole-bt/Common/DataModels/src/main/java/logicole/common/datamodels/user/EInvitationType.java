package logicole.common.datamodels.user;

public enum EInvitationType {
    SINGLE("SINGLE"),
    GROUP("GROUP");

    public final String displayText;

    EInvitationType(String displayText) {
        this.displayText = displayText;
    }

}
