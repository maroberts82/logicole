import {FinancialSystemRef} from './financial-system-ref.model';
import {FundingNodeConfigChild} from './funding-node-config-child.model';
import {FieldConfig} from './field-config.model';
import {FundingSourceField} from './funding-source-field.model';

export class FundingNodeConfig {
  public id: string;
  public financialSystemRef: FinancialSystemRef;
  public type: string;
  public subType: string;
  public displayLabel: string;
  public allowCreate: boolean;
  public allowRetire: boolean;
  public allowExpire: boolean;
  public isEditable: boolean;
  public isTargetRequired: boolean;
  public isTargetEditable: boolean;
  public markForRollover: boolean;
  public hasSLOA: boolean;
  public hasChildLimit: boolean;
  public childLimit: number;
  public children: FundingNodeConfigChild[] = [];
  public fieldConfig: FieldConfig[] = [];
  public filters: FundingSourceField[] = [];

  constructor(obj?: FundingNodeConfig) {
    this.id = obj && obj.id || null;
    this.financialSystemRef = obj && obj.financialSystemRef || new FinancialSystemRef();
    this.type = obj && obj.type || null;
    this.subType = obj && obj.subType || null;
    this.displayLabel = obj && obj.displayLabel || null;
    this.allowCreate = obj && obj.allowCreate || true;
    this.allowRetire = obj && obj.allowRetire || true;
    this.allowExpire = obj && obj.allowExpire || true;
    this.isEditable = obj && obj.isEditable || true;
    this.isTargetRequired = obj && obj.isTargetRequired || true;
    this.isTargetEditable = obj && obj.isTargetEditable || true;
    this.markForRollover = obj && obj.markForRollover || false;
    this.hasSLOA = obj && obj.hasSLOA || true;
    this.hasChildLimit = obj && obj.hasChildLimit || false;
    this.childLimit = obj && obj.childLimit || 0;
    this.fieldConfig = obj && obj.fieldConfig || [];
    this.filters = obj && obj.filters || [];
  }
}
