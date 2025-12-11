import {RequirementForm} from './requirement-form.model';
import {DdForm1391CostEstimate} from './dd-form-1391-cost-estimate';
import {DdForm1391RequirementCost} from './dd-form-1391-requirement-cost';

export class DdForm1391Form extends RequirementForm {
  public component: string;
  public formTitle: string;
  public projectNumber: string;
  public programElement: string;
  public subtotalLabel: string;
  public subtotalText: string;
  public subtotal: number;
  public adjustedSubtotalText: string;
  public adjustedSubtotal: number;

  public contingencyType: string;
  public contingencyPercentage: string;
  public contingencyCost: string;

  public planningAndDesignType: string;
  public planningAndDesignPercentage: string;
  public planningAndDesignCost: string;

  public siohType: string;
  public siohPercentage: string;
  public siohCost: string;

  public totalFundedCost: string;

  public totalRequest: string;
  public totalRequestRounded: string;
  public total: string;

  public formDate: string;
  public installationAndLocationName: string;
  public projectTitle: string;
  public categoryCode: string;
  public estimateWorkAmt: string;

  public costEstimateTitle: string;
  public costEstimateCost: string;
  public costEstimateSubtotal: string;
  public description: string;
  public requirementArea: string;
  public adequateArea: string;
  public substandardArea: string;
  public projectExplanation: string;
  public requirementExplanation: string;
  public currentSituation: string;
  public impactNotProvided: string;
  public equipmentCostAmt: string;
  public temporaryFacilityCostAmt: string;

  public costEstimates: DdForm1391CostEstimate[];
  public requirementCosts: DdForm1391RequirementCost[];

  public propertyRecord: string;
  public criticality: string;
  public yearBuilt: string;
  public plantReplacementValue: string;
  public hazardousMaterialInfo: string;
  public economicAnalysis: string;
  public phasingSummary: string;
  public otherProposedProjects: string;

  public nfaId: string;
  public priorToProjectExecution: string;
  public postToProjectExecution: string;
  public totalByNavySrmClass: string;
  public sustainment: string;

  public sitePlanAttachment: string;
  public costEstimateAttachment: string;
  public economicAnalysisAttachment: string;
  public deficiencyLocationDrawingsAttachment: string;
  public photographsAttachment: string;
  public otherAttachment: string;

  // for PT only
  public projectTitleNumberOfLines: number;

}
