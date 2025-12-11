package logicole.common.datamodels.user;

public class LoginGroupInvitationCredential {

    private final String jsonWebToken;
    private final UserProfile userProfile;

    public LoginGroupInvitationCredential(final UserProfile userProfile, final String jsonWebToken) {
        this.userProfile = userProfile;
        this.jsonWebToken = jsonWebToken;
    }

    public String getJsonWebToken() {
        return jsonWebToken;
    }

    public UserProfile getUserProfile() {
        return userProfile;
    }
}
