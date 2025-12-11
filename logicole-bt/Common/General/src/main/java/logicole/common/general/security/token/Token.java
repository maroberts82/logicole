package logicole.common.general.security.token;

import java.util.Date;

public class Token {

    private final String id;
    private final String issuer;
    private final Date issuedAt;
    private final Date notBefore;
    private final Date expirationDate;
    private final String pkiDn;
    private final String userProfileId;

    // The actual, full JWT String
    private final String jwtString;


    public Token(final String id,
                 final String issuer,
                 final Date issuedAt,
                 final Date notBefore,
                 final Date expirationDate,
                 final String pkiDn,
                 final String userProfileId,
                 final String jwtString) {

        this.id = id;
        this.issuer = issuer;
        this.issuedAt = issuedAt;
        this.notBefore = notBefore;
        this.expirationDate = expirationDate;
        this.pkiDn = pkiDn;
        this.userProfileId = userProfileId;
        this.jwtString = jwtString;
    }

    public String getId() {
        return id;
    }

    public String getIssuer() {
        return issuer;
    }

    public Date getIssuedAt() {
        return issuedAt;
    }

    public Date getNotBefore() {
        return notBefore;
    }

    public Date getExpirationDate() {
        return expirationDate;
    }

    public String getPkiDn() {
        return pkiDn;
    }

    public String getUserProfileId() {
        return userProfileId;
    }

    public String getJwtString() {
        return jwtString;
    }
}
