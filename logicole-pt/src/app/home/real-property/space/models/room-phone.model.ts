export class RoomPhone {
  public phoneExtension: string;
  public phoneClass: string;
  public jackId: string;

  // PT only
  public isNewRecord: boolean = false;
  public isMarkedForDelete: boolean = false;

  constructor(obj?: RoomPhone) {
    this.phoneExtension = obj && obj.phoneExtension || '';
    this.phoneClass = obj && obj.phoneClass || null;
    this.jackId = obj && obj.jackId || '';

    this.isNewRecord = obj && obj.isNewRecord || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
