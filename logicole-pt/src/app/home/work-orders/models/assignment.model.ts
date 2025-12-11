import {SkillRef} from '../../asset/maintenance-procedures/models/skill-ref.model';
import {ActualCost} from './actual-cost.model';
import {CostSummary} from './cost-summary.model';
import {Contract} from './contract.model';
import {AssignmentReason} from '../constants/assignment-reason.enum';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {Personnel} from '../../utilities/business-contacts/models/personnel.model';
import {LaborCost} from './labor-cost.model';

export class Assignment {
  public assignmentId: string;
  public businessContactRef: BusinessContactRef;
  public personnel: Personnel;
  public skillRef: SkillRef;
  public defaultLaborRate: number;
  public reason: AssignmentReason;
  public assignedDate: Date;
  public requiredCompletionDate: Date;
  public contract: Contract;
  public actualCosts: ActualCost[] = [];
  public estimatedCosts: CostSummary = new CostSummary();
  public estimatedLaborCosts: LaborCost[] = [];
  public totalAssignmentEstimatedLaborHours: number;
  public isEstimatedLaborCostOverride: boolean;
  public isLeadShop: boolean;
  public reworkCosts: CostSummary;
  public totalAssignmentReworkLaborHours: number;
  public qualityControlReworkCosts: CostSummary;
  public totalAssignmentQualityControlReworkLaborHours: number;
  public qualityAssuranceReworkCosts: CostSummary;
  public totalAssignmentQualityAssuranceReworkLaborHours: number;
  public finalAcceptanceReworkCosts: CostSummary;
  public totalAssignmentFinalAcceptanceReworkLaborHours: number;

  // PT only
  public actualCostSummary: CostSummary = new CostSummary();
  public isMarkedForDelete: boolean;

  constructor(obj?: Assignment) {
    this.assignmentId = obj && obj.assignmentId;
    this.businessContactRef = obj && obj.businessContactRef || new BusinessContactRef();
    this.personnel = obj && obj.personnel || new Personnel();
    this.skillRef = obj && obj.skillRef || new SkillRef();
    this.reason = obj && obj.reason;
    this.assignedDate = obj && obj.assignedDate || new Date();
    this.requiredCompletionDate = obj && obj.requiredCompletionDate;
    this.actualCosts = obj && obj.actualCosts || [];
    this.contract = obj && obj.contract || new Contract();
    this.actualCostSummary = obj && obj.actualCostSummary || new CostSummary();
    this.estimatedCosts = obj && obj.estimatedCosts || new CostSummary();
    this.estimatedLaborCosts = obj && obj.estimatedLaborCosts || new Array<LaborCost>();
    this.totalAssignmentEstimatedLaborHours = obj && obj.totalAssignmentEstimatedLaborHours;
    this.isEstimatedLaborCostOverride = obj && obj.isEstimatedLaborCostOverride;
    this.isLeadShop = obj && obj.isLeadShop || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }

}
