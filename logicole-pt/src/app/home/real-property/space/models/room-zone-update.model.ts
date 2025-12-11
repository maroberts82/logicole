export class RoomZoneUpdate {
  public updateAction: string;
  public id: string;
  public name: string;

  constructor(obj?: RoomZoneUpdate) {
    this.updateAction = obj && obj.updateAction || '';
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || '';
  }
}
