export class OrganizationCode {
  public id: string;
  public code: string;
  public name: string;
  public description: string;
  public hashValue: number;

  constructor(obj?: OrganizationCode) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
