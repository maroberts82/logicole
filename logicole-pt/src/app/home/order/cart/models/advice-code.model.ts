export class AdviceCode {
  public id: string;
  public code: string;
  public description: string;

  // PT only
  public displayText: string;

  constructor(obj?: AdviceCode) {
    this.code = obj && obj.code || '';
    this.description = obj && obj.description || '';
  }
}
