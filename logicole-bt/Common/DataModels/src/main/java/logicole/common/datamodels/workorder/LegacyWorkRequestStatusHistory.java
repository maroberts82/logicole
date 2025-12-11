package logicole.common.datamodels.workorder;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class LegacyWorkRequestStatusHistory {
    public String statusName;
    public String engineeringStatus;
    public String changedBy;
    public String userChangedDate;
    public String systemChangedDate;
    @LcJsonFormatDate
    public Date userChangedDateUTC;
    @LcJsonFormatDate
    public Date systemChangedDateUTC;
    public String calendarDays;
    public String businessDays;
    public Integer statusHistorySerial;
    public boolean isCurrentStatus = false;  // Default
}
