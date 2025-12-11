package logicole.common.datamodels.workorder;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class DownTime {
    @LcJsonFormatDate
    public Date startTime;
    @LcJsonFormatDate
    public Date endTime;
    public CalendarDays calendarDays;
}
