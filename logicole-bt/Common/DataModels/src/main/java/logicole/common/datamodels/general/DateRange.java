package logicole.common.datamodels.general;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class DateRange {
    @LcJsonFormatDate
    public Date startDate;
    @LcJsonFormatDate
    public Date endDate;
}
