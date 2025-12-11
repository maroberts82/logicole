package logicole.common.datamodels.user;

public class LoginCredential {

    private final String jsonWebToken;
    private final CurrentUser currentUser;

    public LoginCredential(final CurrentUser currentUser, final String jsonWebToken) {
        this.currentUser = currentUser;
        this.jsonWebToken = jsonWebToken;
    }

    public String getJsonWebToken() {
        return jsonWebToken;
    }

    public CurrentUser getCurrentUser() {
        return currentUser;
    }
}
