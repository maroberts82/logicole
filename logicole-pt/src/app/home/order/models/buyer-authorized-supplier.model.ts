export class BuyerAuthorizedSupplier {
  public isSelected: boolean;
  public id: string;
  public name: string;
  public description: string;
  public org: string;
  public orgName: string;
  public siteName: string;

  constructor(obj?: any);
  constructor(obj: BuyerAuthorizedSupplier){
    this.isSelected = obj && obj.isSelected || false;
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;
    this.org = obj && obj.org || null;
    this.orgName = obj && obj.orgName || null;
    this.siteName = obj && obj.siteName || null;
  }
}
