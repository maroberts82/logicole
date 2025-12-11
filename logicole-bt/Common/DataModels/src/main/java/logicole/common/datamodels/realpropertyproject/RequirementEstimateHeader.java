package logicole.common.datamodels.realpropertyproject;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementEstimateSourceType;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementExecutionMethodRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementFundingSourceRef;

import java.util.Date;

public class RequirementEstimateHeader {

    public String id;
    public ERequirementEstimateSourceType estimateSourceType;
    public String estimateSource;
    public Date estimateDate;

    public String estimatorFirstName;       // TODO: REMOVE THIS ONE...
    public String estimatorLastName;        // TODO: REMOVE THIS ONE...
    public String estimatorPhone;
    public String estimatorEmail;
    public String estimatorName;

    public MonetaryValue estimateDesignAmt;
    public MonetaryValue estimateWorkAmt;
    public MonetaryValue temporaryFacilityCostAmt;
    public MonetaryValue equipmentCostAmt;

    //proposed Funding Sources
    public RequirementFundingSourceRef fundingSourceRef;
    //Execution Method
    public RequirementExecutionMethodRef executionMethodRef;

    public Boolean isIncludeOverheadInd;          // Include P/D in overhead costs.
    public Double estimateAdjustmentFactor;
}
