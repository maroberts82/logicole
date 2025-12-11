export class RoomOccupancyUpdate {
  public updateAction: string;
  public id: string = '';
  public customerIdDashName: string = '';
  public sharedSpace: number = 0;

  constructor(obj?: RoomOccupancyUpdate) {
    this.updateAction = obj && obj.updateAction || '';
    this.id = obj && obj.id || '';
    this.customerIdDashName = obj && obj.customerIdDashName || '';
    this.sharedSpace = obj && obj.sharedSpace || 0;
  }
}
