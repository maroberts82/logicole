package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonValue;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.userRequest.UserRequest;
import logicole.common.datamodels.userRequest.UserRequestRequirementComment;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserRequirement extends PersistedEntity implements IReferencedData  {
    public String name;
    public ERequirementType requirementType;
    public EAcknowledgementContentType acknowledgementContentType = EAcknowledgementContentType.TEXT;
    public String acceptanceText;
    public String acceptanceUrl;
    public boolean isAcknowledged;
    @LcJsonFormatDate
    public Date completedDate;
    @LcJsonFormatDate
    public Date verifiedDate;
    public String instructions;
    public Attachment completionTemplateAttachment;
    public Attachment attachment;

    public UserRequest.Participant requiringParty;
    public UserRequest.Participant supplyingParty;

    public EStatus status;

    public List<UserRequestRequirementComment> comments = new ArrayList<>();

    public boolean isExpiringRequirement;
    @LcJsonFormatDate
    public Date expirationDate;

    public UserRequirement(ERequirementType requirementType) {
        this.requirementType = requirementType;
    }

    public UserRequirement() {

    }
    // *********** Inner classes and types ******************

    public enum EStatus{
        PENDING_COMPLETION("Pending Completion"),
        PENDING_VERIFICATION("Pending Verification"),
        VERIFIED("Verified");

        public final String displayText;

        EStatus(String displayText) {
            this.displayText = displayText;
        }

        @JsonValue
        public String getJsonValue() {
            return this.displayText;
        }
    }

    public enum ERequirementType{
        TEXT_ACKNOWLEDGEMENT("Text Acknowledgement"),
        DOCUMENT_COMPLETION("Document Completion"),
        FILE_UPLOAD("File Upload");

        public final String displayText;

        ERequirementType(String displayText) {
            this.displayText = displayText;
        }

        @JsonValue
        public String getJsonValue() {
            return this.displayText;
        }
    }

    public enum EAcknowledgementContentType{
        TEXT("Text"),
        URL("Url"),
        FILE("File");

        public final String displayText;

        EAcknowledgementContentType(String displayText) {
            this.displayText = displayText;
        }

        @JsonValue
        public String getJsonValue() {
            return this.displayText;
        }
    }

    @Override
    @BsonIgnore
    @JsonIgnore
    public UserRequirementRef getRef() {
        UserRequirementRef ref = new UserRequirementRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }
}