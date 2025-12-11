export class Person {

  public userId: string;
  public firstName: string;
  public lastName: string;
  public phoneNumber: string;
  public email: string;
  public defaultDodaac: string;

  constructor(obj?: Person) {
    this.userId = obj && obj.userId || '';
    this.firstName = obj && obj.firstName || '';
    this.lastName = obj && obj.lastName || '';
    this.phoneNumber = obj && obj.phoneNumber || '';
    this.email = obj && obj.email || '';
    this.defaultDodaac = obj && obj.defaultDodaac || '';
  }
}
