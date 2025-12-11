export class InvReturnPickupInfo {
  public pocLastName?: string;
  public pocFirstName?: string;
  public pocPhone?: string;
  public pocEmail?: string;
  public pickupDate?: string;
  public comments?: string;
  public referenceDoc?: string;

  constructor(obj?: InvReturnPickupInfo) {
    this.pocLastName = obj && obj.pocLastName || '';
    this.pocFirstName = obj && obj.pocFirstName || '';
    this.pocPhone = obj && obj.pocPhone || '';
    this.pocEmail = obj && obj.pocEmail || '';
    this.pickupDate = obj && obj.pickupDate || '';
    this.comments = obj && obj.comments || '';
    this.referenceDoc = obj && obj.referenceDoc || '';
  }
}
