import {OrganizationRef} from '@lc-app-models';
import {ZoneRef} from '../../space/models/zone-ref.model';
import {SpaceRef} from '../../space/models/space-ref.model';
import {SectionRef} from '../../section/models/section-ref.model';
import {AssetRef} from '../../../asset/asset-management/models/asset-ref.model';

export class RequirementPackage {
  public id: string = '';
  public siteName: string = '';
  public facilityName: string = '';
  public facilityNumber: string = '';
  public interimFacilityNumber: string = '';
  public facilityRpuid: string = '';
  public isPackageInd: boolean;
  public packageRefId: string = '';
  public requirementNumber: string = '';
  public dmlssRequirementNumber: string = '';
  public title: string = '';
  public requirementType: string = '';
  public requirementClass: string = '';
  public requirementCode: string = '';
  public requester: string = '';
  public requestDate: Date;
  public requirementPriority: string = '';
  public criticality: string;
  public recordStatus: boolean;
  public roomIdList: Array<string>;
  public packageNumber: string = '';
  public estimateDesignAmt: number;
  public estimateWorkAmt: number;
  public designFiscalYear: string = '';
  public programFiscalYear: string = '';
  public localProjectNumber: string = '';
  public managedByNodeRef: OrganizationRef;

  public workflowCurrentStepName: string = '';
  public workflowPreviousActionName: string = '';

  public assetRefList: AssetRef[] = [];
  public sectionRefList: SectionRef[] = [];

  public zoneRefList: ZoneRef[] = [];
  public spaceRefList: SpaceRef[] = [];

  public impactNotProvided: string;
  public currentSituation: string;
  public requirementExplanation: string;
  public hazmatInfo: string;
  public projectExplanation: string;
  public economicAnalysis: string;
  public phasingSummary: string;
  public otherProposedProjects: string;

  // PT only
  public isRecordActiveFormatted: string = '';
  public selected: boolean = false;
  public requestDateFormatted: string = '';
  public totalEstimate: number;

  constructor(obj?: RequirementPackage) {
    this.id = obj && obj.id || '';
    this.siteName = obj && obj.siteName || '';
    this.facilityName = obj && obj.facilityName || '';
    this.facilityNumber = obj && obj.facilityNumber || '';
    this.interimFacilityNumber = obj && obj.interimFacilityNumber || '';
    this.facilityRpuid = obj && obj.facilityRpuid || '';
    this.isPackageInd = obj && obj.isPackageInd || false;
    this.packageRefId = obj && obj.packageRefId || null;
    this.requirementNumber = obj && obj.requirementNumber || '';
    this.title = obj && obj.title || '';
    this.requirementType = obj && obj.requirementType || '';
    this.requirementClass = obj && obj.requirementClass || '';
    this.requirementCode = obj && obj.requirementCode || '';
    this.requester = obj && obj.requester || '';
    this.requestDate = obj && obj.requestDate || null;
    this.requirementPriority = obj && obj.requirementPriority || '';
    this.criticality = obj && obj.criticality || '';
    this.recordStatus = obj && obj.recordStatus || false;
    this.roomIdList = obj && obj.roomIdList || [];
    this.packageNumber = obj && obj.packageNumber || '';
    this.estimateDesignAmt = obj && obj.estimateDesignAmt || 0;
    this.estimateWorkAmt = obj && obj.estimateWorkAmt || 0;
    this.designFiscalYear = obj && obj.designFiscalYear || '';
    this.programFiscalYear = obj && obj.programFiscalYear || '';
    this.localProjectNumber = obj && obj.localProjectNumber || '';
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;

    this.workflowCurrentStepName = obj && obj.workflowCurrentStepName || '';
    this.workflowPreviousActionName = obj && obj.workflowPreviousActionName || '';

    this.assetRefList = obj && obj.assetRefList || [];
    this.sectionRefList = obj && obj.sectionRefList || [];

    this.zoneRefList = obj && obj.zoneRefList || [];
    this.spaceRefList = obj && obj.spaceRefList || [];

    this.impactNotProvided = obj && obj.impactNotProvided || '';
    this.currentSituation = obj && obj.currentSituation || '';
    this.requirementExplanation = obj && obj.requirementExplanation || '';
    this.hazmatInfo = obj && obj.hazmatInfo || '';
    this.projectExplanation = obj && obj.projectExplanation || '';
    this.economicAnalysis = obj && obj.economicAnalysis || '';
    this.phasingSummary = obj && obj.phasingSummary || '';
    this.otherProposedProjects = obj && obj.otherProposedProjects || '';

    this.isRecordActiveFormatted = obj && obj.isRecordActiveFormatted || '';
    this.selected = obj && obj.selected || false;
    this.requestDateFormatted = obj && obj.requestDateFormatted || '';
    this.totalEstimate = obj && obj.totalEstimate || 0;

  }
}
