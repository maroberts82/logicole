export class SlepSite {

  public dodaacId: string;
  public dodaacName: string;
  public isActive: boolean;
  public customerId: string;
  public attnToName: string;
  public attnToPhoneNum: string;
  public attnToEmail: string;
  public attnToAddress: string;
  public updatedDate: string;
  public updatedBy: string;
  public isLogicoleInventory: boolean;

  constructor(obj?: SlepSite) {
    this.dodaacId = obj && obj.dodaacId || '';
    this.dodaacName = obj && obj.dodaacName || '';
    this.isActive = obj && obj.isActive || false;
    this.customerId = obj && obj.customerId || '';
    this.attnToName = obj && obj.attnToName || '';
    this.attnToPhoneNum = obj && obj.attnToPhoneNum || '';
    this.attnToEmail = obj && obj.attnToEmail || '';
    this.attnToAddress = obj && obj.attnToAddress || '';
    this.updatedDate = obj && obj.updatedDate || '';
    this.updatedBy = obj && obj.updatedBy || '';
    this.isLogicoleInventory = obj && obj.isLogicoleInventory || false;
  }
}
