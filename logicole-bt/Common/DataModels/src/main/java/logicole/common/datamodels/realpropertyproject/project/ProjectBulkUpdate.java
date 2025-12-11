package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.realpropertyproject.RequirementRef;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class ProjectBulkUpdate {
    public String id;
    public String projectNumber;
    public String projectTitle;
    public String projectType;
    public String projectCode;
    public String designFiscalYear;
    public String constructionFiscalYear;
    public boolean isProjectActive;
    public String siteName;
    public String lastCompletedMilestoneCode;
    public List<RequirementRef> requirementRefList;
}
