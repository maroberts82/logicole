export class EnterpriseProductIdentifierType {
  public id: string;
  public allowDelete: boolean;
  public enterpriseProductIdentifierType: string;


  constructor(obj?: EnterpriseProductIdentifierType) {
    this.id = obj && obj.id;
    this.allowDelete = obj && obj.allowDelete;
    this.enterpriseProductIdentifierType = obj && obj.enterpriseProductIdentifierType;
  }
}
