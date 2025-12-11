package logicole.common.datamodels.realpropertyproject;

import logicole.common.datamodels.realproperty.form.CostEstimate;
import logicole.common.datamodels.realproperty.form.RequirementCost;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.List;

public class DdForm1391Form extends RequirementForm {

    public String component;
    public String formTitle;
    public String projectNumber;
    public String programElement;
    public String subtotalLabel;
    public String subtotalText;
    public double subtotal;
    public String adjustedSubtotalText;
    public double adjustedSubtotal;

    public String contingencyType;
    public String contingencyPercentage;
    public String contingencyCost;

    public String planningAndDesignType;
    public String planningAndDesignPercentage;
    public String planningAndDesignCost;

    public String siohType;
    public String siohPercentage;
    public String siohCost;

    public String totalFundedCost;

    public String totalRequest;
    public String totalRequestRounded;
    public String total;

    @LcJsonFormatDate
    public String formDate;
    public String installationAndLocationName;
    public String projectTitle;
    public String categoryCode;
    public String estimateWorkAmt;

    // Cost Estimates
    public String costEstimateTitle;
    public String costEstimateCost;
    public String costEstimateSubtotal;
    public String description;
    public String requirementArea;
    public String adequateArea;
    public String substandardArea;
    public String projectExplanation;
    public String requirementExplanation;
    public String currentSituation;
    public String impactNotProvided;
    public String equipmentCostAmt;
    public String temporaryFacilityCostAmt;

    // Detail
    public List<CostEstimate> costEstimates;

    // Additional Data
    public String propertyRecord;
    public String criticality;
    public String yearBuilt;
    public String plantReplacementValue;
    public String hazardousMaterialInfo;
    public String economicAnalysis;
    public String phasingSummary;
    public String otherProposedProjects;

    // Package Children Costs
    public List<RequirementCost> requirementCosts;

    public String nfaId;
    public String priorToProjectExecution;
    public String postToProjectExecution;
    public String totalByNavySrmClass;
    public String sustainment;

    public String sitePlanAttachment;
    public String costEstimateAttachment;
    public String economicAnalysisAttachment;
    public String deficiencyLocationDrawingsAttachment;
    public String photographsAttachment;
    public String otherAttachment;
}
