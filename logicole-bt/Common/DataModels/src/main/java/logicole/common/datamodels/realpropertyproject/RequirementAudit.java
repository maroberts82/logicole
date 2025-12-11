package logicole.common.datamodels.realpropertyproject;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class RequirementAudit {

    public String id;
    @LcJsonFormatDate
    public Date lastAuditDate;
    public String lastAuditBy;

}
