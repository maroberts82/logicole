export class ComponentSubtypeUnitRef {
  public id: string;
  public code: string;
  public description: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.description = obj && obj.description || null;
  }
}
