import {Injectable} from '@angular/core';
import {UnspscCriticalItemCategoryMapRecord} from '../models/unspsc-critical-item-category-map-record.model';

@Injectable()
export class UnspscCriticalItemCategoryMapDataServiceMock {

  public tempData: Array<UnspscCriticalItemCategoryMapRecord>;

  constructor() {
  }

}
