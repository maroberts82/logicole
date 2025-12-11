export class GrantAuthorityTypeRef {
  public id: string;
  public code: string;
  public name: string;
  public description: string;

  constructor(obj?: GrantAuthorityTypeRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;
  }
}
