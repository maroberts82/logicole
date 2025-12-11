export class FundingSourceContinuation {
  public id: any;
  public authorizationId: string;
  public endDate: Date;
  public status: string;
  public type: string;
  public createdDate: Date;
  public createdBy: string;

  constructor(obj?: FundingSourceContinuation) {
    this.id = obj && obj.id || null;
    this.authorizationId = obj && obj.authorizationId || null;
    this.endDate = (obj && obj.endDate) ? new Date(obj.endDate) : new Date();
    this.status = obj && obj.status || null;
    this.type = obj && obj.type || null;
    this.createdDate = obj && obj.createdDate || new Date();
    this.createdBy = obj && obj.createdBy || null;
  }
}
