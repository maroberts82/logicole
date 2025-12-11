export class ItemIdentifier {
  public identifier: string = '';
  public identifierType: string = '';

  constructor(obj?: ItemIdentifier) {
    this.identifier = obj && obj.identifier;
    this.identifierType = obj && obj.identifierType;
  }
}
