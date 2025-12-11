package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectRequest {
    public String requesterName;
    public String requesterPhoneNumber;
    public String requesterEmail;
    public String requesterDesignation;
    @LcJsonFormatDate
    public Date requestDate;
}
