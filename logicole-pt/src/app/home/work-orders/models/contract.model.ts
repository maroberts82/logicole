export class Contract {
  public contractorName: string;
  public contractNumber: string;
  public contractType: string;
  public phoneNumber: string;
  public oneTime: boolean;

  constructor(obj?: Contract) {
    this.contractorName = obj && obj.contractorName || '';
    this.contractNumber = obj && obj.contractNumber || '';
    this.contractType = obj && obj.contractType || '';
    this.phoneNumber = obj && obj.phoneNumber || '';
    this.oneTime = obj && obj.oneTime || false;
  }
}
