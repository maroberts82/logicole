export class ProjectFundSummary {
  public type: string = '';
  public amount: number = 0;

  constructor(obj?: any) {
    this.type = obj?.type || '';
    this.amount = obj?.amount || 0;
  }
}
