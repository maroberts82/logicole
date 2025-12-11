
export class CleaningRequirementContact {
  public firstName: string = '';
  public lastName: string = '';
  public phone: string = '';
  public email: string = '';

  constructor(obj?: CleaningRequirementContact) {
    this.firstName = obj && obj.firstName || '';
    this.lastName = obj && obj.lastName || '';
    this.phone = obj && obj.phone || '';
    this.email = obj && obj.email || '';
  }
}
