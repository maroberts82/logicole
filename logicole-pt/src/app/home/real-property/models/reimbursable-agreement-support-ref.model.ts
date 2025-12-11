export class ReimbursableAgreementSupportRef {
  public id: string;
  public code: string;
  public description: string;
  public supportPercentage: number;
  public hashValue: number;

  constructor(obj?: ReimbursableAgreementSupportRef) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.description = obj && obj.description || '';
    this.supportPercentage = obj && obj.supportPercentage || 0.0;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
