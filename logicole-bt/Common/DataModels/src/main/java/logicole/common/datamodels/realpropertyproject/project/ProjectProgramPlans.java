package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectProgramPlans {
    public String designFiscalYear;
    public String workFiscalYear;
    @LcJsonFormatDate
    public Date estimatedStartDate;
    @LcJsonFormatDate
    public Date estimatedEndDate;
    @LcJsonFormatDate
    public Date projectCompleteDate;
    @LcJsonFormatDate
    public Date projectCancelDate;
}
