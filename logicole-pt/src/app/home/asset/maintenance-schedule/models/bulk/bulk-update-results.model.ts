import {FailedItem} from '../../../../real-property/models/failed-item.model';

export class BulkUpdateResults {
  public succeedItems: string[] = [];
  public failedItems: FailedItem[] = [];

  constructor(obj?: BulkUpdateResults) {
    if (obj && obj.succeedItems) {
      this.succeedItems = [];
      for (let i = 0; i < obj.succeedItems.length; i++) {
        this.succeedItems.push(obj.succeedItems[i]);
      }
    } else {
      this.succeedItems = [];
    }

    if (obj && obj.failedItems) {
      this.failedItems = [];
      for (let i = 0; i < obj.failedItems.length; i++) {
        this.failedItems.push(obj.failedItems[i]);
      }
    } else {
      this.failedItems = [];
    }
  }
}
