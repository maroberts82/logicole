package logicole.common.datamodels.realpropertyproject;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementPriority;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementTypeRef;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RequirementRequestActionInfo extends PersistedEntity {
    public String requirementNumber;
    public String title;
    public RequirementTypeRef typeRef;
    public SiteRef siteRef;
    public FacilityRef facilityRef;
    @LcJsonFormatDate
    public Date requestDate;
    public ERequirementPriority priority;
    public String programFiscalYear;
    public WorkflowState workflowState;
    public String currentStatus;
}
