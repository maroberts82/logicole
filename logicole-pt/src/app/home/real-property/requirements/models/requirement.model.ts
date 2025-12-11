import {FacilityRef} from '../../models/facility-ref.model';
import {SpaceRef} from '../../space/models/space-ref.model';
import {Attachment, OrganizationRef} from '@lc-app-models';
import {RequirementEstimate} from './requirement-estimate.model';
import {RequirementOverhead} from './requirement-overhead.model';
import {AssetRef} from '../../../asset/asset-management/models/asset-ref.model';
import {RequirementFundingSourceRef} from './requirement-funding-source.model';
import {ZoneRef} from '../../space/models/zone-ref.model';
import {RequirementCategoryRef} from './requirement-category-ref.model';
import {RequirementCodeRef} from './requirement-code-ref.model';
import {RequirementExecutionMethodRef} from './requirement-execution-method-ref.model';
import {RequirementTypeRef} from './requirement-type-ref.model';
import {RequirementWorkMethodRef} from './requirement-work-method-ref.model';
import {WorkOrderRef} from '../../../asset/maintenance-schedule/models/work-order-ref.model';
import {ProjectRef} from '../../project/models/project-ref.model';
import {SiteRef} from '../../models/site-ref.model';
import {FacilityTypeRef} from '../../models/facility-type-ref.model';
import {WorkflowState} from '../../../../common-components/lc-workflow/models/workflow-state.model';
import {WorkflowItem} from '../../../../common-components/lc-workflow/models/workflow-item';
import {FacilitySystemRef} from '../../../asset/maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../asset/maintenance-procedures/models/facility-subsystem-ref.model';
import {SectionRef} from '../../section/models/section-ref.model';
import {RequirementWorkflowProcess} from './requirement-workflow/requirement-workflow-process';
import {TagRef} from '../../../../models/tag-ref.model';
import {Journal} from '../../../../models/journal.model';
import {RequirementReviewComment} from './requirement-workflow/requirement-review-comment';
import {CustomFieldValue} from '../../../../models/custom-field-value.model';
import {RequirementPriority} from './requirement-priority.model';
import {PackageChild} from './package-child.model';
import {RequirementLegacyWorkflowHistory} from './requirement-legacy-worflow-history.model';
import {RealPropertyProjectFund} from '../../models/real-property-project-fund.model';


export class Requirement implements WorkflowItem {
  public id: string;
  public adequateArea: number;
  public adequateAreaUom: string;
  public assetRefList: AssetRef[] = [];
  public attachments: Attachment[];
  public categoryRef: RequirementCategoryRef;
  public codeRef: RequirementCodeRef;
  public comments: Array<RequirementReviewComment>;
  public criticality: string;
  public currentSituation: string;
  public description: string;
  public designFiscalYear: string;
  public dmlssRequirementSerial: string;
  public economicAnalysis: string;
  public equipmentCostAmt: number;
  public engineeringNumber: string;
  public estimateAdjustmentFactor: number;
  public estimateDate: Date;
  public estimateDesignAmt: number;
  public estimateList: RequirementEstimate[];
  public estimateSource: string;
  public estimateSourceType: string;
  public estimateWorkAmt: number;
  public estimatorEmail: string;
  public estimatorName: string;
  public estimatorPhone: string;
  public executionMethodRef: RequirementExecutionMethodRef;
  public facilityRef: FacilityRef;
  public isFciIndicator: boolean;
  public hazardSeverity: string;
  public hazmatInfo: string;
  public impactNotProvided: string;
  public isIncludeOverheadInd: boolean;
  public isPackageInd: boolean = false;
  public isRecordActive: boolean;
  public justification: string;
  public lastAuditBy: string;
  public lastAuditDate: Date;
  public otherProposedProjects: string;
  public overheadList: RequirementOverhead[];
  public packageRefId: string;
  public packageChildList: PackageChild[];
  public phasingSummary: string;
  public priority: string;
  public probability: string;
  public programType: string;
  public localProjectNumber: string;
  public otherLocation: string;
  public programFiscalYear: string;
  public projectExplanation: string;
  public fundingSourceRef: RequirementFundingSourceRef;
  public designStatus: string;
  public designStatusExplanation: string;
  public requestDate: Date;
  public requesterEmail: string;
  public requesterDesignation: string;
  public requesterName: string;
  public requesterPhoneNumber: string;
  public requirementArea: number;
  public requirementAreaUom: string;
  public requirementClass: string;
  public requirementExplanation: string;
  public requirementNumber: string;
  public dmlssRequirementNumber: string;
  public requirementSource: string;
  public spaceRefList: SpaceRef[] = [];
  public sectionRefList: SectionRef[] = [];
  public siteDodaac: string;
  public substandardArea: number;
  public substandardAreaUom: string;
  public temporaryFacilityCostAmt: number;
  public title: string;
  public typeRef: RequirementTypeRef;
  public workMethodRef: RequirementWorkMethodRef;
  public zoneRefList: ZoneRef[] = [];
  public tagRefList: TagRef[] = [];
  public customFieldValues: CustomFieldValue[] = [];
  public validationDate: Date;
  public validationSource: string;
  public projectRef: ProjectRef;
  public workOrderRef: WorkOrderRef;
  public siteRef: SiteRef;
  public interimFacilityNumber: string;
  public facilityTypeRef: FacilityTypeRef;
  public primarySystemRef: FacilitySystemRef;
  public primarySubsystemRef: FacilitySubsystemRef;
  public priorityList: RequirementPriority[];

