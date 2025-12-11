import {OrganizationRef} from '@lc-app-models';

export class RequirementSummary {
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

  // PT only
  public isRecordActiveFormatted: string = '';
  public selected: boolean = false;
  public requestDateFormatted: string = '';
  public totalEstimate: number;

  constructor(obj?: RequirementSummary) {
    this.id = obj && obj.id || '';
    this.siteName = obj && obj.siteName || '';
    this.facilityName = obj && obj.facilityName || '';
    this.facilityNumber = obj && obj.facilityNumber || '';
    this.interimFacilityNumber = obj && obj.interimFacilityNumber || '';
    this.facilityRpuid = obj && obj.facilityRpuid || '';
    this.isPackageInd = obj && obj.isPackageInd || false;
    this.packageRefId = obj && obj.packageRefId || null;
    this.requirementNumber = obj && obj.requirementNumber || '';
    this.dmlssRequirementNumber = obj && obj.dmlssRequirementNumber || '';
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

    this.isRecordActiveFormatted = obj && obj.isRecordActiveFormatted || '';
    this.selected = obj && obj.selected || false;
    this.requestDateFormatted = obj && obj.requestDateFormatted || '';
    this.totalEstimate = obj && obj.totalEstimate || 0;

  }
}
