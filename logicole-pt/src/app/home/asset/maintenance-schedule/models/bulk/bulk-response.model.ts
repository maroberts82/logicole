import {FailedItem} from './failed-item.model';

export class BulkResponse {
  public successfulItems: string[];
  public failedItems: FailedItem[];

  constructor(obj?: BulkResponse) {
    this.successfulItems = obj && obj.successfulItems || [];
    this.failedItems = obj && obj.failedItems || [];
  }

}
