package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.asset.businesscontact.Personnel;
import logicole.common.datamodels.asset.businesscontact.SkillRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Assignment {
    public String assignmentId;
    public BusinessContactRef businessContactRef;
    public Personnel personnel;
    public SkillRef skillRef;
    public MonetaryValue defaultLaborRate;
    public EAssignmentReason reason;
    @LcJsonFormatDate
    public Date assignedDate;
    @LcJsonFormatDate
    public Date requiredCompletionDate;
    public Contract contract = new Contract();
    public MonetaryValue totalActualCosts;
    public List<LaborCost> estimatedLaborCosts = new ArrayList<>();
    public CostSummary estimatedCosts = new CostSummary();
    public Float totalAssignmentEstimatedLaborHours;
    public boolean isEstimatedLaborCostOverride;
    public boolean isLeadShop;
    public List<ActualCost> actualCosts = new ArrayList<>();
    public CostSummary actualCostSummary = new CostSummary();
    public Float totalAssignmentActualLaborHours;
    public CostSummary reworkCosts = new CostSummary();
    public Float totalAssignmentReworkLaborHours;
    public CostSummary qualityControlReworkCosts = new CostSummary();
    public Float totalAssignmentQualityControlReworkLaborHours;
    public CostSummary qualityAssuranceReworkCosts = new CostSummary();
    public Float totalAssignmentQualityAssuranceReworkLaborHours;
    public CostSummary finalAcceptanceReworkCosts = new CostSummary();
    public Float totalAssignmentFinalAcceptanceReworkLaborHours;
}
