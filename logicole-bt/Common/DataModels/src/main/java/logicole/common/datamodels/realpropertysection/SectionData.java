package logicole.common.datamodels.realpropertysection;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.space.lookupdata.EMeasurementUnit;

public class SectionData {
    public String sectionId;

    public Double quantity_1;                       // Section_uom_qty_1
    public EMeasurementUnit measurementUnit_1;      // Section_uom_cd_1
    public Double quantity_2;                       // Section_uom_qty_2
    public EMeasurementUnit measurementUnit_2;      // section_uom_cd_2

    public MonetaryValue sectionReplacementCost;     // replace_cost_amt

    public String installYear;                       // install_year
    public Boolean installYearEstimatedInd;         // install_year_estimate_ind

    public String renewalYear;                      // renewal_year
    public Boolean renewalYearEstimatedInd;         // renewal_year_estimate_ind
    public Integer sectionAge;                      // section_age
    public Integer remainingServiceLife;            // section_life_remaining_qty
    public String externalSystemSectionGuid;        // section_id

    public Integer designLife;                      // design_life_qty
    public Integer designLifeRemaining;             // design_life_remaining_qty

    public Integer sectionConditionIndex;

    public Boolean isLinkedToSMS;
}
