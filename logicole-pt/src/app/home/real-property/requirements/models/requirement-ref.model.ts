export class RequirementRef {
  public id: string;
  public requirementNumber: string;
  public title: string;
  public siteDodaac: string;
  public packageRefId: string;
  public hashValue: number;

  constructor(obj?: RequirementRef) {
    this.id = obj && obj.id || null;
    this.requirementNumber = obj && obj.requirementNumber || null;
    this.title = obj && obj.title || null;
    this.siteDodaac = obj && obj.siteDodaac || null;
    this.packageRefId = obj && obj.packageRefId || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
