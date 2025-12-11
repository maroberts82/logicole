export class RealPropertyFundingNodeSummary {
  public id: string;
  public name: string;
  public description: string;
  public status: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;
    this.status = obj && obj.status || null;
  }
}
