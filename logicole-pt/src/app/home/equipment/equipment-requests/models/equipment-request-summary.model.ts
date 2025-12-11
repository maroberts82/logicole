export class EquipmentRequestSummary {
  public id: string;
  public title: string;
  public reqNumber: string;
  public quantity: number;
  public total: number;
  public status: string;
  public reviewStatus: string;
  public submissionDate: Date;
  public submittedBy: string;
  public submittedByOrg: string;
  public customer: string;
  public reviewerOrg: string;
  public reviewerOrgType: string;
  public updatedDate: Date;
  public dmlssStatus: string;
  public nomenclature: string;
  public deviceCode: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.title = obj && obj.title || '';
    this.reqNumber = obj && obj.reqNumber || '';
    this.quantity = obj && obj.quantity || 0;
    this.total = obj && obj.total || 0;
    this.status = obj && obj.status || '';
    this.reviewStatus = obj && obj.reviewStatus || '';
    this.submissionDate = obj && obj.submissionDate || '';
    this.submittedBy = obj && obj.submittedBy || '';
    this.submittedByOrg = obj && obj.submittedByOrg || '';
    this.customer = obj && obj.customer || '';
    this.reviewerOrg = obj && obj.reviewerOrg || '';
    this.reviewerOrgType = obj && obj.reviewerOrgType || '';
    this.updatedDate = obj && obj.updatedDate || '';
    this.dmlssStatus = obj && obj.dmlssStatus || '';
    this.nomenclature = obj && obj.nomenclature || '';
    this.deviceCode = obj && obj.deviceCode || '';
  }
}
