export class GrantAuthorityType {
  public id: string;
  public code: string;
  public name: string;
  public description: string;

  constructor(obj?: GrantAuthorityType) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;
  }
}
