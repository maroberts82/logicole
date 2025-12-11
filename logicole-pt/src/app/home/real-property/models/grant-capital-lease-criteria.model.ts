export class GrantCapitalLeaseCriteria {
  public id: string;
  public code: string;
  public description: string;

  constructor(obj?: GrantCapitalLeaseCriteria) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.description = obj && obj.description || null;
  }
}
