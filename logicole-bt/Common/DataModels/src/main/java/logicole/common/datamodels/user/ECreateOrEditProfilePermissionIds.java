package logicole.common.datamodels.user;

public enum ECreateOrEditProfilePermissionIds {

    MANAGE_USER_PROFILES("57800a1e768bbb531eecd243"),
    CREATE_USER_REQUESTS("5d8e22e76dbc5c44ac073958");

    public final String displayText;

    ECreateOrEditProfilePermissionIds(String displayText) {
        this.displayText = displayText;
    }
}
