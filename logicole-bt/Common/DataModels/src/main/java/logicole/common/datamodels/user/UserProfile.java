package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.user.dashboardConfiguration.DashboardConfiguration;
import logicole.common.datamodels.userRequest.UserRequestRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfile extends PersistedEntity implements IReferencedData {
    public String email;
    public String firstName;
    public String lastName;

    public String pkiDn;
    @LcJsonFormatDate
    public Date lastLoginDate;
    @LcJsonFormatDate
    public Date previousLoginDate;

    public String profileName;
    public String lastLoginIP;
    public String previousLoginIP;

    public List<PermissionRef> assignedPermissions = new ArrayList<>();
    public String reasonForAccess;
    public Boolean isSystemProfile;

    public List<PhoneNumber> phoneNumbers = new ArrayList<>();

    @LcJsonFormatDate
    public Date lockStartDate;
    @LcJsonFormatDate
    public Date lockEndDate;
    @LcJsonFormatDate
    public Date unlockedDate;
    @LcJsonFormatDate
    public Date updatedDate;
    public String updatedBy;
    @LcJsonFormatDate
    public Date createdDate;
    public String createdBy;
    public String createdById;

    @LcJsonFormatDate
    public Date deletedDate;
    public String deleteReason;
    public String userProfileStatus;
    @LcJsonFormatDate
    public Date profileExpirationDate;

    public Invitation invitation = new Invitation();
    public PkiDnUpdate pkiDnUpdate = new PkiDnUpdate();
    public OrganizationRef currentNodeRef = new OrganizationRef();
    public OrganizationRef managedByNodeRef = new OrganizationRef();
    public OrganizationTypeRef nodeTypeRef = new OrganizationTypeRef();
    public DashboardConfiguration dashboardConfiguration = new DashboardConfiguration();

    public List<OrganizationRef> scopeNodeRefs = new ArrayList<>();
    public List<RoleRef> roleRefs = new ArrayList<>();
    public List<RoleRef> assignableRoleRefs = new ArrayList<>();
    public Boolean isAllAssignableRoles;
    public UserRequestRef userRequestRef = new UserRequestRef();
    public List<UserRequirementRef> userRequirementRefs = new ArrayList<>();
    public String statusDescription = null;
    public String businessIntelligenceId = null;

    @BsonIgnore
    public String invitationExpired;

    public String getFullName() {
        return String.format("%s, %s", this.lastName, this.firstName);
    }

    public String getPkiDn() {
        return pkiDn;
    }

    public String recentProfileUpdateReason;
    public List<ProfileUpdateReason> profileUpdateReasons = new ArrayList<>();

    @Override
    @JsonIgnore
    @BsonIgnore
    public UserProfileRef getRef() {
        UserProfileRef ref = new UserProfileRef();
        ref.id = getId();
        ref.fullName = this.getFullName();
        return ref;
    }
}
