export class FacilityLeaseCost {
  public feeCost: number;
  public improveCosts: number;
  public leaseYear: string;
  public rentCost: number;

  // PT Field
  public isMarkedForDelete: boolean = false;

  constructor(obj?: FacilityLeaseCost) {
    this.feeCost = obj && obj.feeCost || 0;
    this.improveCosts = obj && obj.improveCosts || 0;
    this.leaseYear = obj && obj.leaseYear || '';
    this.rentCost = obj && obj.rentCost || 0;

  }
}
