package logicole.common.datamodels.asset.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Review {
    public String auditedBy;
    @LcJsonFormatDate
    public Date auditDate;
}
