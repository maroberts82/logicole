package logicole.common.datamodels.asset.schedule;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Review {
    //TODO...create common Review class (this is duplicative of ../procedure/Review)
    public String auditedBy;
    @LcJsonFormatDate
    public Date auditDate;
}
