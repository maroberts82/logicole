import {FacilityRef} from '../../models/facility-ref.model';
import {ProjectRequest} from './project-request.model';
import {SpaceRef} from '../../space/models/space-ref.model';
import {AssetRef} from '../../../asset/asset-management/models/asset-ref.model';
import {ProjectClassification} from './project-classification.model';
import {ProjectCapitalImprovement} from './project-capital-improvement.model';
import {ProjectPriority} from './project-priority.model';
import {ProjectEstimate} from './project-estimate.model';
import {ProjectDonate} from './project-donate.model';
import {ProjectAssign} from './project-assign.model';
import {ProjectImpact} from './project-impact.model';
import {ProjectMilestone} from './project-milestone.model';
import {RequirementRef} from '../../requirements/models/requirement-ref.model';
import {ProjectAudit} from './project-audit.model';
import {Attachment, OrganizationRef} from '@lc-app-models';
import {ProjectRef} from './project-ref.model';
import {EnvironmentalImpactSummary} from '../../../work-orders/models/environmental-impact-summary.model';
import {WorkOrderRef} from '../../../work-orders/models/work-order-ref.model';
import {ZoneRef} from '../../space/models/zone-ref.model';
import {ProjectContract} from './project-contract.model';
import {ProjectChecklist} from './project-checklist.model';
import {Journal} from '../../../../models/journal.model';
import {TagRef} from '../../../../models/tag-ref.model';
import {SiteRef} from '../../models/site-ref.model';
import {WorkflowItem} from '../../../../common-components/lc-workflow/models/workflow-item';
import {WorkflowState} from '../../../../common-components/lc-workflow/models/workflow-state.model';
import {ProjectReviewComment} from '../components/project-workflow/project-review-comment';
import {CustomFieldValue} from '../../../../models/custom-field-value.model';
import {ProjectChangeOrder} from './project-change-order.model';
import {ProjectBusinessContact} from './project-business-contact';
import {RealPropertyProjectFund} from '../../models/real-property-project-fund.model';

export class Project implements WorkflowItem {
  public id: string = '';
  public projectNumber: string = '';
  public dmlssProjectNumber: string = '';
  public title: string = '';
  public facilityRefList: FacilityRef[] = [];
  public projectRequest: ProjectRequest = new ProjectRequest();
  public spaceRefList: SpaceRef[] = [];
  public zoneRefList: ZoneRef[] = [];
  public assetRefList: AssetRef[] = [];
  public tagRefList: TagRef[] = [];
  public customFieldValues: CustomFieldValue[] = [];
  public businessContactList: ProjectBusinessContact[] = [];
  public estimatedStartDate: Date;
  public estimatedEndDate: Date;
  public projectCompleteDate: Date;
  public projectCancelDate: Date;
  public description: string = '';
  public justification: string = '';
  public projectClassification: ProjectClassification = new ProjectClassification();
  public capitalImprovement: ProjectCapitalImprovement = new ProjectCapitalImprovement();
  public priorityList: ProjectPriority[] = [];
  public projectEstimateList: ProjectEstimate[] = [];
  public projectDonate: ProjectDonate = new ProjectDonate();
  public assignList: ProjectAssign[] = [];
  public impactList: ProjectImpact[] = [];
  public milestoneList: ProjectMilestone[] = [];
  public requirementRefList: RequirementRef[] = [];
  public projectAudit: ProjectAudit = new ProjectAudit();
  public isRecordActive: boolean = false;
  public attachments: Attachment[] = [];
  public environmentalImpactSummary: EnvironmentalImpactSummary = new EnvironmentalImpactSummary();
  public journals: Journal[] = [];
  public siteDodaac: string = '';
  public dmlssProjectSerial: number;
  public associatedProjectRefList: ProjectRef[] = [];
  public workOrderRefList: WorkOrderRef[] = [];
  public projectContractList: ProjectContract[] = [];
  public checklists: ProjectChecklist[] = [];
  public siteRef: SiteRef;
  public workflowState: WorkflowState;
  public comments: Array<ProjectReviewComment>;
  public changeOrdersList: ProjectChangeOrder[] = [];
  public managedByNodeRef: OrganizationRef;

  public requestFundList: RealPropertyProjectFund[] = [];
  public programmedFundList: RealPropertyProjectFund[] = [];

