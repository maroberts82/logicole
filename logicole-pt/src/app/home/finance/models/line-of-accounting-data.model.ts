import {AccountingClassificationRef} from './accounting-classification-ref.model';
import {CostCenterRef} from './cost-center-ref.model';

export class LineOfAccountingData {
  public accountingClassificationRefs: AccountingClassificationRef[] = [];
  public costCenterRefs: CostCenterRef[] = [];

  constructor(obj?: LineOfAccountingData) {
    this.accountingClassificationRefs = obj && obj.accountingClassificationRefs || [];
    this.costCenterRefs = obj && obj.costCenterRefs || [];
  }
}
