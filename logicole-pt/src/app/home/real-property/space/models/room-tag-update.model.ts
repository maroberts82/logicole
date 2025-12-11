export class RoomTagUpdate {
  public updateAction: string;
  public id: string;
  public name: string;

  constructor(obj?: RoomTagUpdate) {
    this.updateAction = obj && obj.updateAction || '';
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || '';
  }
}
