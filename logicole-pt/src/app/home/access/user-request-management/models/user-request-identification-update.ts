export class UserRequestIdentificationUpdate {
  public id: string;
  public profileName: string;
  public expirationDate: Date;
  public firstName: string;
  public lastName: string;
  public email: string;
  public phoneNumbers: Array<any>;
  public pkiDn: string;
  public profileExpirationDate: Date;
  public reasonForAccess: string;
}
