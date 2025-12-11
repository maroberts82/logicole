import {CriticalItemCategoryRef} from './critical-item-category-record.model';

export class UnspscCriticalItemCategoryMapRecord {
  public criticalItemCategoryRef: CriticalItemCategoryRef;
  public unspscCode: number;

  constructor() {
    this.criticalItemCategoryRef = new CriticalItemCategoryRef();
  }
}
