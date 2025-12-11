package logicole.common.datamodels.user;

import java.util.Date;
import java.util.List;

public class AdminProfileUpdate {
    public String id;
    public String profileName;
    public Date expirationDate;
    public String firstName;
    public String lastName;
    public String email;
    public List<PhoneNumber> phone;
    public String pkiDn;
    public String reasonForAccess;
    public Date invitationExpiration;
    public String businessIntelligenceId;
}