  constructor(obj?: Project) {
    this.id = obj && obj.id || '';
    this.projectNumber = obj && obj.projectNumber || '';
    this.dmlssProjectNumber = obj && obj.dmlssProjectNumber || '';
    this.title = obj && obj.title || '';
    if (obj && obj.facilityRefList) {
      this.facilityRefList = [];
      for (let i = 0; i < obj.facilityRefList.length; i++) {
        this.facilityRefList.push(new FacilityRef(obj.facilityRefList[i]));
      }
    } else {
      this.facilityRefList = [];
    }
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;
    this.projectRequest = obj && obj.projectRequest || new ProjectRequest();
    if (obj && obj.spaceRefList) {
      this.spaceRefList = [];
      for (let i = 0; i < obj.spaceRefList.length; i++) {
        this.spaceRefList.push(new SpaceRef(obj.spaceRefList[i]));
      }
    } else {
      this.spaceRefList = [];
    }
    if (obj && obj.zoneRefList) {
      this.zoneRefList = [];
      for (let i = 0; i < obj.zoneRefList.length; i++) {
        this.zoneRefList.push(new ZoneRef(obj.zoneRefList[i]));
      }
    } else {
      this.zoneRefList = [];
    }
    if (obj && obj.assetRefList) {
      this.assetRefList = [];
      for (let i = 0; i < obj.assetRefList.length; i++) {
        this.assetRefList.push(new AssetRef(obj.assetRefList[i]));
      }
    } else {
      this.assetRefList = [];
    }

    this.tagRefList = [];
    if (obj && obj.tagRefList) {
      obj.tagRefList.forEach(tag => this.tagRefList.push(new TagRef(tag)));
    }

    this.customFieldValues = obj && obj.customFieldValues || [];
    this.estimatedStartDate = obj && obj.estimatedStartDate || null;
    this.estimatedEndDate = obj && obj.estimatedEndDate || null;
    this.projectCompleteDate = obj && obj.projectCompleteDate || null;
    this.projectCancelDate = obj && obj.projectCancelDate || null;
    this.description = obj && obj.description || '';
    this.justification = obj && obj.justification || '';
    this.projectClassification = obj && obj.projectClassification || new ProjectClassification();
    this.capitalImprovement = obj && obj.capitalImprovement || new ProjectCapitalImprovement();
    if (obj && obj.priorityList) {
      this.priorityList = [];
      for (let i = 0; i < obj.priorityList.length; i++) {
        this.priorityList.push(new ProjectPriority(obj.priorityList[i]));
      }
    } else {
      this.priorityList = [];
    }
    if (obj && obj.businessContactList) {
      this.businessContactList = [];
      for (let i = 0; i < obj.businessContactList.length; i++) {
        this.businessContactList.push(new ProjectBusinessContact(obj.businessContactList[i]));
      }
    } else {
      this.businessContactList = [];
    }
    if (obj && obj.projectEstimateList) {
      this.projectEstimateList = [];
      for (let i = 0; i < obj.projectEstimateList.length; i++) {
        this.projectEstimateList.push(new ProjectEstimate(obj.projectEstimateList[i]));
      }
    } else {
      this.projectEstimateList = [];
    }
    this.projectDonate = obj && obj.projectDonate || new ProjectDonate();
    if (obj && obj.assignList) {
      this.assignList = [];
      for (let i = 0; i < obj.assignList.length; i++) {
        this.assignList.push(new ProjectAssign(obj.assignList[i]));
      }
    } else {
      this.assignList = [];
    }
    if (obj && obj.impactList) {
      this.impactList = [];
      for (let i = 0; i < obj.impactList.length; i++) {
        this.impactList.push(new ProjectImpact(obj.impactList[i]));
      }
    } else {
      this.impactList = [];
    }
    if (obj && obj.milestoneList) {
      this.milestoneList = [];
      for (let i = 0; i < obj.milestoneList.length; i++) {
        this.milestoneList.push(new ProjectMilestone(obj.milestoneList[i]));
      }
    } else {
      this.milestoneList = [];
    }
    if (obj && obj.requirementRefList) {
      this.requirementRefList = [];
      for (let i = 0; i < obj.requirementRefList.length; i++) {
        this.requirementRefList.push(new RequirementRef(obj.requirementRefList[i]));
      }
    } else {
      this.requirementRefList = [];
    }
    this.projectAudit = obj && obj.projectAudit || new ProjectAudit();
    this.isRecordActive = obj && obj.isRecordActive || false;
    if (obj && obj.attachments) {
      this.attachments = [];
      for (let i = 0; i < obj.attachments.length; i++) {
        this.attachments.push(obj.attachments[i]);
      }
    } else {
      this.attachments = [];
    }

    this.environmentalImpactSummary = obj && obj.environmentalImpactSummary || new EnvironmentalImpactSummary();
    this.journals = obj && obj.journals || [];
    this.siteDodaac = obj && obj.siteDodaac || '';
    this.dmlssProjectSerial = obj && obj.dmlssProjectSerial || 0;
    if (obj && obj.associatedProjectRefList) {
      this.associatedProjectRefList = [];
      for (let i = 0; i < obj.associatedProjectRefList.length; i++) {
        this.associatedProjectRefList.push(new ProjectRef(obj.associatedProjectRefList[i]));
      }
    } else {
      this.associatedProjectRefList = [];
    }

    if (obj && obj.workOrderRefList) {
      this.workOrderRefList = [];
      for (let i = 0; i < obj.workOrderRefList.length; i++) {
        this.workOrderRefList.push(obj.workOrderRefList[i]);
      }
    } else {
      this.workOrderRefList = [];
    }

    if (obj && obj.projectContractList) {
      this.projectContractList = [];
      for (let i = 0; i < obj.projectContractList.length; i++) {
        this.projectContractList.push(new ProjectContract(obj.projectContractList[i]));
      }
    } else {
      this.projectContractList = [];
    }

    if (obj && obj.checklists) {
      this.checklists = [];
      for (let i = 0; i < obj.checklists.length; i++) {
        this.checklists.push(new ProjectChecklist(obj.checklists[i]));
      }
    } else {
      this.checklists = [];
    }

    if (obj && obj.changeOrdersList) {
      this.changeOrdersList = [];
      for (let i = 0; i < obj.changeOrdersList.length; i++) {
        this.changeOrdersList.push(new ProjectChangeOrder(obj.changeOrdersList[i]));
      }
    } else {
      this.changeOrdersList = [];
    }

    this.siteRef = obj && obj.siteRef || null;
    this.workflowState = obj && obj.workflowState || new WorkflowState();
    this.comments = obj && obj.comments || new Array<ProjectReviewComment>();

    this.requestFundList = obj && obj.requestFundList ? obj.requestFundList.map(requestFund => new RealPropertyProjectFund(requestFund)) : [];
    this.programmedFundList = obj && obj.programmedFundList ? obj.programmedFundList.map(programmedFund => new RealPropertyProjectFund(programmedFund)) : [];
  }

  public getWorkflowState(): WorkflowState {
    return this.workflowState;
  }
}
