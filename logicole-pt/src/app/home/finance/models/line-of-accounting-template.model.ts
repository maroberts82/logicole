import {OrganizationRef} from '@lc-app-models';
import {FinancialSystemRef} from './financial-system-ref.model';
import {FundIdentificationRef} from './fund-identification-ref.model';
import {AccountingClassificationRef} from './accounting-classification-ref.model';
import {CostCenterRef} from './cost-center-ref.model';

export class LineOfAccountingTemplate {
  public id: string;
  public accountingClassificationRef: AccountingClassificationRef;
  public costCenterRef: CostCenterRef;
  public fundIdentificationRef: FundIdentificationRef;
  public fiscalYear: string;
  public duration: number;
  public description: string;
  public financialSystemRef: FinancialSystemRef;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.accountingClassificationRef = obj && obj.accountingClassificationRef;
    this.costCenterRef = obj && obj.costCenterRef;
    this.fundIdentificationRef = obj && obj.fundIdentificationRef;
    this.fiscalYear = obj && obj.fiscalYear;
    this.duration = obj && obj.duration;
    this.description = obj && obj.description;
    this.financialSystemRef = obj && obj.financialSystemRef;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }
}
