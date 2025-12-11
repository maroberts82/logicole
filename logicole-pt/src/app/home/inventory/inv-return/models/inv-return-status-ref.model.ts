export class InvReturnStatusRef {
  public id: string;
  public name: string;
  public hashValue: number;

  constructor(obj?: InvReturnStatusRef) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.hashValue = obj && obj.hashValue || 0;
  }
}
