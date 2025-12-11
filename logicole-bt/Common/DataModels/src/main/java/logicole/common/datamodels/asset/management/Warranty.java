package logicole.common.datamodels.asset.management;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class Warranty {
    public String warrantyPoc;  // TODO: Update to PocRef once ready
    @LcJsonFormatDate
    public Date warrantyBeginDate;
    public Integer warrantyLaborDuration;
    public ECalendarType warrantyLaborCalendarType;
    @LcJsonFormatDate
    public Date warrantyLaborEndDate;
    public Integer warrantyPartsDuration;
    public ECalendarType warrantyPartsCalendarType;
    @LcJsonFormatDate
    public Date warrantyPartsEndDate;

}
