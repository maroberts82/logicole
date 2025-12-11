export class InvStratificationRef {
  public id: string;
  public name: string;
  public hashValue: number;

  constructor(obj?: any);
  constructor(obj: InvStratificationRef) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
