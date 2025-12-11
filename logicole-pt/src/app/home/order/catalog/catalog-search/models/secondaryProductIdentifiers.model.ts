export class  SecondaryProductIdentifiers {
  public identifier: string;
  public identifierType: string;

  constructor(obj?: any);
  constructor(obj: SecondaryProductIdentifiers){
    this.identifier = obj && obj.identifier || null;
    this.identifierType = obj && obj.identifierType || null;
  }
}
