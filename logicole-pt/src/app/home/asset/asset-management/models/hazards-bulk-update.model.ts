export class HazardsBulkUpdate {
  public updateAction: string;
  public hazard: string;

  constructor(obj?: any) {
    this.updateAction = obj && obj.updateAction || null;
    this.hazard = obj && obj.hazard || null;
  }
}
