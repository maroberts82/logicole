package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectEstimateType;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectEstimate {
    public String estimateSource;
    public EProjectEstimateType estimateSourceType;
    @LcJsonFormatDate
    public Date estimateDate;
    public String estimatorName;
    public String estimatorPhone;
    public String estimatorEmail;
    public MonetaryValue estimateDesignAmt;
    public MonetaryValue estimateWorkAmt;
    public MonetaryValue temporaryFacilityCostAmt;
    public MonetaryValue equipmentCostAmt;
    // public List<FundingSource> fundingSources;
    public String designStatus;
}
