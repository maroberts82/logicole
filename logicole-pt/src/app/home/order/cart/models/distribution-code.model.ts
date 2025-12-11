export class DistributionCode {
  public code: string;
  public description: string;

  // PT only
  public displayText: string;

  constructor(obj?: DistributionCode) {
    this.code = obj && obj.code || '';
    this.description = obj && obj.description || '';
  }
}
