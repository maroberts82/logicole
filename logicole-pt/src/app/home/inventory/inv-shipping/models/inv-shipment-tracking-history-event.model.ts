export class InvShipmentTrackingHistoryEvent {
  public id: string;
  public date: string;
  public status: string;
  public location: string;

  constructor(obj?: InvShipmentTrackingHistoryEvent) {
    this.id = obj && obj.id || '';
    this.date = obj && obj.date || '';
    this.status = obj && obj.status || '';
    this.location = obj && obj.location || '';
  }
}
