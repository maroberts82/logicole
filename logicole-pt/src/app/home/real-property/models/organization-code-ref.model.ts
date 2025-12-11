export class OrganizationCodeRef {
  public id: string;
  public code: string;
  public name: string;
  public description: string;

  constructor(obj?: OrganizationCodeRef) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.name = obj && obj.name || '';
    this.description = obj && obj.description || '';
  }
}
