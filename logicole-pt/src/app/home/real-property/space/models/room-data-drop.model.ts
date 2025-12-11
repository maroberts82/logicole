
export class RoomDataDrop {
  public dataDropId: string;

  // PT only
  public isNewRecord: boolean = false;
  public isMarkedForDelete: boolean = false;

  constructor(obj?: RoomDataDrop) {
    this.dataDropId = obj && obj.dataDropId || '';
    this.isNewRecord = obj && obj.isNewRecord || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
