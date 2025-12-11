export class DemandCode {
  public code: string;
  public description: string;

  // PT only
  public displayText: string;

  constructor(obj?: DemandCode) {
    this.code = obj && obj.code || '';
    this.description = obj && obj.description || '';
  }
}
