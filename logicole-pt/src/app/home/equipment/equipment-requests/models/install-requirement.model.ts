export class InstallRequirement {
  public description: string;
  public cost: number;
  public includedCost: boolean;

  constructor(obj?: any) {
    this.description = obj && obj.description || '';
    this.cost = obj && obj.cost || null;
    this.includedCost = obj && obj.includedCost || false;
  }
}
