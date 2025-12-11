export class WorkLoadTotals {
  public count: number;
  public cost: number;
  public laborHours: number;
  public startDate: Date;

  constructor(obj?: WorkLoadTotals) {
    this.count = obj && obj.count || 0;
    this.cost = obj && obj.cost || 0;
    this.laborHours = obj && obj.laborHours || 0;
    this.startDate = obj && obj.startDate || new Date();
  }

}
