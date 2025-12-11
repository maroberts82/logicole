package logicole.common.datamodels.general;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Comment {
    public String id;
    public String text;
    @LcJsonFormatDate
    public Date created;
    public String userName;
    public String userId;
}
