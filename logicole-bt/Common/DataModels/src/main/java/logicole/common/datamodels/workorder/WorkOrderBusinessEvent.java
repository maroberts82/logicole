package logicole.common.datamodels.workorder;

import java.util.Date;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realproperty.RealPropertyFunding;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.general.annotations.LcJsonFormatDate;

public class WorkOrderBusinessEvent {
    public static final String ACTION_ESTIMATED_COST_UPDATE = "Update estimated cost committed";
    public static final String ACTION_ESTIMATED_COST_ADD = "Add estimated cost committed";
    public static final String ACTION_ESTIMATED_COST_REMOVE = "Remove estimated committed cost";
    public static final String ACTION_ESTIMATED_COST_DECOMMITED = "Estimated cost decommited";
    public static final String ACTION_ACTUAL_COST_OBLIGATED = "Actual cost obligated";

	public String action;
	public WorkOrderRef workOrderRef;
	public RealPropertyFunding realPropertyProjectFund;
	public MonetaryValue transactionalAmount;
    public String fundType;
    
    public String woFundingFiscalYear;
    public String woSubject;
    public String woLegacyNumber;
    public SiteRef woSiteRef;
    public FacilityRef woFacilityRef;
    public ClassificationTypeRef woClassificationTypeRef;
    @LcJsonFormatDate
    public Date woRequestDate;
    public String woWorkflowStepName;
}
