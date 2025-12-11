export class ConsultantDropdownOption {
  public email: string;
  public phoneNumber: string;

  public id?: string;
  public fullName?: string;

  constructor(obj?: ConsultantDropdownOption) {
    this.id = obj && obj.id || '';
    this.email = obj && obj.email || '';
    this.phoneNumber = obj && obj.phoneNumber || '';
    this.fullName = obj && obj.fullName || '';
  }
}
