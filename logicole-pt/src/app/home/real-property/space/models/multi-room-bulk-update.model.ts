import {BulkDataFieldUpdate} from './bulk-data-field-update.model';

export class MultiRoomBulkUpdate {
  public dataFieldUpdateList: BulkDataFieldUpdate[] = [];
  public roomIds: string[] = [];

  constructor(obj?: MultiRoomBulkUpdate) {
    if (obj && obj.dataFieldUpdateList) {
      this.dataFieldUpdateList = [];
      for (let i = 0; i < obj.dataFieldUpdateList.length; i++) {
        this.dataFieldUpdateList.push(obj.dataFieldUpdateList[i]);
      }
    } else {
      this.dataFieldUpdateList = [];
    }
    if (obj && obj.roomIds) {
      this.roomIds = [];
      for (let i = 0; i < obj.roomIds.length; i++) {
        this.roomIds.push(obj.roomIds[i]);
      }
    } else {
      this.roomIds = [];
    }
  }
}
