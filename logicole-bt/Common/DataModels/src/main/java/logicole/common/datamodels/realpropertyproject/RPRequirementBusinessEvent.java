package logicole.common.datamodels.realpropertyproject;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementTypeRef;

public class RPRequirementBusinessEvent {
    public static final String ACTION_PROGRAMMED_FUND_UPDATE = "Update requirement committed fund";
    public static final String ACTION_PROGRAMMED_FUND_ADD = "Add requirement committed fund";
    public static final String ACTION_PROGRAMMED_FUND_REMOVE = "Remove requirement committed fund";

	public String action;
	public RequirementRef requirementRef;
	public RealPropertyProjectFund realPropertyProjectFund;
	public MonetaryValue transactionalAmount;
	
    public SiteRef rqSiteRef;
    public String rqProgramFiscalYear;
    public FacilityRef rqFacilityRef;
    public RequirementTypeRef rqTypeRef;
    public String rqWorkflowStepName;

}
