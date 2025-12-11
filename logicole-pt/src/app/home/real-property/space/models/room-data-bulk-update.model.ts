export class RoomDataBulkUpdate {
  public dataName: string;
  public dataValue: string;
  public roomIds: string[] = [];

  constructor(obj?: RoomDataBulkUpdate) {
    this.dataName = obj && obj.dataName || null;
    this.dataValue = obj && obj.dataValue || null;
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
