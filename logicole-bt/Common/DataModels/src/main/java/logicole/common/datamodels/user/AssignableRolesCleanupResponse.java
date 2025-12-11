package logicole.common.datamodels.user;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AssignableRolesCleanupResponse {
    public String id;
    public String profileName;
    public Date expirationDate;
    public String firstName;
    public String lastName;
    public String email;
    public List<PhoneNumber> phoneNumbers;
    public String pkiDn;
    public List<String> removedAssignableRoles = new ArrayList<>();
    public List<String> addedAssignableRoles = new ArrayList<>();
    public List<String> reasonList = new ArrayList<>();
}
