package logicole.common.datamodels.realpropertysection;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeRef;

public class SectionSystemInformationAndClassification {
    public String sectionId;
    // System Information...
    public FacilitySystemRef systemRef;                     // fm_sys.fac_system_serial
    public Double systemConditionIndex;                     // fm_sys.sci_sys_cond_index_num
    public MonetaryValue systemReplacementCost;             // fm_sys.sys_replace_cost_amt
    public String externalSystemGuid;                       // fm_sys.system_guid;

    public FacilitySubsystemRef subsystemRef;               // fm_subsys.fac_subsys_serial
    public Double subsystemConditionIndex;                  // fm_subsys.bcci_cond_index_num
    public MonetaryValue subsystemReplacementCost;          // fm_subsys.subsys_replace_cost_amt
    public String externalSubsystemGuid;                    // fm_subsys.component_guid

    // Classification..
    public AssemblyCategoryRef assemblyCategoryRef;         // assemb_cat_serial
    public ComponentSubtypeRef componentSubtypeRef;         // fm_comp_subtype_serial
}
