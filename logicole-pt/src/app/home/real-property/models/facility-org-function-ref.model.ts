export class FacilityOrgFunctionRef {
  public id: string;
  public description: string;
  public hashValue: number;

  constructor(obj?: FacilityOrgFunctionRef) {
    this.id = obj && obj.id || '';
    this.description = obj && obj.description || '';
    this.hashValue = obj && obj.hashValue || 0;
  }
}
