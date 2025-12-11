package logicole.common.datamodels.realpropertyproject;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class RequirementRequest {

    public String id;
    public String requesterName;
    public String requesterPhoneNumber;
    public String requesterEmail;
    public String requesterDesignation;
    @LcJsonFormatDate
    public Date requestDate;

}
