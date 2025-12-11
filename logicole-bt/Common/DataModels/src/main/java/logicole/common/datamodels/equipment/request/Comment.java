package logicole.common.datamodels.equipment.request;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class Comment {
    public Long id;
    public String firstName;
    public String lastName;
    public String comment;
    public String userId;

    @LcJsonFormatDate
    public Date created;
}