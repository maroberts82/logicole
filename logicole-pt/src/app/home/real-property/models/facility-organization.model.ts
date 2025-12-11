export class FacilityOrganization {
  public id: string = '';
  public orgFunction: string = '';
  public orgName: string = '';

  constructor(obj?: FacilityOrganization) {
    this.id = obj && obj.id || '';
    this.orgFunction = obj && obj.orgFunction;
    this.orgName = obj && obj.orgName;
  }
}
