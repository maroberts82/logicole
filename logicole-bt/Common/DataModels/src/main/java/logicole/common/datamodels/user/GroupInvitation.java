package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GroupInvitation extends PersistedEntity {

    public String name;
    @LcJsonFormatDate
    public Date expirationDate;
    public String reason;
    @LcJsonFormatDate
    public Date deletedDate;
    @LcJsonFormatDate
    public Date updatedDate;
    public String updatedBy;
    public UserProfileTemplate userProfileTemplate;
    public long pendingCount;
    public long activeCount;
    public long deniedCount;
    @BsonIgnore
    public String isExpired;
}
