export class LaborRate {
  public isShop: boolean;
  public isEmployeeType: boolean;
  public id: string;
  public shopRate: number;
  public militaryRate: number;
  public civilianRate: number;
  public contractorRate: number;
  public localNationalRate: number;

  constructor(obj?: LaborRate) {
    this.id = obj && obj.id;
    this.shopRate = obj && obj.shopRate;
    this.militaryRate = obj && obj.militaryRate;
    this.civilianRate = obj && obj.civilianRate;
    this.contractorRate = obj && obj.contractorRate;
    this.localNationalRate = obj && obj.localNationalRate;
    this.isShop = obj && obj.isShop;
    this.isEmployeeType = obj && obj.isEmployeeType;
  }
}
