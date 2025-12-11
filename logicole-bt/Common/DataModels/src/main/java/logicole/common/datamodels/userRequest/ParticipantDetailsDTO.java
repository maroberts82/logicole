package logicole.common.datamodels.userRequest;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.bson.codecs.pojo.annotations.BsonProperty;

public class ParticipantDetailsDTO {
    @BsonProperty("id")
    @JsonProperty("appUserProfileRefId")
    public String id;
    public UserRequest.EParticipantType participantType;
    public String fullName;
    public String email;
    public String profileName;
    public String workPhoneNumber;
}
