export class RoomAttributeUpdate {
  public updateAction: string;
  public id: string;
  public type: string;
  public name: string;
  public value: string;

  constructor(obj?: RoomAttributeUpdate) {
    this.updateAction = obj && obj.updateAction || '';
    this.id = obj && obj.id || null;
    this.type = obj && obj.type || '';
    this.name = obj && obj.name || '';
    this.value = obj && obj.value || '';
  }
}
