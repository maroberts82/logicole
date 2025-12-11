export class AssociatedOrganizationRef {

  public id: string = '';
  public code: string;
  public name: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.name = obj && obj.name || '';
  }

}
