export class RoomHazardUpdate {
  public updateAction: string;
  public id: string;
  public name: string;
  public comments: string;

  constructor(obj?: RoomHazardUpdate) {
    this.updateAction = obj && obj.updateAction || '';
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || '';
    this.comments = obj && obj.comments || '';
  }
}
