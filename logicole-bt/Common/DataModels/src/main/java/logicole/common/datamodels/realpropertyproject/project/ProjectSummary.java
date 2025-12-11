package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.List;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class ProjectSummary {
    public String id;
    public String projectNumber;
    public String dmlssProjectNumber;
    public String projectTitle;
    public String projectType;
    public String rpirProjectType;
    public String projectCode;
    public String designFiscalYear;
    public String constructionFiscalYear;
    public boolean isProjectActive;
    public String siteName;
    public String lastCompletedMilestoneCode;
    public List<String> roomIdList;
    public String workflowCurrentStepName;
    public String workflowPreviousActionName;

    @LcJsonFormatDate
    public Date projectCompleteDate;
    @LcJsonFormatDate
    public Date placedInServiceDate;
    public MonetaryValue recordedCost;
    @LcJsonFormatDate
    public Date projectCancelDate;
    public Integer estimatedUsefulQuantity;
    public String capitalImprovementCode;
    @LcJsonFormatDate
    public Date projectActualCompOrCancelDate;
}
