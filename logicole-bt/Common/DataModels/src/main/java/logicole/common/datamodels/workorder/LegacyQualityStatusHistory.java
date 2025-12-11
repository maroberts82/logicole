package logicole.common.datamodels.workorder;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class LegacyQualityStatusHistory {
    public String inspectorOrganization;
    public String inspectorName;
    public String evaluationDate;
    @LcJsonFormatDate
    public Date evaluationDateUTC;
    public String evaluationHours;
    public String statusName;
    public Integer qaQcSerial;

}
