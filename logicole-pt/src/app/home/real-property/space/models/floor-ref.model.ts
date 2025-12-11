export class FloorRef {
  public id: string;
  public identifier: string;
  public name: string;
  public hashValue: number;

  constructor(obj?: FloorRef) {
    this.id = obj && obj.id || null;
    this.identifier = obj && obj.identifier || null;
    this.name = obj && obj.name || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
