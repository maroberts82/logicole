package logicole.common.datamodels.userRequest;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class UserRequestRequirementComment {
    public String commentId;
    public String comment;
    public String fullName;
    public String userId;
    @LcJsonFormatDate
    public Date createdDate;
}
