package logicole.common.datamodels.slep;

import java.util.Date;

import org.bson.codecs.pojo.annotations.BsonIgnore;
import org.bson.codecs.pojo.annotations.BsonProperty;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class AppUserProfile {
    
    @BsonProperty("id")
    public String id;
    @BsonIgnore
    public String email;
    @BsonIgnore
    public Date lastLoginDate;
    @BsonIgnore
    public String firstName;
    @BsonIgnore
    public String lastName;
    @BsonIgnore
    public String slepRoleName;
    @BsonIgnore
    public String slepRoleId;
    @BsonIgnore
    public String phoneNumber;
    @BsonIgnore
    public String reasonForAccess;
    @BsonIgnore
    public Date createdDate;
    @BsonIgnore
    public String createdBy;
    @BsonIgnore
    public String createdByID;
}
