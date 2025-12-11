package logicole.common.datamodels.realproperty.form;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.List;

public class DDForm1391 {

    // Title
    public String component;
    public String formTitle;
    @LcJsonFormatDate
    public Date formDate;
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

}
