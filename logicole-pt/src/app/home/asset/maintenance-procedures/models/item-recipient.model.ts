export class ItemRecipient {
  public id: string;
  public name: string;

  constructor(obj?: ItemRecipient) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
  }
}
