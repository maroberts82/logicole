package logicole.common.datamodels.realpropertyproject.project;

import java.util.ArrayList;
import java.util.List;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.RealPropertyProjectFund;

public class RPProjectBusinessEvent {
    public static final String ACTION_PROGRAMMED_FUND_UPDATE = "Update project programmed committed fund";
    public static final String ACTION_PROGRAMMED_FUND_ADD = "Add project programmed committed fund";
    public static final String ACTION_PROGRAMMED_FUND_REMOVE = "Remove project programmed committed fund";

    public static final String ACTION_CONSTRUCTION_AWARD_UPDATE = "Update project construction obligated award";
    public static final String ACTION_CONSTRUCTION_AWARD_ADD = "Add project construction obligated award";
    public static final String ACTION_CONSTRUCTION_AWARD_REMOVE = "Remove project construction obligated award";

    public static final String ACTION_DESIGN_AWARD_UPDATE = "Update project design obligated award";
    public static final String ACTION_DESIGN_AWARD_ADD = "Add project design obligated award";
    public static final String ACTION_DESIGN_AWARD_REMOVE = "Remove project design obligated award";

    public static final String ACTION_CHANGE_ORDER_UPDATE = "Update project change order committed fund";
    public static final String ACTION_CHANGE_ORDER_ADD = "Add project change order committed fund";
    public static final String ACTION_CHANGE_ORDER_REMOVE = "Remove project change order committed fund";


    public String action;
    public RealPropertyProjectRef realPropertyProjectRef;
    public RealPropertyProjectFund realPropertyProjectFund;
    public MonetaryValue transactionalAmount;
    
    public SiteRef projectSiteRef;
    public String projectWorkFiscalYear;
    public List<FacilityRef> projectFacilityRefList = new ArrayList<>();
    public List<ProjectMilestone> projectMilestoneList = new ArrayList<>();
    public String projectWorkflowStepName;
}
