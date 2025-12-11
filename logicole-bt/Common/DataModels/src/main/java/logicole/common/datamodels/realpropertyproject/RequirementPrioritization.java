package logicole.common.datamodels.realpropertyproject;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RequirementPrioritization {
    public String id;
    public String requirementNumber;
    public String title;
    public MonetaryValue estimateWorkAmt;
    public MonetaryValue estimateDesignAmt;
    public String programFiscalYear;
    public List<RequirementPriority> priorityList;
    public SiteRef siteRef;
    public FacilityRef facilityRef;
}