  public workflowState: WorkflowState;
  public requirementWorkflowProcess: RequirementWorkflowProcess;
  public journals: Journal[] = [];
  public clearAssets: boolean = false;
  public managedByNodeRef: OrganizationRef;
  public legacyWorkflowHistories: RequirementLegacyWorkflowHistory[] = [];

  public requestFundList: RealPropertyProjectFund[] = [];
  public programmedFundList: RealPropertyProjectFund[] = [];
  public showFunding: boolean = false;

  // UI only
  public isRecordActiveFormatted: string = '';
  public requestDateFormatted: string = '';

  constructor(obj?: Requirement) {
    this.id = obj && obj.id || '';
    this.adequateArea = obj && obj.adequateArea || null;
    this.adequateAreaUom = obj && obj.adequateAreaUom || '';
    this.assetRefList = obj && obj.assetRefList || [];
    this.attachments = obj && obj.attachments || [];
    this.categoryRef = obj && obj.categoryRef || null;
    this.codeRef = obj && obj.codeRef || null;
    this.comments = obj && obj.comments || new Array<RequirementReviewComment>();
    this.criticality = obj && obj.criticality || null;
    this.currentSituation = obj && obj.currentSituation || '';
    this.description = obj && obj.description || '';
    this.designFiscalYear = obj && obj.designFiscalYear || '';
    this.dmlssRequirementSerial = obj && obj.dmlssRequirementSerial || '';
    this.economicAnalysis = obj && obj.economicAnalysis || '';
    this.engineeringNumber = obj && obj.engineeringNumber || '';
    this.estimateAdjustmentFactor = obj && obj.estimateAdjustmentFactor || null;
    this.estimateDate = obj && obj.estimateDate || null;

    this.estimateDesignAmt = (obj && !this.estimateDesignAmt) ? obj.estimateDesignAmt : null;
    this.estimateWorkAmt = (obj && !this.estimateWorkAmt) ? obj.estimateWorkAmt : null;
    this.temporaryFacilityCostAmt = (obj && !this.temporaryFacilityCostAmt) ? obj.temporaryFacilityCostAmt : null;
    this.equipmentCostAmt = (obj && !this.equipmentCostAmt) ? obj.equipmentCostAmt : null;

    this.estimateList = [];
    if (obj && obj.estimateList) {
      obj.estimateList.forEach(item => {
          const re = new RequirementEstimate(item);
          re.itemCost = item.itemCost;
          re.itemTotal = item.itemTotal;
          this.estimateList.push(re);
        }
      );
    }

    this.estimateSource = obj && obj.estimateSource || null;
    this.estimateSourceType = obj && obj.estimateSourceType || null;
    this.estimatorEmail = obj && obj.estimatorEmail || '';
    this.estimatorName = obj && obj.estimatorName || '';
    this.estimatorPhone = obj && obj.estimatorPhone || '';
    this.executionMethodRef = obj && obj.executionMethodRef || null;
    this.facilityRef = obj && obj.facilityRef || null;
    this.isFciIndicator = obj && obj.isFciIndicator || false;
    this.hazardSeverity = obj && obj.hazardSeverity || null;
    this.hazmatInfo = obj && obj.hazmatInfo || '';
    this.impactNotProvided = obj && obj.impactNotProvided || '';
    this.isIncludeOverheadInd = obj && obj.isIncludeOverheadInd || null;
    this.isPackageInd = obj && obj.isPackageInd || false;
    this.isRecordActive = obj && obj.isRecordActive || null;
    this.justification = obj && obj.justification || '';
    this.lastAuditBy = obj && obj.lastAuditBy || '';
    this.lastAuditDate = obj && obj.lastAuditDate || null;
    this.otherProposedProjects = obj && obj.otherProposedProjects || '';

    this.overheadList = [];
    if (obj && obj.overheadList) {
      obj.overheadList.forEach(item => {
          const ro = new RequirementOverhead(item);
          ro.overheadCost = item.overheadCost;
          ro.overheadPercentage = item.overheadPercentage;
          this.overheadList.push(ro);
        }
      );
    }

    this.packageRefId = obj && obj.packageRefId || null;

    this.packageChildList = [];
    if (obj && obj.packageChildList) {
      obj.packageChildList.forEach(item => this.packageChildList.push(new PackageChild(item)));
    }

    this.phasingSummary = obj && obj.phasingSummary || '';
    this.priority = obj && obj.priority || null;
    this.probability = obj && obj.probability || null;
    this.programType = obj && obj.programType || null;
    this.localProjectNumber = obj && obj.localProjectNumber || null;
    this.otherLocation = obj && obj.otherLocation || null;
    this.programFiscalYear = obj && obj.programFiscalYear || '';
    this.projectExplanation = obj && obj.projectExplanation || '';
    this.fundingSourceRef = obj && obj.fundingSourceRef || null;
    this.designStatus = obj && obj.designStatus || null;
    this.designStatusExplanation = obj && obj.designStatusExplanation || null;
    this.requestDate = obj && obj.requestDate || null;
    this.requesterEmail = obj && obj.requesterEmail || '';
    this.requesterDesignation = obj && obj.requesterDesignation || '';
    this.requesterName = obj && obj.requesterName || '';
    this.requesterPhoneNumber = obj && obj.requesterPhoneNumber || '';
    this.requirementArea = obj && obj.requirementArea || null;
    this.requirementAreaUom = obj && obj.requirementAreaUom || '';
    this.requirementClass = obj && obj.requirementClass || null;
    this.requirementExplanation = obj && obj.requirementExplanation || '';
    this.requirementNumber = obj && obj.requirementNumber || '';
    this.dmlssRequirementNumber = obj && obj.dmlssRequirementNumber || '';
    this.requirementSource = obj && obj.requirementSource || null;
    this.spaceRefList = obj && obj.spaceRefList || [];
    this.sectionRefList = obj && obj.sectionRefList || [];
    this.siteDodaac = obj && obj.siteDodaac || '';
    this.substandardArea = obj && obj.substandardArea || null;
    this.substandardAreaUom = obj && obj.substandardAreaUom || '';
    this.title = obj && obj.title || '';
    this.typeRef = obj && obj.typeRef || null;
    this.workMethodRef = obj && obj.workMethodRef || null;
    this.zoneRefList = obj && obj.zoneRefList || [];
    this.tagRefList = obj && obj.tagRefList || [];
    this.customFieldValues = obj && obj.customFieldValues || [];
    this.isRecordActiveFormatted = obj && obj.isRecordActiveFormatted || '';
    this.requestDateFormatted = obj && obj.requestDateFormatted || '';
    this.validationDate = obj && obj.validationDate || null;
    this.validationSource = obj && obj.validationSource || '';
    this.projectRef = obj && obj.projectRef || null;
    this.workOrderRef = obj && obj.workOrderRef || null;
    this.siteRef = obj && obj.siteRef || null;
    this.interimFacilityNumber = obj && obj.interimFacilityNumber || '';
    this.facilityTypeRef = obj && obj.facilityTypeRef || null;
    this.workflowState = obj && obj.workflowState || new WorkflowState();
    this.requirementWorkflowProcess = obj && obj.requirementWorkflowProcess || new RequirementWorkflowProcess();
    this.primarySystemRef = obj && obj.primarySystemRef || null;
    this.primarySubsystemRef = obj && obj.primarySubsystemRef || null;
    this.journals = obj && obj.journals || [];
    this.clearAssets = obj && obj.clearAssets || false;
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;

    this.priorityList = [];
    if (obj && obj.priorityList) {
      obj.priorityList.forEach(item => this.priorityList.push(new RequirementPriority(item)));
    }
    this.legacyWorkflowHistories = obj && obj.legacyWorkflowHistories || [];

    this.requestFundList = obj && obj.requestFundList ? obj.requestFundList.map(requestFund => new RealPropertyProjectFund(requestFund)) : [];
    this.programmedFundList = obj && obj.programmedFundList ? obj.programmedFundList.map(programmedFund => new RealPropertyProjectFund(programmedFund)) : [];
    this.showFunding = obj && obj.showFunding || false;
  }

  public getWorkflowState(): WorkflowState {
    return this.workflowState;
  }
}
