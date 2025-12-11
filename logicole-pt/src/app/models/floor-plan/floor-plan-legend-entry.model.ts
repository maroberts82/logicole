export class FloorPlanLegendEntry {
  public roomNumber: string = '';
  public key: string = '';
  public color: string = '';
  public pattern: string = '';
  public area: number = 0;

  constructor(obj?: FloorPlanLegendEntry) {
    this.roomNumber = obj && obj.roomNumber || '';
    this.key = obj && obj.key || '';
    this.color = obj && obj.color || '';
    this.pattern = obj && obj.pattern || '';
    this.area = obj && obj.area || 0;
  }
}
