package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectChecklistDescription;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectChecklistStatus;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectChecklist {
        public EProjectChecklistDescription checklistDescription;
        public EProjectChecklistStatus checklistStatus;
        @LcJsonFormatDate
        public Date checklistDate;
}
