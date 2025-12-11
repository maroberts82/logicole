import {FieldConfig} from './field-config.model';

export class FundingNodeConfigChild {
  public type: string;
  public displayLabel: string;
  public autoGenerate: boolean;
  public allowCreate: boolean;
  public isTargetEditable: boolean;
  public requireTarget: boolean;
  public allowCategoryTargets: boolean;
  public requireCategoryTargets: boolean;
  public hasChildLimit: boolean;
  public lockTargetOnceUsed: boolean;
  public childLimit: number;
  public autoGenerateName: boolean;
  public defaultUsageTypes: string[] = [];
  public children: FundingNodeConfigChild[] = [];
  public allowRetire: boolean;
  public fieldConfig: FieldConfig[] = [];
  public usageEditable: boolean = true;

  constructor(obj?: FundingNodeConfigChild) {
    this.type = obj && obj.type || null;
    this.displayLabel = obj && obj.displayLabel || null;
    this.autoGenerate = obj && obj.autoGenerate || false;
    this.allowCreate = obj && obj.allowCreate || true;
    this.isTargetEditable = obj && obj.isTargetEditable || true;
    this.requireTarget = obj && obj.requireTarget || false;
    this.allowCategoryTargets = obj && obj.allowCategoryTargets || true;
    this.requireCategoryTargets = obj && obj.requireCategoryTargets || false;
    this.lockTargetOnceUsed = obj && obj.lockTargetOnceUsed || false;
    this.hasChildLimit = obj && obj.hasChildLimit || false;
    this.childLimit = obj && obj.childLimit || 0;
    this.defaultUsageTypes = obj && obj.defaultUsageTypes || [];
    this.allowRetire = obj && obj.allowRetire || false;
    this.fieldConfig = obj && obj.fieldConfig || [];
    this.usageEditable = obj && obj.usageEditable || true;
  }
}
