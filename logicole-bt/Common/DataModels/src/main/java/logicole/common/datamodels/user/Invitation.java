package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Invitation {
    @BsonProperty
    public String id;
    @LcJsonFormatDate
    public Date acceptedDate;
    @LcJsonFormatDate
    public Date deniedDate;
    public String deniedReason;
    @LcJsonFormatDate
    public Date expirationDate;
    @LcJsonFormatDate
    public Date sentDate;
    public String status;
}
