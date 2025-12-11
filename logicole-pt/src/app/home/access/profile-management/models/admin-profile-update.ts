export class AdminProfileUpdate {
  public id: string;
  public profileName: string;
  public expirationDate: Date;
  public firstName: string;
  public lastName: string;
  public email: string;
  public phone: Array<any>;
  public pkiDn: string;
  public reasonForAccess: string;
  public invitationExpiration: Date;
  public businessIntelligenceId: string;
}
