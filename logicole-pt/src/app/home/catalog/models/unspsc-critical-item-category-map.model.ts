import {CriticalItemCategoryRef} from '../../jmlfdc-admin/abi-management/models/critical-item-category-record.model';

export class UnspscCriticalItemCategoryMap {
  public id: string;
  public criticalItemCategoryRef: CriticalItemCategoryRef;
  public unspscCode: number;

  constructor(obj?: UnspscCriticalItemCategoryMap) {
    this.id = obj && obj.id;
    this.criticalItemCategoryRef = obj && obj.criticalItemCategoryRef;
    this.unspscCode = obj && obj.unspscCode;
  }
}
