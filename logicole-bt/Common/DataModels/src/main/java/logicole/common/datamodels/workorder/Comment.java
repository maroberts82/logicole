package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Comment {
    @BsonProperty
    public String id;
    public String text;
    public String firstName;
    public String lastName;
    public String step;
    public String action;
    public String userId;
    @LcJsonFormatDate
    public Date created;
    @LcJsonFormatDate
    public Date followUpDate;
}
