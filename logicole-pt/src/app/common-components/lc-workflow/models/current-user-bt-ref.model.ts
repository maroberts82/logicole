export class CurrentUserBtRef {
  public fullName: string;
  public pkiDn: string;
  public currentOrgId: string;
  public orgTypeId: string;
  public correlationId: string;

  constructor(obj?: any) {
    this.fullName = obj && obj.fullName;
    this.pkiDn = obj && obj.pkiDn;
    this.currentOrgId = obj && obj.currentOrgId;
    this.orgTypeId = obj && obj.orgTypeId;
    this.correlationId = obj && obj.correlationId;
  }
}
