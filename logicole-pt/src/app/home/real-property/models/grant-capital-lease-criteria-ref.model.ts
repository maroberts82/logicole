export class GrantCapitalLeaseCriteriaRef {
  public id: string;
  public code: string;
  public description: string;

  constructor(obj?: GrantCapitalLeaseCriteriaRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.description = obj && obj.description || null;
  }
}
