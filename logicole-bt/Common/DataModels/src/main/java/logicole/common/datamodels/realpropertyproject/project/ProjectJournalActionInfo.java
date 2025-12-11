package logicole.common.datamodels.realpropertyproject.project;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.List;

public class ProjectJournalActionInfo extends PersistedEntity {
    public String projectNumber;
    public String title;
    public SiteRef siteRef;
    public String journalSubject;
    public String actionRequired;
    public String constructionFiscalYear;
    @LcJsonFormatDate
    public Date actionRequiredDate;
    @LcJsonFormatDate
    public Date journalDate;
    public String lastCompletedMilestone;
    public String projectStatus;
}
