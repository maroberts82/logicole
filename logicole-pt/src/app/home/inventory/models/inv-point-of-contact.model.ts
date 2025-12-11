export class InvPointOfContact {
  public isDefault: boolean;
  public firstName: string;
  public lastName: string;
  public title: string;
  public dutyTitle: string;
  public mobilePhone: string;
  public workPhone: string;
  public email: string;
  public website: string;

  constructor(obj?: InvPointOfContact) {
    this.isDefault = obj && obj.isDefault || false;
    this.firstName = obj && obj.firstName || '';
    this.lastName = obj && obj.lastName || '';
    this.title = obj && obj.title || '';
    this.dutyTitle = obj && obj.dutyTitle || '';
    this.mobilePhone = obj && obj.mobilePhone || '';
    this.workPhone = obj && obj.workPhone || '';
    this.email = obj && obj.email || '';
    this.website = obj && obj.website || '';
  }
}
