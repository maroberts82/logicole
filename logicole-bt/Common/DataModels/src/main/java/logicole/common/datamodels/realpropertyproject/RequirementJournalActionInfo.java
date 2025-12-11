package logicole.common.datamodels.realpropertyproject;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RequirementJournalActionInfo extends PersistedEntity{
    public String requirementNumber;
    public String title;
    public String siteName;
    public String journalSubject;
    public String journalAction;
    @LcJsonFormatDate
    public Date journalDate;
    @LcJsonFormatDate
    public Date requiredDate;
    public Boolean isRecordActive;

}
