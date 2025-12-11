export class InvReturnVendorCreditInfo {
  public vendor?: string;
  public status?: string;
  public creditAmount?: number;
  public comments?: string;

  constructor(obj?: InvReturnVendorCreditInfo) {
    this.vendor = obj && obj.vendor || '';
    this.status = obj && obj.status || '';
    this.creditAmount = obj && obj.creditAmount || 0;
    this.comments = obj && obj.comments || '';
  }
}
