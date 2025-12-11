

export class FinanceDecision {
  public actions: string[];
  public lineNumber: number[];

  constructor(obj?: FinanceDecision) {
    this.actions =  obj && obj.actions || [];
    this.lineNumber =  obj && obj.lineNumber || [];
  }
}
