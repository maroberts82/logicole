package logicole.common.datamodels.workorder;

import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class MaximoEventHistory {
    public String process;
    public String action;
    @LcJsonFormatDate
    public Date date;
    public String details;
    public CurrentUserBtRef currentUserBtRef;

    public Date getDate() {
        return this.date;
    }

}
