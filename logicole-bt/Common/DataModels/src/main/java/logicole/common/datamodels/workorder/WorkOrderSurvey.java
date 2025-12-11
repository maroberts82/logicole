package logicole.common.datamodels.workorder;

import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class WorkOrderSurvey {
    @LcJsonFormatDate
    public Date surveyDate;
    public String respondentName;
    public ERating rating;
    public Integer score;
    public List<Comment> comments = new ArrayList<>();
    public UserProfileRef userProfileRef;
}
