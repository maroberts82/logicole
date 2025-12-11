export class CommandClaimant {
  public id: string;
  public code: string;
  public description: string;
  public service: string;
  public reportingComponentCode: string;

  constructor(obj?: CommandClaimant) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.description = obj && obj.description || '';
    this.service = obj && obj.service || '';
    this.reportingComponentCode = obj && obj.reportingComponentCode || '';
  }
}
