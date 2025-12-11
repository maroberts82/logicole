export class ReconciliationPeriodRef {
  public id: string;
  public endDate: Date;

  constructor(obj?: ReconciliationPeriodRef) {
    this.id = obj && obj.id;
    this.endDate = obj && obj.endDate;
  }
}
