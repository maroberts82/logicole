package logicole.common.datamodels.userRequest;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.user.*;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserRequest extends PersistedEntity implements IReferencedData {
    // User Info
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

    // Request Info
    public String reasonForAccess;
    public String cancelReason;
    public String rejectReason;
    public String userDeclineReason;
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    // Roles/Scope Info
    public OrganizationTypeRef nodeTypeRef = new OrganizationTypeRef();
    public List<OrganizationRef> scopeNodeRefs = new ArrayList<>();
    public List<RoleRef> roleRefs = new ArrayList<>();
    public List<RoleRef> assignableRoleRefs = new ArrayList<>();
    public Boolean isAllAssignableRoles;

    public List<UserRequirementRef> userRequirementRefs = new ArrayList<>();

    public List<Participant> participants = new ArrayList<>();
    public EState state;

    public List<Transition> transitions = new ArrayList<>();
    public List<UserRequestComment> comments = new ArrayList<>();

    public static class Participant {
        public EParticipantType participantType;
        public UserProfileRef userProfileRef;
    }

    public enum EParticipantType {
        SUPERVISOR("Supervisor"),
        PRIMARY_ACCESS_MANAGER("Primary Access Manager"),
        ACCESS_MANAGER("Access Manager"),
        ACCESS_REVIEWER("Access Reviewer"),
        CANDIDATE("Candidate");

        public final String displayText;

        EParticipantType(String displayText) {
            this.displayText = displayText;
        }

        @JsonValue
        public String getJsonValue() {
            return this.displayText;
        }

        public static EParticipantType fromString(String type) {
            for (EParticipantType participantTypeValue : EParticipantType.values()) {
                if (participantTypeValue.displayText.equals(type)) {
                    return participantTypeValue;
                }
            }
            throw new EnumConstantNotPresentException(EParticipantType.class, type);
        }
    }

    public enum EState {
        PRESUBMITTAL("Pre-submittal"),
        SENT_TO_SUPERVISOR_FOR_REWORK("Sent to Supervisor for Rework"),
        WITHDRAWN_FROM_ACCESS_MANAGER("Withdrawn from Access Manager"),

        SENT_TO_ACCESS_MANAGER_FOR_REVIEW("Sent to Access Manager for Review"),
        WITHDRAWN_FROM_CANDIDATE("Withdrawn from Candidate"),

        SENT_TO_CANDIDATE_FOR_COMPLETION("Sent to Candidate for Completion"),

        REQUIREMENT_VERIFICATION("Requirement Verification"),

        ACCESS_MANAGER_APPROVED("Approved by Access Manager"),
        ACCESS_MANAGER_REJECTED("Rejected by Access Manager"),

        ACTIVATED("Activated"),
        CANCELLED("Cancelled"),
        USER_DECLINED("User Declined"),

        ALL("All");

        public final String displayText;

        EState(String displayText) {
            this.displayText = displayText;
        }

        @JsonValue
        public String getJsonValue() {
            return this.displayText;
        }

        public static EState fromString(String type) {
            for (EState userRequestStateValue : EState.values()) {
                if (userRequestStateValue.displayText.equals(type)) {
                    return userRequestStateValue;
                }
            }
            throw new EnumConstantNotPresentException(EState.class, type);
        }
    }

    public static class Transition {
        public String initiatorFullName;
        @LcJsonFormatDate
        public Date transitionDate;
        public UserRequest.EState fromState;
        public UserRequest.EState toState;
    }

    @Override
    @BsonIgnore
    @JsonIgnore
    public UserRequestRef getRef() {
        UserRequestRef ref = new UserRequestRef();
        ref.id = getId();
        return ref;
    }
}
