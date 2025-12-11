package logicole.common.datamodels.userRequest;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.user.PhoneNumber;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserRequirement;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class UserRequestDTO {
    public String id;
    public String profileName;
    public String email;
    public String firstName;
    public String lastName;
    public String pkiDn;
    public List<PhoneNumber> phoneNumbers = new ArrayList<>();
    @LcJsonFormatDate
    public Date profileExpirationDate;
    @LcJsonFormatDate
    public Date expirationDate;
    public PersistedEntity.Metadata _metadata;

    // Request Info
    public String reasonForAccess;
    public OrganizationRef managedByNodeRef;

    // Roles/Scope Info
    public OrganizationTypeRef nodeTypeRef;
    public List<OrganizationRef> scopeNodeRefs = new ArrayList<>();
    public List<RoleRef> roleRefs = new ArrayList<>();
    public List<RoleRef> assignableRoleRefs = new ArrayList<>();
    public Boolean isAllAssignableRoles;

    public List<UserRequirement> requirements = new ArrayList<>();

    public List<UserRequest.Participant> participants = new ArrayList<>();
    public UserRequest.EState state;

    public List<UserRequest.Transition> transitions = new ArrayList<>();
    public List<UserRequestComment> comments = new ArrayList<>();

    public UserRequestDTO(UserRequest userRequest) {
        this.id = userRequest.getId();
        this.profileName = userRequest.profileName;
        this.email = userRequest.email;
        this.firstName = userRequest.firstName;
        this.lastName = userRequest.lastName;
        this.pkiDn = userRequest.pkiDn;
        this.phoneNumbers = userRequest.phoneNumbers;
        this.profileExpirationDate = userRequest.profileExpirationDate;
        this.expirationDate = userRequest.expirationDate;
        this._metadata = new PersistedEntity.Metadata();
        this._metadata.createdDate = userRequest._metadata.createdDate;
        this.reasonForAccess = userRequest.reasonForAccess;
        this.managedByNodeRef = userRequest.managedByNodeRef;
        this.nodeTypeRef = userRequest.nodeTypeRef;
        this.scopeNodeRefs = userRequest.scopeNodeRefs;
        this.roleRefs = userRequest.roleRefs;
        this.assignableRoleRefs = userRequest.assignableRoleRefs;
        this.isAllAssignableRoles = userRequest.isAllAssignableRoles;
        this.participants = userRequest.participants;
        this.state = userRequest.state;
    }

    public static UserRequestDTO getUserRequestDTOForCandidate(UserRequest userRequest) {
        return new UserRequestDTO(userRequest);
    }

    public static UserRequestDTO getUserRequestDTO(UserRequest userRequest) {
        UserRequestDTO userRequestDTO = new UserRequestDTO(userRequest);
        userRequestDTO.transitions = userRequest.transitions;
        userRequestDTO.comments = userRequest.comments;
        return userRequestDTO;
    }

    public UserRequestDTO() {}
}
