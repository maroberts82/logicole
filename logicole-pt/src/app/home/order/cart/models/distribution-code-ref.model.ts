export class DistributionCodeRef {
  public id?: string;
  public code: string;
  public description: string;

  constructor(obj?: DistributionCodeRef) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
  }
}
