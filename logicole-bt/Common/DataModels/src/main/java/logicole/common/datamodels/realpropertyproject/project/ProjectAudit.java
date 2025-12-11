package logicole.common.datamodels.realpropertyproject.project;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class ProjectAudit {
    @LcJsonFormatDate
    public Date lastAuditDate;
    public String lastAuditBy;
}
